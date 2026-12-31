package com.fitbs.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.fitbs.app.ui.components.FitBSBrandHeader
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.registerState.collectAsState()
    val hasLetter = state.password.any { it.isLetter() }
    val hasDigit = state.password.any { it.isDigit() }
    val isLongEnough = state.password.length >= 6
    val strength = listOf(isLongEnough, hasLetter && hasDigit).count { it }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                FitBSBrandHeader(subtitle = "Crea tu espacio de entrenamiento")

                Spacer(Modifier.height(32.dp))

                SectionCard {
                    FitBSSectionHeader(
                        title = "Crear cuenta",
                        subtitle = "Personaliza tu perfil y empieza a registrar tu progreso"
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))

                    if (state.generalError != null) {
                        FitBSInlineBanner(state.generalError!!, isError = true)
                        Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    }

                    FitBSTextField(
                        value = state.name,
                        onValueChange = viewModel::onRegisterNameChanged,
                        label = "Nombre completo",
                        leadingIcon = Icons.Default.Person,
                        errorText = state.nameError
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))

                    FitBSTextField(
                        value = state.email,
                        onValueChange = viewModel::onRegisterEmailChanged,
                        label = "Correo electrónico",
                        leadingIcon = Icons.Default.Email,
                        errorText = state.emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))

                    FitBSTextField(
                        value = state.password,
                        onValueChange = viewModel::onRegisterPasswordChanged,
                        label = "Contraseña",
                        leadingIcon = Icons.Default.Lock,
                        trailingIcon = {
                            IconButton(onClick = viewModel::toggleRegisterPasswordVisibility) {
                                Icon(
                                    imageVector = if (state.isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (state.isPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        errorText = state.passwordError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    if (state.password.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when (strength) {
                                0 -> "Mínimo 6 caracteres"
                                1 -> "Añade letras y números para una clave más fuerte"
                                else -> "Contraseña robusta"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (strength == 2) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))

                    FitBSTextField(
                        value = state.confirmPassword,
                        onValueChange = viewModel::onRegisterConfirmPasswordChanged,
                        label = "Confirmar contraseña",
                        leadingIcon = Icons.Default.Lock,
                        trailingIcon = {
                            IconButton(onClick = viewModel::toggleRegisterConfirmPasswordVisibility) {
                                Icon(
                                    imageVector = if (state.isConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (state.isConfirmPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (state.isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        errorText = state.confirmPasswordError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))

                    FitBSButton(
                        text = if (state.isLoading) "Creando cuenta..." else "Crear cuenta",
                        onClick = viewModel::register,
                        enabled = !state.isLoading
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    FitBSInlineBanner(
                        message = "Registro local de demostración: solo se guardan tu nombre y correo en este dispositivo. La contraseña nunca se persiste."
                    )
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "¿Ya tienes cuenta?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToLogin) {
                        Text(
                            text = "Iniciar sesión",
                            style = FitBSType.BodyEmphasis,
                            color = OrangePrimary
                        )
                    }
                }
            }
        }
    }
}
