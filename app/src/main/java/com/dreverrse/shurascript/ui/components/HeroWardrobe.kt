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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dreverrse.shurascript.HeroReplaceSlot
import com.dreverrse.shurascript.ScriptSafety
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.HeroWardrobe
import com.dreverrse.shurascript.ui.bridge.SkinWardrobeStore
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Clean, colorful MLBB hero card for the 2-column Hero grid.
 * Artwork takes center stage; tapping opens the Hero Replace Sheet (no immediate install).
 */
@Composable
fun HeroGridCard(
    wardrobe: HeroWardrobe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val role = wardrobe.role
    val ctx = LocalContext.current
    val artwork = rememberSkinArtwork(
        scriptId = wardrobe.showcaseScript.id,
        hero = wardrobe.rawHero,
        preferHeroPortrait = !wardrobe.hasInstalled,
    )
    val heroSubtitle = remember(wardrobe.rawHero) { HeroArtLoader.heroTitle(ctx, wardrobe.rawHero) }

    ShuraGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp),
        borderColor = if (wardrobe.hasInstalled) ShuraColors.Success.copy(alpha = 0.7f) else role.primary.copy(alpha = 0.42f),
        cornerRadius = 20.dp,
        containerBrush = Brush.verticalGradient(
            colors = listOf(role.surfaceTint, ShuraColors.SurfaceCard),
        ),
        onClick = onClick,
    ) {
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = wardrobe.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x380B0F20),
                                Color(0x220C1022),
                                Color(0xAA0C1022),
                                Color(0xF20A0E1E),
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
                            colors = listOf(role.primary.copy(alpha = 0.5f), role.surfaceTint, ShuraColors.CanvasTop),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = wardrobe.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "H",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.3f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0D1224))
                        .border(1.1.dp, role.glow.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    MlbbRoleIcon(role = role, size = 15.dp, tint = role.glow)
                }

                if (wardrobe.hasInstalled) {
                    ShuraBadge(
                        text = "Aktif",
                        backgroundColor = ShuraColors.SuccessBg.copy(alpha = 0.94f),
                        contentColor = ShuraColors.Success,
                        leadingIcon = { CheckIcon(ShuraColors.Success, size = 10.dp) },
                    )
                } else if (wardrobe.skinCount > 1) {
                    ShuraBadge(
                        text = "${wardrobe.skinCount} skin",
                        backgroundColor = Color(0xBB10162B),
                        contentColor = ShuraColors.TextPrimary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = wardrobe.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShuraColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val active = wardrobe.activeScript
                Text(
                    text = when {
                        active != null -> "${SkinWardrobeStore.slotDisplayLabel(wardrobe.activeSlotId)} → ${MlbbCatalogMeta.displaySkinName(active)}"
                        heroSubtitle.isNotBlank() -> heroSubtitle
                        else -> MlbbCatalogMeta.displaySkinName(wardrobe.showcaseScript)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active != null) ShuraColors.Success else role.glow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Clean per-hero skin replacement sheet driven live by ShuraApi.replaceSlots + ScriptSafety.
 * Never mentions developer/internal terms; requires explicit tap on the confirm button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroReplaceSheet(
    wardrobe: HeroWardrobe,
    api: ShuraApi,
    initialScriptId: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirmReplace: (HeroReplaceSlot, SkinScript) -> Unit,
    onConfirmRestoreHero: () -> Unit,
    onRequestDeleteScript: (SkinScript) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var slots by remember(wardrobe.heroKey) { mutableStateOf<List<HeroReplaceSlot>>(emptyList()) }
    var selectedSlot by remember(wardrobe.heroKey) { mutableStateOf<HeroReplaceSlot?>(null) }
    var slotInfoNote by remember(wardrobe.heroKey) { mutableStateOf<String?>(null) }

    // null means "Skin Asli" (Restore hero to default)
    var selectedTargetId by remember(wardrobe.heroKey, initialScriptId) {
        val defaultPick = initialScriptId?.takeIf { id -> wardrobe.scripts.any { it.id == id } }
            ?: wardrobe.activeScript?.id
            ?: wardrobe.showcaseScript.id
        mutableStateOf<String?>(defaultPick)
    }

    val selectedScript = wardrobe.scripts.firstOrNull { it.id == selectedTargetId }
    val previewScript = selectedScript ?: wardrobe.showcaseScript
    val ctx = LocalContext.current
    val previewArtwork = rememberSkinArtwork(
        scriptId = previewScript.id,
        hero = wardrobe.rawHero,
        preferHeroPortrait = selectedScript == null,
    )
    val officialSkinTitle = remember(selectedScript?.id) {
        selectedScript?.let { HeroArtLoader.officialSkinName(ctx, it.id) }.orEmpty()
    }
    val heroTitle = remember(wardrobe.rawHero) { HeroArtLoader.heroTitle(ctx, wardrobe.rawHero) }
    var showFullPreview by remember { mutableStateOf(false) }
    val role = wardrobe.role

    var safetyReport by remember(selectedScript?.id) { mutableStateOf<ScriptSafety.Report?>(null) }

    LaunchedEffect(wardrobe.heroKey) {
        val loadedSlots = withContext(Dispatchers.IO) { SkinWardrobeStore.slotsFor(api, wardrobe) }
        slots = loadedSlots
        selectedSlot = loadedSlots.firstOrNull { it.supported } ?: loadedSlots.firstOrNull()
    }

    LaunchedEffect(selectedScript?.id, selectedScript?.ready) {
        safetyReport = if (selectedScript != null) {
            withContext(Dispatchers.IO) { SkinWardrobeStore.safetyFor(api, selectedScript) }
        } else {
            null
        }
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
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Full-bleed HD skin artwork preview header (tap to inspect full-screen HD)
                ShuraGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(222.dp),
                    borderColor = role.primary.copy(alpha = 0.6f),
                    cornerRadius = 20.dp,
                    onClick = { showFullPreview = true },
                ) {
                    if (previewArtwork != null) {
                        Image(
                            bitmap = previewArtwork,
                            contentDescription = "${wardrobe.displayName} ${previewScript.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x260C1022),
                                            Color(0x3D0C1022),
                                            Color(0xEE0B0F20),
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
                            ShuraBadge(
                                text = role.label,
                                backgroundColor = Color(0xCC12172C),
                                contentColor = role.onBadge,
                                borderColor = role.primary.copy(alpha = 0.55f),
                                leadingIcon = { MlbbRoleIcon(role = role, size = 13.dp, tint = role.glow) },
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (wardrobe.hasInstalled) {
                                    ShuraBadge(
                                        text = "Aktif",
                                        backgroundColor = ShuraColors.SuccessBg.copy(alpha = 0.94f),
                                        contentColor = ShuraColors.Success,
                                        leadingIcon = { CheckIcon(ShuraColors.Success, size = 11.dp) },
                                    )
                                }
                                ShuraBadge(
                                    text = "Preview HD",
                                    backgroundColor = Color(0xCC12172C),
                                    contentColor = ShuraColors.TextPrimary,
                                    borderColor = ShuraColors.BorderSubtle,
                                    leadingIcon = { ExpandPreviewIcon(color = ShuraColors.TextPrimary, size = 11.dp) },
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = wardrobe.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ShuraColors.TextPrimary,
                            )
                            val subTitle = when {
                                officialSkinTitle.isNotBlank() && selectedScript != null ->
                                    "${MlbbCatalogMeta.displaySkinName(selectedScript)} · $officialSkinTitle"
                                heroTitle.isNotBlank() -> heroTitle
                                else -> ""
                            }
                            if (subTitle.isNotBlank()) {
                                Text(
                                    text = subTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShuraColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val fromLabel = wardrobe.activeScript?.let { MlbbCatalogMeta.displaySkinName(it) }
                                ?: (selectedSlot?.label ?: "Basic")
                            val toLabel = selectedScript?.let { MlbbCatalogMeta.displaySkinName(it) } ?: "Skin Asli"
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xCC11172B),
                                border = BorderStroke(1.dp, role.primary.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = "$fromLabel  →  $toLabel",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = role.glow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Live safety verdict for the chosen skin
                safetyReport?.let { report ->
                    SafetyVerdictRow(report = report)
                }

                // Step 1: Base skin slot selector (live from api.replaceSlots)
                if (slots.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShuraSectionTitle(title = "Skin Asal")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(slots, key = { it.id }) { slot ->
                                val isChosen = selectedSlot?.id == slot.id
                                val shape = RoundedCornerShape(12.dp)
                                Row(
                                    modifier = Modifier
                                        .clip(shape)
                                        .background(
                                            when {
                                                isChosen -> role.primary.copy(alpha = 0.24f)
                                                slot.supported -> ShuraColors.SurfaceElevated
                                                else -> ShuraColors.SurfaceInput.copy(alpha = 0.72f)
                                            },
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = when {
                                                isChosen -> role.glow
                                                slot.supported -> ShuraColors.BorderSubtle
                                                else -> Color(0xFF2B3556)
                                            },
                                            shape = shape,
                                        )
                                        .clickable {
                                            if (slot.supported) {
                                                selectedSlot = slot
                                                slotInfoNote = null
                                            } else {
                                                slotInfoNote = "Slot ${slot.label} belum tersedia untuk skin ini."
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (!slot.supported) {
                                        LockIcon(color = ShuraColors.TextMuted, size = 12.dp)
                                    }
                                    Text(
                                        text = slot.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (slot.supported) ShuraColors.TextPrimary else ShuraColors.TextMuted,
                                    )
                                }
                            }
                        }
                        if (slotInfoNote != null) {
                            Text(
                                text = slotInfoNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ShuraColors.Warning,
                            )
                        }
                    }
                }

                // Step 2: Skins belonging to this hero
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShuraSectionTitle(
                        title = "Pilih Skin ${wardrobe.displayName}",
                        trailing = "${wardrobe.skinCount} skin",
                    )

                    BasicSkinOptionRow(
                        heroName = wardrobe.displayName,
                        selected = selectedScript == null,
                        currentlyDefault = !wardrobe.hasInstalled,
                        onClick = { selectedTargetId = null },
                    )

                    wardrobe.scripts.forEach { skin ->
                        HeroSkinRow(
                            script = skin,
                            role = role,
                            selected = selectedTargetId == skin.id,
                            onClick = { selectedTargetId = skin.id },
                        )
                    }
                }
            }

            HorizontalDivider(
                color = Color(0xFF283254),
                modifier = Modifier.padding(vertical = 10.dp),
            )

            // Confirm footer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activeOnHero = wardrobe.activeScript
                val isBlocked = safetyReport?.risk == ScriptSafety.Risk.HIGH
                val isSwap = selectedScript != null &&
                    activeOnHero != null &&
                    activeOnHero.id != selectedScript.id

                if (isSwap) {
                    Text(
                        text = "${activeOnHero?.let { MlbbCatalogMeta.displaySkinName(it) }} akan otomatis dikembalikan dulu sebelum memasang ${selectedScript?.let { MlbbCatalogMeta.displaySkinName(it) }}.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShuraColors.Success,
                    )
                }

                if (selectedScript == null) {
                    ShuraPrimaryButton(
                        text = if (wardrobe.hasInstalled) {
                            "Kembalikan ${wardrobe.displayName} ke Asli"
                        } else {
                            "Sedang Memakai Skin Asli"
                        },
                        onClick = {
                            onDismiss()
                            onConfirmRestoreHero()
                        },
                        enabled = !busy && wardrobe.hasInstalled,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            RestoreIcon(
                                color = if (!busy && wardrobe.hasInstalled) Color.White else ShuraColors.TextMuted,
                                size = 16.dp,
                            )
                        },
                    )
                } else {
                    val slotToUse = selectedSlot?.takeIf { it.supported }
                    val selectedDisplay = MlbbCatalogMeta.displaySkinName(selectedScript)
                    val ctaLabel = when {
                        isBlocked -> "Skin Diblokir (Tidak Aman)"
                        selectedScript.installed -> "Pasang Ulang $selectedDisplay"
                        activeOnHero != null -> "Ganti ke $selectedDisplay"
                        else -> "Pasang ${wardrobe.displayName} · $selectedDisplay"
                    }
                    ShuraPrimaryButton(
                        text = ctaLabel,
                        onClick = {
                            if (slotToUse != null) {
                                onDismiss()
                                onConfirmReplace(slotToUse, selectedScript)
                            }
                        },
                        enabled = !busy && !isBlocked && slotToUse != null,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (wardrobe.hasInstalled) {
                            ShuraOutlineButton(
                                text = "Kembalikan Asli",
                                accentColor = ShuraColors.Warning,
                                onClick = {
                                    onDismiss()
                                    onConfirmRestoreHero()
                                },
                                enabled = !busy,
                                modifier = Modifier.weight(1f),
                                leadingIcon = { RestoreIcon(ShuraColors.Warning, size = 15.dp) },
                            )
                        }
                        ShuraOutlineButton(
                            text = "Hapus Cache",
                            accentColor = ShuraColors.Danger,
                            onClick = {
                                onDismiss()
                                onRequestDeleteScript(selectedScript)
                            },
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { TrashIcon(ShuraColors.Danger, size = 15.dp) },
                        )
                    }
                }
            }
        }
    }

    if (showFullPreview && previewArtwork != null) {
        Dialog(
            onDismissRequest = { showFullPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5080B18))
                    .clickable { showFullPreview = false },
            ) {
                Image(
                    bitmap = previewArtwork,
                    contentDescription = "${wardrobe.displayName} HD Preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 56.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShuraBadge(
                        text = role.label,
                        backgroundColor = Color(0xCC12172C),
                        contentColor = role.onBadge,
                        borderColor = role.primary.copy(alpha = 0.6f),
                        leadingIcon = { MlbbRoleIcon(role = role, size = 14.dp, tint = role.glow) },
                    )
                    Surface(
                        onClick = { showFullPreview = false },
                        shape = CircleShape,
                        color = Color(0xCC18203B),
                        border = BorderStroke(1.dp, ShuraColors.BorderSubtle),
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            CloseIcon(color = ShuraColors.TextPrimary, size = 18.dp)
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xF0080B18)),
                            ),
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = wardrobe.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ShuraColors.TextPrimary,
                    )
                    val labelLine = buildString {
                        if (selectedScript != null) {
                            append(MlbbCatalogMeta.displaySkinName(selectedScript))
                            if (officialSkinTitle.isNotBlank()) append(" · $officialSkinTitle")
                        } else {
                            append("Skin Asli")
                            if (heroTitle.isNotBlank()) append(" · $heroTitle")
                        }
                    }
                    Text(
                        text = labelLine,
                        style = MaterialTheme.typography.titleSmall,
                        color = role.glow,
                    )
                }
            }
        }
    }
}

@Composable
private fun BasicSkinOptionRow(
    heroName: String,
    selected: Boolean,
    currentlyDefault: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFF253054) else ShuraColors.SurfaceCard.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ShuraColors.AccentSky else Color(0xFF283354),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A2240)),
                contentAlignment = Alignment.Center,
            ) {
                RestoreIcon(color = ShuraColors.AccentSky, size = 19.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$heroName · Skin Asli",
                    style = MaterialTheme.typography.titleSmall,
                    color = ShuraColors.TextPrimary,
                )
                Text(
                    text = if (currentlyDefault) "Sedang dipakai" else "Restore ke tampilan bawaan MLBB",
                    style = MaterialTheme.typography.bodySmall,
                    color = ShuraColors.TextSecondary,
                )
            }
            RadioCheckDot(selected = selected, accent = ShuraColors.AccentSky)
        }
    }
}

@Composable
private fun HeroSkinRow(
    script: SkinScript,
    role: MlbbRole,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tier = MlbbCatalogMeta.tierFor(script)
    val artwork = rememberSkinArtwork(script.id, script.hero)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) role.surfaceTint.copy(alpha = 0.90f) else ShuraColors.SurfaceCard.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = when {
                selected -> role.glow
                script.installed -> ShuraColors.Success.copy(alpha = 0.65f)
                else -> Color(0xFF283354)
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
                    .size(width = 68.dp, height = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(role.surfaceTint),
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
                    MlbbRoleIcon(role = role, size = 20.dp, tint = role.glow)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = MlbbCatalogMeta.displaySkinName(script),
                        style = MaterialTheme.typography.titleSmall,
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
                    text = buildString {
                        append(tier.label)
                        if (script.sizeBytes > 0) append(" · ${formatBytes(script.sizeBytes)}")
                        if (script.ready) append(" · Siap")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ShuraColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (script.password.isNotBlank()) {
                    Text(
                        text = "Password: ${script.password}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShuraColors.Warning,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            RadioCheckDot(
                selected = selected,
                accent = if (script.installed) ShuraColors.Success else role.glow,
            )
        }
    }
}

@Composable
private fun RadioCheckDot(selected: Boolean, accent: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) accent else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (selected) accent else ShuraColors.TextMuted.copy(alpha = 0.5f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            CheckIcon(color = Color(0xFF0D1120), size = 13.dp)
        }
    }
}
