package com.dreverrse.shurascript

/**
 * Pure path arithmetic for skin-script archives: which folder inside an extracted script
 * is the root that maps onto MLBB's assets directory, and which files sit under it.
 */
object ScriptLayout {
    private val MLBB_PACKAGES = listOf("com.mobile.legends", "com.mobilelegends.mi")
    private val CONTENT_DIRS = setOf("Art", "UI", "Audio", "Scenes")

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
            val hit = norm.firstOrNull { it.contains(marker) }
            if (hit != null) return hit.substring(0, hit.indexOf(marker) + marker.length)
        }

        val counts = LinkedHashMap<String, Int>()
        for (p in norm) {
            val segs = p.split('/')
            val i = segs.indexOfFirst { it in CONTENT_DIRS }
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
}
