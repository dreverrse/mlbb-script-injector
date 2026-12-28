package com.dreverrse.shurascript

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * The only entry point the UI needs. Every screen action is one call here; the Compose shell in
 * MainActivity is a thin client so a different UI (agy) can replace it without touching any of
 * the download / Shizuku / install logic.
 */
class ShuraApi(private val ctx: Context) {

    val store = ScriptStore(ctx)
    val installer = Installer(ctx, store)

    val shizuku: ShizukuBridge.State get() = ShizukuBridge.state.value

    fun init() {
        ShizukuBridge.init(ctx)
        // Warm the catalog off the main thread: parsing is cheap but storage walks are not.
        Thread { runCatching { store.builtinIndex() } }.apply { isDaemon = true }.start()
    }

    fun requestShizuku() = ShizukuBridge.requestPermission()
    fun refreshShizuku() = ShizukuBridge.refresh()
    fun openShizukuManager() = ShizukuBridge.openShizuku(ctx)

    /** One best pick per hero — the default shelf. */
    fun shelf(): List<SkinScript> = store.listBest()

    /** Every script in the catalog, grouped for browse screens. */
    fun catalog(query: String = "", hero: String = ""): List<SkinScript> {
        val all = store.list()
        return all.filter { s ->
            (hero.isBlank() || s.hero.equals(hero, true)) &&
                (query.isBlank() || s.name.contains(query, true) || s.hero.contains(query, true))
        }
    }

    fun heroes(): List<Pair<String, Int>> =
        store.builtinIndex().entries.groupingBy { it.hero }.eachCount().entries
            .sortedWith(compareBy({ HeroPriority.rank(it.key.lowercase()) }, { it.key.lowercase() }))
            .map { it.key to it.value }

    fun installedIds(): Set<String> = store.list().filter { it.installed }.map { it.id }.toSet()

    fun summary(): String {
        val idx = store.builtinIndex()
        val mb = idx.totalBytes / (1024.0 * 1024.0)
        return "${idx.entries.size} script · ${idx.heroes} hero · ${"%.0f".format(mb)} MB di server"
    }

    fun storageUsed(): Long = store.storageUsed()

    fun clearCache() = store.clearDownloads()

    fun importZip(uri: Uri, name: String) = store.importZip(uri, name)
    fun importFolder(uri: Uri) = store.importFolder(uri)

    fun delete(id: String) = store.delete(id)

    /** Downloads (if needed) and deploys one script. Blocks; call off the main thread. */
    fun install(script: SkinScript, onLog: (String) -> Unit): Boolean {
        val shizuku = ShizukuBridge.await()
        if (shizuku.granted && !shizuku.bound) onLog("Shizuku: service belum terhubung")
        val svc = shizuku.service ?: run {
            onLog("Shizuku belum siap — buka Shizuku lalu minta izin")
            return false
        }
        val content = store.ensureContent(script, onLog).getOrElse {
            onLog("Gagal menyiapkan ${script.name}: ${it.message}")
            return false
        }
        onLog("Siap: ${script.name} (${content.walkTopDown().count { it.isFile }} file)")
        val cached = store.list().firstOrNull { it.id == script.id } ?: script
        val assets = installer.detectAssets(svc) ?: run {
            onLog("Folder assets MLBB tidak ketemu — MLBB terpasang di HP ini?")
            return false
        }
        return installer.install(cached, svc, assets, onLog)
    }

    fun restore(script: SkinScript, onLog: (String) -> Unit): Boolean {
        val svc = ShizukuBridge.await().service ?: run {
            onLog("Shizuku belum siap")
            return false
        }
        val assets = installer.detectAssets(svc) ?: run {
            onLog("Folder assets MLBB tidak ketemu")
            return false
        }
        return installer.restore(script, svc, assets, onLog)
    }

    fun resetAll(onLog: (String) -> Unit): Boolean {
        val svc = ShizukuBridge.await().service ?: run {
            onLog("Shizuku belum siap")
            return false
        }
        val assets = installer.detectAssets(svc) ?: run {
            onLog("Folder assets MLBB tidak ketemu")
            return false
        }
        return installer.resetGame(svc, assets, onLog)
    }

    /** True when the assets folder is reachable, i.e. Shizuku can actually do the install. */
    fun assetsReady(): Boolean = runCatching {
        ShizukuBridge.await().service?.let { installer.detectAssets(it) } != null
    }.getOrDefault(false)

    fun apkSize(): Long = runCatching {
        ctx.applicationInfo.sourceDir?.let { File(it).length() } ?: 0L
    }.getOrDefault(0L)
}
