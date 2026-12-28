package com.dreverrse.shurascript

/**
 * A base skin slot on a hero that a script can replace ("basic", "elite", "special", "starlight").
 * Mirrors the slot descriptor in docs/FRONTEND_TO_BACKEND.md; the UI renders whatever
 * [SkinSlots.slotsFor] returns and enables a slot only when [supported] is true.
 */
data class HeroReplaceSlot(
    val id: String,
    val label: String,
    /** `skinNN` ordinal tag MLBB uses for this hero's skin ("" for the default look). */
    val skinCode: String = "",
    val supported: Boolean = true,
)

/**
 * Slot arithmetic for the Replace contract (docs/FRONTEND_TO_BACKEND.md).
 *
 * The library's archives write the hero's default-look asset paths, so the `basic` slot deploys
 * them as-is and every other slot is remapped onto that skin's ordinal (`skinNN`) — see
 * [ScriptLayout.remapForSlot] and [HeroSkinIndex]. A slot is deployable for a hero only when the
 * hero actually has that tier; offering a slot that cannot be renamed would write dead files.
 */
object SkinSlots {

    const val BASIC = "basic"

    /** Labels per slot id, in display order. */
    private val LABELS = linkedMapOf(
        BASIC to "Basic (Default)",
        "elite" to "Elite",
        "special" to "Special",
        "starlight" to "Starlight",
    )

    private val ALIASES = mapOf(
        "basic" to BASIC,
        "base" to BASIC,
        "default" to BASIC,
        "basic (default)" to BASIC,
        "basic/default" to BASIC,
    )

    /** Canonical slot id for whatever the caller passes; unknown input is returned trimmed/lowercased. */
    fun normalize(raw: String): String {
        val key = raw.trim().lowercase()
        return ALIASES[key] ?: key
    }

    /** All known slot ids, in display order — the slots an archive may be deployed onto. */
    fun allSlots(): List<String> = LABELS.keys.toList()

    /**
     * True when the slot id is one the backend knows. Whether a given hero can actually take it is
     * decided per hero by [HeroSkinIndex.hasSlot] (used by [slotsFor] and the installer).
     */
    fun isSupported(slot: String): Boolean = normalize(slot) in LABELS

    /** Ordinal tag for [slot] on [hero] (`skinNN`), or "" for the default look / unknown tier. */
    fun skinCode(hero: String, slot: String): String {
        val ordinal = HeroSkinIndex.skinOrdinal(hero, slot) ?: return ""
        return if (ordinal <= 0) "" else "skin%02d".format(ordinal)
    }

    /** Slots advertised for [hero]: every known slot, deployable when the hero has that tier. */
    fun slotsFor(hero: String, entries: List<BuiltinEntry>): List<HeroReplaceSlot> {
        val owned = entries.filter { it.hero.equals(hero.trim(), ignoreCase = true) }
        return LABELS.map { (id, label) ->
            HeroReplaceSlot(
                id = id,
                label = label,
                skinCode = skinCode(hero, id),
                supported = owned.isNotEmpty() && isSupported(id) && HeroSkinIndex.hasSlot(hero, id),
            )
        }
    }

    /**
     * Active replacement per hero: hero (lowercase) -> (slotId, scriptId).
     * [slotById] is the installed script id -> slot map the caller read off disk; ids that are not
     * part of [entries] (a user import, or a script that vanished from the catalog) are skipped.
     */
    fun activeMap(
        entries: List<BuiltinEntry>,
        slotById: Map<String, String>,
    ): Map<String, Pair<String, String>> {
        val byId = entries.associateBy { it.id }
        val out = LinkedHashMap<String, Pair<String, String>>()
        for ((scriptId, slot) in slotById.entries.sortedBy { it.key }) {
            val hero = byId[scriptId]?.hero?.trim()?.lowercase().orEmpty()
            if (hero.isEmpty()) continue
            out.putIfAbsent(hero, normalize(slot) to scriptId)
        }
        return out
    }
}
