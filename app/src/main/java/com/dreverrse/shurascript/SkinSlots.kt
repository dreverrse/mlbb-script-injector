package com.dreverrse.shurascript

/**
 * A base skin slot on a hero that a script can replace ("basic", "elite", "special", "starlight").
 * Mirrors the slot descriptor in docs/FRONTEND_TO_BACKEND.md; the UI renders whatever
 * [SkinSlots.slotsFor] returns and enables a slot only when [supported] is true.
 */
data class HeroReplaceSlot(
    val id: String,
    val label: String,
    /** Remap token for the skin variant, used when the backend rewrites asset names. */
    val skinCode: String = "",
    val supported: Boolean = true,
)

/**
 * Slot arithmetic for the Replace contract (docs/FRONTEND_TO_BACKEND.md).
 *
 * Every archive in this library writes the hero's base asset paths, so a script deployed onto a
 * non-basic slot is remapped (see [ScriptLayout.remapForSlot]) onto that skin variant: the owned
 * Starlight skin, for example, renders the deployed script's assets instead of the default look.
 * All four slots are therefore deployable; [isSupported] is true for every known slot.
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

    /** Remap token per slot: appended to asset bundle names so the mod lands on that variant. */
    private val SKIN_CODES = linkedMapOf(
        BASIC to "",
        "elite" to "elite",
        "special" to "special",
        "starlight" to "starlight",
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
     * True when the backend can deploy a script onto this slot. Every known slot is deployable:
     * non-basic slots get the archive's asset names remapped onto the matching skin variant.
     */
    fun isSupported(slot: String): Boolean = normalize(slot) in LABELS

    /** Remap token for [slot] ("" for the base slot); unknown slots fall back to their own id. */
    fun skinCode(slot: String): String {
        val s = normalize(slot)
        return SKIN_CODES[s] ?: s
    }

    /** Slots advertised for [hero]: every known slot, deployable whenever the hero has scripts. */
    fun slotsFor(hero: String, entries: List<BuiltinEntry>): List<HeroReplaceSlot> {
        val owned = entries.filter { it.hero.equals(hero.trim(), ignoreCase = true) }
        return LABELS.map { (id, label) ->
            HeroReplaceSlot(
                id = id,
                label = label,
                skinCode = skinCode(id),
                supported = owned.isNotEmpty() && isSupported(id),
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
