package com.dreverrse.shurascript

/**
 * Pure path arithmetic for skin-script archives: which folder inside an extracted script
 * is the root that maps onto MLBB's assets directory, and which files sit under it.
 */
object ScriptLayout {
    private val MLBB_PACKAGES = listOf("com.mobile.legends", "com.mobilelegends.mi")
    private val CONTENT_DIRS_CANONICAL = mapOf(
        "art" to "Art",
        "ui" to "UI",
        "audio" to "Audio",
        "scenes" to "Scenes",
    )

    /** Normalised candidate path, or null when it is absolute or climbs out of the tree. */
    fun normalize(path: String): String? {
        if (path.startsWith("/")) return null
        val p = path.replace('\\', '/').trim('/')
        if (p.isEmpty()) return null
        if (p.split('/').any { it == ".." || it == "." }) return null
        return p
    }

    /**
     * Returns the prefix (trailing slash kept; "" when the archive root is the content root)
     * that should be stripped before deploying onto the game's assets folder.
     */
    fun detectRoot(paths: List<String>): String {
        val norm = paths.mapNotNull { normalize(it) }
        if (norm.isEmpty()) return ""

        for (pkg in MLBB_PACKAGES) {
            val marker = "Android/data/$pkg/files/dragon2017/assets/"
            val hit = norm.firstOrNull { it.contains(marker, ignoreCase = true) }
            if (hit != null) {
                val idx = hit.indexOf(marker, ignoreCase = true)
                return hit.substring(0, idx + marker.length)
            }
        }

        val counts = LinkedHashMap<String, Int>()
        for (p in norm) {
            val segs = p.split('/')
            val i = segs.indexOfFirst { it.lowercase() in CONTENT_DIRS_CANONICAL }
            if (i >= 0) {
                val candidate = if (i == 0) "" else segs.subList(0, i).joinToString("/") + "/"
                counts[candidate] = (counts[candidate] ?: 0) + 1
            }
        }
        return counts.entries
            .sortedWith(compareBy({ -it.value }, { it.key.length }))
            .firstOrNull()?.key ?: ""
    }

    /** Relative paths to deploy, with `root` stripped. Order is stable. */
    fun deployPaths(paths: List<String>, root: String): List<String> =
        paths.mapNotNull { normalize(it) }
            .filter { it.startsWith(root) && it.length > root.length }
            .map { it.removePrefix(root) }
            .filter { it.isNotEmpty() }
            .sorted()

    /**
     * Canonicalises the top-level MLBB asset directory casing (`art/` -> `Art/`, `ui/` -> `UI/`,
     * `audio/` -> `Audio/`, `scenes/` -> `Scenes/`) so archives created on case-insensitive OSes
     * land in the exact directory Android's case-sensitive filesystem expects.
     */
    fun canonicalizeAssetDir(relPath: String): String {
        val slash = relPath.indexOf('/')
        if (slash <= 0) return relPath
        val first = relPath.substring(0, slash)
        val canonical = CONTENT_DIRS_CANONICAL[first.lowercase()] ?: return relPath
        return if (first == canonical) relPath else canonical + relPath.substring(slash)
    }

    /**
     * Remap deploy paths onto the skin variant for [slot]. The base slot keeps the archive's own
     * names; other slots get the skin token appended before the file extension so the mod's assets
     * land on that variant — e.g. `Art/android/h/hero_kongfu_skin.unity3d` becomes
     * `Art/android/h/hero_kongfu_skin_starlight.unity3d` for the Starlight slot.
     */
    fun remapForSlot(paths: List<String>, slot: String): List<String> {
        val canonical = paths.map(::canonicalizeAssetDir)
        val s = SkinSlots.normalize(slot)
        if (s == SkinSlots.BASIC) return canonical
        val token = SkinSlots.skinCode(s)
        if (token.isBlank()) return canonical
        return canonical.map { remapName(it, token) }
    }

    /**
     * Pairs each source path (relative to [root], matching the real extracted file on disk)
     * with its destination path under MLBB's assets folder (remapped when [slot] != basic).
     */
    fun deployPlan(paths: List<String>, root: String, slot: String): List<Pair<String, String>> {
        val sources = deployPaths(paths, root)
        val dests = remapForSlot(sources, slot)
        return sources.zip(dests)
    }

    /** Insert `_$token` before the final extension of a path's file name (directory kept). */
    private fun remapName(path: String, token: String): String {
        val slash = path.lastIndexOf('/')
        val dir = if (slash >= 0) path.substring(0, slash + 1) else ""
        val name = if (slash >= 0) path.substring(slash + 1) else path
        val dot = name.lastIndexOf('.')
        return if (dot > 0) "$dir${name.substring(0, dot)}_$token${name.substring(dot)}"
        else "$dir${name}_$token"
    }
}
