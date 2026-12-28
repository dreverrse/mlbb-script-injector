package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.HeroWardrobe
import com.dreverrse.shurascript.ui.bridge.HermesSkinBridge
import com.dreverrse.shurascript.ui.bridge.ReplaceSlot
import com.dreverrse.shurascript.ui.theme.ElementalResolver
import com.dreverrse.shurascript.ui.theme.TeyvatColors

/**
 * Colorful Genshin Character Archive tile representing ONE hero (and all of their skins neatly).
 * Tapping opens the Hero Wardrobe Replace Sheet — never executes install immediately.
 */
@Composable
fun HeroWardrobeGridCard(
    wardrobe: HeroWardrobe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val element = wardrobe.element
    val rarity = wardrobe.highestRarity
    val artwork = rememberSkinArtwork(wardrobe.showcaseScript.id, wardrobe.hero)

    TeyvatCard(
        modifier = modifier
            .fillMaxWidth()
            .height(206.dp),
        accentColor = if (wardrobe.hasInstalled) TeyvatColors.StatusSuccess else element.primary,
        cornerRadius = 18.dp,
        containerBrush = Brush.verticalGradient(
            colors = listOf(
                element.surfaceTint,
                TeyvatColors.SurfaceCard,
            ),
        ),
        onClick = onClick,
    ) {
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = wardrobe.hero,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x450C1224),
                                Color(0x330E162B),
                                Color(0xB80E152B),
                                Color(0xF50B1122),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                element.primary.copy(alpha = 0.55f),
                                element.surfaceTint,
                                TeyvatColors.SkyAbyss,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = wardrobe.hero.firstOrNull()?.uppercaseChar()?.toString() ?: "H",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.35f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top badges: Element crest + Skin count / Active seal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0D1428))
                        .border(1.2.dp, element.glow, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    ElementVisionIcon(element = element, size = 15.dp, tint = element.glow)
                }

                if (wardrobe.hasInstalled) {
                    StatusPill(
                        text = "Aktif",
                        backgroundColor = TeyvatColors.StatusSuccessContainer.copy(alpha = 0.94f),
                        contentColor = TeyvatColors.StatusSuccess,
                        leadingIcon = { CheckSealIcon(TeyvatColors.StatusSuccess, size = 11.dp) },
                    )
                } else {
                    StatusPill(
                        text = "${wardrobe.skinCount} Skin",
                        backgroundColor = Color(0xCC121A34),
                        contentColor = TeyvatColors.GoldRadiant,
                        borderColor = TeyvatColors.GoldHairlineStrong,
                    )
                }
            }

            // Bottom hero identity & current replacement status
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                RarityStarsRow(rarity = rarity, starSize = 10.dp)
                Text(
                    text = wardrobe.hero,
                    style = MaterialTheme.typography.titleMedium,
                    color = TeyvatColors.ParchmentIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val active = wardrobe.activeScript
                Text(
                    text = if (active != null) {
                        "Basic → ${active.name}"
                    } else {
                        "Basic · ${wardrobe.showcaseScript.name}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active != null) TeyvatColors.StatusSuccess else element.glow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Interactive Genshin Dressing-Room / Replace Skin Sheet for a single Hero.
 * Lets the user inspect source slot + pick target skin (or Basic/Original) before confirming.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroWardrobeSheet(
    wardrobe: HeroWardrobe,
    initialScriptId: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirmReplace: (ReplaceSlot, SkinScript) -> Unit,
    onConfirmRestoreHero: () -> Unit,
    onRequestDeleteScript: (SkinScript) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val slots = remember(wardrobe) { HermesSkinBridge.sourceSlotsFor(wardrobe) }
    var selectedSlot by remember(wardrobe.hero) {
        mutableStateOf(slots.firstOrNull { it.supportedByBackend } ?: slots.first())
    }
    // null represents selecting "Basic / Original" (Restore)
    var selectedTargetId by remember(wardrobe.hero, initialScriptId) {
        val defaultPick = initialScriptId?.takeIf { id -> wardrobe.scripts.any { it.id == id } }
            ?: wardrobe.activeScript?.id
            ?: wardrobe.showcaseScript.id
        mutableStateOf<String?>(defaultPick)
    }
    var slotNotice by remember { mutableStateOf<String?>(null) }

    val selectedScript = wardrobe.scripts.firstOrNull { it.id == selectedTargetId }
    val previewScript = selectedScript ?: wardrobe.showcaseScript
    val previewArtwork = rememberSkinArtwork(previewScript.id, wardrobe.hero)
    val previewRarity = ElementalResolver.rarityFor(previewScript)
    val element = wardrobe.element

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
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp),
        ) {
            // Scrollable wardrobe inspection area
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live Visual Replace Preview Header
                TeyvatCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp),
                    accentColor = if (selectedScript == null) TeyvatColors.StatusWarning else previewRarity.endColor,
                    cornerRadius = 20.dp,
                    containerBrush = Brush.linearGradient(
                        colors = listOf(element.surfaceTint, Color(0xFF1A2346), previewRarity.badgeBg),
                    ),
                ) {
                    if (previewArtwork != null) {
                        Image(
                            bitmap = previewArtwork,
                            contentDescription = "${wardrobe.hero} ${previewScript.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x380C1224),
                                            Color(0x660E162B),
                                            Color(0xF20B1122),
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = "${element.label} · ${wardrobe.skinCount} Skin",
                                backgroundColor = element.surfaceTint.copy(alpha = 0.90f),
                                contentColor = element.onBadge,
                                borderColor = element.border,
                                leadingIcon = {
                                    ElementVisionIcon(element = element, size = 12.dp, tint = element.glow)
                                },
                            )
                            if (wardrobe.hasInstalled) {
                                StatusPill(
                                    text = "Aktif: ${wardrobe.activeScript?.name}",
                                    backgroundColor = TeyvatColors.StatusSuccessContainer.copy(alpha = 0.94f),
                                    contentColor = TeyvatColors.StatusSuccess,
                                    leadingIcon = { CheckSealIcon(TeyvatColors.StatusSuccess, size = 11.dp) },
                                )
                            } else {
                                StatusPill(
                                    text = "Saat ini: Basic",
                                    backgroundColor = Color(0xCC1B2446),
                                    contentColor = TeyvatColors.ParchmentIvory,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (selectedScript != null) {
                                RarityStarsRow(rarity = previewRarity, starSize = 12.dp, showLabel = true)
                            }
                            Text(
                                text = wardrobe.hero,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TeyvatColors.ParchmentIvory,
                            )
                            // Clear "Source -> Target" replace ribbon
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xCC121A34),
                                border = BorderStroke(1.dp, TeyvatColors.GoldHairlineStrong),
                            ) {
                                val fromLabel = wardrobe.activeScript?.let { "${it.name} (Aktif)" }
                                    ?: selectedSlot.label
                                val toLabel = selectedScript?.name ?: "Basic / Original"
                                Text(
                                    text = "Replace: $fromLabel  →  $toLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TeyvatColors.GoldRadiant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Step 1: Source skin slot (interconnected with Hermes backend contract)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TeyvatSectionHeader(
                        title = "1. Skin Asal yang Di-replace",
                        trailing = "Hermes Bridge",
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(slots, key = { it.id }) { slot ->
                            val isChosen = selectedSlot.id == slot.id
                            val shape = RoundedCornerShape(14.dp)
                            val borderColor = when {
                                isChosen -> TeyvatColors.GoldRadiant
                                slot.supportedByBackend -> TeyvatColors.GoldHairline
                                else -> Color(0xFF3A4568)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(shape)
                                    .background(
                                        when {
                                            isChosen -> TeyvatColors.GoldRadiant.copy(alpha = 0.22f)
                                            slot.supportedByBackend -> TeyvatColors.SurfaceCardElevated
                                            else -> TeyvatColors.SurfaceInput.copy(alpha = 0.72f)
                                        },
                                    )
                                    .border(1.dp, borderColor, shape)
                                    .clickable {
                                        if (slot.supportedByBackend) {
                                            selectedSlot = slot
                                            slotNotice = null
                                        } else {
                                            slotNotice = "Slot ${slot.label} sudah terdaftar di kontrak Hermes (docs/FRONTEND_TO_BACKEND.md) dan otomatis aktif begitu backend menambahkan remap slot ID."
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (slot.supportedByBackend) {
                                    CelestiaStarIcon(
                                        color = if (isChosen) TeyvatColors.GoldRadiant else TeyvatColors.TextMuted,
                                        size = 12.dp,
                                    )
                                } else {
                                    KeyLockIcon(color = TeyvatColors.TextMuted, size = 12.dp)
                                }
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (slot.supportedByBackend) TeyvatColors.ParchmentIvory else TeyvatColors.TextMuted,
                                )
                            }
                        }
                    }
                    Text(
                        text = slotNotice ?: selectedSlot.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (slotNotice != null) TeyvatColors.StatusWarning else TeyvatColors.TextMuted,
                    )
                }

                // Step 2: Pick target skin for this hero
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TeyvatSectionHeader(
                        title = "2. Pilih Skin ${wardrobe.hero}",
                        trailing = "${wardrobe.skinCount} Tersedia",
                    )

                    // Option 0: Original / Basic (Restore)
                    HeroBasicOptionRow(
                        hero = wardrobe.hero,
                        selected = selectedScript == null,
                        currentlyBasic = !wardrobe.hasInstalled,
                        onClick = { selectedTargetId = null },
                    )

                    // Every skin for THIS hero neatly listed
                    wardrobe.scripts.forEach { skin ->
                        HeroSkinOptionRow(
                            script = skin,
                            element = element,
                            selected = selectedTargetId == skin.id,
                            onClick = { selectedTargetId = skin.id },
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            HorizontalDivider(
                color = TeyvatColors.GoldHairline,
                modifier = Modifier.padding(vertical = 10.dp),
            )

            // Sticky Confirm Footer — user explicitly confirms before any backend call runs
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activeOnHero = wardrobe.activeScript
                val swapWarning = selectedScript != null &&
                    activeOnHero != null &&
                    activeOnHero.id != selectedScript.id

                if (swapWarning) {
                    Text(
                        text = "Auto-swap rapi: backend akan me-restore ${activeOnHero?.name} dulu sebelum memasang ${selectedScript?.name}.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TeyvatColors.StatusSuccess,
                    )
                }

                if (selectedScript == null) {
                    GenshinGoldButton(
                        text = if (wardrobe.hasInstalled) {
                            "Kembalikan ${wardrobe.hero} ke Basic"
                        } else {
                            "${wardrobe.hero} Sudah Memakai Basic"
                        },
                        onClick = {
                            onDismiss()
                            onConfirmRestoreHero()
                        },
                        enabled = !busy && wardrobe.hasInstalled,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            RestoreCycleIcon(
                                color = if (!busy && wardrobe.hasInstalled) {
                                    TeyvatColors.ParchmentDarkText
                                } else {
                                    TeyvatColors.TextMuted
                                },
                                size = 16.dp,
                            )
                        },
                    )
                } else {
                    val ctaLabel = when {
                        selectedScript.installed -> "Pasang Ulang ${wardrobe.hero} · ${selectedScript.name}"
                        activeOnHero != null -> "Ganti ${wardrobe.hero}: ${activeOnHero.name} → ${selectedScript.name}"
                        else -> "Replace ${wardrobe.hero} Basic → ${selectedScript.name}"
                    }
                    GenshinGoldButton(
                        text = ctaLabel,
                        onClick = {
                            onDismiss()
                            onConfirmReplace(selectedSlot, selectedScript)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (wardrobe.hasInstalled) {
                            GenshinOutlineButton(
                                text = "Kembalikan Basic",
                                accentColor = TeyvatColors.StatusWarning,
                                onClick = {
                                    onDismiss()
                                    onConfirmRestoreHero()
                                },
                                enabled = !busy,
                                modifier = Modifier.weight(1f),
                                leadingIcon = {
                                    RestoreCycleIcon(TeyvatColors.StatusWarning, size = 15.dp)
                                },
                            )
                        }
                        GenshinOutlineButton(
                            text = "Hapus Cache Skin",
                            accentColor = TeyvatColors.StatusDanger,
                            onClick = {
                                onDismiss()
                                onRequestDeleteScript(selectedScript)
                            },
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = {
                                TrashClearIcon(TeyvatColors.StatusDanger, size = 15.dp)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBasicOptionRow(
    hero: String,
    selected: Boolean,
    currentlyBasic: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) Color(0xFF28345C) else TeyvatColors.SurfaceCard.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) TeyvatColors.GoldRadiant else Color(0xFF2D3A60),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 62.dp, height = 46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A2542))
                    .border(1.dp, TeyvatColors.GoldHairline, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                RestoreCycleIcon(color = TeyvatColors.GoldRadiant, size = 20.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$hero · Original / Basic",
                    style = MaterialTheme.typography.titleSmall,
                    color = TeyvatColors.ParchmentIvory,
                )
                Text(
                    text = if (currentlyBasic) {
                        "Sedang dipakai (tanpa modifikasi)"
                    } else {
                        "Restore kembali ke skin bawaan MLBB"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TeyvatColors.TextSecondary,
                )
            }
            SelectionStarIndicator(selected = selected, accent = TeyvatColors.GoldRadiant)
        }
    }
}

@Composable
private fun HeroSkinOptionRow(
    script: SkinScript,
    element: com.dreverrse.shurascript.ui.theme.GenshinElement,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val rarity = ElementalResolver.rarityFor(script)
    val artwork = rememberSkinArtwork(script.id, script.hero)
    val shape = RoundedCornerShape(14.dp)

    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) element.surfaceTint.copy(alpha = 0.92f) else TeyvatColors.SurfaceCard.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = when {
                selected -> rarity.endColor
                script.installed -> TeyvatColors.StatusSuccess.copy(alpha = 0.65f)
                else -> element.border.copy(alpha = 0.4f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 68.dp, height = 50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(element.surfaceTint)
                    .border(1.dp, rarity.endColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (artwork != null) {
                    Image(
                        bitmap = artwork,
                        contentDescription = script.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    ElementVisionIcon(element = element, size = 22.dp, tint = element.glow)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = script.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TeyvatColors.ParchmentIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    RarityStarsRow(rarity = rarity, starSize = 10.dp)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (script.installed) {
                        StatusPill(
                            text = "Terpasang",
                            backgroundColor = TeyvatColors.StatusSuccessContainer,
                            contentColor = TeyvatColors.StatusSuccess,
                        )
                    }
                    Text(
                        text = buildString {
                            if (script.sizeBytes > 0) append(formatBytes(script.sizeBytes))
                            else append("Lokal")
                            append(" · ${script.fileCount} file")
                            if (script.ready) append(" · Siap")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TeyvatColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (script.password.isNotBlank()) {
                    Text(
                        text = "Password: ${script.password}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TeyvatColors.StatusWarning,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            SelectionStarIndicator(
                selected = selected,
                accent = if (script.installed) TeyvatColors.StatusSuccess else rarity.endColor,
            )
        }
    }
}

@Composable
private fun SelectionStarIndicator(selected: Boolean, accent: Color) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = 1.4.dp,
                color = if (selected) accent else TeyvatColors.TextMuted.copy(alpha = 0.45f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            CelestiaStarIcon(color = accent, size = 14.dp)
        }
    }
}
