package com.dreverrse.shurascript.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.ui.theme.GenshinElement
import com.dreverrse.shurascript.ui.theme.TeyvatColors
import com.dreverrse.shurascript.ui.theme.WishRarity
import kotlin.math.PI
import kotlin.math.sin

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    val mb = bytes / (1024.0 * 1024.0)
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        else -> String.format("%.0f KB", bytes / 1024.0)
    }
}

/**
 * Animated Genshin Impact starlit aurora canvas with soft elemental nebula clouds
 * and gently twinkling 4-point Celestia constellations.
 */
@Composable
fun CelestialSkyBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "celestial_sky")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sky_pulse",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep Teyvat starry indigo base gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E1730),
                    Color(0xFF171E3E),
                    Color(0xFF1B1938),
                    Color(0xFF0D1428),
                ),
            ),
        )

        val breathA = 0.5f + 0.5f * sin(pulse)
        val breathB = 0.5f + 0.5f * sin(pulse + 2.1f)

        // Upper-right Anemo-Hydro celestial aurora
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TeyvatColors.NebulaCyan.copy(alpha = 0.22f + 0.06f * breathA),
                    GenshinElement.ANEMO.primary.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.88f, h * 0.10f),
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.88f, h * 0.10f),
        )

        // Mid-left Electro-Rose mystic nebula
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TeyvatColors.NebulaViolet.copy(alpha = 0.22f + 0.06f * breathB),
                    TeyvatColors.NebulaRose.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.08f, h * 0.42f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.08f, h * 0.42f),
        )

        // Bottom-right Liyue Solar Gold horizon glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TeyvatColors.GoldRadiant.copy(alpha = 0.16f + 0.05f * breathA),
                    GenshinElement.PYRO.primary.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.86f, h * 0.88f),
                radius = w * 0.68f,
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.86f, h * 0.88f),
        )

        // Subtle constellation stars
        val stars = listOf(
            Triple(0.12f, 0.07f, 3.6f),
            Triple(0.28f, 0.13f, 2.2f),
            Triple(0.72f, 0.06f, 4.2f),
            Triple(0.88f, 0.19f, 2.6f),
            Triple(0.16f, 0.30f, 3.0f),
            Triple(0.64f, 0.26f, 2.4f),
            Triple(0.91f, 0.46f, 3.8f),
            Triple(0.09f, 0.62f, 2.8f),
            Triple(0.45f, 0.74f, 2.2f),
            Triple(0.82f, 0.80f, 3.4f),
            Triple(0.23f, 0.89f, 3.0f),
        )
        stars.forEachIndexed { i, (sx, sy, radius) ->
            val twinkle = 0.35f + 0.55f * (0.5f + 0.5f * sin(pulse + i * 0.9f))
            val cx = w * sx
            val cy = h * sy
            val starColor = when (i % 3) {
                0 -> TeyvatColors.GoldRadiant.copy(alpha = twinkle)
                1 -> TeyvatColors.NebulaCyan.copy(alpha = twinkle)
                else -> TeyvatColors.ParchmentIvory.copy(alpha = twinkle)
            }
            val p = Path().apply {
                moveTo(cx, cy - radius * 2.1f)
                lineTo(cx + radius * 0.55f, cy - radius * 0.55f)
                lineTo(cx + radius * 2.1f, cy)
                lineTo(cx + radius * 0.55f, cy + radius * 0.55f)
                lineTo(cx, cy + radius * 2.1f)
                lineTo(cx - radius * 0.55f, cy + radius * 0.55f)
                lineTo(cx - radius * 2.1f, cy)
                lineTo(cx - radius * 0.55f, cy - radius * 0.55f)
                close()
            }
            drawPath(p, color = starColor)
        }
    }
}

/**
 * Ornate Genshin-styled glass card with champagne-gold filigree border and subtle corner finials.
 */
@Composable
fun TeyvatCard(
    modifier: Modifier = Modifier,
    accentColor: Color = TeyvatColors.GoldLustrous,
    containerBrush: Brush = Brush.linearGradient(
        colors = listOf(
            TeyvatColors.SurfaceCardElevated.copy(alpha = 0.92f),
            TeyvatColors.SurfaceCard.copy(alpha = 0.95f),
        ),
    ),
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(containerBrush)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.65f),
                    TeyvatColors.GoldHairline,
                    accentColor.copy(alpha = 0.40f),
                ),
            ),
            shape = shape,
        )
        .drawBehind {
            val inset = 7.dp.toPx()
            val d = 2.6.dp.toPx()
            val finialColor = accentColor.copy(alpha = 0.55f)
            val corners = listOf(
                Offset(inset, inset),
                Offset(size.width - inset, inset),
                Offset(inset, size.height - inset),
                Offset(size.width - inset, size.height - inset),
            )
            for (c in corners) {
                val p = Path().apply {
                    moveTo(c.x, c.y - d)
                    lineTo(c.x + d, c.y)
                    lineTo(c.x, c.y + d)
                    lineTo(c.x - d, c.y)
                    close()
                }
                drawPath(p, color = finialColor)
            }
        }
    val finalModifier = if (onClick != null) baseModifier.clickable(onClick = onClick) else baseModifier
    Box(modifier = finalModifier, content = content)
}

/**
 * Signature Genshin warm ivory-gold primary CTA pill button.
 */
@Composable
fun GenshinGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFFBE9BA),
                TeyvatColors.GoldRadiant,
                Color(0xFFF2C15A),
            ),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF434C66),
                Color(0xFF394259),
            ),
        )
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = TeyvatColors.ParchmentDarkText,
            disabledContentColor = TeyvatColors.TextMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) Color(0xFFFFF4D1).copy(alpha = 0.85f) else Color(0xFF566280),
                shape = shape,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) TeyvatColors.ParchmentDarkText else TeyvatColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Vibrant elemental gradient button for card actions.
 */
@Composable
fun GenshinElementButton(
    text: String,
    element: GenshinElement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(
            colors = listOf(element.primary, element.glow),
        )
    } else {
        Brush.horizontalGradient(colors = listOf(Color(0xFF333D5A), Color(0xFF2B344D)))
    }
    val textColor = if (enabled) Color(0xFF0A1020) else TeyvatColors.TextMuted
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = textColor,
            disabledContentColor = TeyvatColors.TextMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.45f) else Color(0xFF475375),
                shape = shape,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Gold-trimmed translucent secondary outline pill button.
 */
@Composable
fun GenshinOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = TeyvatColors.GoldRadiant,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) accentColor.copy(alpha = 0.65f) else Color(0xFF3D4866),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = accentColor.copy(alpha = 0.10f),
            contentColor = if (enabled) TeyvatColors.TextPrimary else TeyvatColors.TextMuted,
            disabledContentColor = TeyvatColors.TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
        modifier = modifier.heightIn(min = 42.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Ornate gold diamond section divider header.
 */
@Composable
fun TeyvatSectionHeader(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CelestiaStarIcon(color = TeyvatColors.GoldRadiant, size = 14.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TeyvatColors.ParchmentIvory,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(TeyvatColors.GoldHairlineStrong, Color.Transparent),
                    ),
                ),
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = TeyvatColors.GoldRadiant,
            )
        }
    }
}

/**
 * Renders 3★, 4★ or 5★ glowing Celestia stars for skin rarity.
 */
@Composable
fun RarityStarsRow(
    rarity: WishRarity,
    modifier: Modifier = Modifier,
    starSize: Dp = 12.dp,
    showLabel: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(rarity.stars) {
            CelestiaStarIcon(color = rarity.endColor, size = starSize)
        }
        if (showLabel) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = rarity.label,
                style = MaterialTheme.typography.labelSmall,
                color = rarity.textColor,
            )
        }
    }
}

/**
 * Compact status chip pill used inside cards and banners.
 */
@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    borderColor: Color = contentColor.copy(alpha = 0.45f),
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Statue of the Seven / Waypoint Resonance card for Shizuku status.
 */
@Composable
fun ShizukuResonanceBanner(
    state: ShizukuBridge.State,
    api: ShuraApi,
    onLog: (String) -> Unit,
    compact: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val (title, subtitle, accent, containerBg) = when {
        state.bound -> Quad(
            "Resonansi Shizuku Aktif",
            "Layanan siap memasang & mengembalikan skin MLBB",
            TeyvatColors.StatusSuccess,
            TeyvatColors.StatusSuccessContainer,
        )
        state.granted -> Quad(
            "Menghubungkan Layanan…",
            "Izin diberikan, menyambungkan saluran Shizuku",
            TeyvatColors.StatusWarning,
            TeyvatColors.StatusWarningContainer,
        )
        state.available -> Quad(
            "Shizuku Siap — Beri Izin",
            "Ketuk Izin agar Shura dapat menulis folder assets MLBB",
            TeyvatColors.StatusWarning,
            TeyvatColors.StatusWarningContainer,
        )
        else -> Quad(
            "Shizuku Belum Berjalan",
            "Buka aplikasi Shizuku & aktifkan sebelum Install/Restore",
            TeyvatColors.StatusDanger,
            TeyvatColors.StatusDangerContainer,
        )
    }

    // If compact and already bound, show a sleek slim jade ribbon instead of taking vertical space.
    if (compact && state.bound) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = TeyvatColors.StatusSuccessContainer.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, TeyvatColors.StatusSuccess.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(TeyvatColors.StatusSuccess),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Shizuku Terhubung · Siap Pasang Skin",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD6FFF2),
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { api.refreshShizuku() },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "Cek",
                        style = MaterialTheme.typography.labelMedium,
                        color = TeyvatColors.StatusSuccess,
                    )
                }
            }
        }
        return
    }

    TeyvatCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = accent,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(
                containerBg.copy(alpha = 0.92f),
                TeyvatColors.SurfaceCard.copy(alpha = 0.94f),
            ),
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    ShrineAltarIcon(color = accent, size = 19.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TeyvatColors.TextPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TeyvatColors.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.available && !state.granted) {
                    GenshinGoldButton(
                        text = "Izinkan Shizuku",
                        onClick = { api.requestShizuku() },
                    )
                }
                if (!state.available) {
                    GenshinGoldButton(
                        text = "Buka Shizuku",
                        onClick = {
                            if (!api.openShizukuManager()) {
                                onLog("Aplikasi Shizuku belum terpasang di perangkat ini")
                            }
                        },
                    )
                }
                GenshinOutlineButton(
                    text = "Cek Ulang",
                    accentColor = accent,
                    onClick = { api.refreshShizuku() },
                )
            }
        }
    }
}

/**
 * Glowing Genshin Wish-beam progress ribbon displayed while downloading / installing / restoring.
 */
@Composable
fun CelestialProgressBanner(
    visible: Boolean,
    latestMessage: String,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF1F2B52),
            border = BorderStroke(1.dp, TeyvatColors.GoldHairlineStrong),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SparkleBurstIcon(color = TeyvatColors.GoldRadiant, size = 16.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = latestMessage.ifBlank { "Menjalankan ritual Shura…" },
                        style = MaterialTheme.typography.labelLarge,
                        color = TeyvatColors.ParchmentIvory,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = TeyvatColors.GoldRadiant,
                    trackColor = Color(0xFF33416B),
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
