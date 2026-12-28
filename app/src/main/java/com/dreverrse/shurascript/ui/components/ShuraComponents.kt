package com.dreverrse.shurascript.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors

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
 * Rich, luminous multi-color backdrop with smooth ambient aurora washes
 * harmonized with the magenta Shura logo and vibrant MLBB role accents.
 */
@Composable
fun ShuraAuroraBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    ShuraColors.CanvasTop,
                    ShuraColors.CanvasMid,
                    ShuraColors.CanvasBottom,
                ),
            ),
        )

        // Upper-right vibrant magenta-violet glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ShuraColors.BrandMagenta.copy(alpha = 0.24f),
                    ShuraColors.AccentViolet.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.90f, h * 0.08f),
                radius = w * 0.80f,
            ),
            radius = w * 0.80f,
            center = Offset(w * 0.90f, h * 0.08f),
        )

        // Mid-left radiant cyan-teal glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ShuraColors.AccentSky.copy(alpha = 0.20f),
                    MlbbRole.SUPPORT.primary.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.05f, h * 0.44f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.05f, h * 0.44f),
        )

        // Lower-right warm amber-gold glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ShuraColors.AccentGold.copy(alpha = 0.16f),
                    MlbbRole.FIGHTER.primary.copy(alpha = 0.07f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.88f, h * 0.88f),
                radius = w * 0.68f,
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.88f, h * 0.88f),
        )
    }
}

/**
 * Clean translucent glass card with crisp subtle light-catch border.
 */
@Composable
fun ShuraGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ShuraColors.BorderSubtle,
    containerBrush: Brush = Brush.linearGradient(
        colors = listOf(
            ShuraColors.SurfaceElevated.copy(alpha = 0.88f),
            ShuraColors.SurfaceCard.copy(alpha = 0.94f),
        ),
    ),
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val base = modifier
        .clip(shape)
        .background(containerBrush)
        .border(width = 1.dp, color = borderColor, shape = shape)
    val finalMod = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = finalMod, content = content)
}

/**
 * Primary vibrant brand CTA button (magenta-rose gradient).
 */
@Composable
fun ShuraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(
            colors = listOf(
                ShuraColors.BrandMagenta,
                Color(0xFFFF36A4),
                Color(0xFFFF6E8D),
            ),
        )
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF333D5A), Color(0xFF2B344D)))
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = ShuraColors.TextMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(gradient),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Color.White else ShuraColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Vibrant role-tinted CTA button.
 */
@Composable
fun ShuraRoleButton(
    text: String,
    role: MlbbRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(13.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(role.primary, role.glow))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF333D5A), Color(0xFF2B344D)))
    }
    val textColor = if (enabled) Color(0xFF0E1220) else ShuraColors.TextMuted
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = textColor,
            disabledContentColor = ShuraColors.TextMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(shape)
            .background(gradient),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

/**
 * Clean translucent outline button.
 */
@Composable
fun ShuraOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = ShuraColors.TextSecondary,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) accentColor.copy(alpha = 0.55f) else Color(0xFF3A4462),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = accentColor.copy(alpha = 0.10f),
            contentColor = if (enabled) ShuraColors.TextPrimary else ShuraColors.TextMuted,
            disabledContentColor = ShuraColors.TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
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
 * Clean, understated section header without decorative clutter.
 */
@Composable
fun ShuraSectionTitle(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ShuraColors.TextPrimary,
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = ShuraColors.TextMuted,
            )
        }
    }
}

/**
 * Compact pill badge.
 */
@Composable
fun ShuraBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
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
 * Clean Shizuku connection status card.
 */
@Composable
fun ShizukuStatusBanner(
    state: ShizukuBridge.State,
    api: ShuraApi,
    onLog: (String) -> Unit,
    assetsReady: Boolean? = null,
    compact: Boolean = true,
    modifier: Modifier = Modifier,
) {
    // When compact and already ready, hide completely to keep the hero browsing area uncluttered.
    if (compact && state.bound) return

    val (title, subtitle, accent, containerBg) = when {
        state.bound && assetsReady == false -> Quad(
            "Shizuku terhubung · MLBB belum terdeteksi",
            "Pastikan Mobile Legends sudah terpasang di perangkat ini",
            ShuraColors.Warning,
            ShuraColors.WarningBg,
        )
        state.bound -> Quad(
            "Shizuku terhubung",
            if (assetsReady == true) "Folder MLBB terdeteksi · Siap pasang dan restore skin"
            else "Siap memasang dan mengembalikan skin MLBB",
            ShuraColors.Success,
            ShuraColors.SuccessBg,
        )
        state.granted -> Quad(
            "Menghubungkan Shizuku…",
            "Izin sudah diberikan, sedang menyambungkan layanan",
            ShuraColors.Warning,
            ShuraColors.WarningBg,
        )
        state.available -> Quad(
            "Izin Shizuku diperlukan",
            "Berikan izin agar Shura Script dapat memasang skin ke MLBB",
            ShuraColors.Warning,
            ShuraColors.WarningBg,
        )
        else -> Quad(
            "Shizuku belum aktif",
            "Jalankan aplikasi Shizuku terlebih dahulu untuk pasang atau restore skin",
            ShuraColors.Danger,
            ShuraColors.DangerBg,
        )
    }

    ShuraGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.45f),
        cornerRadius = 16.dp,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(containerBg.copy(alpha = 0.92f), ShuraColors.SurfaceCard.copy(alpha = 0.95f)),
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = ShuraColors.TextPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ShuraColors.TextSecondary,
                    )
                }
            }
            if (!state.bound || !compact) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.available && !state.granted) {
                        ShuraPrimaryButton(
                            text = "Izinkan",
                            onClick = { api.requestShizuku() },
                        )
                    }
                    if (!state.available) {
                        ShuraPrimaryButton(
                            text = "Buka Shizuku",
                            onClick = {
                                if (!api.openShizukuManager()) {
                                    onLog("Aplikasi Shizuku belum terpasang di perangkat ini")
                                }
                            },
                        )
                    }
                    ShuraOutlineButton(
                        text = "Cek Ulang",
                        accentColor = accent,
                        onClick = { api.refreshShizuku() },
                    )
                }
            }
        }
    }
}

/**
 * Live progress ribbon while downloading / verifying / deploying a skin.
 */
@Composable
fun ShuraProgressBanner(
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
                .padding(bottom = 10.dp),
            shape = RoundedCornerShape(14.dp),
            color = ShuraColors.SurfaceElevated,
            border = BorderStroke(1.dp, ShuraColors.BrandPinkGlow.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = latestMessage.ifBlank { "Memproses…" },
                    style = MaterialTheme.typography.labelLarge,
                    color = ShuraColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ShuraColors.BrandPinkGlow,
                    trackColor = Color(0xFF2E3960),
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
