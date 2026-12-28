package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreverrse.shurascript.ScriptSafety
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.SkinWardrobeStore
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Horizontal featured skin banner carousel with full-bleed MLBB splash art.
 * Tapping opens that hero's Replace Sheet (never installs immediately on tap).
 */
@Composable
fun HeroSpotlightCarousel(
    featured: List<SkinScript>,
    onSelect: (SkinScript) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (featured.isEmpty()) return
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(featured, key = { "spot_${it.id}" }) { script ->
            SpotlightSkinBanner(
                script = script,
                onClick = { onSelect(script) },
            )
        }
    }
}

@Composable
private fun SpotlightSkinBanner(
    script: SkinScript,
    onClick: () -> Unit,
) {
    val role = MlbbCatalogMeta.roleFor(script.hero, script.id)
    val tier = MlbbCatalogMeta.tierFor(script)
    val heroTitle = MlbbCatalogMeta.displayHeroName(script.hero)
    val artwork = rememberSkinArtwork(script.id, script.hero)

    ShuraGlassCard(
        modifier = Modifier
            .width(296.dp)
            .height(176.dp),
        borderColor = role.primary.copy(alpha = 0.55f),
        cornerRadius = 20.dp,
        containerBrush = Brush.linearGradient(
            colors = listOf(role.surfaceTint, ShuraColors.SurfaceCard, tier.badgeBg),
        ),
        onClick = onClick,
    ) {
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = "$heroTitle ${script.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x280C1022),
                                Color(0x550D1226),
                                Color(0xEB0C1022),
                            ),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ShuraBadge(
                    text = role.label,
                    backgroundColor = Color(0xCC12172C),
                    contentColor = role.onBadge,
                    borderColor = role.primary.copy(alpha = 0.55f),
                    leadingIcon = {
                        MlbbRoleIcon(role = role, size = 13.dp, tint = role.glow)
                    },
                )
                if (script.installed) {
                    ShuraBadge(
                        text = "Terpasang",
                        backgroundColor = ShuraColors.SuccessBg,
                        contentColor = ShuraColors.Success,
                        leadingIcon = { CheckIcon(ShuraColors.Success, size = 11.dp) },
                    )
                } else {
                    ShuraBadge(
                        text = tier.label,
                        backgroundColor = Color(0xCC12172C),
                        contentColor = tier.textColor,
                        borderColor = tier.startColor.copy(alpha = 0.5f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = heroTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = ShuraColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = MlbbCatalogMeta.displaySkinName(script),
                        style = MaterialTheme.typography.titleSmall,
                        color = role.glow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = role.primary,
                ) {
                    Text(
                        text = if (script.installed) "Atur" else "Pilih",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0E1220),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

/**
 * Horizontal MLBB Role filter bar with authentic MLBB Role icons.
 */
@Composable
fun MlbbRoleFilterStrip(
    selectedRole: MlbbRole?,
    onSelect: (MlbbRole?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "role_all") {
            val active = selectedRole == null
            RoleChipItem(
                label = "Semua",
                accent = ShuraColors.BrandPinkGlow,
                selected = active,
                onClick = { onSelect(null) },
                icon = {
                    AllRolesGridIcon(
                        color = if (active) Color.White else ShuraColors.TextSecondary,
                        size = 14.dp,
                    )
                },
            )
        }
        items(MlbbRole.entries, key = { it.name }) { role ->
            val active = selectedRole == role
            RoleChipItem(
                label = role.label,
                accent = role.primary,
                selected = active,
                onClick = { onSelect(if (active) null else role) },
                icon = {
                    MlbbRoleIcon(
                        role = role,
                        size = 15.dp,
                        tint = if (active) Color(0xFF0E1220) else role.glow,
                    )
                },
            )
        }
    }
}

@Composable
private fun RoleChipItem(
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val bg = if (selected) accent else ShuraColors.SurfaceCard.copy(alpha = 0.92f)
    val textColor = when {
        !selected -> ShuraColors.TextPrimary
        accent == ShuraColors.BrandPinkGlow -> Color.White
        else -> Color(0xFF0E1220)
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.35f) else accent.copy(alpha = 0.35f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}

/**
 * Clean MLBB Hero/Skin portrait thumbnail with role badge.
 */
@Composable
fun HeroPortraitFrame(
    hero: String,
    role: MlbbRole,
    installed: Boolean,
    artwork: ImageBitmap? = null,
    size: Dp = 62.dp,
    modifier: Modifier = Modifier,
) {
    val initial = hero.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val shape = RoundedCornerShape(15.dp)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size - 2.dp)
                .align(Alignment.Center)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(role.primary.copy(alpha = 0.85f), role.surfaceTint),
                    ),
                )
                .border(1.2.dp, role.primary.copy(alpha = 0.65f), shape),
            contentAlignment = Alignment.Center,
        ) {
            if (artwork != null) {
                Image(
                    bitmap = artwork,
                    contentDescription = hero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = initial,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }

        Box(
            modifier = Modifier
                .size(21.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(ShuraColors.CanvasTop)
                .border(1.dp, role.glow, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MlbbRoleIcon(role = role, size = 12.dp, tint = role.glow)
        }

        if (installed) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(ShuraColors.Success)
                    .border(1.5.dp, ShuraColors.CanvasTop, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CheckIcon(color = Color(0xFF06231C), size = 10.dp)
            }
        }
    }
}

/**
 * Clean, art-forward skin row card for the All Skins / Local Imports views.
 */
@Composable
fun SkinItemCard(
    script: SkinScript,
    busy: Boolean,
    onSelectReplace: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val role = MlbbCatalogMeta.roleFor(script.hero, script.id)
    val heroTitle = MlbbCatalogMeta.displayHeroName(script.hero)
    val artwork = rememberSkinArtwork(script.id, script.hero)

    ShuraGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (script.installed) ShuraColors.Success.copy(alpha = 0.6f) else role.primary.copy(alpha = 0.32f),
        cornerRadius = 18.dp,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(role.surfaceTint.copy(alpha = 0.72f), ShuraColors.SurfaceCard.copy(alpha = 0.96f)),
        ),
        onClick = onSelectReplace,
    ) {
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.14f),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                role.surfaceTint.copy(alpha = 0.80f),
                                ShuraColors.SurfaceCard.copy(alpha = 0.78f),
                                Color(0x6612172C),
                            ),
                        ),
                    ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeroPortraitFrame(
                hero = heroTitle,
                role = role,
                installed = script.installed,
                artwork = artwork,
                size = 62.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = heroTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShuraColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (script.installed) {
                        ShuraBadge(
                            text = "Aktif",
                            backgroundColor = ShuraColors.SuccessBg,
                            contentColor = ShuraColors.Success,
                        )
                    }
                }
                Text(
                    text = MlbbCatalogMeta.displaySkinName(script),
                    style = MaterialTheme.typography.titleSmall,
                    color = role.glow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(role.label)
                        if (script.scriptType.isNotBlank() && script.scriptType != "skin") {
                            append(" · ${MlbbCatalogMeta.scriptTypeLabel(script.scriptType)}")
                        }
                        if (script.sizeBytes > 0) append(" · ${formatBytes(script.sizeBytes)}")
                        if (!script.builtin) append(" · Import")
                        else if (script.ready) append(" · Siap offline")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ShuraColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (script.password.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        KeyIcon(color = ShuraColors.Warning, size = 12.dp)
                        Text(
                            text = "Password: ${script.password}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShuraColors.Warning,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            if (script.installed) {
                ShuraOutlineButton(
                    text = "Restore",
                    accentColor = ShuraColors.Warning,
                    onClick = onRestore,
                    enabled = !busy,
                )
            } else {
                ShuraRoleButton(
                    text = "Pilih",
                    role = role,
                    onClick = onSelectReplace,
                    enabled = !busy,
                )
            }
        }
    }
}

/**
 * Detail & action sheet for custom imported scripts without a catalog hero grouping.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomScriptDetailSheet(
    script: SkinScript,
    api: ShuraApi,
    busy: Boolean,
    onDismiss: () -> Unit,
    onInstall: () -> Unit,
    onRestore: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val role = MlbbCatalogMeta.roleFor(script.hero, script.id)
    val titleHero = MlbbCatalogMeta.displayHeroName(script.hero)
    val artwork = rememberSkinArtwork(script.id, script.hero)
    var safety by remember(script.id) { mutableStateOf<ScriptSafety.Report?>(null) }

    LaunchedEffect(script.id, script.ready) {
        safety = withContext(Dispatchers.IO) { SkinWardrobeStore.safetyFor(api, script) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShuraColors.SurfaceSheet,
        contentColor = ShuraColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF47557D)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ShuraGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
                borderColor = role.primary.copy(alpha = 0.55f),
                cornerRadius = 20.dp,
            ) {
                if (artwork != null) {
                    Image(
                        bitmap = artwork,
                        contentDescription = script.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x330C1022), Color(0xEE0C1022)),
                                ),
                            ),
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = titleHero,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ShuraColors.TextPrimary,
                    )
                    Text(
                        text = MlbbCatalogMeta.displaySkinName(script),
                        style = MaterialTheme.typography.titleMedium,
                        color = role.glow,
                    )
                }
            }

            safety?.let { report ->
                SafetyVerdictRow(report = report)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricBox(
                    label = "Ukuran",
                    value = if (script.sizeBytes > 0) formatBytes(script.sizeBytes) else "Lokal",
                    accent = ShuraColors.AccentGold,
                    modifier = Modifier.weight(1f),
                )
                MetricBox(
                    label = "Berkas",
                    value = "${script.fileCount} file",
                    accent = ShuraColors.AccentSky,
                    modifier = Modifier.weight(1f),
                )
                MetricBox(
                    label = "Tipe",
                    value = MlbbCatalogMeta.scriptTypeLabel(script.scriptType),
                    accent = role.glow,
                    modifier = Modifier.weight(1f),
                )
            }

            ShuraPrimaryButton(
                text = if (script.installed) "Pasang Ulang" else "Pasang ke MLBB",
                onClick = {
                    onDismiss()
                    onInstall()
                },
                enabled = !busy && safety?.risk != ScriptSafety.Risk.HIGH,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShuraOutlineButton(
                    text = "Restore Asli",
                    accentColor = ShuraColors.Warning,
                    onClick = {
                        onDismiss()
                        onRestore()
                    },
                    enabled = !busy && script.installed,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        RestoreIcon(
                            color = if (!busy && script.installed) ShuraColors.Warning else ShuraColors.TextMuted,
                            size = 15.dp,
                        )
                    },
                )
                ShuraOutlineButton(
                    text = "Hapus",
                    accentColor = ShuraColors.Danger,
                    onClick = {
                        onDismiss()
                        onRequestDelete()
                    },
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        TrashIcon(
                            color = if (!busy) ShuraColors.Danger else ShuraColors.TextMuted,
                            size = 15.dp,
                        )
                    },
                )
            }
        }
    }
}

/**
 * Compact, honest safety indicator driven by ScriptSafety.
 */
@Composable
fun SafetyVerdictRow(
    report: ScriptSafety.Report,
    modifier: Modifier = Modifier,
) {
    val effective = SkinWardrobeStore.effectiveRisk(report)
    val (accent, bg) = when (effective) {
        ScriptSafety.Risk.LOW -> ShuraColors.Success to ShuraColors.SuccessBg
        ScriptSafety.Risk.MEDIUM -> ShuraColors.Warning to ShuraColors.WarningBg
        ScriptSafety.Risk.HIGH -> ShuraColors.Danger to ShuraColors.DangerBg
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShieldSafetyIcon(color = accent, size = 16.dp)
            Text(
                text = ScriptSafety.advice(report),
                style = MaterialTheme.typography.bodySmall,
                color = ShuraColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        color = ShuraColors.SurfaceElevated.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, ShuraColors.BorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = ShuraColors.TextMuted)
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
