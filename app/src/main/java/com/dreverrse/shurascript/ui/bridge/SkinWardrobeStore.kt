package com.dreverrse.shurascript.ui.bridge

import com.dreverrse.shurascript.HeroReplaceSlot
import com.dreverrse.shurascript.ScriptSafety
import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import com.dreverrse.shurascript.ui.theme.MlbbRole
import com.dreverrse.shurascript.ui.theme.SkinTier

/**
 * Clean per-hero wardrobe model organized by MLBB role and active replacement state.
 */
data class HeroWardrobe(
    val heroKey: String,
    val rawHero: String,
    val displayName: String,
    val role: MlbbRole,
    val scripts: List<SkinScript>,
    val installedScripts: List<SkinScript>,
    val activeSlotId: String?,
    val showcaseScript: SkinScript,
    val highestTier: SkinTier,
) {
    val activeScript: SkinScript? get() = installedScripts.firstOrNull()
    val hasInstalled: Boolean get() = installedScripts.isNotEmpty()
    val skinCount: Int get() = scripts.size
}

/**
 * Coordinates hero grouping, slot discovery, skin replacement, and safety checks via [ShuraApi].
 */
object SkinWardrobeStore {

    fun buildWardrobes(
        catalog: List<SkinScript>,
        heroOrder: List<Pair<String, Int>>,
        shelf: List<SkinScript>,
        activeSlots: Map<String, Pair<String, String>>,
    ): List<HeroWardrobe> {
        val rankMap = HashMap<String, Int>(heroOrder.size)
        heroOrder.forEachIndexed { index, (heroName, _) ->
            rankMap[heroName.trim().lowercase()] = index
        }
        val shelfByHero = shelf
            .filter { it.hero.isNotBlank() }
            .associateBy { it.hero.trim().lowercase() }

        val grouped = LinkedHashMap<String, MutableList<SkinScript>>()
        for (script in catalog) {
            if (script.hero.isBlank()) continue
            val key = script.hero.trim().lowercase()
            grouped.getOrPut(key) { mutableListOf() }.add(script)
        }

        return grouped.entries.map { (key, list) ->
            val rawHero = list.first().hero.trim()
            val display = MlbbCatalogMeta.displayHeroName(rawHero)
            val sortedSkins = list.sortedWith(
                compareByDescending<SkinScript> { it.installed }
                    .thenByDescending { MlbbCatalogMeta.tierFor(it).rank }
                    .thenBy { it.name.lowercase() },
            )
            val installed = sortedSkins.filter { it.installed }
            val activePair = activeSlots[key]
            val showcase = installed.firstOrNull()
                ?: shelfByHero[key]
                ?: sortedSkins.first()
            val topTier = sortedSkins
                .maxByOrNull { MlbbCatalogMeta.tierFor(it).rank }
                ?.let { MlbbCatalogMeta.tierFor(it) }
                ?: SkinTier.SPECIAL

            HeroWardrobe(
                heroKey = key,
                rawHero = rawHero,
                displayName = display,
                role = MlbbCatalogMeta.roleFor(rawHero, showcase.id),
                scripts = sortedSkins,
                installedScripts = installed,
                activeSlotId = activePair?.first,
                showcaseScript = showcase,
                highestTier = topTier,
            )
        }.sortedWith(
            compareByDescending<HeroWardrobe> { it.hasInstalled }
                .thenBy { rankMap[it.heroKey] ?: 10_000 }
                .thenByDescending { it.skinCount }
                .thenBy { it.displayName.lowercase() },
        )
    }

    fun slotsFor(api: ShuraApi, wardrobe: HeroWardrobe): List<HeroReplaceSlot> =
        api.replaceSlots(wardrobe.rawHero)

    fun replaceSkin(
        api: ShuraApi,
        slotId: String,
        target: SkinScript,
        onLog: (String) -> Unit,
    ): Boolean = api.replace(slotId, target, onLog)

    fun restoreHero(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        onLog: (String) -> Unit,
    ): Boolean = api.restoreHero(wardrobe.rawHero, onLog)

    fun safetyFor(api: ShuraApi, script: SkinScript): ScriptSafety.Report =
        api.safetyReport(script)

    fun slotDisplayLabel(slotId: String?): String = when (slotId?.lowercase()) {
        null, "", "basic", "default" -> "Basic"
        "elite" -> "Elite"
        "special" -> "Special"
        "starlight" -> "Starlight"
        else -> slotId.replaceFirstChar { it.uppercase() }
    }
}
