package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import com.dreverrse.shurascript.ui.bridge.SkinVariantOption
import com.dreverrse.shurascript.ui.bridge.SkinWardrobeStore
import com.dreverrse.shurascript.ui.bridge.TargetSkinGroup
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
 * Face-focused alignment so MLBB hero portraits always frame the character's face crisply.
 */
private val FaceFocusAlignment = BiasAlignment(0f, -0.58f)

/**
 * Clean lavender-framed hero card for the 2-column Hero grid,
 * featuring face-focused HD artwork, frosted glass pill, and white circular arrow CTA.
 */
@Composable
fun HeroGridCard(
    wardrobe: HeroWardrobe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val role = wardrobe.role
    val ctx = LocalContext.current
    val groups = remember(wardrobe.heroKey, wardrobe.scripts) {
        SkinWardrobeStore.groupTargetSkins(wardrobe)
    }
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
            .height(236.dp)
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = ShuraColors.LavenderDeep.copy(alpha = 0.16f),
                spotColor = ShuraColors.LavenderDeep.copy(alpha = 0.22f),
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(ShuraColors.LavenderLight, ShuraColors.LavenderMid),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.45f), cardShape)
            .clickable(onClick = onClick),
    ) {
        if (artwork != null) {
            Image(
                bitmap = artwork,
                contentDescription = wardrobe.displayName,
                contentScale = ContentScale.Crop,
                alignment = FaceFocusAlignment,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ShuraColors.LavenderLight.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color(0x6E181236),
                                Color(0xD8120D28),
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
                        borderColor = Color(0x70FFFFFF),
                    ) {
                        Text(
                            text = "${groups.size} skin",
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
                    val activeDedicated = active?.let { MlbbCatalogMeta.parseDedicatedReplace(it) }
                    Text(
                        text = when {
                            active != null && activeDedicated != null ->
                                "${activeDedicated.first} → ${activeDedicated.second}"
                            active != null ->
                                "${SkinWardrobeStore.slotDisplayLabel(wardrobe.activeSlotId)} → ${MlbbCatalogMeta.displaySkinName(active)}"
                            heroSubtitle.isNotBlank() -> heroSubtitle
                            else -> groups.firstOrNull()?.targetName ?: MlbbCatalogMeta.displaySkinName(wardrobe.showcaseScript)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active != null) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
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
 * Per-hero skin replacement sheet aligned with real-time MLBB skins:
 * - Groups per-source archives cleanly by Target Skin so the user picks their exact MLBB source skin.
 * - For default-look archives, shows ONLY real slots the hero actually owns in MLBB (`supported == true`).
 * - Includes face-framed HD banner + pinch-to-zoom full-screen 4K preview + real slide-to-install pill.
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
    val targetGroups = remember(wardrobe.heroKey, wardrobe.scripts) {
        SkinWardrobeStore.groupTargetSkins(wardrobe)
    }

    // null means "Skin Asli" (Restore hero to default)
    var selectedGroupKey by remember(wardrobe.heroKey, initialScriptId) {
        val initialScript = initialScriptId?.let { id -> wardrobe.scripts.firstOrNull { it.id == id } }
            ?: wardrobe.activeScript
            ?: wardrobe.showcaseScript
        val foundGroup = targetGroups.firstOrNull { g -> g.variants.any { it.script.id == initialScript.id } }
            ?: targetGroups.firstOrNull()
        mutableStateOf<String?>(foundGroup?.key)
    }

    val selectedGroup = targetGroups.firstOrNull { it.key == selectedGroupKey }

    // Track which variant inside the selected TargetSkinGroup is active
    var selectedVariantId by remember(wardrobe.heroKey, selectedGroupKey, initialScriptId) {
        val group = targetGroups.firstOrNull { it.key == selectedGroupKey }
        val initPick = group?.variants?.firstOrNull { it.script.id == initialScriptId }?.script?.id
            ?: group?.variants?.firstOrNull { it.script.installed }?.script?.id
            ?: group?.variants?.firstOrNull()?.script?.id
        mutableStateOf(initPick)
    }

    val selectedVariant: SkinVariantOption? = selectedGroup?.variants?.firstOrNull { it.script.id == selectedVariantId }
        ?: selectedGroup?.variants?.firstOrNull()
    val selectedScript: SkinScript? = selectedVariant?.script

    // True when this group consists of dedicated per-source-skin Whale archives (already mapped to a real MLBB skin)
    val dedicatedVariants = remember(selectedGroup) {
        selectedGroup?.variants?.filter { it.dedicatedSourceLabel != null }.orEmpty()
    }
    val usesDedicatedSourcePicker = selectedVariant?.dedicatedSourceLabel != null || dedicatedVariants.size > 1

    // Supported real-time MLBB remap slots (only used for standard default-look archives)
    var realSlots by remember(wardrobe.heroKey) { mutableStateOf<List<HeroReplaceSlot>>(emptyList()) }
    var selectedRemapSlot by remember(wardrobe.heroKey) { mutableStateOf<HeroReplaceSlot?>(null) }

    val previewScript = selectedScript ?: wardrobe.showcaseScript
    val ctx = LocalContext.current
    val previewArtwork = rememberSkinArtwork(
        scriptId = previewScript.id,
        hero = wardrobe.rawHero,
        preferHeroPortrait = selectedScript == null,
        highRes = true,
    )
    val officialSkinTitle = remember(selectedScript?.id) {
        selectedScript?.let { HeroArtLoader.officialSkinName(ctx, it.id) }.orEmpty()
    }
    val heroTitle = remember(wardrobe.rawHero) { HeroArtLoader.heroTitle(ctx, wardrobe.rawHero) }
    var showFullPreview by remember { mutableStateOf(false) }
    val role = wardrobe.role

    var safetyReport by remember(selectedScript?.id) { mutableStateOf<ScriptSafety.Report?>(null) }

    LaunchedEffect(wardrobe.heroKey, selectedScript?.hero) {
        val loaded = withContext(Dispatchers.IO) {
            SkinWardrobeStore.supportedSlotsFor(api, wardrobe, selectedScript)
        }
        realSlots = loaded
        val currentId = selectedRemapSlot?.id ?: wardrobe.activeSlotId
        selectedRemapSlot = loaded.firstOrNull { it.id.equals(currentId, ignoreCase = true) }
            ?: loaded.firstOrNull()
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .haze(state = sheetHaze)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 148.dp),
            ) {
                // Top face-focused HD showcase banner + overlapping floating black stats pill
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(262.dp)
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
                                alignment = FaceFocusAlignment,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                ShuraColors.LavenderLight.copy(alpha = 0.10f),
                                                Color.Transparent,
                                                Color(0x52120D28),
                                            ),
                                        ),
                                    ),
                            )
                        }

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

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    onClick = { showFullPreview = true },
                                    shape = CircleShape,
                                    color = ShuraColors.PitchBlack.copy(alpha = 0.85f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ExpandPreviewIcon(color = Color.White, size = 15.dp)
                                        Text(
                                            text = "Preview HD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating Pitch-Black 3-column Stats Pill
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp)
                            .padding(top = 226.dp)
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
                                value = "${targetGroups.size}",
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

                // Crisp light content section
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
                            officialSkinTitle.isNotBlank() && selectedGroup != null ->
                                "${selectedGroup.targetName} · $officialSkinTitle"
                            heroTitle.isNotBlank() -> heroTitle
                            else -> "Pilih skin asal MLBB lalu geser tombol bawah untuk memasang."
                        }
                        Text(
                            text = subTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShuraColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        val fromLabel = when {
                            selectedScript == null ->
                                wardrobe.activeScript?.let { MlbbCatalogMeta.displaySkinName(it) } ?: "Skin Asli"
                            selectedVariant?.dedicatedSourceLabel != null ->
                                selectedVariant.dedicatedSourceLabel
                            else -> selectedRemapSlot?.label ?: "Basic (Default)"
                        }
                        val toLabel = selectedGroup?.targetName ?: "Skin Asli"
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
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                            )
                        }
                    }

                    safetyReport?.let { report ->
                        SafetyVerdictRow(report = report)
                    }

                    // Real-time MLBB Skin Asal selector:
                    // - If the chosen skin has dedicated per-source archives, show those exact real MLBB skins.
                    // - Otherwise show ONLY the real `supported == true` MLBB slots this hero actually owns.
                    if (selectedScript != null) {
                        if (usesDedicatedSourcePicker && selectedGroup != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ShuraSectionTitle(
                                    title = "Skin Asal MLBB",
                                    trailing = "${selectedGroup.variants.size} opsi",
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(selectedGroup.variants, key = { it.script.id }) { variant ->
                                        val isChosen = variant.script.id == selectedScript.id
                                        val label = variant.dedicatedSourceLabel ?: "Default"
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (isChosen) ShuraColors.PitchBlack else ShuraColors.SurfaceElevated,
                                                )
                                                .clickable { selectedVariantId = variant.script.id }
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            if (variant.script.installed) {
                                                CheckIcon(
                                                    color = if (isChosen) Color(0xFF6EE7B7) else ShuraColors.Success,
                                                    size = 12.dp,
                                                )
                                            }
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isChosen) Color.White else ShuraColors.TextPrimary,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Pilih skin ${wardrobe.displayName} yang kamu pakai di MLBB sekarang.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShuraColors.TextSecondary,
                                )
                            }
                        } else if (realSlots.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ShuraSectionTitle(
                                    title = "Skin Asal MLBB",
                                    trailing = "${realSlots.size} skin tersedia",
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(realSlots, key = { it.id }) { slot ->
                                        val isChosen = selectedRemapSlot?.id == slot.id
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (isChosen) ShuraColors.PitchBlack else ShuraColors.SurfaceElevated,
                                                )
                                                .clickable { selectedRemapSlot = slot }
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = slot.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isChosen) Color.White else ShuraColors.TextPrimary,
                                            )
                                        }
                                    }
                                }
                                val chosen = selectedRemapSlot
                                if (chosen != null && chosen.skinCode.isNotBlank()) {
                                    Text(
                                        text = "Mengganti tampilan ${chosen.label} milik ${wardrobe.displayName} · model & efek skill",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShuraColors.TextSecondary,
                                    )
                                }
                            }
                        }
                    }

                    // Skin options list (cleanly grouped by target skin)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShuraSectionTitle(
                            title = "Pilih Skin ${wardrobe.displayName}",
                            trailing = "${targetGroups.size} skin",
                        )

                        BasicSkinOptionRow(
                            heroName = wardrobe.displayName,
                            selected = selectedGroup == null,
                            currentlyDefault = !wardrobe.hasInstalled,
                            onClick = { selectedGroupKey = null },
                        )

                        targetGroups.forEach { group ->
                            HeroSkinGroupRow(
                                group = group,
                                role = role,
                                selected = selectedGroupKey == group.key,
                                onClick = {
                                    selectedGroupKey = group.key
                                    selectedVariantId = group.variants.firstOrNull { it.script.installed }?.script?.id
                                        ?: group.variants.firstOrNull()?.script?.id
                                },
                            )
                        }
                    }
                }
            }

            // Floating bottom blurred fade + interactive slide-to-install pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .hazeChild(
                        state = sheetHaze,
                        style = HazeStyle(
                            backgroundColor = ShuraColors.SurfaceSheet,
                            tint = HazeTint(ShuraColors.SurfaceSheet.copy(alpha = 0.72f)),
                            blurRadius = 22.dp,
                            noiseFactor = 0.04f,
                            fallbackTint = HazeTint(ShuraColors.SurfaceSheet.copy(alpha = 0.94f)),
                        ),
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ShuraColors.SurfaceSheet.copy(alpha = 0.0f),
                                ShuraColors.SurfaceSheet.copy(alpha = 0.86f),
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
                        text = "${activeOnHero?.let { MlbbCatalogMeta.displaySkinName(it) }} otomatis dikembalikan dulu sebelum memasang skin baru.",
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
                    // Dedicated per-source archives already carry target-slot files internally,
                    // so deploy them directly on "basic" (no double-remapping).
                    val effectiveSlot = if (selectedVariant?.dedicatedSourceLabel != null) {
                        HeroReplaceSlot(id = "basic", label = selectedVariant.dedicatedSourceLabel, supported = true)
                    } else {
                        selectedRemapSlot?.takeIf { it.supported }
                    }
                    val selectedDisplay = selectedGroup?.targetName ?: MlbbCatalogMeta.displaySkinName(selectedScript)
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
                            if (effectiveSlot != null) {
                                onDismiss()
                                onConfirmReplace(effectiveSlot, selectedScript)
                            }
                        },
                        enabled = !busy && !isBlocked && effectiveSlot != null,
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
        FullScreenHdPreviewDialog(
            bitmap = previewArtwork,
            role = role,
            heroName = wardrobe.displayName,
            skinLine = buildString {
                if (selectedGroup != null) {
                    append(selectedGroup.targetName)
                    if (officialSkinTitle.isNotBlank()) append(" · $officialSkinTitle")
                } else {
                    append("Skin Asli")
                    if (heroTitle.isNotBlank()) append(" · $heroTitle")
                }
            },
            onDismiss = { showFullPreview = false },
        )
    }
}

/**
 * Razor-sharp full-screen HD/4K preview with pinch-to-zoom, pan, and double-tap zoom.
 */
@Composable
private fun FullScreenHdPreviewDialog(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    role: MlbbRole,
    heroName: String,
    skinLine: String,
    onDismiss: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFA090910))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (scale > 1.2f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.4f
                            }
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 3.8f)
                        scale = nextScale
                        offset = if (nextScale <= 1.02f) {
                            Offset.Zero
                        } else {
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-600f * nextScale, 600f * nextScale),
                                y = (offset.y + pan.y).coerceIn(-600f * nextScale, 600f * nextScale),
                            )
                        }
                    }
                },
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = "$heroName HD Preview",
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShuraBadge(
                        text = role.label,
                        backgroundColor = Color.White,
                        contentColor = ShuraColors.PitchBlack,
                        leadingIcon = { MlbbRoleIcon(role = role, size = 14.dp, tint = ShuraColors.PitchBlack) },
                    )
                    ShuraBadge(
                        text = if (scale > 1.05f) "${"%.1f".format(scale)}x" else "HD · Zoom",
                        backgroundColor = Color(0x99201B3A),
                        contentColor = Color.White,
                        borderColor = Color(0x66FFFFFF),
                    )
                }

                Surface(
                    onClick = onDismiss,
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
                            colors = listOf(Color.Transparent, Color(0xE8090910)),
                        ),
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = heroName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    text = skinLine,
                    style = MaterialTheme.typography.titleSmall,
                    color = ShuraColors.LavenderLight,
                )
                Text(
                    text = "Cubit atau ketuk dua kali untuk memperbesar detail",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.58f),
                )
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
                    .size(width = 64.dp, height = 48.dp)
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
private fun HeroSkinGroupRow(
    group: TargetSkinGroup,
    role: MlbbRole,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val script = group.representative
    val artwork = rememberSkinArtwork(script.id, script.hero)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) ShuraColors.LavenderSoft else ShuraColors.SurfaceCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = when {
                selected -> ShuraColors.LavenderDeep
                group.isInstalled -> ShuraColors.Success.copy(alpha = 0.55f)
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
                    .size(width = 68.dp, height = 50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ShuraColors.LavenderSoft),
                contentAlignment = Alignment.Center,
            ) {
                if (artwork != null) {
                    Image(
                        bitmap = artwork,
                        contentDescription = group.targetName,
                        contentScale = ContentScale.Crop,
                        alignment = FaceFocusAlignment,
                        filterQuality = FilterQuality.High,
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
                        text = group.targetName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ShuraColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (group.isInstalled) {
                        ShuraBadge(
                            text = "Aktif",
                            backgroundColor = ShuraColors.SuccessBg,
                            contentColor = ShuraColors.Success,
                        )
                    }
                }
                Text(
                    text = buildString {
                        if (group.hasMultipleSources) {
                            append("${group.variants.size} pilihan skin asal")
                        } else {
                            val singleSrc = group.variants.firstOrNull()?.dedicatedSourceLabel
                            if (singleSrc != null) append("Ganti dari $singleSrc")
                            else append(role.label)
                        }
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
