package com.dreverrse.shurascript.ui.screens

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.Shura
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.HeroWardrobe
import com.dreverrse.shurascript.ui.bridge.HermesSkinBridge
import com.dreverrse.shurascript.ui.components.ArchiveBookIcon
import com.dreverrse.shurascript.ui.components.CelestiaStarIcon
import com.dreverrse.shurascript.ui.components.CelestialProgressBanner
import com.dreverrse.shurascript.ui.components.CelestialSkyBackground
import com.dreverrse.shurascript.ui.components.CheckSealIcon
import com.dreverrse.shurascript.ui.components.CloseCrossIcon
import com.dreverrse.shurascript.ui.components.CompassWishIcon
import com.dreverrse.shurascript.ui.components.ElementFilterStrip
import com.dreverrse.shurascript.ui.components.ElementVisionIcon
import com.dreverrse.shurascript.ui.components.EquippedShieldIcon
import com.dreverrse.shurascript.ui.components.FeaturedWishBannerCarousel
import com.dreverrse.shurascript.ui.components.FolderTreeIcon
import com.dreverrse.shurascript.ui.components.GenshinGoldButton
import com.dreverrse.shurascript.ui.components.GenshinOutlineButton
import com.dreverrse.shurascript.ui.components.GenshinScriptCard
import com.dreverrse.shurascript.ui.components.HeroWardrobeGridCard
import com.dreverrse.shurascript.ui.components.HeroWardrobeSheet
import com.dreverrse.shurascript.ui.components.PrimogemIcon
import com.dreverrse.shurascript.ui.components.RestoreCycleIcon
import com.dreverrse.shurascript.ui.components.ScriptDetailSheet
import com.dreverrse.shurascript.ui.components.SearchLensIcon
import com.dreverrse.shurascript.ui.components.ShizukuResonanceBanner
import com.dreverrse.shurascript.ui.components.ShrineAltarIcon
import com.dreverrse.shurascript.ui.components.SparkleBurstIcon
import com.dreverrse.shurascript.ui.components.StatusPill
import com.dreverrse.shurascript.ui.components.TeyvatCard
import com.dreverrse.shurascript.ui.components.TeyvatSectionHeader
import com.dreverrse.shurascript.ui.components.TrashClearIcon
import com.dreverrse.shurascript.ui.components.ZipArchiveIcon
import com.dreverrse.shurascript.ui.components.formatBytes
import com.dreverrse.shurascript.ui.theme.ElementalResolver
import com.dreverrse.shurascript.ui.theme.GenshinElement
import com.dreverrse.shurascript.ui.theme.ShuraGenshinTheme
import com.dreverrse.shurascript.ui.theme.TeyvatColors
import com.dreverrse.shurascript.ui.theme.WishRarity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class TeyvatTab(val label: String) {
    HERO("Hero"),
    KATALOG("Katalog"),
    TERPASANG("Terpasang"),
    ALTAR("Altar"),
}

private enum class CatalogRarityFilter(val label: String) {
    ALL("Semua"),
    FIVE_STAR("5★"),
    FOUR_STAR("4★"),
    INSTALLED("Aktif"),
}

private data class LibrarySnapshot(
    val shelf: List<SkinScript>,
    val catalog: List<SkinScript>,
    val heroes: List<Pair<String, Int>>,
    val summary: String,
    val storageBytes: Long,
    val apkBytes: Long,
)

private data class WardrobeSelection(
    val heroKey: String,
    val initialScriptId: String? = null,
)

private fun scriptLabel(s: SkinScript): String =
    if (s.hero.isBlank()) s.name else "${s.hero} · ${s.name}"

private fun resolveDisplayName(ctx: Context, uri: Uri): String? = runCatching {
    ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
}.getOrNull()

@Composable
fun ShuraGenshinApp() {
    val ctx = LocalContext.current
    val api = remember { Shura.get(ctx) }
    val shizuku by ShizukuBridge.state.collectAsState()
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(TeyvatTab.HERO) }
    var shelf by remember { mutableStateOf(emptyList<SkinScript>()) }
    var catalog by remember { mutableStateOf(emptyList<SkinScript>()) }
    var heroes by remember { mutableStateOf(emptyList<Pair<String, Int>>()) }
    var summary by remember { mutableStateOf("Memuat katalog Teyvat…") }
    var storageUsed by remember { mutableLongStateOf(0L) }
    var apkSize by remember { mutableLongStateOf(0L) }
    var initialLoaded by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedElement by remember { mutableStateOf<GenshinElement?>(null) }
    var selectedHero by remember { mutableStateOf("") }
    var rarityFilter by remember { mutableStateOf(CatalogRarityFilter.ALL) }

    var busy by remember { mutableStateOf(false) }
    var liveStatus by remember { mutableStateOf("") }
    val logs = remember { mutableStateListOf<String>() }

    // Neat Hero Wardrobe sheet selection (no immediate execution until user confirms inside sheet!)
    var activeWardrobeSelection by remember { mutableStateOf<WardrobeSelection?>(null) }
    // Fallback detail sheet for custom imports without a hero name
    var detailScript by remember { mutableStateOf<SkinScript?>(null) }
    var confirmResetGame by remember { mutableStateOf(false) }
    var confirmClearCache by remember { mutableStateOf(false) }
    var pendingDeleteScript by remember { mutableStateOf<SkinScript?>(null) }

    fun pushLog(msg: String) {
        mainHandler.post {
            liveStatus = msg
            logs.add(0, msg)
            while (logs.size > 120) {
                logs.removeAt(logs.size - 1)
            }
        }
    }

    fun toast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun refreshLibrary() {
        scope.launch {
            val snap = withContext(Dispatchers.IO) {
                LibrarySnapshot(
                    shelf = api.shelf(),
                    catalog = api.catalog(),
                    heroes = api.heroes(),
                    summary = api.summary(),
                    storageBytes = api.storageUsed(),
                    apkBytes = api.apkSize(),
                )
            }
            shelf = snap.shelf
            catalog = snap.catalog
            heroes = snap.heroes
            summary = snap.summary
            storageUsed = snap.storageBytes
            apkSize = snap.apkBytes
            initialLoaded = true
        }
    }

    LaunchedEffect(Unit) {
        api.refreshShizuku()
        refreshLibrary()
    }

    fun runAction(label: String, block: () -> Boolean) {
        if (busy) return
        scope.launch {
            busy = true
            pushLog("$label…")
            val ok = withContext(Dispatchers.IO) {
                runCatching { block() }.getOrElse {
                    pushLog("Gagal: ${it.message ?: "kesalahan tidak diketahui"}")
                    false
                }
            }
            if (ok) {
                pushLog("$label selesai")
                toast("$label berhasil!")
            } else {
                toast("$label belum selesai — cek log di tab Altar")
            }
            refreshLibrary()
            busy = false
        }
    }

    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                pushLog("Mengimpor arsip ZIP…")
                val name = resolveDisplayName(ctx, uri) ?: uri.lastPathSegment ?: "script.zip"
                val result = withContext(Dispatchers.IO) { api.importZip(uri, name) }
                result
                    .onSuccess {
                        pushLog("Import ZIP berhasil: ${it.name} (${it.fileCount} file)")
                        toast("Berhasil import ${it.name}")
                    }
                    .onFailure {
                        pushLog("Import ZIP gagal: ${it.message}")
                        toast("Import ZIP gagal: ${it.message}")
                    }
                refreshLibrary()
                busy = false
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                pushLog("Mengimpor folder script…")
                val result = withContext(Dispatchers.IO) { api.importFolder(uri) }
                result
                    .onSuccess {
                        pushLog("Import folder berhasil: ${it.name} (${it.fileCount} file)")
                        toast("Berhasil import ${it.name}")
                    }
                    .onFailure {
                        pushLog("Import folder gagal: ${it.message}")
                        toast("Import folder gagal: ${it.message}")
                    }
                refreshLibrary()
                busy = false
            }
        }
    }

    val wardrobes = remember(catalog, heroes, shelf) {
        HermesSkinBridge.buildWardrobes(catalog = catalog, heroOrder = heroes, shelf = shelf)
    }
    val wardrobeByHeroKey = remember(wardrobes) {
        wardrobes.associateBy { it.hero.lowercase() }
    }
    val activeHeroWardrobes = remember(wardrobes) { wardrobes.filter { it.hasInstalled } }
    val installedScripts = remember(catalog) { catalog.filter { it.installed } }
    val customScripts = remember(catalog) { catalog.filter { !it.builtin } }

    fun openScriptInWardrobe(script: SkinScript) {
        val key = script.hero.trim().lowercase()
        if (key.isNotEmpty() && wardrobeByHeroKey.containsKey(key)) {
            activeWardrobeSelection = WardrobeSelection(heroKey = key, initialScriptId = script.id)
        } else {
            detailScript = script
        }
    }

    ShuraGenshinTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            CelestialSkyBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.height(10.dp))
                TeyvatTopBar(
                    summary = summary,
                    installedCount = installedScripts.size,
                    onInstalledClick = { activeTab = TeyvatTab.TERPASANG },
                )

                Spacer(Modifier.height(10.dp))

                CelestialProgressBanner(
                    visible = busy,
                    latestMessage = liveStatus,
                )

                if (activeTab != TeyvatTab.ALTAR) {
                    ShizukuResonanceBanner(
                        state = shizuku,
                        api = api,
                        onLog = ::pushLog,
                        compact = true,
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                    ) { tab ->
                        when (tab) {
                            TeyvatTab.HERO -> HeroWardrobeTabScreen(
                                wardrobes = wardrobes,
                                shelf = shelf,
                                loaded = initialLoaded,
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                selectedElement = selectedElement,
                                onElementChange = { selectedElement = it },
                                busy = busy,
                                onOpenWardrobe = { w ->
                                    activeWardrobeSelection = WardrobeSelection(heroKey = w.hero.lowercase())
                                },
                                onSelectFeatured = { s -> openScriptInWardrobe(s) },
                            )

                            TeyvatTab.KATALOG -> KatalogTabScreen(
                                catalog = catalog,
                                heroes = heroes,
                                loaded = initialLoaded,
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                selectedHero = selectedHero,
                                onHeroChange = { selectedHero = it },
                                rarityFilter = rarityFilter,
                                onRarityChange = { rarityFilter = it },
                                busy = busy,
                                onPickReplace = { s -> openScriptInWardrobe(s) },
                                onRestore = { s -> runAction("Restore ${scriptLabel(s)}") { api.restore(s, ::pushLog) } },
                                onSelectDetail = { s -> openScriptInWardrobe(s) },
                            )

                            TeyvatTab.TERPASANG -> TerpasangTabScreen(
                                activeWardrobes = activeHeroWardrobes,
                                installed = installedScripts,
                                customImports = customScripts,
                                busy = busy,
                                onOpenWardrobe = { w ->
                                    activeWardrobeSelection = WardrobeSelection(heroKey = w.hero.lowercase())
                                },
                                onRestoreHero = { w ->
                                    runAction("Kembalikan ${w.hero} ke Basic") {
                                        HermesSkinBridge.restoreHero(api, w, ::pushLog)
                                    }
                                },
                                onPickScript = { s -> openScriptInWardrobe(s) },
                                onRestoreScript = { s -> runAction("Restore ${scriptLabel(s)}") { api.restore(s, ::pushLog) } },
                                onImportZip = {
                                    zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                },
                                onImportFolder = { folderPicker.launch(null) },
                                onRequestResetGame = { confirmResetGame = true },
                                onBrowseHeroes = { activeTab = TeyvatTab.HERO },
                            )

                            TeyvatTab.ALTAR -> AltarTabScreen(
                                shizuku = shizuku,
                                api = api,
                                storageUsed = storageUsed,
                                apkSize = apkSize,
                                installedCount = installedScripts.size,
                                totalScripts = catalog.size,
                                heroCount = wardrobes.size,
                                busy = busy,
                                logs = logs,
                                onLog = ::pushLog,
                                onImportZip = {
                                    zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                },
                                onImportFolder = { folderPicker.launch(null) },
                                onRequestClearCache = { confirmClearCache = true },
                                onRequestResetGame = { confirmResetGame = true },
                                onClearLogs = { logs.clear() },
                            )
                        }
                    }
                }
            }

            // Floating Snackbar above dock
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 16.dp, end = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF233058),
                    contentColor = TeyvatColors.ParchmentIvory,
                    shape = RoundedCornerShape(14.dp),
                )
            }

            // Floating Teyvat Bottom Dock
            TeyvatFloatingDock(
                activeTab = activeTab,
                installedCount = installedScripts.size,
                onSelectTab = { activeTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }

        // Per-Hero Replace Wardrobe Sheet (explicit confirmation — never runs on accidental tap!)
        activeWardrobeSelection?.let { sel ->
            val freshWardrobe = wardrobeByHeroKey[sel.heroKey]
            if (freshWardrobe != null) {
                HeroWardrobeSheet(
                    wardrobe = freshWardrobe,
                    initialScriptId = sel.initialScriptId,
                    busy = busy,
                    onDismiss = { activeWardrobeSelection = null },
                    onConfirmReplace = { slot, target ->
                        runAction("Replace ${freshWardrobe.hero} → ${target.name}") {
                            HermesSkinBridge.replaceHeroSkin(
                                api = api,
                                wardrobe = freshWardrobe,
                                sourceSlot = slot,
                                target = target,
                                onLog = ::pushLog,
                            )
                        }
                    },
                    onConfirmRestoreHero = {
                        runAction("Kembalikan ${freshWardrobe.hero} ke Basic") {
                            HermesSkinBridge.restoreHero(api, freshWardrobe, ::pushLog)
                        }
                    },
                    onRequestDeleteScript = { target ->
                        pendingDeleteScript = target
                    },
                )
            } else {
                activeWardrobeSelection = null
            }
        }

        // Fallback Script Detail Sheet for custom imports without a hero field
        detailScript?.let { script ->
            val fresh = catalog.firstOrNull { it.id == script.id }
                ?: shelf.firstOrNull { it.id == script.id }
                ?: script
            ScriptDetailSheet(
                script = fresh,
                busy = busy,
                onDismiss = { detailScript = null },
                onInstall = { runAction("Install ${scriptLabel(fresh)}") { api.install(fresh, ::pushLog) } },
                onRestore = { runAction("Restore ${scriptLabel(fresh)}") { api.restore(fresh, ::pushLog) } },
                onRequestDelete = { pendingDeleteScript = fresh },
            )
        }

        // Reset Game confirmation dialog
        if (confirmResetGame) {
            TeyvatConfirmDialog(
                title = "Reset Semua Skin Game?",
                body = "Semua skin yang sedang terpasang akan di-restore kembali ke file asli Mobile Legends. Kamu perlu restart MLBB setelah selesai.",
                confirmLabel = "Reset Game",
                confirmAccent = TeyvatColors.StatusDanger,
                onDismiss = { confirmResetGame = false },
                onConfirm = {
                    confirmResetGame = false
                    runAction("Reset game") { api.resetAll(::pushLog) }
                },
            )
        }

        // Clear Cache confirmation dialog
        if (confirmClearCache) {
            TeyvatConfirmDialog(
                title = "Bersihkan Cache Unduhan?",
                body = "Segmen arsip yang tersimpan di penyimpanan lokal (${formatBytes(storageUsed)}) akan dihapus untuk menghemat ruang. Script yang sudah terpasang tetap aman.",
                confirmLabel = "Bersihkan",
                confirmAccent = TeyvatColors.GoldRadiant,
                onDismiss = { confirmClearCache = false },
                onConfirm = {
                    confirmClearCache = false
                    scope.launch {
                        busy = true
                        pushLog("Membersihkan cache unduhan…")
                        withContext(Dispatchers.IO) { api.clearCache() }
                        pushLog("Cache berhasil dibersihkan")
                        toast("Cache unduhan dibersihkan")
                        refreshLibrary()
                        busy = false
                    }
                },
            )
        }

        // Delete script data confirmation dialog
        pendingDeleteScript?.let { target ->
            TeyvatConfirmDialog(
                title = "Hapus Data Script?",
                body = "Menghapus berkas lokal dan backup untuk ${scriptLabel(target)}. Script katalog tetap bisa diunduh ulang kapan saja.",
                confirmLabel = "Hapus",
                confirmAccent = TeyvatColors.StatusDanger,
                onDismiss = { pendingDeleteScript = null },
                onConfirm = {
                    pendingDeleteScript = null
                    scope.launch {
                        busy = true
                        withContext(Dispatchers.IO) { api.delete(target.id) }
                        pushLog("Data lokal ${target.name} dihapus")
                        toast("Data ${target.name} dihapus")
                        refreshLibrary()
                        busy = false
                    }
                },
            )
        }
    }
}

@Composable
private fun TeyvatTopBar(
    summary: String,
    installedCount: Int,
    onInstalledClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF283E78),
                            Color(0xFF472C75),
                            Color(0xFF7B4E24),
                        ),
                    ),
                )
                .border(1.4.dp, TeyvatColors.GoldRadiant.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            PrimogemIcon(size = 26.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Shura Script",
                    style = MaterialTheme.typography.titleLarge,
                    color = TeyvatColors.ParchmentIvory,
                )
                Spacer(Modifier.width(6.dp))
                CelestiaStarIcon(color = TeyvatColors.GoldRadiant, size = 12.dp)
            }
            Text(
                text = summary,
                style = MaterialTheme.typography.labelMedium,
                color = TeyvatColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            onClick = onInstalledClick,
            shape = RoundedCornerShape(999.dp),
            color = if (installedCount > 0) TeyvatColors.StatusSuccessContainer else TeyvatColors.SurfaceCardElevated,
            border = BorderStroke(
                1.dp,
                if (installedCount > 0) TeyvatColors.StatusSuccess.copy(alpha = 0.7f) else TeyvatColors.GoldHairline,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (installedCount > 0) {
                    CheckSealIcon(color = TeyvatColors.StatusSuccess, size = 13.dp)
                } else {
                    CelestiaStarIcon(color = TeyvatColors.GoldRadiant, size = 12.dp)
                }
                Text(
                    text = "$installedCount Aktif",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (installedCount > 0) TeyvatColors.StatusSuccess else TeyvatColors.GoldRadiant,
                )
            }
        }
    }
}

@Composable
private fun TeyvatSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = TeyvatColors.TextMuted,
            )
        },
        leadingIcon = {
            SearchLensIcon(color = TeyvatColors.GoldRadiant, size = 19.dp)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    CloseCrossIcon(color = TeyvatColors.TextSecondary, size = 16.dp)
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = TeyvatColors.SurfaceInput.copy(alpha = 0.92f),
            unfocusedContainerColor = TeyvatColors.SurfaceInput.copy(alpha = 0.80f),
            focusedBorderColor = TeyvatColors.GoldRadiant,
            unfocusedBorderColor = TeyvatColors.GoldHairline,
            focusedTextColor = TeyvatColors.TextPrimary,
            unfocusedTextColor = TeyvatColors.TextPrimary,
            cursorColor = TeyvatColors.GoldRadiant,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Tab 1: Neat 2-column Genshin Character Archive organized strictly by Hero.
 * Tap any Hero card to open their dedicated Replace Skin Wardrobe sheet.
 */
@Composable
private fun HeroWardrobeTabScreen(
    wardrobes: List<HeroWardrobe>,
    shelf: List<SkinScript>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedElement: GenshinElement?,
    onElementChange: (GenshinElement?) -> Unit,
    busy: Boolean,
    onOpenWardrobe: (HeroWardrobe) -> Unit,
    onSelectFeatured: (SkinScript) -> Unit,
) {
    val featured = remember(shelf) {
        shelf
            .sortedByDescending { ElementalResolver.rarityFor(it).stars }
            .take(8)
    }

    val filtered = remember(wardrobes, query, selectedElement) {
        wardrobes.filter { w ->
            val matchQuery = query.isBlank() ||
                w.hero.contains(query, ignoreCase = true) ||
                w.scripts.any { it.name.contains(query, ignoreCase = true) }
            val matchElem = selectedElement == null || w.element == selectedElement
            matchQuery && matchElem
        }
    }
    val pairedRows = remember(filtered) { filtered.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 104.dp),
    ) {
        item(key = "hero_search") {
            TeyvatSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Cari hero (Chou, Gusion…) atau skin (Kof, Legend)…",
            )
        }

        if (query.isBlank() && selectedElement == null && featured.isNotEmpty()) {
            item(key = "hero_wish_header") {
                TeyvatSectionHeader(
                    title = "Sorotan Wish Bintang 5",
                    trailing = "${featured.size} Hero",
                )
            }
            item(key = "hero_wish_carousel") {
                FeaturedWishBannerCarousel(
                    featured = featured,
                    busy = busy,
                    onInstall = onSelectFeatured,
                    onSelect = onSelectFeatured,
                )
            }
        }

        item(key = "hero_elements") {
            ElementFilterStrip(
                selectedElement = selectedElement,
                onSelect = onElementChange,
            )
        }

        item(key = "hero_grid_header") {
            TeyvatSectionHeader(
                title = selectedElement?.let { "Wardrobe Elemen ${it.label}" } ?: "Wardrobe per Hero",
                trailing = "${filtered.size} Hero",
            )
        }

        if (!loaded) {
            item(key = "hero_loading") {
                EmptyConstellationState(
                    title = "Menyusun Wardrobe Hero…",
                    subtitle = "Mengelompokkan 155 skin rapi sesuai masing-masing hero.",
                )
            }
        } else if (filtered.isEmpty()) {
            item(key = "hero_empty") {
                EmptyConstellationState(
                    title = "Hero Tidak Ditemukan",
                    subtitle = "Coba ubah kata pencarian atau pilih Semua Elemen.",
                )
            }
        } else {
            items(pairedRows, key = { row -> row.joinToString("_") { it.hero } }) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeroWardrobeGridCard(
                        wardrobe = row[0],
                        onClick = { onOpenWardrobe(row[0]) },
                        modifier = Modifier.weight(1f),
                    )
                    if (row.size > 1) {
                        HeroWardrobeGridCard(
                            wardrobe = row[1],
                            onClick = { onOpenWardrobe(row[1]) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KatalogTabScreen(
    catalog: List<SkinScript>,
    heroes: List<Pair<String, Int>>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedHero: String,
    onHeroChange: (String) -> Unit,
    rarityFilter: CatalogRarityFilter,
    onRarityChange: (CatalogRarityFilter) -> Unit,
    busy: Boolean,
    onPickReplace: (SkinScript) -> Unit,
    onRestore: (SkinScript) -> Unit,
    onSelectDetail: (SkinScript) -> Unit,
) {
    val filtered = remember(catalog, query, selectedHero, rarityFilter) {
        catalog.filter { s ->
            val matchHero = selectedHero.isBlank() || s.hero.equals(selectedHero, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                s.hero.contains(query, ignoreCase = true) ||
                s.name.contains(query, ignoreCase = true)
            val matchRarity = when (rarityFilter) {
                CatalogRarityFilter.ALL -> true
                CatalogRarityFilter.FIVE_STAR -> ElementalResolver.rarityFor(s) == WishRarity.FIVE_STAR
                CatalogRarityFilter.FOUR_STAR -> ElementalResolver.rarityFor(s) == WishRarity.FOUR_STAR
                CatalogRarityFilter.INSTALLED -> s.installed
            }
            matchHero && matchQuery && matchRarity
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 104.dp),
    ) {
        item(key = "katalog_search") {
            TeyvatSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Cari di seluruh ${catalog.size} script…",
            )
        }

        // Rarity & installed quick pills
        item(key = "katalog_rarity") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CatalogRarityFilter.entries.forEach { filter ->
                    val active = rarityFilter == filter
                    val accent = when (filter) {
                        CatalogRarityFilter.ALL -> TeyvatColors.GoldRadiant
                        CatalogRarityFilter.FIVE_STAR -> WishRarity.FIVE_STAR.startColor
                        CatalogRarityFilter.FOUR_STAR -> WishRarity.FOUR_STAR.endColor
                        CatalogRarityFilter.INSTALLED -> TeyvatColors.StatusSuccess
                    }
                    Surface(
                        onClick = { onRarityChange(filter) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) accent else TeyvatColors.SurfaceCardElevated,
                        border = BorderStroke(1.dp, if (active) Color.White.copy(alpha = 0.7f) else accent.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color(0xFF0A1020) else TeyvatColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Hero quick-filter ribbon from api.heroes()
        if (heroes.isNotEmpty()) {
            item(key = "katalog_heroes") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "hero_all") {
                        HeroFilterChip(
                            label = "Semua Hero",
                            count = catalog.size,
                            element = null,
                            selected = selectedHero.isBlank(),
                            onClick = { onHeroChange("") },
                        )
                    }
                    items(heroes, key = { it.first }) { (hero, count) ->
                        val elem = ElementalResolver.elementFor(hero)
                        HeroFilterChip(
                            label = hero,
                            count = count,
                            element = elem,
                            selected = selectedHero.equals(hero, ignoreCase = true),
                            onClick = {
                                onHeroChange(if (selectedHero.equals(hero, ignoreCase = true)) "" else hero)
                            },
                        )
                    }
                }
            }
        }

        item(key = "katalog_header") {
            TeyvatSectionHeader(
                title = if (selectedHero.isBlank()) "Arsip Katalog Lengkap" else "Skin $selectedHero",
                trailing = "${filtered.size} Script",
            )
        }

        if (!loaded) {
            item(key = "katalog_loading") {
                EmptyConstellationState(
                    title = "Membuka Arsip Katalog…",
                    subtitle = "Menyiapkan seluruh daftar skin hero.",
                )
            }
        } else if (filtered.isEmpty()) {
            item(key = "katalog_empty") {
                EmptyConstellationState(
                    title = "Script Tidak Ditemukan",
                    subtitle = "Coba hapus filter hero atau ganti kata kunci pencarian.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { script ->
                GenshinScriptCard(
                    script = script,
                    busy = busy,
                    onInstall = { onPickReplace(script) },
                    onRestore = { onRestore(script) },
                    onOpenDetail = { onSelectDetail(script) },
                )
            }
        }
    }
}

@Composable
private fun HeroFilterChip(
    label: String,
    count: Int,
    element: GenshinElement?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = element?.primary ?: TeyvatColors.GoldRadiant
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) accent else TeyvatColors.SurfaceCard.copy(alpha = 0.92f),
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.75f) else accent.copy(alpha = 0.42f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (element != null) {
            ElementVisionIcon(
                element = element,
                size = 13.dp,
                tint = if (selected) Color(0xFF0A1020) else element.glow,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color(0xFF0A1020) else TeyvatColors.TextPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color(0xFF1D243B) else TeyvatColors.TextMuted,
        )
    }
}

@Composable
private fun TerpasangTabScreen(
    activeWardrobes: List<HeroWardrobe>,
    installed: List<SkinScript>,
    customImports: List<SkinScript>,
    busy: Boolean,
    onOpenWardrobe: (HeroWardrobe) -> Unit,
    onRestoreHero: (HeroWardrobe) -> Unit,
    onPickScript: (SkinScript) -> Unit,
    onRestoreScript: (SkinScript) -> Unit,
    onImportZip: () -> Unit,
    onImportFolder: () -> Unit,
    onRequestResetGame: () -> Unit,
    onBrowseHeroes: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 104.dp),
    ) {
        // Quick Import deck
        item(key = "terpasang_actions") {
            TeyvatCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = TeyvatColors.NebulaCyan,
                containerBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF193256),
                        Color(0xFF231F4B),
                    ),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SparkleBurstIcon(color = TeyvatColors.GoldRadiant, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Import Script Eksternal",
                            style = MaterialTheme.typography.titleMedium,
                            color = TeyvatColors.ParchmentIvory,
                        )
                    }
                    Text(
                        text = "Masukkan arsip ZIP atau folder script milikmu sendiri (mendukung struktur Art/UI/Audio/Scenes).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TeyvatColors.TextSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GenshinGoldButton(
                            text = "Import ZIP",
                            onClick = onImportZip,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { ZipArchiveIcon(TeyvatColors.ParchmentDarkText, size = 16.dp) },
                        )
                        GenshinOutlineButton(
                            text = "Import Folder",
                            accentColor = TeyvatColors.NebulaCyan,
                            onClick = onImportFolder,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { FolderTreeIcon(TeyvatColors.NebulaCyan, size = 16.dp) },
                        )
                    }
                }
            }
        }

        item(key = "terpasang_installed_header") {
            TeyvatSectionHeader(
                title = "Replace Aktif per Hero",
                trailing = "${installed.size} Terpasang",
            )
        }

        if (installed.isEmpty()) {
            item(key = "terpasang_empty") {
                EmptyConstellationState(
                    title = "Belum Ada Skin Terpasang",
                    subtitle = "Buka tab Hero, pilih heromu (misal Chou), lalu pilih skin penggantinya dengan rapi.",
                    actionLabel = "Buka Wardrobe Hero",
                    onAction = onBrowseHeroes,
                )
            }
        } else {
            item(key = "terpasang_reset_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TeyvatColors.StatusDangerContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, TeyvatColors.StatusDanger.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ingin kembali ke skin bawaan?",
                                style = MaterialTheme.typography.titleSmall,
                                color = TeyvatColors.ParchmentIvory,
                            )
                            Text(
                                text = "Reset game akan me-restore semua ${installed.size} script aktif sekaligus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFCCD2),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        GenshinOutlineButton(
                            text = "Reset",
                            accentColor = TeyvatColors.StatusDanger,
                            onClick = onRequestResetGame,
                            enabled = !busy,
                            leadingIcon = { RestoreCycleIcon(TeyvatColors.StatusDanger, size = 15.dp) },
                        )
                    }
                }
            }

            items(activeWardrobes, key = { "active_w_${it.hero}" }) { wardrobe ->
                ActiveHeroReplacementCard(
                    wardrobe = wardrobe,
                    busy = busy,
                    onChangeSkin = { onOpenWardrobe(wardrobe) },
                    onRestoreHero = { onRestoreHero(wardrobe) },
                )
            }

            val standaloneInstalled = installed.filter { it.hero.isBlank() }
            items(standaloneInstalled, key = { "inst_${it.id}" }) { script ->
                GenshinScriptCard(
                    script = script,
                    busy = busy,
                    onInstall = { onPickScript(script) },
                    onRestore = { onRestoreScript(script) },
                    onOpenDetail = { onPickScript(script) },
                )
            }
        }

        if (customImports.isNotEmpty()) {
            item(key = "terpasang_custom_header") {
                Spacer(Modifier.height(4.dp))
                TeyvatSectionHeader(
                    title = "Koleksi Import Lokal",
                    trailing = "${customImports.size} Script",
                )
            }
            items(customImports, key = { "custom_${it.id}" }) { script ->
                GenshinScriptCard(
                    script = script,
                    busy = busy,
                    onInstall = { onPickScript(script) },
                    onRestore = { onRestoreScript(script) },
                    onOpenDetail = { onPickScript(script) },
                )
            }
        }
    }
}

@Composable
private fun ActiveHeroReplacementCard(
    wardrobe: HeroWardrobe,
    busy: Boolean,
    onChangeSkin: () -> Unit,
    onRestoreHero: () -> Unit,
) {
    val active = wardrobe.activeScript ?: return
    TeyvatCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = TeyvatColors.StatusSuccess,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(
                TeyvatColors.StatusSuccessContainer.copy(alpha = 0.72f),
                TeyvatColors.SurfaceCard.copy(alpha = 0.96f),
            ),
        ),
        onClick = onChangeSkin,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ElementVisionIcon(element = wardrobe.element, size = 22.dp, tint = wardrobe.element.glow)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wardrobe.hero,
                        style = MaterialTheme.typography.titleMedium,
                        color = TeyvatColors.ParchmentIvory,
                    )
                    Text(
                        text = "Basic  →  ${active.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TeyvatColors.StatusSuccess,
                    )
                }
                StatusPill(
                    text = "${wardrobe.skinCount} pilihan",
                    backgroundColor = Color(0xFF1A2648),
                    contentColor = TeyvatColors.GoldRadiant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GenshinGoldButton(
                    text = "Ganti Skin ${wardrobe.hero}",
                    onClick = onChangeSkin,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                )
                GenshinOutlineButton(
                    text = "Restore Basic",
                    accentColor = TeyvatColors.StatusWarning,
                    onClick = onRestoreHero,
                    enabled = !busy,
                    leadingIcon = { RestoreCycleIcon(TeyvatColors.StatusWarning, size = 15.dp) },
                )
            }
        }
    }
}

@Composable
private fun AltarTabScreen(
    shizuku: ShizukuBridge.State,
    api: ShuraApi,
    storageUsed: Long,
    apkSize: Long,
    installedCount: Int,
    totalScripts: Int,
    heroCount: Int,
    busy: Boolean,
    logs: List<String>,
    onLog: (String) -> Unit,
    onImportZip: () -> Unit,
    onImportFolder: () -> Unit,
    onRequestClearCache: () -> Unit,
    onRequestResetGame: () -> Unit,
    onClearLogs: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 104.dp),
    ) {
        item(key = "altar_shizuku_header") {
            TeyvatSectionHeader(title = "Altar Resonansi Shizuku")
        }
        item(key = "altar_shizuku_card") {
            ShizukuResonanceBanner(
                state = shizuku,
                api = api,
                onLog = onLog,
                compact = false,
            )
        }

        item(key = "altar_hermes_header") {
            TeyvatSectionHeader(
                title = "Koneksi Backend Hermes",
                trailing = HermesSkinBridge.CONTRACT_VERSION,
            )
        }
        item(key = "altar_hermes_card") {
            TeyvatCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = TeyvatColors.NebulaCyan,
                containerBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF162B4D), Color(0xFF1E2246)),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mode Replace per Hero",
                            style = MaterialTheme.typography.titleSmall,
                            color = TeyvatColors.ParchmentIvory,
                        )
                        StatusPill(
                            text = "Terhubung ShuraApi",
                            backgroundColor = TeyvatColors.StatusSuccessContainer,
                            contentColor = TeyvatColors.StatusSuccess,
                        )
                    }
                    Text(
                        text = "$heroCount wardrobe hero aktif · Auto-swap restore sebelum replace aktif · Slot Basic siap pakai. Kontrak perluasan slot (Elite/Special/Starlight) terdokumentasi di docs/FRONTEND_TO_BACKEND.md.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TeyvatColors.TextSecondary,
                    )
                }
            }
        }

        item(key = "altar_storage_header") {
            TeyvatSectionHeader(title = "Kristal Penyimpanan")
        }
        item(key = "altar_storage_card") {
            TeyvatCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = TeyvatColors.GoldRadiant,
                containerBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF222A4E),
                        Color(0xFF1A2240),
                    ),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AltarStatBox(
                            label = "Cache Script",
                            value = formatBytes(storageUsed),
                            accent = TeyvatColors.GoldRadiant,
                            modifier = Modifier.weight(1f),
                        )
                        AltarStatBox(
                            label = "Ukuran APK",
                            value = if (apkSize > 0) formatBytes(apkSize) else "< 50 MB",
                            accent = TeyvatColors.NebulaCyan,
                            modifier = Modifier.weight(1f),
                        )
                        AltarStatBox(
                            label = "Terpasang",
                            value = "$installedCount / $totalScripts",
                            accent = TeyvatColors.StatusSuccess,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GenshinOutlineButton(
                            text = "Bersihkan Cache",
                            accentColor = TeyvatColors.GoldRadiant,
                            onClick = onRequestClearCache,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { TrashClearIcon(TeyvatColors.GoldRadiant, size = 15.dp) },
                        )
                        GenshinOutlineButton(
                            text = "Reset Game",
                            accentColor = TeyvatColors.StatusDanger,
                            onClick = onRequestResetGame,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { RestoreCycleIcon(TeyvatColors.StatusDanger, size = 15.dp) },
                        )
                    }
                }
            }
        }

        item(key = "altar_import_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GenshinOutlineButton(
                    text = "Import ZIP",
                    accentColor = GenshinElement.ELECTRO.primary,
                    onClick = onImportZip,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = { ZipArchiveIcon(GenshinElement.ELECTRO.glow, size = 16.dp) },
                )
                GenshinOutlineButton(
                    text = "Import Folder",
                    accentColor = GenshinElement.ANEMO.primary,
                    onClick = onImportFolder,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = { FolderTreeIcon(GenshinElement.ANEMO.glow, size = 16.dp) },
                )
            }
        }

        item(key = "altar_logs_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeyvatSectionHeader(
                    title = "Kronik Aktivitas",
                    modifier = Modifier.weight(1f),
                )
                if (logs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Text(
                            text = "Hapus Log",
                            style = MaterialTheme.typography.labelMedium,
                            color = TeyvatColors.TextMuted,
                        )
                    }
                }
            }
        }

        item(key = "altar_logs_box") {
            TeyvatCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = GenshinElement.ELECTRO.primary,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (logs.isEmpty()) {
                        Text(
                            text = "Belum ada catatan aktivitas. Setiap proses unduh, verifikasi SHA-256, dan replace skin akan tercatat di sini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TeyvatColors.TextMuted,
                        )
                    } else {
                        logs.take(40).forEachIndexed { idx, entry ->
                            Row(verticalAlignment = Alignment.Top) {
                                CelestiaStarIcon(
                                    color = if (idx == 0) TeyvatColors.GoldRadiant else TeyvatColors.NebulaCyan.copy(alpha = 0.7f),
                                    size = 10.dp,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = entry,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (idx == 0) TeyvatColors.ParchmentIvory else TeyvatColors.TextSecondary,
                                )
                            }
                            if (idx < minOf(logs.size, 40) - 1) {
                                HorizontalDivider(color = Color(0xFF28355C))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AltarStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = TeyvatColors.SurfaceInput.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TeyvatColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

@Composable
private fun EmptyConstellationState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    TeyvatCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = TeyvatColors.GoldLustrous,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimogemIcon(size = 38.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TeyvatColors.ParchmentIvory,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TeyvatColors.TextSecondary,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                GenshinGoldButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

/**
 * Floating ornate Genshin bottom navigation dock (4 concise tabs, >= 48dp touch height).
 */
@Composable
private fun TeyvatFloatingDock(
    activeTab: TeyvatTab,
    installedCount: Int,
    onSelectTab: (TeyvatTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = TeyvatColors.SurfaceNavBar,
        border = BorderStroke(1.2.dp, TeyvatColors.GoldHairlineStrong),
        shadowElevation = 12.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeyvatTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val activeAccent = when (tab) {
                    TeyvatTab.HERO -> TeyvatColors.GoldRadiant
                    TeyvatTab.KATALOG -> TeyvatColors.NebulaCyan
                    TeyvatTab.TERPASANG -> TeyvatColors.StatusSuccess
                    TeyvatTab.ALTAR -> GenshinElement.ELECTRO.glow
                }
                val itemShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(itemShape)
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        activeAccent.copy(alpha = 0.24f),
                                        activeAccent.copy(alpha = 0.08f),
                                    ),
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) activeAccent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = itemShape,
                        )
                        .semantics {
                            selected = isSelected
                            contentDescription = tab.label
                        }
                        .clickable(role = Role.Tab) { onSelectTab(tab) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        val iconTint = if (isSelected) activeAccent else TeyvatColors.TextMuted
                        Box {
                            when (tab) {
                                TeyvatTab.HERO -> CompassWishIcon(color = iconTint, size = 21.dp)
                                TeyvatTab.KATALOG -> ArchiveBookIcon(color = iconTint, size = 21.dp)
                                TeyvatTab.TERPASANG -> EquippedShieldIcon(color = iconTint, size = 21.dp)
                                TeyvatTab.ALTAR -> ShrineAltarIcon(color = iconTint, size = 21.dp)
                            }
                            if (tab == TeyvatTab.TERPASANG && installedCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(TeyvatColors.StatusSuccess),
                                )
                            }
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) activeAccent else TeyvatColors.TextMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeyvatConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    confirmAccent: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TeyvatColors.SurfaceSheet,
        titleContentColor = TeyvatColors.ParchmentIvory,
        textContentColor = TeyvatColors.TextSecondary,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CelestiaStarIcon(color = confirmAccent, size = 16.dp)
                Spacer(Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            GenshinOutlineButton(
                text = confirmLabel,
                accentColor = confirmAccent,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = TeyvatColors.TextSecondary,
                )
            }
        },
    )
}
