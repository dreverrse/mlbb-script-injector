package com.dreverrse.shurascript.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Teyvat / Celestia inspired design tokens for Shura Script.
 * Rich starlit indigo surfaces paired with radiant champagne gold filigree
 * and vivid seven-element accents inspired by Genshin Impact.
 */
object TeyvatColors {
    // Starlit twilight skies & elevated glass panels
    val SkyAbyss = Color(0xFF0C1224)
    val SkyMidnight = Color(0xFF131D38)
    val SkyTwilight = Color(0xFF1E2348)
    val SurfaceCard = Color(0xFF192340)
    val SurfaceCardElevated = Color(0xFF212E52)
    val SurfaceSheet = Color(0xFF151E37)
    val SurfaceInput = Color(0xFF111930)
    val SurfaceNavBar = Color(0xEE141D36)

    // Signature Genshin gold & parchment ivory
    val GoldRadiant = Color(0xFFF6D379)
    val GoldLustrous = Color(0xFFE5B85C)
    val GoldAntique = Color(0xFFB88D44)
    val GoldHairline = Color(0x5CE6C27A)
    val GoldHairlineStrong = Color(0xA8F6D379)
    val ParchmentIvory = Color(0xFFFBF4E2)
    val ParchmentDarkText = Color(0xFF261E14)

    // High-contrast accessible text tokens (>= 4.5:1 on SurfaceCard)
    val TextPrimary = Color(0xFFF8F4EA)
    val TextSecondary = Color(0xFFC8D5EE)
    val TextMuted = Color(0xFF9AB0D4)

    // Semantic status colors (vivid & crystal clear)
    val StatusSuccess = Color(0xFF3EE6B5)
    val StatusSuccessContainer = Color(0xFF123B38)
    val StatusWarning = Color(0xFFFFCA58)
    val StatusWarningContainer = Color(0xFF3D2E14)
    val StatusDanger = Color(0xFFFF6B7A)
    val StatusDangerContainer = Color(0xFF3F1926)

    // Iridescent Primogem nebula glow accents
    val NebulaCyan = Color(0xFF38BDF8)
    val NebulaViolet = Color(0xFFB36BFF)
    val NebulaRose = Color(0xFFF472B6)
    val NebulaGold = Color(0xFFFBBF24)
}

private val TeyvatColorScheme = darkColorScheme(
    primary = TeyvatColors.GoldRadiant,
    onPrimary = TeyvatColors.ParchmentDarkText,
    primaryContainer = Color(0xFF3A2D15),
    onPrimaryContainer = TeyvatColors.ParchmentIvory,
    secondary = TeyvatColors.NebulaCyan,
    onSecondary = Color(0xFF062033),
    secondaryContainer = Color(0xFF12324F),
    onSecondaryContainer = Color(0xFFD9F3FF),
    tertiary = TeyvatColors.NebulaViolet,
    onTertiary = Color(0xFF1E0836),
    tertiaryContainer = Color(0xFF321A54),
    onTertiaryContainer = Color(0xFFF1E2FF),
    background = TeyvatColors.SkyAbyss,
    onBackground = TeyvatColors.TextPrimary,
    surface = TeyvatColors.SurfaceCard,
    onSurface = TeyvatColors.TextPrimary,
    surfaceVariant = TeyvatColors.SurfaceCardElevated,
    onSurfaceVariant = TeyvatColors.TextSecondary,
    outline = TeyvatColors.GoldHairline,
    outlineVariant = Color(0xFF2C3B63),
    error = TeyvatColors.StatusDanger,
    onError = Color(0xFF2C060C),
)

private val TeyvatTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.4.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.3.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

@Composable
fun ShuraGenshinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TeyvatColorScheme,
        typography = TeyvatTypography,
        content = content,
    )
}
