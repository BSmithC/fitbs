package com.fitbs.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Single font family shared by every FitBS text. No custom font assets are bundled,
 * so the platform sans-serif keeps rendering crisp and consistent across densities.
 */
val FitBSFontFamily: FontFamily = FontFamily.SansSerif

private fun fitBSTextStyle(
    size: Int,
    line: Int,
    weight: FontWeight,
    tracking: Float
): TextStyle = TextStyle(
    fontFamily = FitBSFontFamily,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.sp
)

/**
 * Centralized FitBS type scale.
 *
 * - Large headings use a subtle positive tracking so they breathe without looking airy.
 * - Line heights stay around 1.25x–1.45x of the font size to avoid cramped lines.
 * - Small text gets slightly looser tracking for comfortable reading on dark surfaces.
 * - Weight hierarchy is limited to Bold / SemiBold / Regular (with Medium only for captions).
 */
val FitBSTypography = Typography(
    displayLarge = fitBSTextStyle(48, 60, FontWeight.Bold, 0.40f),
    displayMedium = fitBSTextStyle(40, 50, FontWeight.Bold, 0.35f),
    displaySmall = fitBSTextStyle(34, 44, FontWeight.Bold, 0.30f),
    headlineLarge = fitBSTextStyle(30, 38, FontWeight.Bold, 0.25f),
    headlineMedium = fitBSTextStyle(25, 33, FontWeight.Bold, 0.20f),
    headlineSmall = fitBSTextStyle(21, 28, FontWeight.Bold, 0.15f),
    titleLarge = fitBSTextStyle(20, 28, FontWeight.Bold, 0.12f),
    titleMedium = fitBSTextStyle(16, 23, FontWeight.Bold, 0.10f),
    titleSmall = fitBSTextStyle(14, 21, FontWeight.SemiBold, 0.08f),
    bodyLarge = fitBSTextStyle(16, 24, FontWeight.Normal, 0.10f),
    bodyMedium = fitBSTextStyle(14, 21, FontWeight.Normal, 0.08f),
    bodySmall = fitBSTextStyle(12, 18, FontWeight.Normal, 0.15f),
    labelLarge = fitBSTextStyle(14, 21, FontWeight.Bold, 0.10f),
    labelMedium = fitBSTextStyle(12, 18, FontWeight.SemiBold, 0.15f),
    labelSmall = fitBSTextStyle(11, 16, FontWeight.SemiBold, 0.20f)
)

/**
 * Semantic styles derived from [FitBSTypography].
 * Components should reference these instead of overriding fontSize / letterSpacing / fontWeight
 * on individual Text composables.
 */
object FitBSType {
    /** Brand wordmark only: deliberately wider tracking than body headings. */
    val Wordmark = FitBSTypography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp
    )

    /** Small uppercase eyebrows: readable tracking without letter separation. */
    val Eyebrow = FitBSTypography.labelSmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp
    )

    /** Chips and compact interactive labels. */
    val Chip = FitBSTypography.labelMedium.copy(fontWeight = FontWeight.Bold)

    /** Small status badges. */
    val Badge = FitBSTypography.labelSmall.copy(fontWeight = FontWeight.Bold)

    /** Emphasized body copy for values, row titles and descriptions that need weight. */
    val BodyEmphasis = FitBSTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
    val BodyLargeEmphasis = FitBSTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
    val CaptionEmphasis = FitBSTypography.bodySmall.copy(fontWeight = FontWeight.Medium)

    /** Bottom navigation labels: compact so 5 sections fit on 360dp screens. */
    val NavLabel = FitBSTypography.labelSmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.08.sp
    )

    /** Primary and secondary action labels. */
    val Button = FitBSTypography.titleMedium.copy(fontWeight = FontWeight.Bold)
    val TextButton = FitBSTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
}

/** Centralized vertical rhythm shared by headers, cards and screen sections. */
object FitBSSpacing {
    val EyebrowToTitle = 10.dp
    val TitleToSubtitle = 8.dp
    val HeaderToContent = 20.dp
    val CardTitleToSubtitle = 6.dp
    val CardHeaderToContent = 16.dp
    val SectionGap = 20.dp
    val ItemGap = 12.dp
    val ScreenHorizontal = 20.dp
    val ScreenTop = 20.dp
}
