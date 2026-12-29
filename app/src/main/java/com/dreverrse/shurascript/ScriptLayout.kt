package com.dreverrse.shurascript

/**
 * Pure path arithmetic for skin-script archives: which folder inside an extracted script
 * is the root that maps onto MLBB's assets directory, and which files sit under it.
 */
object ScriptLayout {
    private val MLBB_PACKAGES = listOf(
        "com.mobile.legends",
        "com.mobilelegends.mi",
        "com.mobile.legends.usa",
        "com.vng.mlbbvn",
        "com.mobile.legends.hwag",
        "com.mobile.legends.tap",
    )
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

    /** `hero_<code>_skin` plus an optional LOD suffix and `_add`, as MLBB ships it. */
    private val MODEL_BUNDLE = Regex("""^(hero_.+?)_skin((?:_(?:shadow_high|shadow_extlow|extlow|high))?)(?:_add)?$""")

    /** An existing skin tag such as `_skin02` inside a bundle name. */
    private val SKIN_TAG = Regex("""_skin\d{2}(?=_|$)""")

    /**
     * Remap deploy paths onto the skin variant for [slot] on [hero].
     *
     * Every archive in the library writes the hero's default-look names, so the base slot keeps them
     * untouched. Other slots rewrite the names the way MLBB addresses each skin: the default look is
     * `hero_<code>_skin`, the N-th skin is `hero_<code>_skinNN_*` (see [HeroSkinIndex]). Observed in
     * Mobaskin's per-slot packages for Novaria Collector (`Default` → `Starlight` / `Special`):
     *  - model bundles move onto the ordinal: `hero_jufa_skin.unity3d` → `hero_jufa_skin02_add.unity3d`,
     *    `hero_jufa_skin_high_add.unity3d` → `hero_jufa_skin02_high_add.unity3d`,
     *    transform models append instead: `hero_Novaria_bianshen_skin.unity3d` →
     *    `hero_Novaria_bianshen_skin_skin02_add.unity3d`;
     *  - skill/effect bundles get `_skinNN_add` appended (`Novaria_attack_bullet.unity3d` →
     *    `Novaria_attack_bullet_skin02_add.unity3d`), an existing `_skinNN_` tag is repointed;
     *  - the Basic-tier skin (ordinal 1) only swaps the model bundles, so skills stay plain.
     *
     * Heroes without that tier (or an unknown hero) are returned unchanged — the caller is expected
     * to refuse the slot first via [HeroSkinIndex.hasSlot].
     */
    fun remapForSlot(paths: List<String>, slot: String, hero: String = ""): List<String> {
        val canonical = paths.map(::canonicalizeAssetDir)
        val s = SkinSlots.normalize(slot)
        if (s == SkinSlots.BASIC) return canonical
        val ordinal = HeroSkinIndex.skinOrdinal(hero, s) ?: return canonical
        if (ordinal <= 0) return canonical
        val tag = "skin%02d".format(ordinal)
        return canonical.map { remapName(it, tag, ordinal) }
    }

    /**
     * Pairs each source path (relative to [root], matching the real extracted file on disk)
     * with its destination path under MLBB's assets folder (remapped when [slot] != basic).
     */
    fun deployPlan(
        paths: List<String>,
        root: String,
        slot: String,
        hero: String = "",
    ): List<Pair<String, String>> {
        val sources = deployPaths(paths, root)
        val dests = remapForSlot(sources, slot, hero)
        return sources.zip(dests)
    }

    /**
     * Renames one bundle for the skin [tag] (`skinNN`). Non-bundle files, audio/UI and bundles that
     * MLBB never varies per skin (`heroshow_*`) are left alone.
     */
    private fun remapName(path: String, tag: String, ordinal: Int): String {
        val slash = path.lastIndexOf('/')
        val dir = if (slash >= 0) path.substring(0, slash + 1) else ""
        val name = if (slash >= 0) path.substring(slash + 1) else path
        if (!name.endsWith(".unity3d")) return path
        if (!path.startsWith("Art/", ignoreCase = true)) return path
        val stem = name.removeSuffix(".unity3d")

        MODEL_BUNDLE.matchEntire(stem)?.let { m ->
            val head = m.groupValues[1]
            val mods = m.groupValues[2]
            return if (head.endsWith("_bianshen")) {
                // Transform models keep their own `_skin` token for skins 02+, and swap it for 01.
                if (ordinal == 1) "$dir${head}_${tag}${mods}_add.unity3d"
                else "$dir${head}_skin_${tag}${mods}_add.unity3d"
            } else "$dir${head}_${tag}${mods}_add.unity3d"
        }
        if (stem.startsWith("heroshow_")) return path
        if (ordinal == 1) return path
        if (SKIN_TAG.containsMatchIn(stem)) return "$dir${SKIN_TAG.replace(stem) { "_$tag" }}.unity3d"
        // Bundles that already carry their own `_add` are not per-skin variants; leave them.
        if (stem.endsWith("_add")) return path
        return "$dir${stem}_${tag}_add.unity3d"
    }
}
