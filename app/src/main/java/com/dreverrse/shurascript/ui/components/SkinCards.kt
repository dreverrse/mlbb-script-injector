package com.dreverrse.shurascript.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val SkinFaceFocus = BiasAlignment(0f, -0.58f)

/**
 * Horizontal featured hero-skin spotlight carousel modeled after the reference's
 * large lavender-framed card with frosted glass pills and crisp white circular arrow CTA.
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
        horizontalArrangement = Arrangement.spacedBy(14.dp),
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
    val ctx = LocalContext.current
    val role = MlbbCatalogMeta.roleFor(script.hero, script.id)
    val heroTitle = MlbbCatalogMeta.displayHeroName(script.hero)
    val dedicated = remember(script.id) { MlbbCatalogMeta.parseDedicatedReplace(script) }
    val skinTitle = dedicated?.second ?: MlbbCatalogMeta.displaySkinName(script)
    val officialTitle = remember(script.id) { HeroArtLoader.officialSkinName(ctx, script.id) }
    val artwork = rememberSkinArtwork(script.id, script.hero)
    val cardHaze = remember { HazeState() }
    val cardShape = RoundedCornerShape(30.dp)

    Box(
        modifier = Modifier
            .width(308.dp)
            .height(220.dp)
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = ShuraColors.LavenderDeep.copy(alpha = 0.22f),
                spotColor = ShuraColors.LavenderDeep.copy(alpha = 0.26f),
            )
            .clip(cardShape)
            .border(1.dp, Color.White.copy(alpha = 0.55f), cardShape)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = cardHaze)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ShuraColors.LavenderLight,
                            ShuraColors.LavenderMid,
                            ShuraColors.LavenderDeep,
                        ),
                    ),
                ),
        ) {
            if (artwork != null) {
                Image(
                    bitmap = artwork,
                    contentDescription = "$heroTitle $skinTitle",
                    contentScale = ContentScale.Crop,
                    alignment = SkinFaceFocus,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ShuraColors.LavenderLight.copy(alpha = 0.12f),
                                Color(0x10171230),
                                Color(0x821B143D),
                                Color(0xD6120D2A),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        MlbbRoleIcon(role = role, size = 18.dp, tint = ShuraColors.PitchBlack)
                    }

                    ShuraFrostedPill(
                        hazeState = cardHaze,
                        tintColor = Color(0x42FFFFFF),
                        fallbackColor = Color(0x99282052),
                        borderColor = Color(0x75FFFFFF),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = role.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                            )
                            if (script.sizeBytes > 0) {
                                Text(
                                    text = formatBytes(script.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                ShuraFrostedPill(
                    hazeState = cardHaze,
                    modifier = Modifier.size(36.dp),
                    tintColor = if (script.installed) ShuraColors.Success.copy(alpha = 0.45f) else Color(0x3DFFFFFF),
                    fallbackColor = if (script.installed) ShuraColors.Success.copy(alpha = 0.85f) else Color(0x88241C4A),
                    borderColor = Color(0x75FFFFFF),
                ) {
                    if (script.installed) {
                        CheckIcon(color = Color.White, size = 15.dp)
                    } else {
                        ExpandPreviewIcon(color = Color.White, size = 15.dp)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = heroTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ShuraFrostedPill(
                        hazeState = cardHaze,
                        tintColor = Color(0x48FFFFFF),
                        fallbackColor = Color(0xAA261E50),
                        borderColor = Color(0x80FFFFFF),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = when {
                                    script.installed -> "Skin Aktif"
                                    officialTitle.isNotBlank() -> officialTitle
                                    else -> "Skin Pilihan"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = skinTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(6.dp, CircleShape, ambientColor = Color(0x280B0B0F), spotColor = Color(0x280B0B0F))
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        ArrowRightIcon(color = ShuraColors.PitchBlack, size = 19.dp)
                    }
                }
            }
        }
    }
}

/**
 * Clean MLBB 5-role pill filter strip (the only tag filter — no tier or hero clutter):
 * Active = Pitch Black pill with white role icon & text; Inactive = Soft Light Grey pill.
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
                selected = active,
                onClick = { onSelect(if (active) null else role) },
                icon = {
                    MlbbRoleIcon(
                        role = role,
                        size = 15.dp,
                        tint = if (active) Color.White else ShuraColors.PitchBlack.copy(alpha = 0.80f),
                    )
                },
            )
        }
    }
}

@Composable
private fun RoleChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ShuraColors.PitchBlack else ShuraColors.SurfaceElevated,
        animationSpec = tween(180),
        label = "role_chip_bg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else ShuraColors.TextSecondary,
        animationSpec = tween(180),
        label = "role_chip_fg",
    )
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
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
 * Clean face-centered MLBB Hero/Skin portrait thumbnail with role badge.
 */
@Composable
fun HeroPortraitFrame(
    hero: String,
    role: MlbbRole,
    installed: Boolean,
    artwork: ImageBitmap? = null,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    val initial = hero.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val shape = RoundedCornerShape(17.dp)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size - 2.dp)
                .align(Alignment.Center)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(ShuraColors.LavenderLight, ShuraColors.LavenderMid),
                    ),
                )
                .border(1.dp, ShuraColors.BorderSubtle, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (artwork != null) {
                Image(
                    bitmap = artwork,
                    contentDescription = hero,
                    contentScale = ContentScale.Crop,
                    alignment = SkinFaceFocus,
                    filterQuality = FilterQuality.High,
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
                .size(22.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(ShuraColors.PitchBlack)
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MlbbRoleIcon(role = role, size = 12.dp, tint = Color.White)
        }

        if (installed) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(ShuraColors.Success)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CheckIcon(color = Color.White, size = 10.dp)
            }
        }
    }
}

/**
 * Clean pure-white skin row card for the All Skins / Local Imports views.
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
    val dedicated = remember(script.id) { MlbbCatalogMeta.parseDedicatedReplace(script) }
    val skinDisplay = dedicated?.second ?: MlbbCatalogMeta.displaySkinName(script)
    val artwork = rememberSkinArtwork(script.id, script.hero)

    ShuraGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (script.installed) ShuraColors.Success.copy(alpha = 0.45f) else ShuraColors.BorderSubtle,
        cornerRadius = 22.dp,
        shadowElevation = 4.dp,
        onClick = onSelectReplace,
    ) {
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
                size = 64.dp,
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
                    text = skinDisplay,
                    style = MaterialTheme.typography.titleSmall,
                    color = ShuraColors.LavenderDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(role.label)
                        if (dedicated != null) append(" · dari ${dedicated.first}")
                        if (script.scriptType.isNotBlank() && script.scriptType != "skin") {
                            append(" · ${MlbbCatalogMeta.scriptTypeLabel(script.scriptType)}")
                        }
                        if (script.sizeBytes > 0) append(" · ${formatBytes(script.sizeBytes)}")
                        if (!script.builtin) append(" · Import")
                        else if (script.ready) append(" · Siap offline")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ShuraColors.TextMuted,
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (!busy) ShuraColors.PitchBlack else ShuraColors.SurfaceElevated)
                        .then(if (!busy) Modifier.clickable(onClick = onSelectReplace) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    ArrowRightIcon(
                        color = if (!busy) Color.White else ShuraColors.TextMuted,
                        size = 17.dp,
                    )
                }
            }
        }
    }
}

/**
 * Clean light detail & action sheet for custom imported scripts.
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
    val artwork = rememberSkinArtwork(script.id, script.hero, highRes = true)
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
                    .background(Color(0xFFD0D3DF)),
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ShuraColors.LavenderLight, ShuraColors.LavenderMid),
                        ),
                    ),
            ) {
                if (artwork != null) {
                    Image(
                        bitmap = artwork,
                        contentDescription = script.name,
                        contentScale = ContentScale.Crop,
                        alignment = SkinFaceFocus,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x1815102C), Color(0xCC140F2B)),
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
                        color = Color.White,
                    )
                    Text(
                        text = MlbbCatalogMeta.displaySkinName(script),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.88f),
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
                    accent = ShuraColors.PitchBlack,
                    modifier = Modifier.weight(1f),
                )
                MetricBox(
                    label = "Berkas",
                    value = "${script.fileCount} file",
                    accent = ShuraColors.LavenderDeep,
                    modifier = Modifier.weight(1f),
                )
                MetricBox(
                    label = "Tipe",
                    value = MlbbCatalogMeta.scriptTypeLabel(script.scriptType),
                    accent = role.primary,
                    modifier = Modifier.weight(1f),
                )
            }

            ShuraChevronPillButton(
                text = if (script.installed) "Geser · Pasang Ulang" else "Geser · Pasang ke MLBB",
                releaseHint = "Lepas untuk memasang script",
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
 * Compact light-mode safety verdict card driven by ScriptSafety.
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
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
        shape = RoundedCornerShape(16.dp),
        color = ShuraColors.SurfaceElevated,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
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
