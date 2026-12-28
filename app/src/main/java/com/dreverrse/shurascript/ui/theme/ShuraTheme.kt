package com.dreverrse.shurascript.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dreverrse.shurascript.R

/**
 * Clean light-minimalist + periwinkle-lavender + pitch-black frosted-glass visual system.
 */
object ShuraColors {
    // Clean airy light canvas
    val CanvasTop = Color(0xFFFAFAFC)
    val CanvasMid = Color(0xFFF6F6FA)
    val CanvasBottom = Color(0xFFF3F3F8)

    // Elevated light surfaces & soft grey pills
    val SurfaceCard = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFEFEFF4)
    val SurfaceSheet = Color(0xFFFAFAFC)
    val SurfaceInput = Color(0xFFEFEFF4)
    val SurfaceDock = Color(0xD9FFFFFF)

    // Core reference accents: Pitch Black & Periwinkle-Lavender Violet
    val PitchBlack = Color(0xFF0B0B0F)
    val LavenderLight = Color(0xFFA7B3FF)
    val LavenderMid = Color(0xFF8B7AF6)
    val LavenderDeep = Color(0xFF7C3AED)
    val LavenderSoft = Color(0xFFEEEBFF)

    // Brand mark & complementary accents
    val BrandMagenta = Color(0xFFEC008C)
    val BrandPinkGlow = Color(0xFF7C3AED)
    val AccentGold = Color(0xFFD97706)
    val AccentGoldLight = Color(0xFFFEF3C7)
    val AccentSky = Color(0xFF4F46E5)
    val AccentViolet = Color(0xFF7C3AED)

    // Delicate crisp borders
    val BorderSubtle = Color(0x160B0B0F)
    val BorderHighlight = Color(0x557C3AED)
    val BorderGlass = Color(0xB8FFFFFF)

    // High-contrast readable ink on light surfaces
    val TextPrimary = Color(0xFF0B0B0F)
    val TextSecondary = Color(0xFF565B70)
    val TextMuted = Color(0xFF8E93A6)
    val TextOnLight = Color(0xFF0B0B0F)
    val TextOnDark = Color(0xFFFFFFFF)

    // Semantic statuses (high-contrast light mode)
    val Success = Color(0xFF059669)
    val SuccessBg = Color(0xFFE6F8F1)
    val Warning = Color(0xFFD97706)
    val WarningBg = Color(0xFFFEF4E2)
    val Danger = Color(0xFFE11D48)
    val DangerBg = Color(0xFFFDECEF)
}

/**
 * Crisp three-voice typography pairing:
 * - Oxanium: bold geometric display headlines & hero titles
 * - Plus Jakarta Sans: modern clean sans for descriptions, lists, and actions
 * - Chakra Petch: compact technical font for chips, metrics, and badges
 */
object ShuraFonts {
    val Display = FontFamily(
        Font(R.font.oxanium_semibold, FontWeight.SemiBold),
        Font(R.font.oxanium_bold, FontWeight.Bold),
        Font(R.font.oxanium_extrabold, FontWeight.ExtraBold),
    )

    val Body = FontFamily(
        Font(R.font.jakarta_regular, FontWeight.Normal),
        Font(R.font.jakarta_medium, FontWeight.Medium),
        Font(R.font.jakarta_semibold, FontWeight.SemiBold),
        Font(R.font.jakarta_bold, FontWeight.Bold),
    )

    val Tag = FontFamily(
        Font(R.font.chakra_semibold, FontWeight.SemiBold),
        Font(R.font.chakra_bold, FontWeight.Bold),
    )
}

private val ShuraColorScheme = lightColorScheme(
    primary = ShuraColors.PitchBlack,
    onPrimary = Color.White,
    primaryContainer = ShuraColors.LavenderSoft,
    onPrimaryContainer = ShuraColors.LavenderDeep,
    secondary = ShuraColors.LavenderDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAE7FF),
    onSecondaryContainer = Color(0xFF311B92),
    tertiary = ShuraColors.LavenderMid,
    onTertiary = Color.White,
    background = ShuraColors.CanvasTop,
    onBackground = ShuraColors.TextPrimary,
    surface = ShuraColors.SurfaceCard,
    onSurface = ShuraColors.TextPrimary,
    surfaceVariant = ShuraColors.SurfaceElevated,
    onSurfaceVariant = ShuraColors.TextSecondary,
    outline = ShuraColors.BorderSubtle,
    outlineVariant = Color(0xFFE2E4EC),
    error = ShuraColors.Danger,
    onError = Color.White,
)

private val ShuraTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = ShuraFonts.Tag,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ShuraFonts.Tag,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.35.sp,
    ),
)

@Composable
fun ShuraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShuraColorScheme,
        typography = ShuraTypography,
        content = content,
    )
}
