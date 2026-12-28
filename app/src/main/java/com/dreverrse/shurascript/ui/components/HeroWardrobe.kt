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
import androidx.compose.ui.draw.shadow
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Clean lavender-framed hero card for the 2-column Hero grid,
 * featuring frosted glass status pills and the crisp white circular arrow button.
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
    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(234.dp)
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = ShuraColors.LavenderDeep.copy(alpha = 0.14f),
                spotColor = ShuraColors.LavenderDeep.copy(alpha = 0.18f),
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(ShuraColors.LavenderLight, ShuraColors.LavenderMid),
                ),
            )
            .clickable(onClick = onClick),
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
                                ShuraColors.LavenderLight.copy(alpha = 0.10f),
                                Color(0x10181236),
                                Color(0x781B143D),
                                Color(0xD6120D29),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = wardrobe.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "H",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.35f),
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
                // Crisp white circular role badge
                Box(
                    modifier = Modifier
                        .size(29.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MlbbRoleIcon(role = role, size = 15.dp, tint = ShuraColors.PitchBlack)
                }

                if (wardrobe.hasInstalled) {
                    ShuraBadge(
                        text = "Aktif",
                        backgroundColor = ShuraColors.Success,
                        contentColor = Color.White,
                        leadingIcon = { CheckIcon(Color.White, size = 10.dp) },
                    )
                } else {
                    ShuraFrostedPill(
                        fallbackColor = Color(0x78241C4A),
                        borderColor = Color(0x66FFFFFF),
                    ) {
                        Text(
                            text = "${wardrobe.skinCount} skin",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = wardrobe.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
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
                        color = if (active != null) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                // Crisp white circular arrow CTA matching the reference card
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    ArrowRightIcon(color = ShuraColors.PitchBlack, size = 15.dp)
                }
            }
        }
    }
}

/**
 * Per-hero skin replacement sheet modeled after the reference detail screen:
 * - Full-bleed lavender-backed HD hero showcase with pitch-black circular top buttons (← & HD preview)
 * - Overlapping floating pitch-black 3-column stats pill (Skin | Role | Status)
 * - Crisp white lower surface with blurred floating ">>>" pitch-black action bar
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
    val sheetHaze = remember { HazeState() }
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

    LaunchedEffect(wardrobe.heroKey, selectedScript?.hero) {
        val loadedSlots = withContext(Dispatchers.IO) {
            SkinWardrobeStore.slotsFor(api, wardrobe, selectedScript)
        }
        slots = loadedSlots
        val currentId = selectedSlot?.id ?: wardrobe.activeSlotId
        selectedSlot = loadedSlots.firstOrNull { it.supported && it.id.equals(currentId, ignoreCase = true) }
            ?: loadedSlots.firstOrNull { it.supported }
            ?: loadedSlots.firstOrNull()
        slotInfoNote = null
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
        dragHandle = null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Scrollable sheet body (source for Haze blur behind the floating CTA dock)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .haze(state = sheetHaze)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 140.dp),
            ) {
                // Top lavender showcase banner + overlapping pitch-black floating stats pill
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(252.dp)
                            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(ShuraColors.LavenderLight, ShuraColors.LavenderMid),
                                ),
                            )
                            .clickable { showFullPreview = true },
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
                                                ShuraColors.LavenderLight.copy(alpha = 0.12f),
                                                Color.Transparent,
                                                Color(0x55120D28),
                                            ),
                                        ),
                                    ),
                            )
                        }

                        // Top circular black buttons (← back & HD preview), exact match to reference
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ShuraColors.PitchBlack)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center,
                            ) {
                                ArrowLeftIcon(color = Color.White, size = 19.dp)
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ShuraColors.PitchBlack)
                                    .clickable { showFullPreview = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                ExpandPreviewIcon(color = Color.White, size = 18.dp)
                            }
                        }
                    }

                    // Floating Pitch-Black 3-column Stats Pill overlapping bottom edge of hero artwork
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp)
                            .padding(top = 216.dp)
                            .fillMaxWidth()
                            .shadow(14.dp, CircleShape, ambientColor = Color(0x300B0B0F), spotColor = Color(0x380B0B0F)),
                        shape = CircleShape,
                        color = ShuraColors.PitchBlack,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HeroStatColumn(
                                value = "${wardrobe.skinCount}",
                                label = "Skin",
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.22f)),
                            )
                            HeroStatColumn(
                                value = role.label,
                                label = "Role",
                                modifier = Modifier.weight(1.25f),
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.22f)),
                            )
                            HeroStatColumn(
                                value = if (wardrobe.hasInstalled) "Aktif" else "Asli",
                                label = "Status",
                                valueColor = if (wardrobe.hasInstalled) Color(0xFF6EE7B7) else Color.White,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Crisp white lower content section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = wardrobe.displayName.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ShuraColors.TextPrimary,
                        )
                        val subTitle = when {
                            officialSkinTitle.isNotBlank() && selectedScript != null ->
                                "${MlbbCatalogMeta.displaySkinName(selectedScript)} · $officialSkinTitle"
                            heroTitle.isNotBlank() -> heroTitle
                            else -> "Pilih skin asal dan skin pengganti untuk ${wardrobe.displayName}."
                        }
                        Text(
                            text = subTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShuraColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        val fromLabel = if (selectedScript == null) {
                            wardrobe.activeScript?.let { MlbbCatalogMeta.displaySkinName(it) } ?: "Skin Asli"
                        } else {
                            selectedSlot?.label ?: "Basic (Default)"
                        }
                        val toLabel = selectedScript?.let { MlbbCatalogMeta.displaySkinName(it) } ?: "Skin Asli"
                        Surface(
                            shape = CircleShape,
                            color = ShuraColors.LavenderSoft,
                        ) {
                            Text(
                                text = "$fromLabel  →  $toLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = ShuraColors.LavenderDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Live safety verdict
                    safetyReport?.let { report ->
                        SafetyVerdictRow(report = report)
                    }

                    // Base skin slot selector (live from api.replaceSlots with per-hero ordinal support)
                    if (slots.isNotEmpty()) {
                        val supportedCount = slots.count { it.supported }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShuraSectionTitle(
                                title = "Skin Asal",
                                trailing = "$supportedCount slot tersedia",
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(slots, key = { it.id }) { slot ->
                                    val isChosen = selectedSlot?.id == slot.id
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isChosen -> ShuraColors.PitchBlack
                                                    slot.supported -> ShuraColors.SurfaceElevated
                                                    else -> Color(0xFFF4F4F8)
                                                },
                                            )
                                            .clickable {
                                                if (slot.supported) {
                                                    selectedSlot = slot
                                                    slotInfoNote = null
                                                } else {
                                                    slotInfoNote = "${wardrobe.displayName} tidak memiliki skin ${slot.label}."
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (!slot.supported) {
                                            LockIcon(color = ShuraColors.TextMuted, size = 12.dp)
                                        }
                                        Text(
                                            text = slot.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = when {
                                                isChosen -> Color.White
                                                slot.supported -> ShuraColors.TextPrimary
                                                else -> ShuraColors.TextMuted
                                            },
                                        )
                                    }
                                }
                            }
                            val chosenSlot = selectedSlot
                            if (slotInfoNote != null) {
                                Text(
                                    text = slotInfoNote!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShuraColors.Warning,
                                )
                            } else if (chosenSlot != null && chosenSlot.supported && chosenSlot.skinCode.isNotBlank() && selectedScript != null) {
                                Text(
                                    text = "Mengganti tampilan ${chosenSlot.label} · model & efek skill hero",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShuraColors.TextSecondary,
                                )
                            }
                        }
                    }

                    // Skin options list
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
            }

            // Floating bottom blurred fade + signature pitch-black ">>>" CTA dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .hazeChild(
                        state = sheetHaze,
                        style = HazeStyle(
                            backgroundColor = ShuraColors.SurfaceSheet,
                            tint = HazeTint(ShuraColors.SurfaceSheet.copy(alpha = 0.72f)),
                            blurRadius = 20.dp,
                            noiseFactor = 0.04f,
                            fallbackTint = HazeTint(ShuraColors.SurfaceSheet.copy(alpha = 0.94f)),
                        ),
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ShuraColors.SurfaceSheet.copy(alpha = 0.0f),
                                ShuraColors.SurfaceSheet.copy(alpha = 0.85f),
                                ShuraColors.SurfaceSheet,
                            ),
                        ),
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                    ShuraChevronPillButton(
                        text = if (wardrobe.hasInstalled) {
                            "Geser · Kembalikan Asli"
                        } else {
                            "Sedang Memakai Skin Asli"
                        },
                        releaseHint = "Lepas untuk restore asli",
                        onClick = {
                            onDismiss()
                            onConfirmRestoreHero()
                        },
                        enabled = !busy && wardrobe.hasInstalled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    val slotToUse = selectedSlot?.takeIf { it.supported }
                    val selectedDisplay = MlbbCatalogMeta.displaySkinName(selectedScript)
                    val ctaLabel = when {
                        isBlocked -> "Skin Diblokir (Tidak Aman)"
                        selectedScript.installed -> "Geser · Pasang Ulang"
                        activeOnHero != null -> "Geser · Ganti ke $selectedDisplay"
                        else -> "Geser · Pasang $selectedDisplay"
                    }
                    ShuraChevronPillButton(
                        text = ctaLabel,
                        releaseHint = "Lepas untuk memasang skin",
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
                    .background(Color(0xF50B0B12))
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
                        backgroundColor = Color.White,
                        contentColor = ShuraColors.PitchBlack,
                        leadingIcon = { MlbbRoleIcon(role = role, size = 14.dp, tint = ShuraColors.PitchBlack) },
                    )
                    Surface(
                        onClick = { showFullPreview = false },
                        shape = CircleShape,
                        color = Color.White,
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            CloseIcon(color = ShuraColors.PitchBlack, size = 18.dp)
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xF00B0B12)),
                            ),
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = wardrobe.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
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
                        color = ShuraColors.LavenderLight,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
        )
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
        shape = RoundedCornerShape(18.dp),
        color = if (selected) ShuraColors.LavenderSoft else ShuraColors.SurfaceCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ShuraColors.LavenderDeep else ShuraColors.BorderSubtle,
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(ShuraColors.SurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                RestoreIcon(color = ShuraColors.PitchBlack, size = 19.dp)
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
            RadioCheckDot(selected = selected, accent = ShuraColors.PitchBlack)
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
        shape = RoundedCornerShape(18.dp),
        color = if (selected) ShuraColors.LavenderSoft else ShuraColors.SurfaceCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = when {
                selected -> ShuraColors.LavenderDeep
                script.installed -> ShuraColors.Success.copy(alpha = 0.55f)
                else -> ShuraColors.BorderSubtle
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(ShuraColors.LavenderSoft),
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
                    MlbbRoleIcon(role = role, size = 20.dp, tint = ShuraColors.LavenderDeep)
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            RadioCheckDot(selected = selected, accent = ShuraColors.PitchBlack)
        }
    }
}

@Composable
private fun RadioCheckDot(
    selected: Boolean,
    accent: Color,
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) accent else Color.Transparent)
            .border(
                width = 1.6.dp,
                color = if (selected) accent else Color(0xFFC7CAD6),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            CheckIcon(color = Color.White, size = 12.dp)
        }
    }
}
