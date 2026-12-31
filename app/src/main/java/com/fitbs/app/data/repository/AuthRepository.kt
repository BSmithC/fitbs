package com.fitbs.app.data.repository

import com.fitbs.app.data.local.datastore.UserPreferencesRepository

data class AuthSession(
    val email: String,
    val displayName: String,
    val isLocalDemo: Boolean = true
)

/**
 * Contract for authentication. The current implementation keeps a local demo session only;
 * a future backend (OAuth, Firebase, custom API) can replace it without changing the UI.
 * Passwords are never persisted by this app.
 */
interface AuthRepository {
    suspend fun signIn(email: String, password: String, rememberMe: Boolean): Result<AuthSession>
    suspend fun signUp(name: String, email: String, password: String): Result<AuthSession>
    suspend fun requestPasswordReset(email: String): Result<Unit>
    suspend fun signOut()
}

class LocalDemoAuthRepository(
    private val userPreferences: UserPreferencesRepository
) : AuthRepository {

    override suspend fun signIn(
        email: String,
        password: String,
        rememberMe: Boolean
    ): Result<AuthSession> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Correo y contraseña obligatorios."))
        }
        // No password is stored or verified: local demo session only.
        userPreferences.login(email.trim(), rememberMe)
        return Result.success(
            AuthSession(email = email.trim(), displayName = email.trim().substringBefore('@'), isLocalDemo = true)
        )
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String
    ): Result<AuthSession> {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Completa todos los campos."))
        }
        // Only the display name and email are persisted; password is discarded immediately.
        userPreferences.registerUser(name.trim(), email.trim())
        return Result.success(
            AuthSession(email = email.trim(), displayName = name.trim(), isLocalDemo = true)
        )
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> =
        Result.failure(
            IllegalStateException(
                "Aún no hay un servidor de cuentas configurado. En esta versión local puedes " +
                    "iniciar sesión con cualquier correo válido; tus datos permanecen en este dispositivo."
            )
        )

    override suspend fun signOut() {
        userPreferences.logout()
    }
}
