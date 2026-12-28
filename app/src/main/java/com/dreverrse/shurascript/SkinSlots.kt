package com.dreverrse.shurascript

/**
 * A base skin slot on a hero that a script can replace ("basic", "elite", "special", "starlight").
 * Mirrors the slot descriptor in docs/FRONTEND_TO_BACKEND.md; the UI renders whatever
 * [SkinSlots.slotsFor] returns and enables a slot only when [supported] is true.
 */
data class HeroReplaceSlot(
    val id: String,
    val label: String,
    /** MLBB skin id used for asset remapping, when the catalog knows it. */
    val skinCode: String = "",
    val supported: Boolean = true,
)

/**
 * Slot arithmetic for the Replace contract (docs/FRONTEND_TO_BACKEND.md).
 *
 * Every archive in this library writes the hero's base asset paths, so "basic" is the only slot the
 * backend can really deploy. The other slots are still advertised (with supported = false) so the UI
 * can show them as planned instead of inventing them on its own.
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

    /** True when the backend can actually deploy a script onto this slot. */
    fun isSupported(slot: String): Boolean = normalize(slot) == BASIC

    /** Slots advertised for [hero]: every known slot, with `supported` reflecting the catalog. */
    fun slotsFor(hero: String, entries: List<BuiltinEntry>): List<HeroReplaceSlot> {
        val owned = entries.filter { it.hero.equals(hero.trim(), ignoreCase = true) }
        return LABELS.map { (id, label) ->
            val carrier = owned.firstOrNull { e -> id in e.supportedSlots.map(::normalize) }
            HeroReplaceSlot(
                id = id,
                label = label,
                skinCode = carrier?.skinId.orEmpty(),
                supported = owned.isNotEmpty() && isSupported(id) && carrier != null,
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
