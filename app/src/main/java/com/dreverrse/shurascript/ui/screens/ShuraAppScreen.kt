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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.Shura
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.HeroWardrobe
import com.dreverrse.shurascript.ui.bridge.SkinWardrobeStore
import com.dreverrse.shurascript.ui.components.CloseIcon
import com.dreverrse.shurascript.ui.components.CustomScriptDetailSheet
import com.dreverrse.shurascript.ui.components.FolderIcon
import com.dreverrse.shurascript.ui.components.HeroGridCard
import com.dreverrse.shurascript.ui.components.HeroReplaceSheet
import com.dreverrse.shurascript.ui.components.HeroSpotlightCarousel
import com.dreverrse.shurascript.ui.components.MlbbRoleFilterStrip
import com.dreverrse.shurascript.ui.components.MlbbRoleIcon
import com.dreverrse.shurascript.ui.components.NavHeroIcon
import com.dreverrse.shurascript.ui.components.NavInstalledIcon
import com.dreverrse.shurascript.ui.components.NavSettingsIcon
import com.dreverrse.shurascript.ui.components.NavSkinsIcon
import com.dreverrse.shurascript.ui.components.RestoreIcon
import com.dreverrse.shurascript.ui.components.SearchIcon
import com.dreverrse.shurascript.ui.components.ShizukuStatusBanner
import com.dreverrse.shurascript.ui.components.ShuraAuroraBackground
import com.dreverrse.shurascript.ui.components.ShuraBadge
import com.dreverrse.shurascript.ui.components.ShuraBrandLogo
import com.dreverrse.shurascript.ui.components.ShuraGlassCard
import com.dreverrse.shurascript.ui.components.ShuraOutlineButton
import com.dreverrse.shurascript.ui.components.ShuraPrimaryButton
import com.dreverrse.shurascript.ui.components.ShuraProgressBanner
import com.dreverrse.shurascript.ui.components.ShuraSectionTitle
import com.dreverrse.shurascript.ui.components.SkinItemCard
import com.dreverrse.shurascript.ui.components.TrashIcon
import com.dreverrse.shurascript.ui.components.ZipIcon
import com.dreverrse.shurascript.ui.components.formatBytes
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors
import com.dreverrse.shurascript.ui.theme.ShuraTheme
import com.dreverrse.shurascript.ui.theme.SkinTier
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(val label: String) {
    HERO("Hero"),
    SKINS("Skin"),
    INSTALLED("Terpasang"),
    SETTINGS("Pengaturan"),
}

private enum class SkinTierFilter(val label: String) {
    ALL("Semua"),
    LEGEND("Legend"),
    EPIC("Epic"),
    ACTIVE("Aktif"),
}

private data class CatalogSnapshot(
    val shelf: List<SkinScript>,
    val catalog: List<SkinScript>,
    val heroes: List<Pair<String, Int>>,
    val activeSlots: Map<String, Pair<String, String>>,
    val storageBytes: Long,
    val apkBytes: Long,
)

private data class HeroSheetTarget(
    val heroKey: String,
    val initialScriptId: String? = null,
)

private fun scriptTitle(s: SkinScript): String =
    if (s.hero.isBlank()) s.name else "${MlbbCatalogMeta.displayHeroName(s.hero)} · ${MlbbCatalogMeta.displaySkinName(s)}"

private fun resolveFileName(ctx: Context, uri: Uri): String? = runCatching {
    ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
}.getOrNull()

@Composable
fun ShuraAppScreen() {
    val ctx = LocalContext.current
    val api = remember { Shura.get(ctx) }
    val shizuku by ShizukuBridge.state.collectAsState()
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val mainHazeState = remember { HazeState() }

    var activeTab by remember { mutableStateOf(AppTab.HERO) }
    var shelf by remember { mutableStateOf(emptyList<SkinScript>()) }
    var catalog by remember { mutableStateOf(emptyList<SkinScript>()) }
    var heroes by remember { mutableStateOf(emptyList<Pair<String, Int>>()) }
    var activeSlots by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var storageUsed by remember { mutableLongStateOf(0L) }
    var apkSize by remember { mutableLongStateOf(0L) }
    var mlbbAssetsReady by remember { mutableStateOf<Boolean?>(null) }
    var assetsRecheckTick by remember { mutableLongStateOf(0L) }
    var loaded by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<MlbbRole?>(null) }
    var selectedHeroFilter by remember { mutableStateOf("") }
    var tierFilter by remember { mutableStateOf(SkinTierFilter.ALL) }

    var busy by remember { mutableStateOf(false) }
    var liveStatus by remember { mutableStateOf("") }
    val logs = remember { mutableStateListOf<String>() }

    var sheetTarget by remember { mutableStateOf<HeroSheetTarget?>(null) }
    var customDetail by remember { mutableStateOf<SkinScript?>(null) }
    var confirmResetGame by remember { mutableStateOf(false) }
    var confirmClearCache by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SkinScript?>(null) }

    fun pushLog(msg: String) {
        mainHandler.post {
            liveStatus = msg
            logs.add(0, msg)
            while (logs.size > 120) {
                logs.removeAt(logs.size - 1)
            }
        }
    }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun refreshData() {
        scope.launch {
            val snap = withContext(Dispatchers.IO) {
                CatalogSnapshot(
                    shelf = api.shelf(),
                    catalog = api.catalog(),
                    heroes = api.heroes(),
                    activeSlots = api.activeReplacements(),
                    storageBytes = api.storageUsed(),
                    apkBytes = api.apkSize(),
                )
            }
            shelf = snap.shelf
            catalog = snap.catalog
            heroes = snap.heroes
            activeSlots = snap.activeSlots
            storageUsed = snap.storageBytes
            apkSize = snap.apkBytes
            loaded = true
        }
    }

    LaunchedEffect(Unit) {
        api.refreshShizuku()
        refreshData()
    }

    LaunchedEffect(shizuku.bound, assetsRecheckTick) {
        mlbbAssetsReady = if (shizuku.bound) {
            withContext(Dispatchers.IO) { api.assetsReady() }
        } else {
            null
        }
    }

    fun runTask(label: String, block: () -> Boolean) {
        if (busy) return
        scope.launch {
            busy = true
            pushLog("$label…")
            val ok = withContext(Dispatchers.IO) {
                runCatching { block() }.getOrElse {
                    pushLog("Gagal: ${it.message ?: "terjadi kesalahan"}")
                    false
                }
            }
            if (ok) {
                pushLog("$label selesai")
                showToast("$label berhasil")
            } else {
                showToast("$label gagal — lihat riwayat di Pengaturan")
            }
            refreshData()
            busy = false
        }
    }

    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                pushLog("Mengimpor file ZIP…")
                val name = resolveFileName(ctx, uri) ?: uri.lastPathSegment ?: "script.zip"
                val result = withContext(Dispatchers.IO) { api.importZip(uri, name) }
                result
                    .onSuccess {
                        pushLog("Import berhasil: ${it.name} (${it.fileCount} file)")
                        showToast("Berhasil import ${it.name}")
                    }
                    .onFailure {
                        pushLog("Import gagal: ${it.message}")
                        showToast("Import gagal: ${it.message}")
                    }
                refreshData()
                busy = false
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                pushLog("Mengimpor folder…")
                val result = withContext(Dispatchers.IO) { api.importFolder(uri) }
                result
                    .onSuccess {
                        pushLog("Import berhasil: ${it.name} (${it.fileCount} file)")
                        showToast("Berhasil import ${it.name}")
                    }
                    .onFailure {
                        pushLog("Import gagal: ${it.message}")
                        showToast("Import gagal: ${it.message}")
                    }
                refreshData()
                busy = false
            }
        }
    }

    val wardrobes = remember(catalog, heroes, shelf, activeSlots) {
        SkinWardrobeStore.buildWardrobes(
            catalog = catalog,
            heroOrder = heroes,
            shelf = shelf,
            activeSlots = activeSlots,
        )
    }
    val wardrobeByKey = remember(wardrobes) { wardrobes.associateBy { it.heroKey } }
    val activeWardrobes = remember(wardrobes) { wardrobes.filter { it.hasInstalled } }
    val installedScripts = remember(catalog) { catalog.filter { it.installed } }
    val customScripts = remember(catalog) { catalog.filter { !it.builtin } }

    fun openScript(script: SkinScript) {
        val key = MlbbCatalogMeta.canonicalHeroKey(script.hero)
        if (key.isNotEmpty() && wardrobeByKey.containsKey(key)) {
            sheetTarget = HeroSheetTarget(heroKey = key, initialScriptId = script.id)
        } else {
            customDetail = script
        }
    }

    ShuraTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            // Haze source layer: background + scrolling content blurred in real time behind bottom navigation
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .haze(state = mainHazeState),
            ) {
                ShuraAuroraBackground()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp),
                ) {
                    Spacer(Modifier.height(10.dp))
                    ShuraTopHeader(
                        shizukuBound = shizuku.bound,
                        settingsActive = activeTab == AppTab.SETTINGS,
                        onToggleSettings = {
                            activeTab = if (activeTab == AppTab.SETTINGS) AppTab.HERO else AppTab.SETTINGS
                        },
                    )

                    Spacer(Modifier.height(10.dp))

                    ShuraProgressBanner(
                        visible = busy,
                        latestMessage = liveStatus,
                    )

                    if (activeTab != AppTab.SETTINGS && !shizuku.bound) {
                        ShizukuStatusBanner(
                            state = shizuku,
                            api = api,
                            onLog = ::pushLog,
                            onRecheck = { assetsRecheckTick++ },
                            compact = true,
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "main_tabs",
                        ) { tab ->
                            when (tab) {
                                AppTab.HERO -> HeroListTab(
                                    wardrobes = wardrobes,
                                    shelf = shelf,
                                    loaded = loaded,
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    selectedRole = selectedRole,
                                    onRoleChange = { selectedRole = it },
                                    onOpenWardrobe = { w -> sheetTarget = HeroSheetTarget(heroKey = w.heroKey) },
                                    onSelectSpotlight = { s -> openScript(s) },
                                )

                                AppTab.SKINS -> AllSkinsTab(
                                    catalog = catalog,
                                    heroes = heroes,
                                    loaded = loaded,
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    selectedRole = selectedRole,
                                    onRoleChange = { selectedRole = it },
                                    selectedHero = selectedHeroFilter,
                                    onHeroChange = { selectedHeroFilter = it },
                                    tierFilter = tierFilter,
                                    onTierChange = { tierFilter = it },
                                    busy = busy,
                                    onSelectScript = { s -> openScript(s) },
                                    onRestoreScript = { s -> runTask("Restore ${scriptTitle(s)}") { api.restore(s, ::pushLog) } },
                                )

                                AppTab.INSTALLED -> InstalledTab(
                                    activeWardrobes = activeWardrobes,
                                    installed = installedScripts,
                                    customImports = customScripts,
                                    busy = busy,
                                    onOpenWardrobe = { w -> sheetTarget = HeroSheetTarget(heroKey = w.heroKey) },
                                    onRestoreHero = { w ->
                                        runTask("Kembalikan ${w.displayName} ke Asli") {
                                            SkinWardrobeStore.restoreHero(api, w, ::pushLog)
                                        }
                                    },
                                    onSelectScript = { s -> openScript(s) },
                                    onRestoreScript = { s -> runTask("Restore ${scriptTitle(s)}") { api.restore(s, ::pushLog) } },
                                    onImportZip = {
                                        zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                    },
                                    onImportFolder = { folderPicker.launch(null) },
                                    onRequestResetGame = { confirmResetGame = true },
                                    onExploreHeroes = { activeTab = AppTab.HERO },
                                )

                                AppTab.SETTINGS -> SettingsTab(
                                    shizuku = shizuku,
                                    api = api,
                                    assetsReady = mlbbAssetsReady,
                                    onRecheckAssets = { assetsRecheckTick++ },
                                    storageUsed = storageUsed,
                                    apkSize = apkSize,
                                    installedCount = installedScripts.size,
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
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp, start = 16.dp, end = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ShuraColors.PitchBlack,
                    contentColor = Color.White,
                    shape = CircleShape,
                )
            }

            // Real-time frosted glass blurred floating bottom navigation dock
            ShuraBottomDock(
                activeTab = activeTab,
                installedCount = installedScripts.size,
                hazeState = mainHazeState,
                onSelect = { activeTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }

        // Per-Hero Replace Sheet
        sheetTarget?.let { target ->
            val fresh = wardrobeByKey[target.heroKey]
            if (fresh != null) {
                HeroReplaceSheet(
                    wardrobe = fresh,
                    api = api,
                    initialScriptId = target.initialScriptId,
                    busy = busy,
                    onDismiss = { sheetTarget = null },
                    onConfirmReplace = { slot, skin ->
                        runTask("Pasang ${fresh.displayName} · ${MlbbCatalogMeta.displaySkinName(skin)}") {
                            SkinWardrobeStore.replaceSkin(api, fresh, slot.id, skin, ::pushLog)
                        }
                    },
                    onConfirmRestoreHero = {
                        runTask("Kembalikan ${fresh.displayName} ke Asli") {
                            SkinWardrobeStore.restoreHero(api, fresh, ::pushLog)
                        }
                    },
                    onRequestDeleteScript = { pendingDelete = it },
                )
            } else {
                sheetTarget = null
            }
        }

        // Custom imported script sheet
        customDetail?.let { script ->
            val fresh = catalog.firstOrNull { it.id == script.id } ?: script
            CustomScriptDetailSheet(
                script = fresh,
                api = api,
                busy = busy,
                onDismiss = { customDetail = null },
                onInstall = { runTask("Pasang ${scriptTitle(fresh)}") { api.install(fresh, ::pushLog) } },
                onRestore = { runTask("Restore ${scriptTitle(fresh)}") { api.restore(fresh, ::pushLog) } },
                onRequestDelete = { pendingDelete = fresh },
            )
        }

        if (confirmResetGame) {
            ShuraConfirmDialog(
                title = "Reset Semua Skin?",
                body = "Semua skin yang sedang aktif akan dikembalikan ke file asli Mobile Legends. Restart MLBB setelah selesai.",
                confirmLabel = "Reset Game",
                accent = ShuraColors.Danger,
                onDismiss = { confirmResetGame = false },
                onConfirm = {
                    confirmResetGame = false
                    runTask("Reset game") { api.resetAll(::pushLog) }
                },
            )
        }

        if (confirmClearCache) {
            ShuraConfirmDialog(
                title = "Bersihkan Cache?",
                body = "File unduhan sementara (${formatBytes(storageUsed)}) akan dihapus untuk menghemat ruang. Skin yang sudah terpasang tetap aktif.",
                confirmLabel = "Bersihkan",
                accent = ShuraColors.LavenderDeep,
                onDismiss = { confirmClearCache = false },
                onConfirm = {
                    confirmClearCache = false
                    scope.launch {
                        busy = true
                        pushLog("Membersihkan cache…")
                        withContext(Dispatchers.IO) { api.clearCache() }
                        pushLog("Cache dibersihkan")
                        showToast("Cache dibersihkan")
                        refreshData()
                        busy = false
                    }
                },
            )
        }

        pendingDelete?.let { target ->
            ShuraConfirmDialog(
                title = "Hapus Data Lokal?",
                body = "Menghapus cache dan backup lokal untuk ${scriptTitle(target)}.",
                confirmLabel = "Hapus",
                accent = ShuraColors.Danger,
                onDismiss = { pendingDelete = null },
                onConfirm = {
                    pendingDelete = null
                    scope.launch {
                        busy = true
                        withContext(Dispatchers.IO) { api.delete(target.id) }
                        pushLog("Data lokal ${target.name} dihapus")
                        showToast("Data ${target.name} dihapus")
                        refreshData()
                        busy = false
                    }
                },
            )
        }
    }
}

/**
 * Pure minimal top bar: standalone Shura logo ONLY (no text, no container background)
 * paired with the Settings gear toggle on the top-right.
 */
@Composable
private fun ShuraTopHeader(
    shizukuBound: Boolean,
    settingsActive: Boolean,
    onToggleSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ShuraBrandLogo(size = 38.dp)

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (settingsActive) ShuraColors.PitchBlack else Color.Transparent)
                .clickable(onClick = onToggleSettings),
            contentAlignment = Alignment.Center,
        ) {
            NavSettingsIcon(
                color = if (settingsActive) Color.White else ShuraColors.PitchBlack,
                size = 22.dp,
            )
            if (!settingsActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 7.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (shizukuBound) ShuraColors.LavenderDeep else ShuraColors.Danger),
                )
            }
        }
    }
}

@Composable
private fun ShuraSearchBar(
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
                color = ShuraColors.TextMuted,
            )
        },
        leadingIcon = { SearchIcon(color = ShuraColors.TextSecondary, size = 19.dp) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    CloseIcon(color = ShuraColors.TextSecondary, size = 16.dp)
                }
            }
        },
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ShuraColors.SurfaceInput,
            unfocusedContainerColor = ShuraColors.SurfaceInput,
            focusedBorderColor = ShuraColors.LavenderMid,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = ShuraColors.TextPrimary,
            unfocusedTextColor = ShuraColors.TextPrimary,
            cursorColor = ShuraColors.LavenderDeep,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun HeroListTab(
    wardrobes: List<HeroWardrobe>,
    shelf: List<SkinScript>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedRole: MlbbRole?,
    onRoleChange: (MlbbRole?) -> Unit,
    onOpenWardrobe: (HeroWardrobe) -> Unit,
    onSelectSpotlight: (SkinScript) -> Unit,
) {
    val spotlight = remember(shelf) {
        shelf
            .sortedByDescending { MlbbCatalogMeta.tierFor(it).rank }
            .take(8)
    }

    val filtered = remember(wardrobes, query, selectedRole) {
        wardrobes.filter { w ->
            val matchQuery = query.isBlank() ||
                w.displayName.contains(query, ignoreCase = true) ||
                w.rawHero.contains(query, ignoreCase = true) ||
                w.role.label.contains(query, ignoreCase = true) ||
                w.scripts.any {
                    it.name.contains(query, ignoreCase = true) ||
                        MlbbCatalogMeta.displaySkinName(it).contains(query, ignoreCase = true)
                }
            val matchRole = selectedRole == null || w.role == selectedRole
            matchQuery && matchRole
        }
    }
    val groupedByRole = remember(filtered) {
        MlbbRole.entries.mapNotNull { role ->
            val list = filtered.filter { it.role == role }
            if (list.isEmpty()) null else role to list
        }
    }
    val rows = remember(filtered) { filtered.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item(key = "hero_headline") {
            Text(
                text = "EXPLORE HERO & SKIN",
                style = MaterialTheme.typography.headlineMedium,
                color = ShuraColors.TextPrimary,
            )
        }

        item(key = "hero_search") {
            ShuraSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Cari hero, role, atau nama skin…",
            )
        }

        item(key = "hero_roles") {
            MlbbRoleFilterStrip(
                selectedRole = selectedRole,
                onSelect = onRoleChange,
            )
        }

        if (query.isBlank() && selectedRole == null && spotlight.isNotEmpty()) {
            item(key = "hero_spot_title") {
                ShuraSectionTitle(title = "Skin Populer")
            }
            item(key = "hero_spot_carousel") {
                HeroSpotlightCarousel(
                    featured = spotlight,
                    onSelect = onSelectSpotlight,
                )
            }
        }

        if (!loaded) {
            item(key = "hero_loading") {
                EmptyStateCard(
                    title = "Memuat daftar hero…",
                    subtitle = "Menyiapkan katalog skin Mobile Legends.",
                )
            }
        } else if (filtered.isEmpty()) {
            item(key = "hero_empty") {
                EmptyStateCard(
                    title = "Hero tidak ditemukan",
                    subtitle = "Coba kata pencarian lain atau ubah kategori role.",
                )
            }
        } else if (selectedRole == null && query.isBlank()) {
            groupedByRole.forEach { (role, list) ->
                item(key = "role_hdr_${role.name}") {
                    RoleCategoryHeader(
                        role = role,
                        heroCount = list.size,
                        showViewAll = list.size > 4,
                        onViewAll = { onRoleChange(role) },
                    )
                }
                val previewRows = list.take(4).chunked(2)
                items(previewRows, key = { pair -> "role_${role.name}_" + pair.joinToString("_") { it.heroKey } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HeroGridCard(
                            wardrobe = pair[0],
                            onClick = { onOpenWardrobe(pair[0]) },
                            modifier = Modifier.weight(1f),
                        )
                        if (pair.size > 1) {
                            HeroGridCard(
                                wardrobe = pair[1],
                                onClick = { onOpenWardrobe(pair[1]) },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            item(key = "hero_grid_title") {
                if (selectedRole != null) {
                    RoleCategoryHeader(
                        role = selectedRole,
                        heroCount = filtered.size,
                        showViewAll = false,
                        onViewAll = {},
                    )
                } else {
                    ShuraSectionTitle(title = "Hasil Pencarian", trailing = "${filtered.size} hero")
                }
            }
            items(rows, key = { pair -> pair.joinToString("_") { it.heroKey } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HeroGridCard(
                        wardrobe = pair[0],
                        onClick = { onOpenWardrobe(pair[0]) },
                        modifier = Modifier.weight(1f),
                    )
                    if (pair.size > 1) {
                        HeroGridCard(
                            wardrobe = pair[1],
                            onClick = { onOpenWardrobe(pair[1]) },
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
private fun RoleCategoryHeader(
    role: MlbbRole,
    heroCount: Int,
    showViewAll: Boolean,
    onViewAll: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ShuraColors.PitchBlack),
            contentAlignment = Alignment.Center,
        ) {
            MlbbRoleIcon(role = role, size = 16.dp, tint = Color.White)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = role.label,
            style = MaterialTheme.typography.titleMedium,
            color = ShuraColors.TextPrimary,
        )
        Spacer(Modifier.width(8.dp))
        ShuraBadge(
            text = "$heroCount",
            backgroundColor = ShuraColors.SurfaceElevated,
            contentColor = ShuraColors.TextSecondary,
        )
        Spacer(Modifier.weight(1f))
        if (showViewAll) {
            TextButton(
                onClick = onViewAll,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "Lihat semua",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShuraColors.LavenderDeep,
                )
            }
        }
    }
}

@Composable
private fun AllSkinsTab(
    catalog: List<SkinScript>,
    heroes: List<Pair<String, Int>>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedRole: MlbbRole?,
    onRoleChange: (MlbbRole?) -> Unit,
    selectedHero: String,
    onHeroChange: (String) -> Unit,
    tierFilter: SkinTierFilter,
    onTierChange: (SkinTierFilter) -> Unit,
    busy: Boolean,
    onSelectScript: (SkinScript) -> Unit,
    onRestoreScript: (SkinScript) -> Unit,
) {
    val dedupHeroes = remember(heroes, selectedRole) {
        val seen = LinkedHashSet<String>()
        heroes.mapNotNull { (hero, _) ->
            val key = MlbbCatalogMeta.canonicalHeroKey(hero)
            val role = MlbbCatalogMeta.roleFor(hero)
            if (selectedRole != null && role != selectedRole) return@mapNotNull null
            if (!seen.add(key)) return@mapNotNull null
            key to MlbbCatalogMeta.displayHeroName(hero)
        }
    }

    val filtered = remember(catalog, query, selectedRole, selectedHero, tierFilter) {
        catalog.filter { s ->
            val role = MlbbCatalogMeta.roleFor(s.hero, s.id)
            val matchRole = selectedRole == null || role == selectedRole
            val matchHero = selectedHero.isBlank() ||
                MlbbCatalogMeta.canonicalHeroKey(s.hero) == selectedHero
            val matchQuery = query.isBlank() ||
                s.hero.contains(query, ignoreCase = true) ||
                MlbbCatalogMeta.displayHeroName(s.hero).contains(query, ignoreCase = true) ||
                s.name.contains(query, ignoreCase = true) ||
                MlbbCatalogMeta.displaySkinName(s).contains(query, ignoreCase = true)
            val matchTier = when (tierFilter) {
                SkinTierFilter.ALL -> true
                SkinTierFilter.LEGEND -> MlbbCatalogMeta.tierFor(s) == SkinTier.LEGEND
                SkinTierFilter.EPIC -> MlbbCatalogMeta.tierFor(s) == SkinTier.EPIC
                SkinTierFilter.ACTIVE -> s.installed
            }
            matchRole && matchHero && matchQuery && matchTier
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item(key = "skin_search") {
            ShuraSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Cari skin atau hero…",
            )
        }

        item(key = "skin_roles") {
            MlbbRoleFilterStrip(
                selectedRole = selectedRole,
                onSelect = {
                    onRoleChange(it)
                    onHeroChange("")
                },
            )
        }

        item(key = "skin_tiers") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkinTierFilter.entries.forEach { f ->
                    val active = tierFilter == f
                    Surface(
                        onClick = { onTierChange(f) },
                        shape = CircleShape,
                        color = if (active) ShuraColors.PitchBlack else ShuraColors.SurfaceElevated,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = f.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else ShuraColors.TextSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        if (dedupHeroes.isNotEmpty()) {
            item(key = "skin_hero_ribbon") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "hero_chip_all") {
                        HeroQuickChip(
                            label = "Semua Hero",
                            role = null,
                            selected = selectedHero.isBlank(),
                            onClick = { onHeroChange("") },
                        )
                    }
                    items(dedupHeroes, key = { it.first }) { (key, display) ->
                        val role = MlbbCatalogMeta.roleFor(key)
                        HeroQuickChip(
                            label = display,
                            role = role,
                            selected = selectedHero == key,
                            onClick = {
                                onHeroChange(if (selectedHero == key) "" else key)
                            },
                        )
                    }
                }
            }
        }

        if (!loaded) {
            item(key = "skin_loading") {
                EmptyStateCard(title = "Memuat daftar skin…", subtitle = "Mohon tunggu sebentar.")
            }
        } else if (filtered.isEmpty()) {
            item(key = "skin_empty") {
                EmptyStateCard(title = "Skin tidak ditemukan", subtitle = "Coba ubah filter atau kata kunci.")
            }
        } else {
            items(filtered, key = { it.id }) { script ->
                SkinItemCard(
                    script = script,
                    busy = busy,
                    onSelectReplace = { onSelectScript(script) },
                    onRestore = { onRestoreScript(script) },
                )
            }
        }
    }
}

@Composable
private fun HeroQuickChip(
    label: String,
    role: MlbbRole?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) ShuraColors.LavenderDeep else ShuraColors.SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (role != null) {
            MlbbRoleIcon(
                role = role,
                size = 13.dp,
                tint = if (selected) Color.White else ShuraColors.PitchBlack.copy(alpha = 0.72f),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else ShuraColors.TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}

@Composable
private fun InstalledTab(
    activeWardrobes: List<HeroWardrobe>,
    installed: List<SkinScript>,
    customImports: List<SkinScript>,
    busy: Boolean,
    onOpenWardrobe: (HeroWardrobe) -> Unit,
    onRestoreHero: (HeroWardrobe) -> Unit,
    onSelectScript: (SkinScript) -> Unit,
    onRestoreScript: (SkinScript) -> Unit,
    onImportZip: () -> Unit,
    onImportFolder: () -> Unit,
    onRequestResetGame: () -> Unit,
    onExploreHeroes: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item(key = "inst_import") {
            ShuraGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ShuraColors.BorderSubtle,
                cornerRadius = 24.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Import Script Sendiri",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShuraColors.TextPrimary,
                    )
                    Text(
                        text = "Tambahkan file ZIP atau folder script MLBB dari penyimpanan perangkat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShuraColors.TextSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ShuraPrimaryButton(
                            text = "Import ZIP",
                            onClick = onImportZip,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { ZipIcon(Color.White, size = 16.dp) },
                        )
                        ShuraOutlineButton(
                            text = "Import Folder",
                            accentColor = ShuraColors.LavenderDeep,
                            onClick = onImportFolder,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { FolderIcon(ShuraColors.LavenderDeep, size = 16.dp) },
                        )
                    }
                }
            }
        }

        item(key = "inst_header") {
            ShuraSectionTitle(
                title = "Skin Terpasang",
                trailing = if (installed.isNotEmpty()) "${installed.size} aktif" else null,
            )
        }

        if (installed.isEmpty()) {
            item(key = "inst_empty") {
                EmptyStateCard(
                    title = "Belum ada skin terpasang",
                    subtitle = "Pilih hero di tab Hero, lalu pilih skin yang ingin dipasang.",
                    actionLabel = "Pilih Hero",
                    onAction = onExploreHeroes,
                )
            }
        } else {
            item(key = "inst_reset") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ShuraColors.DangerBg,
                    border = BorderStroke(1.dp, ShuraColors.Danger.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kembalikan semua skin asli",
                                style = MaterialTheme.typography.titleSmall,
                                color = ShuraColors.TextPrimary,
                            )
                            Text(
                                text = "Restore seluruh skin aktif sekaligus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShuraColors.TextSecondary,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        ShuraOutlineButton(
                            text = "Reset",
                            accentColor = ShuraColors.Danger,
                            onClick = onRequestResetGame,
                            enabled = !busy,
                            leadingIcon = { RestoreIcon(ShuraColors.Danger, size = 15.dp) },
                        )
                    }
                }
            }

            items(activeWardrobes, key = { "act_${it.heroKey}" }) { wardrobe ->
                ActiveHeroCard(
                    wardrobe = wardrobe,
                    busy = busy,
                    onChangeSkin = { onOpenWardrobe(wardrobe) },
                    onRestoreHero = { onRestoreHero(wardrobe) },
                )
            }

            val standalone = installed.filter { it.hero.isBlank() }
            items(standalone, key = { "solo_${it.id}" }) { script ->
                SkinItemCard(
                    script = script,
                    busy = busy,
                    onSelectReplace = { onSelectScript(script) },
                    onRestore = { onRestoreScript(script) },
                )
            }
        }

        if (customImports.isNotEmpty()) {
            item(key = "custom_header") {
                Spacer(Modifier.height(4.dp))
                ShuraSectionTitle(title = "Script Import")
            }
            items(customImports, key = { "cust_${it.id}" }) { script ->
                SkinItemCard(
                    script = script,
                    busy = busy,
                    onSelectReplace = { onSelectScript(script) },
                    onRestore = { onRestoreScript(script) },
                )
            }
        }
    }
}

@Composable
private fun ActiveHeroCard(
    wardrobe: HeroWardrobe,
    busy: Boolean,
    onChangeSkin: () -> Unit,
    onRestoreHero: () -> Unit,
) {
    val active = wardrobe.activeScript ?: return
    val slotLabel = SkinWardrobeStore.slotDisplayLabel(wardrobe.activeSlotId)
    ShuraGlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ShuraColors.Success.copy(alpha = 0.35f),
        cornerRadius = 22.dp,
        containerBrush = Brush.horizontalGradient(
            colors = listOf(ShuraColors.SuccessBg, ShuraColors.SurfaceCard),
        ),
        onClick = onChangeSkin,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ShuraColors.PitchBlack),
                    contentAlignment = Alignment.Center,
                ) {
                    MlbbRoleIcon(role = wardrobe.role, size = 18.dp, tint = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wardrobe.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShuraColors.TextPrimary,
                    )
                    Text(
                        text = "$slotLabel → ${MlbbCatalogMeta.displaySkinName(active)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ShuraColors.Success,
                    )
                }
                ShuraBadge(
                    text = wardrobe.role.label,
                    backgroundColor = ShuraColors.SurfaceElevated,
                    contentColor = ShuraColors.TextSecondary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShuraPrimaryButton(
                    text = "Ganti Skin",
                    onClick = onChangeSkin,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                )
                ShuraOutlineButton(
                    text = "Restore",
                    accentColor = ShuraColors.Warning,
                    onClick = onRestoreHero,
                    enabled = !busy,
                    leadingIcon = { RestoreIcon(ShuraColors.Warning, size = 15.dp) },
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(
    shizuku: ShizukuBridge.State,
    api: com.dreverrse.shurascript.ShuraApi,
    assetsReady: Boolean?,
    onRecheckAssets: () -> Unit,
    storageUsed: Long,
    apkSize: Long,
    installedCount: Int,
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
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item(key = "set_shizuku_title") {
            ShuraSectionTitle(title = "Status Shizuku")
        }
        item(key = "set_shizuku") {
            ShizukuStatusBanner(
                state = shizuku,
                api = api,
                onLog = onLog,
                assetsReady = assetsReady,
                onRecheck = onRecheckAssets,
                compact = false,
            )
        }

        item(key = "set_storage_title") {
            ShuraSectionTitle(title = "Penyimpanan")
        }
        item(key = "set_storage_card") {
            ShuraGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ShuraColors.BorderSubtle,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatCell(
                            label = "Cache",
                            value = formatBytes(storageUsed),
                            accent = ShuraColors.PitchBlack,
                            modifier = Modifier.weight(1f),
                        )
                        StatCell(
                            label = "Aplikasi",
                            value = if (apkSize > 0) formatBytes(apkSize) else "-",
                            accent = ShuraColors.LavenderDeep,
                            modifier = Modifier.weight(1f),
                        )
                        StatCell(
                            label = "Terpasang",
                            value = "$installedCount",
                            accent = ShuraColors.Success,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ShuraOutlineButton(
                            text = "Bersihkan Cache",
                            accentColor = ShuraColors.LavenderDeep,
                            onClick = onRequestClearCache,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { TrashIcon(ShuraColors.LavenderDeep, size = 15.dp) },
                        )
                        ShuraOutlineButton(
                            text = "Reset Game",
                            accentColor = ShuraColors.Danger,
                            onClick = onRequestResetGame,
                            enabled = !busy,
                            modifier = Modifier.weight(1f),
                            leadingIcon = { RestoreIcon(ShuraColors.Danger, size = 15.dp) },
                        )
                    }
                }
            }
        }

        item(key = "set_import") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShuraOutlineButton(
                    text = "Import ZIP",
                    accentColor = ShuraColors.PitchBlack,
                    onClick = onImportZip,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = { ZipIcon(ShuraColors.PitchBlack, size = 15.dp) },
                )
                ShuraOutlineButton(
                    text = "Import Folder",
                    accentColor = ShuraColors.LavenderDeep,
                    onClick = onImportFolder,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                    leadingIcon = { FolderIcon(ShuraColors.LavenderDeep, size = 15.dp) },
                )
            }
        }

        item(key = "set_logs_title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Riwayat Aktivitas",
                    style = MaterialTheme.typography.titleMedium,
                    color = ShuraColors.TextPrimary,
                )
                if (logs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Text(
                            text = "Bersihkan",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShuraColors.TextMuted,
                        )
                    }
                }
            }
        }

        item(key = "set_logs_card") {
            ShuraGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ShuraColors.BorderSubtle,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (logs.isEmpty()) {
                        Text(
                            text = "Belum ada aktivitas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShuraColors.TextMuted,
                        )
                    } else {
                        logs.take(40).forEachIndexed { idx, line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (idx == 0) ShuraColors.TextPrimary else ShuraColors.TextSecondary,
                            )
                            if (idx < minOf(logs.size, 40) - 1) {
                                HorizontalDivider(color = ShuraColors.BorderSubtle)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = ShuraColors.TextMuted)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    ShuraGlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ShuraColors.BorderSubtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShuraBrandLogo(size = 38.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ShuraColors.TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ShuraColors.TextSecondary,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                ShuraPrimaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

/**
 * Floating real-time blurred frosted glass navigation dock.
 * Scrolling hero/skin artwork blurs smoothly behind the dock via Haze,
 * while the active tab stands out in a crisp pitch-black pill.
 */
@Composable
private fun ShuraBottomDock(
    activeTab: AppTab,
    installedCount: Int,
    hazeState: HazeState,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = dockShape,
                ambientColor = ShuraColors.LavenderDeep.copy(alpha = 0.14f),
                spotColor = Color(0x240B0B0F),
            )
            .clip(dockShape)
            .hazeChild(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = ShuraColors.CanvasTop,
                    tint = HazeTint(Color.White.copy(alpha = 0.64f)),
                    blurRadius = 26.dp,
                    noiseFactor = 0.06f,
                    fallbackTint = HazeTint(Color.White.copy(alpha = 0.92f)),
                ),
            )
            .border(1.1.dp, Color.White.copy(alpha = 0.85f), dockShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val dockTabs = remember { listOf(AppTab.HERO, AppTab.SKINS, AppTab.INSTALLED) }
            dockTabs.forEach { tab ->
                val isSelected = tab == activeTab
                val itemShape = CircleShape
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(itemShape)
                        .background(if (isSelected) ShuraColors.PitchBlack else Color.Transparent)
                        .semantics {
                            selected = isSelected
                            contentDescription = tab.label
                        }
                        .clickable(role = Role.Tab) { onSelect(tab) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        val tint = if (isSelected) Color.White else ShuraColors.TextSecondary
                        Box {
                            when (tab) {
                                AppTab.HERO -> NavHeroIcon(color = tint, size = 21.dp)
                                AppTab.SKINS -> NavSkinsIcon(color = tint, size = 21.dp)
                                AppTab.INSTALLED -> NavInstalledIcon(color = tint, size = 21.dp)
                                AppTab.SETTINGS -> Unit
                            }
                            if (tab == AppTab.INSTALLED && installedCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) ShuraColors.LavenderLight else ShuraColors.LavenderDeep),
                                )
                            }
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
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
private fun ShuraConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    accent: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShuraColors.SurfaceCard,
        titleContentColor = ShuraColors.TextPrimary,
        textContentColor = ShuraColors.TextSecondary,
        shape = RoundedCornerShape(26.dp),
        title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            ShuraOutlineButton(
                text = confirmLabel,
                accentColor = accent,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = ShuraColors.TextSecondary,
                )
            }
        },
    )
}
