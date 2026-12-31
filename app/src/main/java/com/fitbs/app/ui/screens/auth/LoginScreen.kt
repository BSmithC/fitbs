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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit
) {
    val state by viewModel.loginState.collectAsState()
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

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
                FitBSBrandHeader(subtitle = "Tu rendimiento. Tu control.")

                Spacer(Modifier.height(32.dp))

                SectionCard {
                    FitBSSectionHeader(
                        title = "Iniciar sesión",
                        subtitle = "Accede a tu panel de entrenamiento y nutrición"
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))

                    if (state.generalError != null) {
                        FitBSInlineBanner(state.generalError!!, isError = true)
                        Spacer(Modifier.height(12.dp))
                    }

                    FitBSTextField(
                        value = state.email,
                        onValueChange = viewModel::onLoginEmailChanged,
                        label = "Correo electrónico",
                        leadingIcon = Icons.Default.Email,
                        errorText = state.emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))

                    FitBSTextField(
                        value = state.password,
                        onValueChange = viewModel::onLoginPasswordChanged,
                        label = "Contraseña",
                        leadingIcon = Icons.Default.Lock,
                        trailingIcon = {
                            IconButton(onClick = viewModel::toggleLoginPasswordVisibility) {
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
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = state.rememberMe,
                                onCheckedChange = { viewModel.toggleLoginRememberMe() },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = OrangePrimary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Text(
                                text = "Recordar sesión",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = { showForgotPasswordDialog = true }) {
                            Text(
                                text = "¿Olvidaste tu contraseña?",
                                style = FitBSType.CaptionEmphasis,
                                color = OrangePrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))

                    FitBSButton(
                        text = if (state.isLoading) "Ingresando..." else "Iniciar sesión",
                        onClick = viewModel::login,
                        enabled = !state.isLoading
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    FitBSInlineBanner(
                        message = "Modo demostración local: no hay servidor de cuentas. Tu información se guarda solo en este dispositivo y la contraseña nunca se almacena."
                    )
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "¿Aún no tienes cuenta?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToRegister) {
                        Text(
                            text = "Crear cuenta",
                            style = FitBSType.BodyEmphasis,
                            color = OrangePrimary
                        )
                    }
                }
            }
        }
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                viewModel.clearForgotPasswordMessage()
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Recuperar contraseña", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                    Text(
                        "FitBS funciona actualmente con sesión local de demostración, sin servidor de autenticación.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.forgotPasswordMessage != null) {
                        FitBSInlineBanner(state.forgotPasswordMessage!!)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::requestPasswordReset) {
                    Text("Solicitar recuperación", style = FitBSType.TextButton, color = OrangePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showForgotPasswordDialog = false
                    viewModel.clearForgotPasswordMessage()
                }) {
                    Text("Entendido", style = FitBSType.TextButton)
                }
            }
        )
    }
}
