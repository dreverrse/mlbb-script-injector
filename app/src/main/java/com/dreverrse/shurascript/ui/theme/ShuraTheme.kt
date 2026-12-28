package com.dreverrse.shurascript.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dreverrse.shurascript.R

/**
 * Colorful, vibrant dark-glass visual system for Shura Script.
 * Harmonized with the Shura magenta brand mark and bright MLBB role accents.
 */
object ShuraColors {
    val CanvasTop = Color(0xFF0E1326)
    val CanvasMid = Color(0xFF151B36)
    val CanvasBottom = Color(0xFF121528)

    val SurfaceCard = Color(0xFF18203B)
    val SurfaceElevated = Color(0xFF212B4D)
    val SurfaceSheet = Color(0xFF141B32)
    val SurfaceInput = Color(0xFF11172B)
    val SurfaceDock = Color(0xF0141A31)

    // Brand & luminous colorful accents
    val BrandMagenta = Color(0xFFEC008C)
    val BrandPinkGlow = Color(0xFFFF4CB5)
    val AccentGold = Color(0xFFF6C867)
    val AccentGoldLight = Color(0xFFFFE5A3)
    val AccentSky = Color(0xFF38BDF8)
    val AccentViolet = Color(0xFFA855F7)

    // Borders
    val BorderSubtle = Color(0x38FFFFFF)
    val BorderHighlight = Color(0x70F6C867)

    // High-contrast readable text
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E8)
    val TextMuted = Color(0xFF93A3C2)
    val TextOnLight = Color(0xFF16131C)

    // Semantic statuses
    val Success = Color(0xFF34D399)
    val SuccessBg = Color(0xFF10362F)
    val Warning = Color(0xFFFBBF24)
    val WarningBg = Color(0xFF3A2B12)
    val Danger = Color(0xFFFB7185)
    val DangerBg = Color(0xFF3C1826)
}

/**
 * Three-voice typography pairing so headings, body text, and gaming tags feel distinct and vivid:
 * - Oxanium: sharp futuristic gaming display font for brand, hero names, and category titles
 * - Plus Jakarta Sans: crisp geometric sans for skin names, actions, and readable body copy
 * - Chakra Petch: technical esports font for role chips, metrics, and badges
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

private val ShuraColorScheme = darkColorScheme(
    primary = ShuraColors.BrandPinkGlow,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF421536),
    onPrimaryContainer = Color(0xFFFFDCF0),
    secondary = ShuraColors.AccentSky,
    onSecondary = Color(0xFF062033),
    secondaryContainer = Color(0xFF12324F),
    onSecondaryContainer = Color(0xFFD9F3FF),
    tertiary = ShuraColors.AccentGold,
    onTertiary = ShuraColors.TextOnLight,
    background = ShuraColors.CanvasTop,
    onBackground = ShuraColors.TextPrimary,
    surface = ShuraColors.SurfaceCard,
    onSurface = ShuraColors.TextPrimary,
    surfaceVariant = ShuraColors.SurfaceElevated,
    onSurfaceVariant = ShuraColors.TextSecondary,
    outline = ShuraColors.BorderSubtle,
    outlineVariant = Color(0xFF2B365A),
    error = ShuraColors.Danger,
    onError = Color(0xFF2B0711),
)

private val ShuraTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = 0.2.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.3.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ShuraFonts.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.2.sp,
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
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = ShuraFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = ShuraFonts.Tag,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.35.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ShuraFonts.Tag,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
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
