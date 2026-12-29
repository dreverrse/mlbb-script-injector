package com.dreverrse.shurascript.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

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
 * Airy, ultra-clean white canvas with whisper-soft periwinkle-lavender ambient light.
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

        // Subtle upper-right lavender halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ShuraColors.LavenderLight.copy(alpha = 0.14f),
                    ShuraColors.LavenderMid.copy(alpha = 0.04f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.92f, h * 0.06f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.92f, h * 0.06f),
        )

        // Whisper-soft lower-left violet tint
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ShuraColors.LavenderDeep.copy(alpha = 0.06f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.08f, h * 0.88f),
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.08f, h * 0.88f),
        )
    }
}

/**
 * Crisp clean light card with soft ambient shadow and hairline border.
 */
@Composable
fun ShuraGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ShuraColors.BorderSubtle,
    containerBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            ShuraColors.SurfaceCard,
            ShuraColors.SurfaceCard,
        ),
    ),
    cornerRadius: Dp = 24.dp,
    shadowElevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val base = modifier
        .shadow(
            elevation = shadowElevation,
            shape = shape,
            ambientColor = Color(0x140B0B0F),
            spotColor = Color(0x160B0B0F),
        )
        .clip(shape)
        .background(containerBrush)
        .border(width = 1.dp, color = borderColor, shape = shape)
    val finalMod = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = finalMod, content = content)
}

/**
 * Frosted glass overlay surface that applies real-time Haze backdrop blur when a [hazeState]
 * is provided, with graceful translucent frost fallback on Android 8-11.
 */
@Composable
fun ShuraFrostedPill(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    shape: Shape = CircleShape,
    tintColor: Color = Color(0x52FFFFFF),
    fallbackColor: Color = Color(0xB8211C3B),
    borderColor: Color = Color(0x7AFFFFFF),
    blurRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val blurred = if (hazeState != null) {
        modifier
            .clip(shape)
            .hazeChild(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = ShuraColors.LavenderMid.copy(alpha = 0.35f),
                    tint = HazeTint(tintColor),
                    blurRadius = blurRadius,
                    noiseFactor = 0.05f,
                    fallbackTint = HazeTint(fallbackColor),
                ),
            )
            .border(1.dp, borderColor, shape)
    } else {
        modifier
            .clip(shape)
            .background(fallbackColor)
            .border(1.dp, borderColor, shape)
    }
    val clickableMod = if (onClick != null) blurred.clickable(onClick = onClick) else blurred
    Box(modifier = clickableMod, contentAlignment = Alignment.Center, content = content)
}

/**
 * Primary pitch-black pill CTA button matching the minimalist reference.
 */
@Composable
fun ShuraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ShuraColors.PitchBlack,
            disabledContainerColor = Color(0xFFDCDDE6),
            contentColor = Color.White,
            disabledContentColor = ShuraColors.TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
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

/**
 * Interactive slide-to-confirm pitch-black capsule with a draggable white ">>>" thumb.
 * Users drag the thumb to the right past the threshold to trigger install/replace/restore.
 */
@Composable
fun ShuraChevronPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    releaseHint: String = "Lepas untuk memasang",
) {
    val shape = CircleShape
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnClick by rememberUpdatedState(onClick)

    val trackHeight = 56.dp
    val thumbSize = 44.dp
    val trackPadding = 6.dp
    val thumbSizePx = with(density) { thumbSize.toPx() }
    val trackPaddingPx = with(density) { trackPadding.toPx() }

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val maxDragPx = (trackWidthPx - thumbSizePx - trackPaddingPx * 2f).coerceAtLeast(1f)
    val grabZonePx = thumbSizePx + trackPaddingPx * 2f + with(density) { 48.dp.toPx() }
    val offsetX = remember { Animatable(0f) }
    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var activeDrag by remember { mutableStateOf(false) }
    var crossedThreshold by remember { mutableStateOf(false) }
    var triggered by remember { mutableStateOf(false) }

    LaunchedEffect(text, enabled) {
        triggered = false
        activeDrag = false
        crossedThreshold = false
        rawDragPx = 0f
        offsetX.snapTo(0f)
    }

    val progress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)
    val isReadyToRelease = progress >= 0.78f
    val bg = if (enabled) ShuraColors.PitchBlack else Color(0xFFD5D7E2)
    val contentColor = if (enabled) Color.White else ShuraColors.TextMuted

    Box(
        modifier = modifier
            .height(trackHeight)
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = Color(0x300B0B0F),
                spotColor = Color(0x380B0B0F),
            )
            .clip(shape)
            .background(bg)
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .pointerInput(enabled, maxDragPx) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { startPos ->
                        triggered = false
                        crossedThreshold = false
                        rawDragPx = offsetX.value
                        activeDrag = startPos.x <= rawDragPx + grabZonePx
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        if (!activeDrag || triggered) return@detectHorizontalDragGestures
                        change.consume()
                        rawDragPx = (rawDragPx + dragAmount).coerceIn(0f, maxDragPx)
                        val nowCrossed = rawDragPx >= maxDragPx * 0.78f
                        if (nowCrossed && !crossedThreshold) {
                            crossedThreshold = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else if (!nowCrossed && crossedThreshold) {
                            crossedThreshold = false
                        }
                        val target = rawDragPx
                        scope.launch { offsetX.snapTo(target) }
                    },
                    onDragEnd = {
                        if (!activeDrag || triggered) {
                            activeDrag = false
                            return@detectHorizontalDragGestures
                        }
                        activeDrag = false
                        if (rawDragPx >= maxDragPx * 0.78f) {
                            triggered = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = maxDragPx,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                )
                                latestOnClick()
                                rawDragPx = 0f
                                offsetX.snapTo(0f)
                                triggered = false
                                crossedThreshold = false
                            }
                        } else {
                            crossedThreshold = false
                            rawDragPx = 0f
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        activeDrag = false
                        crossedThreshold = false
                        rawDragPx = 0f
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                            )
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Lavender-violet progressive trail expanding behind the dragged thumb
        if (enabled && progress > 0.01f) {
            val fillWidthDp = with(density) {
                (offsetX.value + thumbSizePx + trackPaddingPx * 2f).toDp()
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(fillWidthDp)
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ShuraColors.LavenderDeep,
                                ShuraColors.LavenderMid,
                            ),
                        ),
                    ),
            )
        }

        // Slide prompt label (smoothly transitions to release confirmation when past threshold)
        Text(
            text = if (enabled && isReadyToRelease) releaseHint else text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 58.dp, end = 20.dp)
                .alpha(if (isReadyToRelease) 1f else (1f - progress * 0.55f).coerceIn(0.35f, 1f)),
        )

        // Draggable white circular thumb ("✓" when armed, ">>>" while sliding)
        Box(
            modifier = Modifier
                .padding(trackPadding)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSize)
                .shadow(4.dp, CircleShape, ambientColor = Color(0x280B0B0F), spotColor = Color(0x300B0B0F))
                .clip(CircleShape)
                .background(if (enabled) Color.White else Color(0xFFEAEBF2)),
            contentAlignment = Alignment.Center,
        ) {
            if (enabled && isReadyToRelease) {
                CheckIcon(color = ShuraColors.LavenderDeep, size = 20.dp)
            } else {
                TripleChevronIcon(
                    color = if (enabled) ShuraColors.PitchBlack else ShuraColors.TextMuted,
                    size = 20.dp,
                )
            }
        }
    }
}

/**
 * Lavender-violet gradient pill action button for quick selection.
 */
@Composable
fun ShuraRoleButton(
    text: String,
    role: MlbbRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = CircleShape
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(ShuraColors.LavenderMid, ShuraColors.LavenderDeep))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFDCDDE6), Color(0xFFDCDDE6)))
    }
    val textColor = if (enabled) Color.White else ShuraColors.TextMuted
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
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(gradient),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

/**
 * Clean light-pill outline button.
 */
@Composable
fun ShuraOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = ShuraColors.PitchBlack,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) accentColor.copy(alpha = 0.28f) else Color(0xFFE0E2EC),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (enabled) accentColor.copy(alpha = 0.07f) else ShuraColors.SurfaceElevated,
            contentColor = if (enabled) accentColor else ShuraColors.TextMuted,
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
 * Clean minimal section header.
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
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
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
 * Clean Shizuku connection status card tailored for the light theme,
 * with reliable "Buka Shizuku", "Izinkan", and async "Cek Ulang" feedback.
 */
@Composable
fun ShizukuStatusBanner(
    state: ShizukuBridge.State,
    assetsReady: Boolean? = null,
    checking: Boolean = false,
    onOpenShizuku: () -> Unit,
    onRequestPermission: () -> Unit,
    onRecheck: () -> Unit,
    compact: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (compact && state.bound) return

    val (title, subtitle, accent, containerBg) = when {
        state.bound && assetsReady == false -> Quad(
            "Shizuku terhubung · MLBB belum terdeteksi",
            "Pastikan Mobile Legends sudah terpasang lalu buka gamenya minimal sekali",
            ShuraColors.Warning,
            ShuraColors.WarningBg,
        )
        state.bound -> Quad(
            "Shizuku terhubung",
            if (assetsReady == true) "Folder MLBB terdeteksi · Siap pasang dan restore skin"
            else "Memeriksa folder Mobile Legends…",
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
            "Ketuk Izinkan agar aplikasi dapat memasang skin ke MLBB",
            ShuraColors.Warning,
            ShuraColors.WarningBg,
        )
        else -> Quad(
            "Shizuku belum aktif",
            "Buka aplikasi Shizuku lalu jalankan layanannya terlebih dahulu",
            ShuraColors.Danger,
            ShuraColors.DangerBg,
        )
    }

    ShuraGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.28f),
        cornerRadius = 22.dp,
        shadowElevation = 4.dp,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(containerBg, ShuraColors.SurfaceCard),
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
                            onClick = onRequestPermission,
                            enabled = !checking,
                        )
                    }
                    if (!state.available) {
                        ShuraPrimaryButton(
                            text = "Buka Shizuku",
                            onClick = onOpenShizuku,
                            enabled = !checking,
                        )
                    }
                    ShuraOutlineButton(
                        text = if (checking) "Memeriksa…" else "Cek Ulang",
                        accentColor = accent,
                        enabled = !checking,
                        onClick = onRecheck,
                    )
                }
            }
        }
    }
}

/**
 * In-app update notification banner with live download progress bar.
 */
@Composable
fun ShuraUpdateBanner(
    versionTag: String,
    sizeBytes: Long,
    downloading: Boolean,
    progress: Float,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ShuraGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = ShuraColors.LavenderMid.copy(alpha = 0.45f),
        cornerRadius = 22.dp,
        shadowElevation = 6.dp,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(ShuraColors.LavenderSoft, ShuraColors.SurfaceCard),
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pembaruan Tersedia · $versionTag",
                        style = MaterialTheme.typography.titleSmall,
                        color = ShuraColors.TextPrimary,
                    )
                    Text(
                        text = if (downloading) {
                            "Mengunduh pembaruan… ${(progress * 100).toInt()}%"
                        } else {
                            buildString {
                                append("Versi terbaru siap dipasang")
                                if (sizeBytes > 0L) append(" (${formatBytes(sizeBytes)})")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ShuraColors.TextSecondary,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (!downloading) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ShuraPrimaryButton(
                            text = "Update",
                            onClick = onUpdateClick,
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ShuraColors.SurfaceElevated)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            CloseIcon(color = ShuraColors.TextSecondary, size = 14.dp)
                        }
                    }
                }
            }
            if (downloading) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ShuraColors.LavenderDeep,
                    trackColor = Color.White,
                )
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
            shape = RoundedCornerShape(18.dp),
            color = ShuraColors.SurfaceCard,
            border = BorderStroke(1.dp, ShuraColors.LavenderMid.copy(alpha = 0.45f)),
            shadowElevation = 4.dp,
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
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ShuraColors.LavenderDeep,
                    trackColor = ShuraColors.LavenderSoft,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
