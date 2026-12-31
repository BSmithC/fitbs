package com.fitbs.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

val LocalFitBSDarkTheme = staticCompositionLocalOf { true }

object FitBSMotion {
    const val FAST_MS = 160
    const val DEFAULT_MS = 260
    const val SLOW_MS = 420
}

val FitBSShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightColors = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = WhitePure,
    primaryContainer = Color(0xFFFFE6D2),
    onPrimaryContainer = BlackDeep,
    secondary = OrangeSecondary,
    onSecondary = BlackDeep,
    secondaryContainer = Color(0xFFFFEEDF),
    onSecondaryContainer = BlackDeep,
    tertiary = OrangePrimary,
    onTertiary = WhitePure,
    tertiaryContainer = Color(0xFFFFE6D2),
    onTertiaryContainer = BlackDeep,
    background = WhitePure,
    onBackground = BlackDeep,
    surface = LightElevated,
    onSurface = BlackDeep,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = Color(0xFF5C5C5C),
    surfaceTint = OrangePrimary,
    inverseSurface = BlackSecondary,
    inverseOnSurface = WhitePure,
    inversePrimary = OrangeSecondary,
    outline = BorderLight,
    outlineVariant = Color(0xFFEDEDED),
    scrim = BlackDeep.copy(alpha = 0.55f),
    error = ErrorRed,
    onError = WhitePure,
    errorContainer = Color(0xFFFBE9EC),
    onErrorContainer = Color(0xFF7A1F2B),
    surfaceBright = WhitePure,
    surfaceDim = Color(0xFFEFEFEF),
    surfaceContainer = SurfaceLight,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainerLowest = WhitePure,
    surfaceContainerHigh = LightGray,
    surfaceContainerHighest = Color(0xFFD8D8D8)
)

private val DarkColors = darkColorScheme(
    primary = OrangePrimary,
    onPrimary = WhitePure,
    primaryContainer = Color(0xFF3D1E00),
    onPrimaryContainer = OrangeSecondary,
    secondary = OrangeSecondary,
    onSecondary = BlackDeep,
    secondaryContainer = Color(0xFF472300),
    onSecondaryContainer = WhitePure,
    tertiary = OrangeSecondary,
    onTertiary = BlackDeep,
    tertiaryContainer = Color(0xFF3D1E00),
    onTertiaryContainer = OrangeSecondary,
    background = BlackDeep,
    onBackground = WhitePure,
    surface = SurfaceDark,
    onSurface = WhitePure,
    surfaceVariant = BlackSecondary,
    onSurfaceVariant = MediumGray,
    surfaceTint = OrangePrimary,
    inverseSurface = LightGray,
    inverseOnSurface = BlackDeep,
    inversePrimary = OrangePrimary,
    outline = BorderDark,
    outlineVariant = Color(0xFF232323),
    scrim = BlackDeep.copy(alpha = 0.7f),
    error = ErrorRed,
    onError = BlackDeep,
    errorContainer = Color(0xFF442126),
    onErrorContainer = Color(0xFFFFB4BE),
    surfaceBright = DarkElevated,
    surfaceDim = BlackDeep,
    surfaceContainer = SurfaceDark,
    surfaceContainerLow = BlackSecondary,
    surfaceContainerLowest = BlackDeep,
    surfaceContainerHigh = DarkElevated,
    surfaceContainerHighest = DarkTrack
)

@Composable
fun FitBSTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    CompositionLocalProvider(LocalFitBSDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = FitBSTypography,
            shapes = FitBSShapes,
            content = content
        )
    }
}
