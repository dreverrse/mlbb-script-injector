package com.dreverrse.shurascript

import android.content.Context
import android.os.ParcelFileDescriptor
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Copies a script's files into MLBB's assets folder through the Shizuku file service,
 * backing up every original it overwrites so Restore can put the game back as it was.
 */
class Installer(private val ctx: Context, private val store: ScriptStore) {

    data class Entry(val rel: String, val hadBackup: Boolean)

    fun loadManifest(id: String): MutableList<Entry> {
        val file = store.installManifest(id)
        if (!file.exists()) return mutableListOf()
        val arr = JSONArray(file.readText())
        val out = mutableListOf<Entry>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(Entry(o.getString("rel"), o.optBoolean("hadBackup")))
        }
        return out
    }

    private fun saveManifest(id: String, entries: List<Entry>) {
        val arr = JSONArray()
        for (e in entries) arr.put(JSONObject().put("rel", e.rel).put("hadBackup", e.hadBackup))
        store.installManifest(id).apply {
            parentFile?.mkdirs()
            writeText(arr.toString())
        }
    }

    fun detectAssets(svc: IFileService): String? = svc.listMlbbAssetsDirs().firstOrNull()

    /** Every script id that currently has deployed files, whoever installed it. */
    fun installedIds(): List<String> =
        File(ctx.filesDir, "installs").listFiles().orEmpty()
            .filter { it.isFile && it.name.endsWith(".json") }
            .map { it.name.removeSuffix(".json") }

    fun install(
        script: SkinScript,
        svc: IFileService,
        assetsDir: String,
        onLog: (String) -> Unit,
        slot: String = SkinSlots.BASIC,
    ): Boolean {
        if (!SkinSlots.isSupported(slot)) {
            onLog("Slot '$slot' tidak dikenal — pakai basic/elite/special/starlight")
            return false
        }
        val content = store.contentDir(script)
        val files = content.walkTopDown()
            .filter { it.isFile }
            .map { it.relativeTo(content).path.replace('\\', '/') }
            .toList()
        if (files.isEmpty()) {
            onLog("Script kosong: tidak ada file")
            return false
        }

        val root = ScriptLayout.detectRoot(files)
        // Non-basic slots get the archive's asset names remapped onto that skin variant, so the
        // owned skin (e.g. Starlight) renders the script's look instead of the default.
        val deploy = ScriptLayout.remapForSlot(ScriptLayout.deployPaths(files, root), slot)
        if (deploy.isEmpty()) {
            onLog("Tidak ada file yang bisa dipetakan ke assets")
            return false
        }

        val manifest = loadManifest(script.id)
        val backupRoot = store.backupDir(script.id)
        onLog("Install ${script.name} → slot ${SkinSlots.normalize(slot)}: ${deploy.size} file -> $assetsDir")

        var written = 0
        var backedUp = 0
        var failed = 0

        for (rel in deploy) {
            // rel is relative to the archive's content root; the file on disk keeps that root.
            val src = File(content, root + rel)
            val dest = "$assetsDir/$rel"
            val existing = manifest.firstOrNull { it.rel == rel }
            var hadBackup = existing?.hadBackup ?: false

            if (existing == null && svc.exists(dest)) {
                val backupFile = File(backupRoot, rel)
                backupFile.parentFile?.mkdirs()
                val ok = runCatching {
                    svc.openFileForRead(dest).use { pfd ->
                        ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                            backupFile.outputStream().use { input.copyTo(it) }
                        }
                    }
                    true
                }.getOrDefault(false)
                if (ok) {
                    hadBackup = true
                    backedUp++
                } else {
                    onLog("Gagal backup: $rel")
                }
            }

            val ok = runCatching {
                ParcelFileDescriptor.open(src, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    svc.writeFile(pfd, dest)
                }
            }.getOrDefault(false)

            if (ok) written++ else {
                failed++
                onLog("Gagal tulis: $rel")
            }

            if (existing == null) manifest.add(Entry(rel, hadBackup))
            else manifest[manifest.indexOf(existing)] = Entry(rel, hadBackup)
        }

        saveManifest(script.id, manifest)
        store.installSlot(script.id).apply {
            parentFile?.mkdirs()
            writeText(SkinSlots.normalize(slot))
        }
        onLog("Selesai: $written ditulis, $backedUp dibackup, $failed gagal. Restart MLBB.")
        return failed == 0
    }

    fun restore(script: SkinScript, svc: IFileService, assetsDir: String, onLog: (String) -> Unit): Boolean {
        val manifest = loadManifest(script.id)
        if (manifest.isEmpty()) {
            onLog("Belum ada install untuk ${script.name}")
            return false
        }
        val backupRoot = store.backupDir(script.id)
        var restored = 0
        var deleted = 0
        var failed = 0

        for (e in manifest) {
            val dest = "$assetsDir/${e.rel}"
            if (e.hadBackup) {
                val backupFile = File(backupRoot, e.rel)
                val ok = runCatching {
                    ParcelFileDescriptor.open(backupFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                        svc.writeFile(pfd, dest)
                    }
                }.getOrDefault(false)
                if (ok) restored++ else {
                    failed++
                    onLog("Gagal restore: ${e.rel}")
                }
            } else {
                val ok = runCatching { svc.deleteFile(dest) }.getOrDefault(false)
                if (ok) deleted++ else {
                    failed++
                    onLog("Gagal hapus: ${e.rel}")
                }
            }
        }

        store.installManifest(script.id).delete()
        store.installSlot(script.id).delete()
        onLog("Restore ${script.name}: $restored dikembalikan, $deleted dihapus, $failed gagal")
        return failed == 0
    }

    /**
     * Restores everything currently deployed and clears extracted content, so the next install
     * starts from a known-clean game and a known-clean cache. Backups are removed per script.
     */
    fun resetGame(svc: IFileService, assetsDir: String, onLog: (String) -> Unit): Boolean {
        val ids = installedIds()
        if (ids.isEmpty()) {
            onLog("Tidak ada script terpasang")
        }
        var allOk = true
        for (id in ids) {
            val entries = loadManifest(id)
            if (entries.isEmpty()) {
                store.installManifest(id).delete()
                continue
            }
            val script = SkinScript(id, id, File(ctx.filesDir, "scripts/$id"), 0, installed = true)
            allOk = restore(script, svc, assetsDir, onLog) && allOk
            File(ctx.filesDir, "scripts/$id").deleteRecursively()
        }
        store.clearDownloads()
        onLog("Reset selesai — aset game kembali seperti semula")
        return allOk
    }
}
