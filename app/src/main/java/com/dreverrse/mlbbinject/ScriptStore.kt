package com.dreverrse.mlbbinject

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipInputStream

data class SkinScript(
    val id: String,
    val name: String,
    val dir: File,
    val fileCount: Int,
    val installed: Boolean,
)

class ScriptStore(private val ctx: Context) {
    private val scriptsDir = File(ctx.filesDir, "scripts")
    private val installsDir = File(ctx.filesDir, "installs")

    fun list(): List<SkinScript> =
        scriptsDir.listFiles().orEmpty()
            .filter { it.isDirectory }
            .mapNotNull { readMeta(it) }
            .sortedByDescending { it.name.lowercase() }

    fun contentDir(script: SkinScript) = File(script.dir, "content")
    fun backupDir(id: String) = File(ctx.filesDir, "backups/$id")
    fun installManifest(id: String) = File(installsDir, "$id.json")

    private fun readMeta(dir: File): SkinScript? {
        val meta = File(dir, "meta.json")
        val name = if (meta.exists()) {
            runCatching { JSONObject(meta.readText()).optString("name") }.getOrDefault("")
        } else ""
        val content = File(dir, "content")
        val count = content.walkTopDown().count { it.isFile }
        return SkinScript(
            id = dir.name,
            name = name.ifBlank { dir.name },
            dir = dir,
            fileCount = count,
            installed = installManifest(dir.name).exists(),
        )
    }

    private fun newId(): String = "s" + System.currentTimeMillis().toString(36)

    private fun sanitize(name: String): String =
        name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60).ifBlank { "script" }

    fun importZip(uri: Uri, displayName: String): Result<SkinScript> = runCatching {
        val id = newId()
        val dir = File(scriptsDir, id)
        val content = File(dir, "content").apply { mkdirs() }
        var count = 0

        ctx.contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(raw).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val rel = ScriptLayout.normalize(entry.name)
                        if (rel != null) {
                            val out = File(content, rel)
                            if (out.canonicalPath.startsWith(content.canonicalPath)) {
                                out.parentFile?.mkdirs()
                                out.outputStream().use { zip.copyTo(it) }
                                count++
                            }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        } ?: error("tidak bisa membuka $uri")

        if (count == 0) error("arsip kosong")
        writeMeta(dir, sanitize(displayName.removeSuffix(".zip").removeSuffix(".ZIP")))
        readMeta(dir) ?: error("gagal menulis meta")
    }

    fun importFolder(treeUri: Uri): Result<SkinScript> = runCatching {
        val tree = DocumentFile.fromTreeUri(ctx, treeUri) ?: error("folder tidak terbaca")
        val id = newId()
        val dir = File(scriptsDir, id)
        val content = File(dir, "content").apply { mkdirs() }
        val count = copyTree(tree, content, 0)
        if (count == 0) error("folder kosong")
        writeMeta(dir, sanitize(tree.name ?: "script"))
        readMeta(dir) ?: error("gagal menulis meta")
    }

    private fun copyTree(node: DocumentFile, dest: File, depth: Int): Int {
        if (depth > 12) return 0
        var count = 0
        for (child in node.listFiles()) {
            val name = child.name?.let { ScriptLayout.normalize(it) } ?: continue
            val out = File(dest, name)
            if (child.isDirectory) {
                out.mkdirs()
                count += copyTree(child, out, depth + 1)
            } else {
                out.parentFile?.mkdirs()
                ctx.contentResolver.openInputStream(child.uri)?.use { input ->
                    out.outputStream().use { input.copyTo(it) }
                    count++
                }
            }
        }
        return count
    }

    private fun writeMeta(dir: File, name: String) {
        val meta = JSONObject().put("name", name).put("added", System.currentTimeMillis())
        File(dir, "meta.json").writeText(meta.toString())
    }

    fun delete(id: String) {
        File(scriptsDir, id).deleteRecursively()
        backupDir(id).deleteRecursively()
        installManifest(id).delete()
    }
}
