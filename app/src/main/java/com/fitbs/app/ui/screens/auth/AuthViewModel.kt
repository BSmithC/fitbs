package com.fitbs.app.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val forgotPasswordMessage: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false
)

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false
)

/** Controls the one-time startup gate so a remembered session never flashes Login first. */
sealed interface SessionRestoreState {
    data object Checking : SessionRestoreState
    data object ShowRestoreSplash : SessionRestoreState
    data object Ready : SessionRestoreState
}

class AuthViewModel(private val container: AppContainer) : ViewModel() {

    private val authRepository = container.authRepository

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _sessionRestoreState = MutableStateFlow<SessionRestoreState>(SessionRestoreState.Checking)
    val sessionRestoreState: StateFlow<SessionRestoreState> = _sessionRestoreState.asStateFlow()

    init {
        viewModelScope.launch {
            val isLoggedIn = container.userPreferences.isLoggedInFlow.first()
            val rememberMe = container.userPreferences.rememberMeFlow.first()
            val email = container.userPreferences.userEmailFlow.first()

            when {
                isLoggedIn && rememberMe && email.isNotBlank() -> {
                    // Valid locally remembered demo session: show branded restore splash, then enter app.
                    _sessionRestoreState.value = SessionRestoreState.ShowRestoreSplash
                    delay(1400)
                    _sessionRestoreState.value = SessionRestoreState.Ready
                }
                isLoggedIn && (!rememberMe || email.isBlank()) -> {
                    // Session exists but is not restorable (remember disabled / incomplete) -> require login.
                    container.userPreferences.clearTransientSession()
                    _sessionRestoreState.value = SessionRestoreState.Ready
                }
                else -> {
                    _sessionRestoreState.value = SessionRestoreState.Ready
                }
            }
        }
    }

    fun onLoginEmailChanged(email: String) {
        _loginState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onLoginPasswordChanged(password: String) {
        _loginState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun toggleLoginRememberMe() {
        _loginState.update { it.copy(rememberMe = !it.rememberMe) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun login() {
        val state = _loginState.value
        val email = state.email.trim()
        val password = state.password

        val emailErr = validateEmail(email)
        val passwordErr = when {
            password.isBlank() -> "La contraseña es obligatoria"
            password.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
            else -> null
        }
        if (emailErr != null || passwordErr != null) {
            _loginState.update { it.copy(emailError = emailErr, passwordError = passwordErr) }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, generalError = null) }
            val result = authRepository.signIn(email, password, state.rememberMe)
            result.onSuccess {
                _loginState.update { current ->
                    current.copy(isLoading = false, isSuccess = true, password = "")
                }
            }.onFailure { error ->
                _loginState.update {
                    it.copy(isLoading = false, generalError = error.message ?: "No se pudo iniciar sesión.")
                }
            }
        }
    }

    fun requestPasswordReset() {
        val email = _loginState.value.email.trim()
        val emailErr = validateEmail(email)
        if (emailErr != null) {
            _loginState.update { it.copy(emailError = emailErr) }
            return
        }
        viewModelScope.launch {
            val result = authRepository.requestPasswordReset(email)
            val message = result.exceptionOrNull()?.message
                ?: "Si existe una cuenta, se enviarán instrucciones a $email."
            _loginState.update { it.copy(forgotPasswordMessage = message) }
        }
    }

    fun clearForgotPasswordMessage() {
        _loginState.update { it.copy(forgotPasswordMessage = null) }
    }

    fun onRegisterNameChanged(name: String) {
        _registerState.update { it.copy(name = name, nameError = null, generalError = null) }
    }

    fun onRegisterEmailChanged(email: String) {
        _registerState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onRegisterPasswordChanged(password: String) {
        _registerState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onRegisterConfirmPasswordChanged(confirm: String) {
        _registerState.update { it.copy(confirmPassword = confirm, confirmPasswordError = null, generalError = null) }
    }

    fun toggleRegisterPasswordVisibility() {
        _registerState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleRegisterConfirmPasswordVisibility() {
        _registerState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register() {
        val state = _registerState.value
        val name = state.name.trim()
        val email = state.email.trim()
        val password = state.password
        val confirm = state.confirmPassword

        val nameErr = if (name.isBlank()) "El nombre es obligatorio" else null
        val emailErr = validateEmail(email)
        val passErr = when {
            password.isBlank() -> "La contraseña es obligatoria"
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
        val confirmErr = when {
            confirm.isBlank() -> "Confirma tu contraseña"
            confirm != password -> "Las contraseñas no coinciden"
            else -> null
        }
        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _registerState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, generalError = null) }
            val result = authRepository.signUp(name, email, password)
            result.onSuccess {
                _registerState.update { current ->
                    current.copy(isLoading = false, isSuccess = true, password = "", confirmPassword = "")
                }
            }.onFailure { error ->
                _registerState.update {
                    it.copy(isLoading = false, generalError = error.message ?: "No se pudo crear la cuenta.")
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut()
            _loginState.value = LoginUiState()
            _registerState.value = RegisterUiState()
        }
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "El correo electrónico es obligatorio"
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Ingresa un correo electrónico válido"
        else -> null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AuthViewModel(fitBSApp().container)
            }
        }
    }
}
