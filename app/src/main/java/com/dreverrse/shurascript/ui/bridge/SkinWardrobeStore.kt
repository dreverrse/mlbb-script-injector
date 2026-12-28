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
 * Merges duplicate catalog spellings (e.g. Hayabusa + Hayabusha) into one canonical hero.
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
            val key = MlbbCatalogMeta.canonicalHeroKey(heroName)
            rankMap.putIfAbsent(key, index)
        }
        val shelfByHero = LinkedHashMap<String, SkinScript>()
        for (s in shelf) {
            if (s.hero.isBlank()) continue
            val key = MlbbCatalogMeta.canonicalHeroKey(s.hero)
            shelfByHero.putIfAbsent(key, s)
        }

        val grouped = LinkedHashMap<String, MutableList<SkinScript>>()
        for (script in catalog) {
            if (script.hero.isBlank()) continue
            val key = MlbbCatalogMeta.canonicalHeroKey(script.hero)
            grouped.getOrPut(key) { mutableListOf() }.add(script)
        }

        return grouped.entries.map { (key, list) ->
            // Prefer canonical spelling if present (e.g., "Hayabusa" over "Hayabusha")
            val primaryRaw = list.firstOrNull { it.hero.trim().lowercase() == key }?.hero?.trim()
                ?: list.first().hero.trim()
            val display = MlbbCatalogMeta.displayHeroName(primaryRaw)
            val sortedSkins = list.sortedWith(
                compareByDescending<SkinScript> { it.installed }
                    .thenByDescending { MlbbCatalogMeta.tierFor(it).rank }
                    .thenBy { MlbbCatalogMeta.displaySkinName(it).lowercase() },
            )
            val installed = sortedSkins.filter { it.installed }
            val activePair = list
                .map { it.hero.trim().lowercase() }
                .distinct()
                .firstNotNullOfOrNull { activeSlots[it] }
            val showcase = installed.firstOrNull()
                ?: shelfByHero[key]
                ?: sortedSkins.first()
            val topTier = sortedSkins
                .maxByOrNull { MlbbCatalogMeta.tierFor(it).rank }
                ?.let { MlbbCatalogMeta.tierFor(it) }
                ?: SkinTier.SPECIAL

            HeroWardrobe(
                heroKey = key,
                rawHero = primaryRaw,
                displayName = display,
                role = MlbbCatalogMeta.roleFor(primaryRaw, showcase.id),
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

    fun slotsFor(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        selectedScript: SkinScript? = null,
    ): List<HeroReplaceSlot> {
        val heroQuery = selectedScript?.hero?.trim()?.takeIf { it.isNotEmpty() } ?: wardrobe.rawHero
        return api.replaceSlots(heroQuery)
    }

    fun replaceSkin(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        slotId: String,
        target: SkinScript,
        onLog: (String) -> Unit,
    ): Boolean {
        // Restore any installed skin on merged spellings (e.g. Hayabusha vs Hayabusa) first
        val otherAliasInstalled = wardrobe.installedScripts.filter {
            it.id != target.id && !it.hero.equals(target.hero, ignoreCase = true)
        }
        for (old in otherAliasInstalled) {
            if (!api.restore(old, onLog)) return false
        }
        return api.replace(slotId, target, onLog)
    }

    fun restoreHero(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        onLog: (String) -> Unit,
    ): Boolean {
        val rawHeroes = wardrobe.installedScripts
            .map { it.hero.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf(wardrobe.rawHero) }
        var ok = true
        for (h in rawHeroes) {
            ok = api.restoreHero(h, onLog) && ok
        }
        return ok
    }

    fun safetyFor(api: ShuraApi, script: SkinScript): ScriptSafety.Report =
        api.safetyReport(script)

    fun effectiveRisk(report: ScriptSafety.Report): ScriptSafety.Risk {
        val br = ScriptSafety.banRisk(report)
        return if (br.ordinal > report.risk.ordinal) br else report.risk
    }

    fun slotDisplayLabel(slotId: String?): String = when (slotId?.lowercase()) {
        null, "", "basic", "default" -> "Basic"
        "elite" -> "Elite"
        "special" -> "Special"
        "starlight" -> "Starlight"
        else -> slotId.replaceFirstChar { it.uppercase() }
    }
}
