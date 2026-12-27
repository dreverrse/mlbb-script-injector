package com.dreverrse.shurascript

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
    val builtin: Boolean = false,
    val hero: String = "",
    val sizeBytes: Long = 0L,
    /** Content files are on disk; bundled scripts are extracted on first use. */
    val ready: Boolean = true,
    val password: String = "",
)

/**
 * Script library fed by two sources:
 *  - bundled scripts (assets/library/index.json + one zip per script) listed straight from
 *    the index and extracted into private storage the first time they are installed;
 *  - user imports (ZIP or folder) copied into filesDir/scripts.
 */
class ScriptStore(private val ctx: Context) {
    private val scriptsDir = File(ctx.filesDir, "scripts")
    private val installsDir = File(ctx.filesDir, "installs")

    @Volatile private var index: BuiltinIndex? = null

    fun builtinIndex(): BuiltinIndex = index ?: run {
        val parsed = runCatching {
            ctx.assets.open("library/index.json").bufferedReader().use { BuiltinIndex.parse(it.readText()) }
        }.getOrDefault(BuiltinIndex(emptyList()))
        index = parsed
        parsed
    }

    fun list(): List<SkinScript> {
        val byId = LinkedHashMap<String, SkinScript>()

        for (entry in builtinIndex().entries) {
            val dir = File(scriptsDir, entry.id)
            val content = File(dir, "content")
            byId[entry.id] = SkinScript(
                id = entry.id,
                name = entry.name,
                dir = dir,
                fileCount = entry.fileCount,
                installed = installManifest(entry.id).exists(),
                builtin = true,
                hero = entry.hero,
                sizeBytes = entry.sizeBytes,
                ready = content.isDirectory && content.walkTopDown().any { it.isFile },
                password = entry.password,
            )
        }

        scriptsDir.listFiles().orEmpty()
            .filter { it.isDirectory && it.name !in byId }
            .mapNotNull { readMeta(it) }
            .forEach { byId[it.id] = it }

        return byId.values.sortedWith(
            compareByDescending<SkinScript> { it.installed }
                .thenByDescending { it.builtin }
                .thenBy { it.hero.ifBlank { it.name }.lowercase() }
        )
    }

    fun contentDir(script: SkinScript) = File(script.dir, "content")
    fun backupDir(id: String) = File(ctx.filesDir, "backups/$id")
    fun installManifest(id: String) = File(installsDir, "$id.json")

    /** Extracts a bundled script into private storage the first time it is used. */
    fun ensureContent(script: SkinScript): Result<File> = runCatching {
        val content = contentDir(script)
        if (content.isDirectory && content.walkTopDown().any { it.isFile }) return@runCatching content
        val entry = builtinIndex().entry(script.id) ?: return@runCatching content
        content.mkdirs()
        var count = 0
        ctx.assets.open(entry.zip).use { raw ->
            ZipInputStream(raw).use { zip ->
                var e = zip.nextEntry
                while (e != null) {
                    if (!e.isDirectory) {
                        val rel = ScriptLayout.normalize(e.name)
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
                    e = zip.nextEntry
                }
            }
        }
        if (count == 0) error("arsip bawaan kosong: ${script.name}")
        writeMeta(script.dir, script.name, builtin = true, hero = script.hero, password = script.password)
        content
    }

    private fun readMeta(dir: File): SkinScript? {
        val meta = File(dir, "meta.json")
        val json = if (meta.exists()) runCatching { JSONObject(meta.readText()) }.getOrNull() else null
        val content = File(dir, "content")
        val count = content.walkTopDown().count { it.isFile }
        return SkinScript(
            id = dir.name,
            name = json?.optString("name").orEmpty().ifBlank { dir.name },
            dir = dir,
            fileCount = count,
            installed = installManifest(dir.name).exists(),
            builtin = json?.optBoolean("builtin") ?: false,
            hero = json?.optString("hero").orEmpty(),
            ready = count > 0,
            password = json?.optString("password").orEmpty(),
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

    private fun writeMeta(
        dir: File,
        name: String,
        builtin: Boolean = false,
        hero: String = "",
        password: String = "",
    ) {
        val meta = JSONObject().put("name", name).put("added", System.currentTimeMillis())
        if (builtin) {
            meta.put("builtin", true).put("hero", hero)
            if (password.isNotBlank()) meta.put("password", password)
        }
        File(dir, "meta.json").writeText(meta.toString())
    }

    /** Drops install state; for bundled scripts the extracted copy goes too (index keeps the entry). */
    fun delete(id: String) {
        File(scriptsDir, id).deleteRecursively()
        backupDir(id).deleteRecursively()
        installManifest(id).delete()
    }
}

data class BuiltinEntry(
    val id: String,
    val name: String,
    val hero: String,
    val fileCount: Int,
    val sizeBytes: Long,
    val zip: String,
    val password: String = "",
)

class BuiltinIndex(val entries: List<BuiltinEntry>) {
    private val byId = entries.associateBy { it.id }

    fun entry(id: String): BuiltinEntry? = byId[id]

    val totalBytes: Long get() = entries.sumOf { it.sizeBytes }
    val heroes: Int get() = entries.map { it.hero }.filter { it.isNotBlank() }.distinct().size

    companion object {
        fun parse(text: String): BuiltinIndex {
            val root = JSONObject(text)
            val arr = root.optJSONArray("scripts") ?: return BuiltinIndex(emptyList())
            val out = ArrayList<BuiltinEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id")
                if (id.isBlank()) continue
                out.add(
                    BuiltinEntry(
                        id = id,
                        name = o.optString("name").ifBlank { id },
                        hero = o.optString("hero"),
                        fileCount = o.optInt("files"),
                        sizeBytes = o.optLong("size"),
                        zip = o.optString("zip").ifBlank { "library/$id.zip" },
                        password = o.optString("password"),
                    )
                )
            }
            return BuiltinIndex(out)
        }
    }
}
