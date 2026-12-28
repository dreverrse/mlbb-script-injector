package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.theme.ElementalResolver
import com.dreverrse.shurascript.ui.theme.GenshinElement
import com.dreverrse.shurascript.ui.theme.TeyvatColors
import com.dreverrse.shurascript.ui.theme.WishRarity

/**
 * Horizontal Genshin Event Wish-style spotlight banner carousel with real MLBB skin splash art.
 */
@Composable
fun FeaturedWishBannerCarousel(
    featured: List<SkinScript>,
    busy: Boolean,
    onInstall: (SkinScript) -> Unit,
    onSelect: (SkinScript) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (featured.isEmpty()) return
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(featured, key = { "wish_${it.id}" }) { script ->
            FeaturedWishCard(
                script = script,
                busy = busy,
                onInstall = { onInstall(script) },
                onSelect = { onSelect(script) },
            )
        }
    }
}

@Composable
private fun FeaturedWishCard(
    script: SkinScript,
    busy: Boolean,
    onInstall: () -> Unit,
    onSelect: () -> Unit,
) {
    val element = ElementalResolver.elementFor(script.hero, script.id)
    val rarity = ElementalResolver.rarityFor(script)
    val heroTitle = script.hero.ifBlank { "Custom Script" }
    val artwork = rememberSkinArtwork(script.id, script.hero)

    TeyvatCard(
        modifier = Modifier
            .width(308.dp)
            .height(194.dp),
        accentColor = rarity.endColor,
        cornerRadius = 20.dp,
        containerBrush = Brush.linearGradient(
            colors = listOf(
                element.surfaceTint.copy(alpha = 0.96f),
                Color(0xFF1A2246),
                rarity.badgeBg.copy(alpha = 0.94f),
            ),
        ),
        onClick = onSelect,
    ) {
        // Real MLBB Skin Splash Art background when available
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = "$heroTitle ${script.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Cinematic Genshin elemental vignette for guaranteed text contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x550C1224),
                                Color(0x78101830),
                                Color(0xEB0E152B),
                            ),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                element.surfaceTint.copy(alpha = 0.62f),
                                Color.Transparent,
                                rarity.badgeBg.copy(alpha = 0.35f),
                            ),
                        ),
                    ),
            )
        } else {
            // Fallback decorative Genshin constellation & halo art
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            element.primary.copy(alpha = 0.36f),
                            rarity.startColor.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.84f, h * 0.28f),
                        radius = w * 0.56f,
                    ),
                    radius = w * 0.56f,
                    center = Offset(w * 0.84f, h * 0.28f),
                )
                drawCircle(
                    color = rarity.endColor.copy(alpha = 0.22f),
                    radius = h * 0.44f,
                    center = Offset(w * 0.86f, h * 0.34f),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                val ribbon = Path().apply {
                    moveTo(w * 0.52f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.42f)
                    close()
                }
                drawPath(ribbon, color = rarity.endColor.copy(alpha = 0.08f))
            }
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
                StatusPill(
                    text = "${element.label} · ${rarity.label}",
                    backgroundColor = element.surfaceTint.copy(alpha = 0.88f),
                    contentColor = element.onBadge,
                    borderColor = element.border,
                    leadingIcon = {
                        ElementVisionIcon(element = element, size = 12.dp, tint = element.glow)
                    },
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xB80E152B),
                    border = BorderStroke(1.dp, rarity.endColor.copy(alpha = 0.55f)),
                ) {
                    RarityStarsRow(
                        rarity = rarity,
                        starSize = 11.dp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Column {
                Text(
                    text = heroTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TeyvatColors.ParchmentIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = script.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = element.glow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = if (script.sizeBytes > 0) formatBytes(script.sizeBytes) else "Lokal",
                        style = MaterialTheme.typography.labelLarge,
                        color = TeyvatColors.GoldRadiant,
                    )
                    Text(
                        text = "${script.fileCount} file",
                        style = MaterialTheme.typography.labelSmall,
                        color = TeyvatColors.TextSecondary,
                    )
                }

                if (script.installed) {
                    StatusPill(
                        text = "Terpasang",
                        backgroundColor = TeyvatColors.StatusSuccessContainer,
                        contentColor = TeyvatColors.StatusSuccess,
                        leadingIcon = { CheckSealIcon(color = TeyvatColors.StatusSuccess, size = 13.dp) },
                    )
                } else {
                    GenshinGoldButton(
                        text = if (script.ready) "Pasang" else "Unduh & Pasang",
                        onClick = onInstall,
                        enabled = !busy,
                    )
                }
            }
        }
    }
}

/**
 * Colorful horizontal elemental Vision filter bar (Semua + 7 Elements).
 */
@Composable
fun ElementFilterStrip(
    selectedElement: GenshinElement?,
    onSelect: (GenshinElement?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "elem_all") {
            val active = selectedElement == null
            ElementChipItem(
                label = "Semua Elemen",
                accent = TeyvatColors.GoldRadiant,
                selected = active,
                onClick = { onSelect(null) },
                icon = {
                    PrimogemIcon(size = 15.dp)
                },
            )
        }
        items(GenshinElement.entries, key = { it.name }) { element ->
            val active = selectedElement == element
            ElementChipItem(
                label = element.label,
                accent = element.primary,
                selected = active,
                onClick = { onSelect(if (active) null else element) },
                icon = {
                    ElementVisionIcon(
                        element = element,
                        size = 15.dp,
                        tint = if (active) Color(0xFF0A1020) else element.glow,
                    )
                },
            )
        }
    }
}

@Composable
private fun ElementChipItem(
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.82f)))
    } else {
        Brush.horizontalGradient(listOf(TeyvatColors.SurfaceCardElevated, TeyvatColors.SurfaceCard))
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.7f) else accent.copy(alpha = 0.42f),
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
            color = if (selected) Color(0xFF0B1120) else TeyvatColors.TextPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}

/**
 * Hero Vision emblem frame showing real MLBB skin portrait art with elemental aura ring,
 * seamlessly falling back to the hero initial crest when no local artwork exists.
 */
@Composable
fun HeroVisionMedallion(
    hero: String,
    element: GenshinElement,
    rarity: WishRarity,
    installed: Boolean,
    artwork: ImageBitmap? = null,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    val initial = hero.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val frameShape = RoundedCornerShape(16.dp)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size - 4.dp)
                .align(Alignment.Center)
                .clip(frameShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            element.primary.copy(alpha = 0.90f),
                            element.surfaceTint,
                            rarity.startColor.copy(alpha = 0.72f),
                        ),
                    ),
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(rarity.endColor, element.glow),
                    ),
                    shape = frameShape,
                ),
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
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }

        // Bottom-right elemental vision mini crest
        Box(
            modifier = Modifier
                .size(22.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(TeyvatColors.SkyAbyss)
                .border(1.1.dp, element.glow, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            ElementVisionIcon(element = element, size = 13.dp, tint = element.glow)
        }

        // Top-left installed check badge
        if (installed) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(TeyvatColors.StatusSuccess)
                    .border(1.5.dp, TeyvatColors.SkyAbyss, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CheckSealIcon(color = Color(0xFF06231C), size = 11.dp)
            }
        }
    }
}

/**
 * Main colorful Genshin Impact script card featuring real MLBB skin portrait & ambient splash aura.
 */
@Composable
fun GenshinScriptCard(
    script: SkinScript,
    busy: Boolean,
    onInstall: () -> Unit,
    onRestore: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val element = ElementalResolver.elementFor(script.hero, script.id)
    val rarity = ElementalResolver.rarityFor(script)
    val titleHero = script.hero.ifBlank { "Import Lokal" }
    val artwork = rememberSkinArtwork(script.id, script.hero)

    TeyvatCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = if (script.installed) TeyvatColors.StatusSuccess else element.primary,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(
                element.surfaceTint.copy(alpha = 0.78f),
                TeyvatColors.SurfaceCard.copy(alpha = 0.96f),
                TeyvatColors.SurfaceCardElevated.copy(alpha = 0.92f),
            ),
        ),
        onClick = onOpenDetail,
    ) {
        // Subtle ambient real skin splash backdrop blended softly on the right edge
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.16f),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                element.surfaceTint.copy(alpha = 0.82f),
                                TeyvatColors.SurfaceCard.copy(alpha = 0.74f),
                                Color(0x66121A32),
                            ),
                        ),
                    ),
            )
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroVisionMedallion(
                    hero = titleHero,
                    element = element,
                    rarity = rarity,
                    installed = script.installed,
                    artwork = artwork,
                    size = 64.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = titleHero,
                            style = MaterialTheme.typography.titleMedium,
                            color = TeyvatColors.ParchmentIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        RarityStarsRow(rarity = rarity, starSize = 11.dp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = script.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = element.glow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (script.installed) {
                            StatusPill(
                                text = "Terpasang",
                                backgroundColor = TeyvatColors.StatusSuccessContainer,
                                contentColor = TeyvatColors.StatusSuccess,
                                leadingIcon = { CheckSealIcon(TeyvatColors.StatusSuccess, size = 11.dp) },
                            )
                        }
                        StatusPill(
                            text = when {
                                !script.builtin -> "Import"
                                script.ready -> "Siap Offline"
                                script.sizeBytes > 0 -> "Unduh ${formatBytes(script.sizeBytes)}"
                                else -> "Server"
                            },
                            backgroundColor = if (script.ready) Color(0xFF1A3352) else Color(0xFF282046),
                            contentColor = if (script.ready) TeyvatColors.NebulaCyan else Color(0xFFE3C8FF),
                        )
                        if (script.fileCount > 0) {
                            Text(
                                text = "${script.fileCount} file",
                                style = MaterialTheme.typography.labelSmall,
                                color = TeyvatColors.TextSecondary,
                            )
                        }
                    }
                }
            }

            if (script.password.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                StatusPill(
                    text = "Password ZIP: ${script.password}",
                    backgroundColor = TeyvatColors.StatusWarningContainer,
                    contentColor = TeyvatColors.StatusWarning,
                    leadingIcon = { KeyLockIcon(color = TeyvatColors.StatusWarning, size = 12.dp) },
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GenshinElementButton(
                    text = if (script.installed) "Pasang Ulang" else "Install",
                    element = element,
                    onClick = onInstall,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        DownloadCrystalIcon(
                            color = if (!busy) Color(0xFF0A1020) else TeyvatColors.TextMuted,
                            size = 15.dp,
                        )
                    },
                )
                if (script.installed) {
                    GenshinOutlineButton(
                        text = "Restore",
                        accentColor = TeyvatColors.StatusWarning,
                        onClick = onRestore,
                        enabled = !busy,
                        leadingIcon = {
                            RestoreCycleIcon(
                                color = if (!busy) TeyvatColors.StatusWarning else TeyvatColors.TextMuted,
                                size = 15.dp,
                            )
                        },
                    )
                }
                GenshinOutlineButton(
                    text = "Detail",
                    accentColor = TeyvatColors.GoldLustrous,
                    onClick = onOpenDetail,
                    enabled = true,
                )
            }
        }
    }
}

/**
 * Genshin Character / Skin Inspection Bottom Sheet showcasing full-bleed real MLBB splash art.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptDetailSheet(
    script: SkinScript,
    busy: Boolean,
    onDismiss: () -> Unit,
    onInstall: () -> Unit,
    onRestore: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val element = ElementalResolver.elementFor(script.hero, script.id)
    val rarity = ElementalResolver.rarityFor(script)
    val heroTitle = script.hero.ifBlank { "Script Import Lokal" }
    val artwork = rememberSkinArtwork(script.id, script.hero)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TeyvatColors.SurfaceSheet,
        contentColor = TeyvatColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TeyvatColors.GoldLustrous.copy(alpha = 0.7f)),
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
            // Full-bleed MLBB skin splash showcase header
            TeyvatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                accentColor = rarity.endColor,
                cornerRadius = 20.dp,
                containerBrush = Brush.linearGradient(
                    colors = listOf(
                        element.surfaceTint,
                        Color(0xFF1D274C),
                        rarity.badgeBg,
                    ),
                ),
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
                                        Color(0x330C1224),
                                        Color(0x660E162B),
                                        Color(0xF00C1224),
                                    ),
                                ),
                            ),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = "${element.label} · ${element.regionTag}",
                            backgroundColor = element.surfaceTint.copy(alpha = 0.90f),
                            contentColor = element.onBadge,
                            borderColor = element.border,
                            leadingIcon = {
                                ElementVisionIcon(element = element, size = 12.dp, tint = element.glow)
                            },
                        )
                        StatusPill(
                            text = if (script.builtin) "Katalog Resmi" else "Import Lokal",
                            backgroundColor = Color(0xCC1B2446),
                            contentColor = TeyvatColors.ParchmentIvory,
                            borderColor = TeyvatColors.GoldHairlineStrong,
                        )
                    }

                    Column {
                        RarityStarsRow(rarity = rarity, starSize = 13.dp, showLabel = true)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = heroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TeyvatColors.ParchmentIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = script.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = element.glow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Stat triad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DetailMetricTile(
                    label = "Ukuran",
                    value = if (script.sizeBytes > 0) formatBytes(script.sizeBytes) else "Lokal",
                    accent = TeyvatColors.GoldRadiant,
                    modifier = Modifier.weight(1f),
                )
                DetailMetricTile(
                    label = "Berkas",
                    value = "${script.fileCount} file",
                    accent = TeyvatColors.NebulaCyan,
                    modifier = Modifier.weight(1f),
                )
                DetailMetricTile(
                    label = "Status",
                    value = when {
                        script.installed -> "Terpasang"
                        script.ready -> "Siap di HP"
                        else -> "Perlu Unduh"
                    },
                    accent = if (script.installed) TeyvatColors.StatusSuccess else element.primary,
                    modifier = Modifier.weight(1f),
                )
            }

            if (script.password.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TeyvatColors.StatusWarningContainer,
                    border = BorderStroke(1.dp, TeyvatColors.StatusWarning.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KeyLockIcon(color = TeyvatColors.StatusWarning, size = 18.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Arsip Berpassword",
                                style = MaterialTheme.typography.labelMedium,
                                color = TeyvatColors.StatusWarning,
                            )
                            Text(
                                text = script.password,
                                style = MaterialTheme.typography.titleSmall,
                                color = TeyvatColors.ParchmentIvory,
                            )
                        }
                    }
                }
            }

            // Primary action stack
            GenshinGoldButton(
                text = if (script.installed) "Pasang Ulang ke MLBB" else "Install ke MLBB",
                onClick = {
                    onDismiss()
                    onInstall()
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    SparkleBurstIcon(
                        color = if (!busy) TeyvatColors.ParchmentDarkText else TeyvatColors.TextMuted,
                        size = 16.dp,
                    )
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GenshinOutlineButton(
                    text = "Restore Asli",
                    accentColor = TeyvatColors.StatusWarning,
                    onClick = {
                        onDismiss()
                        onRestore()
                    },
                    enabled = !busy && script.installed,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        RestoreCycleIcon(
                            color = if (!busy && script.installed) TeyvatColors.StatusWarning else TeyvatColors.TextMuted,
                            size = 16.dp,
                        )
                    },
                )
                GenshinOutlineButton(
                    text = "Hapus Cache",
                    accentColor = TeyvatColors.StatusDanger,
                    onClick = {
                        onDismiss()
                        onRequestDelete()
                    },
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        TrashClearIcon(
                            color = if (!busy) TeyvatColors.StatusDanger else TeyvatColors.TextMuted,
                            size = 16.dp,
                        )
                    },
                )
            }

            Text(
                text = "Tips: Restart Mobile Legends setelah Install atau Restore agar perubahan skin langsung muncul.",
                style = MaterialTheme.typography.bodySmall,
                color = TeyvatColors.TextMuted,
            )
        }
    }
}

@Composable
private fun DetailMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = TeyvatColors.SurfaceCardElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TeyvatColors.TextMuted,
            )
            Spacer(Modifier.height(4.dp))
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
