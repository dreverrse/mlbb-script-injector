package com.dreverrse.shurascript.ui.screens

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dreverrse.shurascript.BuildConfig
import com.dreverrse.shurascript.ShizukuBridge
import com.dreverrse.shurascript.Shura
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.bridge.AppUpdater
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
import com.dreverrse.shurascript.ui.components.ShuraUpdateBanner
import com.dreverrse.shurascript.ui.components.SkinItemCard
import com.dreverrse.shurascript.ui.components.TrashIcon
import com.dreverrse.shurascript.ui.components.ZipIcon
import com.dreverrse.shurascript.ui.components.formatBytes
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.ShuraColors
import com.dreverrse.shurascript.ui.theme.ShuraTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class AppTab(val label: String) {
    HERO("Hero"),
    SKINS("Skin"),
    INSTALLED("Terpasang"),
    SETTINGS("Pengaturan"),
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val api = remember { Shura.get(ctx) }
    val shizuku by ShizukuBridge.state.collectAsState()
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val mainHazeState = remember { HazeState() }

    // Responsive navigation bar insets across 3-button nav, gesture bar, and tablets
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val dockBottomMargin = if (navBarBottom >= 28.dp) 8.dp else 12.dp
    val dockHorizontalPadding = when {
        screenWidthDp < 360 -> 12.dp
        screenWidthDp >= 600 -> 28.dp
        else -> 16.dp
    }
    val listBottomPadding = navBarBottom + dockBottomMargin + 86.dp

    var activeTab by remember { mutableStateOf(AppTab.HERO) }
    val tabHistory = remember { mutableStateListOf<AppTab>() }

    var shelf by remember { mutableStateOf(emptyList<SkinScript>()) }
    var catalog by remember { mutableStateOf(emptyList<SkinScript>()) }
    var heroes by remember { mutableStateOf(emptyList<Pair<String, Int>>()) }
    var activeSlots by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var storageUsed by remember { mutableLongStateOf(0L) }
    var apkSize by remember { mutableLongStateOf(0L) }
    var mlbbAssetsReady by remember { mutableStateOf<Boolean?>(null) }
    var shizukuChecking by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<MlbbRole?>(null) }

    var busy by remember { mutableStateOf(false) }
    var liveStatus by remember { mutableStateOf("") }
    val logs = remember { mutableStateListOf<String>() }

    // App update state
    var availableUpdate by remember { mutableStateOf<AppUpdater.UpdateInfo?>(null) }
    var dismissUpdateBanner by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }
    var pendingInstallApk by remember { mutableStateOf<File?>(null) }

    var sheetTarget by remember { mutableStateOf<HeroSheetTarget?>(null) }
    var customDetail by remember { mutableStateOf<SkinScript?>(null) }
    var confirmResetGame by remember { mutableStateOf(false) }
    var confirmClearCache by remember { mutableStateOf(false) }
    var confirmExitApp by remember { mutableStateOf(false) }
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

    fun navigateToTab(target: AppTab) {
        if (target == activeTab) return
        tabHistory.add(activeTab)
        while (tabHistory.size > 20) tabHistory.removeAt(0)
        activeTab = target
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

    fun performShizukuRecheck(showResultToast: Boolean) {
        if (shizukuChecking) return
        scope.launch {
            shizukuChecking = true
            api.refreshShizuku()
            val finalState = withContext(Dispatchers.IO) { ShizukuBridge.await() }
            val ready = if (finalState.bound) {
                withContext(Dispatchers.IO) { api.assetsReady() }
            } else {
                null
            }
            mlbbAssetsReady = ready
            shizukuChecking = false
            if (showResultToast) {
                val msg = when {
                    finalState.bound && ready == true -> "Shizuku terhubung · Folder MLBB siap digunakan"
                    finalState.bound && ready == false -> "Shizuku terhubung · Buka MLBB sekali agar folder game terbuat"
                    finalState.available && !finalState.granted -> "Shizuku aktif · Ketuk Izinkan untuk memberi akses"
                    finalState.granted -> "Menyambungkan layanan Shizuku… coba lagi sebentar"
                    else -> "Shizuku belum aktif · Buka aplikasi Shizuku lalu mulai layanan"
                }
                pushLog(msg)
                showToast(msg)
            }
        }
    }

    fun handleOpenShizuku() {
        val opened = api.openShizukuManager()
        if (opened) {
            pushLog("Membuka aplikasi Shizuku…")
            showToast("Membuka Shizuku — jalankan layanan lalu kembali ke sini")
        } else {
            pushLog("Aplikasi Shizuku belum terpasang — membuka halaman unduhan")
            showToast("Shizuku belum terpasang · Membuka Play Store…")
            AppUpdater.openShizukuStore(ctx)
        }
    }

    fun handleRequestShizukuPermission() {
        api.refreshShizuku()
        api.requestShizuku()
        pushLog("Meminta izin Shizuku…")
        showToast("Meminta izin Shizuku…")
    }

    fun checkAppUpdate(manual: Boolean) {
        if (checkingUpdate || downloadingUpdate) return
        scope.launch {
            checkingUpdate = true
            val res = withContext(Dispatchers.IO) { AppUpdater.checkForUpdate() }
            checkingUpdate = false
            when (res) {
                is AppUpdater.CheckResult.Available -> {
                    availableUpdate = res.info
                    dismissUpdateBanner = false
                    if (manual) {
                        showUpdateDialog = true
                    } else {
                        showToast("Pembaruan ${res.info.versionTag} tersedia")
                    }
                }
                is AppUpdater.CheckResult.UpToDate -> {
                    if (manual) showToast("Aplikasi sudah versi terbaru (v${res.currentVersion})")
                }
                is AppUpdater.CheckResult.Error -> {
                    if (manual) showToast("Gagal cek update: ${res.message}")
                }
            }
        }
    }

    fun startApkUpdate(info: AppUpdater.UpdateInfo) {
        if (downloadingUpdate) return
        scope.launch {
            downloadingUpdate = true
            updateProgress = 0f
            showUpdateDialog = false
            pushLog("Mengunduh pembaruan ${info.versionTag}…")
            val result = withContext(Dispatchers.IO) {
                AppUpdater.downloadApk(ctx, info) { p ->
                    mainHandler.post { updateProgress = p }
                }
            }
            downloadingUpdate = false
            result
                .onSuccess { apkFile ->
                    pendingInstallApk = apkFile
                    when (val outcome = AppUpdater.launchApkInstaller(ctx, apkFile)) {
                        is AppUpdater.InstallOutcome.LaunchedInstaller -> {
                            pushLog("Membuka installer untuk ${info.versionTag}")
                            showToast("Silakan konfirmasi pemasangan pembaruan")
                        }
                        is AppUpdater.InstallOutcome.NeedsInstallPermission -> {
                            pushLog("Perlu izin pasang aplikasi tidak dikenal")
                            showToast("Aktifkan izin 'Pasang aplikasi' lalu kembali — pemasangan akan lanjut")
                        }
                        is AppUpdater.InstallOutcome.Failed -> {
                            pushLog("Installer gagal: ${outcome.message} — membuka unduhan browser")
                            showToast("Membuka tautan unduhan pembaruan di browser…")
                            AppUpdater.openExternalUrl(ctx, info.downloadUrl)
                        }
                    }
                }
                .onFailure { err ->
                    pushLog("Gagal unduh update: ${err.message}")
                    showToast("Gagal unduh otomatis — membuka tautan browser…")
                    AppUpdater.openExternalUrl(ctx, info.downloadUrl)
                }
        }
    }

    // Automatically re-check Shizuku, MLBB folder, and any pending APK update install when returning to the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                performShizukuRecheck(showResultToast = false)
                pendingInstallApk?.let { apkFile ->
                    if (apkFile.isFile) {
                        val outcome = AppUpdater.launchApkInstaller(ctx, apkFile)
                        if (outcome is AppUpdater.InstallOutcome.LaunchedInstaller) {
                            pendingInstallApk = null
                        }
                    } else {
                        pendingInstallApk = null
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Smart Back navigation: undo filters -> pop previous tab -> confirm exit (never abrupt exit!)
    BackHandler(enabled = true) {
        when {
            showUpdateDialog -> showUpdateDialog = false
            confirmExitApp -> confirmExitApp = false
            searchQuery.isNotEmpty() -> searchQuery = ""
            selectedRole != null -> selectedRole = null
            tabHistory.isNotEmpty() -> {
                activeTab = tabHistory.removeAt(tabHistory.lastIndex)
            }
            activeTab != AppTab.HERO -> activeTab = AppTab.HERO
            else -> confirmExitApp = true
        }
    }

    LaunchedEffect(Unit) {
        api.refreshShizuku()
        refreshData()
        checkAppUpdate(manual = false)
    }

    LaunchedEffect(shizuku.bound) {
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
            // Haze source layer: background + scrolling content blurred behind the responsive bottom dock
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
                        settingsActive = activeTab == AppTab.SETTINGS,
                        onToggleSettings = {
                            if (activeTab == AppTab.SETTINGS) {
                                activeTab = if (tabHistory.isNotEmpty()) {
                                    tabHistory.removeAt(tabHistory.lastIndex)
                                } else {
                                    AppTab.HERO
                                }
                            } else {
                                navigateToTab(AppTab.SETTINGS)
                            }
                        },
                    )

                    Spacer(Modifier.height(10.dp))

                    val upd = availableUpdate
                    if (upd != null && !dismissUpdateBanner) {
                        ShuraUpdateBanner(
                            versionTag = upd.versionTag,
                            sizeBytes = upd.sizeBytes,
                            downloading = downloadingUpdate,
                            progress = updateProgress,
                            onUpdateClick = { showUpdateDialog = true },
                            onDismiss = { dismissUpdateBanner = true },
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    ShuraProgressBanner(
                        visible = busy,
                        latestMessage = liveStatus,
                    )

                    if (activeTab != AppTab.SETTINGS && !shizuku.bound) {
                        ShizukuStatusBanner(
                            state = shizuku,
                            assetsReady = mlbbAssetsReady,
                            checking = shizukuChecking,
                            onOpenShizuku = ::handleOpenShizuku,
                            onRequestPermission = ::handleRequestShizukuPermission,
                            onRecheck = { performShizukuRecheck(showResultToast = true) },
                            compact = true,
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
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
                                    bottomPadding = listBottomPadding,
                                    onOpenWardrobe = { w -> sheetTarget = HeroSheetTarget(heroKey = w.heroKey) },
                                    onSelectSpotlight = { s -> openScript(s) },
                                )

                                AppTab.SKINS -> AllSkinsTab(
                                    catalog = catalog,
                                    loaded = loaded,
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    selectedRole = selectedRole,
                                    onRoleChange = { selectedRole = it },
                                    busy = busy,
                                    bottomPadding = listBottomPadding,
                                    onSelectScript = { s -> openScript(s) },
                                    onRestoreScript = { s -> runTask("Restore ${scriptTitle(s)}") { api.restore(s, ::pushLog) } },
                                )

                                AppTab.INSTALLED -> InstalledTab(
                                    activeWardrobes = activeWardrobes,
                                    installed = installedScripts,
                                    customImports = customScripts,
                                    busy = busy,
                                    bottomPadding = listBottomPadding,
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
                                    onExploreHeroes = { navigateToTab(AppTab.HERO) },
                                )

                                AppTab.SETTINGS -> SettingsTab(
                                    shizuku = shizuku,
                                    assetsReady = mlbbAssetsReady,
                                    shizukuChecking = shizukuChecking,
                                    storageUsed = storageUsed,
                                    apkSize = apkSize,
                                    installedCount = installedScripts.size,
                                    busy = busy,
                                    logs = logs,
                                    availableUpdate = availableUpdate,
                                    checkingUpdate = checkingUpdate,
                                    downloadingUpdate = downloadingUpdate,
                                    bottomPadding = listBottomPadding,
                                    onOpenShizuku = ::handleOpenShizuku,
                                    onRequestShizuku = ::handleRequestShizukuPermission,
                                    onRecheckShizuku = { performShizukuRecheck(showResultToast = true) },
                                    onCheckUpdate = { checkAppUpdate(manual = true) },
                                    onOpenUpdateDialog = { showUpdateDialog = true },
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
                    .padding(
                        bottom = navBarBottom + dockBottomMargin + 78.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ShuraColors.PitchBlack,
                    contentColor = Color.White,
                    shape = CircleShape,
                )
            }

            // Responsive frosted blurred floating navigation dock adapted to every screen & nav-bar type
            ShuraBottomDock(
                activeTab = activeTab,
                installedCount = installedScripts.size,
                hazeState = mainHazeState,
                onSelect = ::navigateToTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = dockHorizontalPadding,
                        end = dockHorizontalPadding,
                        bottom = navBarBottom + dockBottomMargin,
                    )
                    .widthIn(max = 420.dp),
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

        // Update confirmation dialog
        val updDialogInfo = availableUpdate
        if (showUpdateDialog && updDialogInfo != null) {
            AlertDialog(
                onDismissRequest = { showUpdateDialog = false },
                containerColor = ShuraColors.SurfaceCard,
                titleContentColor = ShuraColors.TextPrimary,
                textContentColor = ShuraColors.TextSecondary,
                shape = RoundedCornerShape(26.dp),
                title = {
                    Text(
                        text = "Pembaruan ${updDialogInfo.versionTag}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = updDialogInfo.notes.take(360),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (updDialogInfo.sizeBytes > 0L) {
                            Text(
                                text = "Ukuran unduhan: ${formatBytes(updDialogInfo.sizeBytes)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ShuraColors.LavenderDeep,
                            )
                        }
                    }
                },
                confirmButton = {
                    ShuraPrimaryButton(
                        text = "Update Sekarang",
                        onClick = { startApkUpdate(updDialogInfo) },
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showUpdateDialog = false }) {
                        Text(
                            text = "Nanti",
                            style = MaterialTheme.typography.labelLarge,
                            color = ShuraColors.TextSecondary,
                        )
                    }
                },
            )
        }

        // Exit confirmation dialog
        if (confirmExitApp) {
            ShuraConfirmDialog(
                title = "Keluar Aplikasi?",
                body = "Apakah kamu yakin ingin keluar dari Shura Script?",
                confirmLabel = "Keluar",
                accent = ShuraColors.PitchBlack,
                onDismiss = { confirmExitApp = false },
                onConfirm = {
                    confirmExitApp = false
                    (ctx as? Activity)?.finish()
                },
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
 * paired with a clean Settings gear icon on the top-right (no indicator dot).
 */
@Composable
private fun ShuraTopHeader(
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
    bottomPadding: Dp,
    onOpenWardrobe: (HeroWardrobe) -> Unit,
    onSelectSpotlight: (SkinScript) -> Unit,
) {
    val spotlight = remember(shelf) {
        shelf
            .sortedByDescending { MlbbCatalogMeta.tierFor(it).rank }
            .take(10)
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
        contentPadding = PaddingValues(bottom = bottomPadding),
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

/**
 * Clean Skins tab with ONLY search bar + MLBB Role filter tags (no Epic/Legend/Aktif or hero name tags).
 */
@Composable
private fun AllSkinsTab(
    catalog: List<SkinScript>,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedRole: MlbbRole?,
    onRoleChange: (MlbbRole?) -> Unit,
    busy: Boolean,
    bottomPadding: Dp,
    onSelectScript: (SkinScript) -> Unit,
    onRestoreScript: (SkinScript) -> Unit,
) {
    val filtered = remember(catalog, query, selectedRole) {
        catalog.filter { s ->
            val role = MlbbCatalogMeta.roleFor(s.hero, s.id)
            val matchRole = selectedRole == null || role == selectedRole
            val matchQuery = query.isBlank() ||
                s.hero.contains(query, ignoreCase = true) ||
                MlbbCatalogMeta.displayHeroName(s.hero).contains(query, ignoreCase = true) ||
                s.name.contains(query, ignoreCase = true) ||
                MlbbCatalogMeta.displaySkinName(s).contains(query, ignoreCase = true)
            matchRole && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(11.dp),
        contentPadding = PaddingValues(bottom = bottomPadding),
    ) {
        item(key = "skin_headline") {
            Text(
                text = "KOLEKSI SKIN",
                style = MaterialTheme.typography.headlineMedium,
                color = ShuraColors.TextPrimary,
            )
        }

        item(key = "skin_search") {
            ShuraSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Cari nama skin atau hero…",
            )
        }

        item(key = "skin_roles") {
            MlbbRoleFilterStrip(
                selectedRole = selectedRole,
                onSelect = onRoleChange,
            )
        }

        if (!loaded) {
            item(key = "skin_loading") {
                EmptyStateCard(title = "Memuat daftar skin…", subtitle = "Mohon tunggu sebentar.")
            }
        } else if (filtered.isEmpty()) {
            item(key = "skin_empty") {
                EmptyStateCard(title = "Skin tidak ditemukan", subtitle = "Coba ubah role atau kata kunci pencarian.")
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
private fun InstalledTab(
    activeWardrobes: List<HeroWardrobe>,
    installed: List<SkinScript>,
    customImports: List<SkinScript>,
    busy: Boolean,
    bottomPadding: Dp,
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
        contentPadding = PaddingValues(bottom = bottomPadding),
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
                    subtitle = "Pilih hero di tab Hero, lalu geser untuk memasang skin.",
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
    val dedicated = MlbbCatalogMeta.parseDedicatedReplace(active)
    val slotLabel = dedicated?.first ?: SkinWardrobeStore.slotDisplayLabel(wardrobe.activeSlotId)
    val targetLabel = dedicated?.second ?: MlbbCatalogMeta.displaySkinName(active)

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
                        text = "$slotLabel → $targetLabel",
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
    assetsReady: Boolean?,
    shizukuChecking: Boolean,
    storageUsed: Long,
    apkSize: Long,
    installedCount: Int,
    busy: Boolean,
    logs: List<String>,
    availableUpdate: AppUpdater.UpdateInfo?,
    checkingUpdate: Boolean,
    downloadingUpdate: Boolean,
    bottomPadding: Dp,
    onOpenShizuku: () -> Unit,
    onRequestShizuku: () -> Unit,
    onRecheckShizuku: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onImportZip: () -> Unit,
    onImportFolder: () -> Unit,
    onRequestClearCache: () -> Unit,
    onRequestResetGame: () -> Unit,
    onClearLogs: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = bottomPadding),
    ) {
        item(key = "set_shizuku_title") {
            ShuraSectionTitle(title = "Status Shizuku")
        }
        item(key = "set_shizuku") {
            ShizukuStatusBanner(
                state = shizuku,
                assetsReady = assetsReady,
                checking = shizukuChecking,
                onOpenShizuku = onOpenShizuku,
                onRequestPermission = onRequestShizuku,
                onRecheck = onRecheckShizuku,
                compact = false,
            )
        }

        item(key = "set_update_title") {
            ShuraSectionTitle(title = "Pembaruan Aplikasi")
        }
        item(key = "set_update_card") {
            ShuraGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (availableUpdate != null) ShuraColors.LavenderMid.copy(alpha = 0.5f) else ShuraColors.BorderSubtle,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Versi v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ShuraColors.TextPrimary,
                        )
                        Text(
                            text = when {
                                downloadingUpdate -> "Sedang mengunduh pembaruan…"
                                availableUpdate != null -> "Versi ${availableUpdate.versionTag} tersedia untuk dipasang"
                                checkingUpdate -> "Memeriksa pembaruan terbaru…"
                                else -> "Periksa pembaruan aplikasi terbaru"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (availableUpdate != null) ShuraColors.LavenderDeep else ShuraColors.TextSecondary,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (availableUpdate != null && !downloadingUpdate) {
                        ShuraPrimaryButton(
                            text = "Update",
                            onClick = onOpenUpdateDialog,
                        )
                    } else {
                        ShuraOutlineButton(
                            text = if (checkingUpdate) "Mengecek…" else "Cek Update",
                            accentColor = ShuraColors.LavenderDeep,
                            enabled = !checkingUpdate && !downloadingUpdate,
                            onClick = onCheckUpdate,
                        )
                    }
                }
            }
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
 * Responsive real-time frosted glass floating navigation dock.
 * Adapts blur, specular highlight, and vertical spacing cleanly across 3-button nav,
 * gesture bar, compact phones, and wide screens.
 */
@Composable
private fun ShuraBottomDock(
    activeTab: AppTab,
    installedCount: Int,
    hazeState: HazeState,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = dockShape,
                ambientColor = ShuraColors.LavenderDeep.copy(alpha = 0.16f),
                spotColor = Color(0x280B0B0F),
            )
            .clip(dockShape)
            .hazeChild(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = ShuraColors.CanvasTop,
                    tint = HazeTint(Color.White.copy(alpha = 0.62f)),
                    blurRadius = 24.dp,
                    noiseFactor = 0.05f,
                    fallbackTint = HazeTint(Color.White.copy(alpha = 0.90f)),
                ),
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.10f),
                    ),
                ),
            )
            .border(
                width = 1.15.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        ShuraColors.LavenderLight.copy(alpha = 0.35f),
                    ),
                ),
                shape = dockShape,
            ),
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
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) ShuraColors.PitchBlack else Color.Transparent,
                    animationSpec = tween(200),
                    label = "dock_bg_${tab.name}",
                )
                val tint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else ShuraColors.TextSecondary,
                    animationSpec = tween(200),
                    label = "dock_fg_${tab.name}",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(CircleShape)
                        .background(pillBg)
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
