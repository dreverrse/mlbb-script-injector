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

    /** Slots a hero's scripts can target (docs/FRONTEND_TO_BACKEND.md, "Slot discovery"). */
    fun replaceSlots(hero: String): List<HeroReplaceSlot> =
        SkinSlots.slotsFor(hero, store.builtinIndex().entries)

    /** hero (lowercase) -> (sourceSlotId, scriptId) for whatever is deployed right now. */
    fun activeReplacements(): Map<String, Pair<String, String>> =
        SkinSlots.activeMap(store.builtinIndex().entries, store.installedSlotMap())

    /**
     * Replaces [sourceSlotId] of `target.hero` with [target]. Anything else already deployed on the
     * same hero is restored first so MLBB backups never overlap. Blocks; call off the main thread.
     */
    fun replace(sourceSlotId: String, target: SkinScript, onLog: (String) -> Unit): Boolean {
        val slot = SkinSlots.normalize(sourceSlotId)
        if (!SkinSlots.isSupported(slot)) {
            onLog("Slot '$sourceSlotId' tidak dikenal — pakai basic/elite/special/starlight.")
            return false
        }
        if (!HeroSkinIndex.hasSlot(target.hero, slot)) {
            onLog("${target.hero} tidak punya skin $slot — pilih basic.")
            return false
        }
        val others = installedForHero(target.hero).filter { it.id != target.id }
        for (old in others) {
            onLog("[Swap] Restore ${old.hero} · ${old.name} dulu")
            if (!restore(old, onLog)) {
                onLog("Gagal restore ${old.name}, dibatalkan demi keamanan backup.")
                return false
            }
        }
        onLog("[Replace ${target.hero}] $slot → ${target.name}")
        return deploy(target, slot, onLog)
    }

    /** Restores every active script of [hero] back to the game's original assets. */
    fun restoreHero(hero: String, onLog: (String) -> Unit): Boolean {
        val active = installedForHero(hero)
        if (active.isEmpty()) {
            onLog("${hero.ifBlank { "Hero" }}: sudah memakai skin asli")
            return true
        }
        onLog("[Restore $hero] ${active.size} script aktif dikembalikan…")
        var allOk = true
        for (s in active) allOk = restore(s, onLog) && allOk
        return allOk
    }

    private fun installedForHero(hero: String): List<SkinScript> {
        val key = hero.trim()
        if (key.isBlank()) return emptyList()
        return store.list().filter { it.installed && it.hero.equals(key, ignoreCase = true) }
    }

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
    fun install(script: SkinScript, onLog: (String) -> Unit): Boolean =
        deploy(script, store.builtinIndex().entry(script.id)?.replaces ?: SkinSlots.BASIC, onLog)

    private fun deploy(script: SkinScript, slot: String, onLog: (String) -> Unit): Boolean {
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
        // Safety gate: scan the extracted files before anything touches the game. A script carrying
        // executables is refused outright; the rest proceed with a logged risk verdict.
        val files = content.walkTopDown().filter { it.isFile }
            .map { it.relativeTo(content).path.replace('\\', '/') }.toList()
        val report = ScriptSafety.scan(files)
        if (report.risk == ScriptSafety.Risk.HIGH) {
            onLog("ScriptSafety: ${script.name} ditolak — ${report.risky.size} file execut/kode:")
            report.risky.take(5).forEach { onLog("  • ${it.file} — ${it.reason}") }
            return false
        }
        onLog("ScriptSafety: ${ScriptSafety.advice(report)}")
        onLog("Siap: ${script.name} (${files.size} file)")
        val cached = store.list().firstOrNull { it.id == script.id } ?: script
        val assets = installer.detectAssets(svc) ?: run {
            onLog("Folder assets MLBB tidak ketemu — MLBB terpasang di HP ini?")
            return false
        }
        return installer.install(cached, svc, assets, onLog, slot)
    }

    /**
     * Pre-install safety verdict for the UI: virus/malware gate + ban-risk score. Call off the main
     * thread (it walks the extracted content). [SkinScript] from [catalog]/[shelf] is the input.
     */
    fun safetyReport(script: SkinScript): ScriptSafety.Report {
        val content = store.contentDir(script)
        if (content.isDirectory) {
            val files = content.walkTopDown().filter { it.isFile }
                .map { it.relativeTo(content).path.replace('\\', '/') }.toList()
            if (files.isNotEmpty()) return ScriptSafety.scan(files)
        }
        // Built-in catalog entries not yet downloaded are SHA-256 verified and scanned file-by-file
        // upon extraction inside deploy(); avoid falsely flagging the ".zip" metadata label.
        val entry = store.builtinIndex().entry(script.id)
        if (entry != null) {
            return ScriptSafety.Report(
                files = entry.fileCount,
                risky = emptyList(),
                unknownExtension = emptyList(),
                risk = ScriptSafety.Risk.LOW,
                cosmeticOnly = true,
            )
        }
        return ScriptSafety.scan(emptyList())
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
