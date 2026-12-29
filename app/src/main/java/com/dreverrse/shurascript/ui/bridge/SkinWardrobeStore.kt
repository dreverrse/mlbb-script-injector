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
 * Merges duplicate catalog spellings (e.g. Hayabusa + Hayabusha, Yi Sun Shin + Yss).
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
 * Groups multiple per-source-skin variants of the same target skin (e.g. "Default - Avatar Aang",
 * "Elite - Avatar Aang", "Starlight - Avatar Aang") into one clean selectable target skin group.
 */
data class TargetSkinGroup(
    val key: String,
    val targetName: String,
    val variants: List<SkinVariantOption>,
    val representative: SkinScript,
) {
    val isInstalled: Boolean get() = variants.any { it.script.installed }
    val hasMultipleSources: Boolean get() = variants.size > 1
}

data class SkinVariantOption(
    val script: SkinScript,
    val dedicatedSourceLabel: String?,
)

/**
 * Coordinates hero grouping, real-time slot discovery, skin replacement, and safety checks via [ShuraApi].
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

    /**
     * Groups a hero's scripts by clean Target Skin name so dedicated per-source archives
     * (e.g. Default/Elite/Starlight -> Avatar Aang) appear as one skin with real source-skin pills.
     */
    fun groupTargetSkins(wardrobe: HeroWardrobe): List<TargetSkinGroup> {
        val buckets = LinkedHashMap<String, MutableList<SkinVariantOption>>()
        val displayNames = HashMap<String, String>()

        for (script in wardrobe.scripts) {
            val dedicated = MlbbCatalogMeta.parseDedicatedReplace(script)
            val targetLabel = dedicated?.second ?: MlbbCatalogMeta.displaySkinName(script)
            val normKey = targetLabel
                .lowercase()
                .replace(Regex("""[^a-z0-9]+"""), " ")
                .trim()
                .ifEmpty { script.id }

            displayNames.putIfAbsent(normKey, targetLabel)
            buckets.getOrPut(normKey) { mutableListOf() }
                .add(SkinVariantOption(script = script, dedicatedSourceLabel = dedicated?.first))
        }

        return buckets.entries.map { (k, rawVariants) ->
            val sortedVariants = rawVariants.sortedWith(
                compareByDescending<SkinVariantOption> { it.script.installed }
                    .thenBy { sourceOrder(it.dedicatedSourceLabel) }
                    .thenBy { (it.dedicatedSourceLabel ?: "").lowercase() },
            )
            val rep = sortedVariants.firstOrNull { it.script.installed }?.script
                ?: sortedVariants.firstOrNull { it.dedicatedSourceLabel == null }?.script
                ?: sortedVariants.first().script
            TargetSkinGroup(
                key = k,
                targetName = displayNames[k] ?: MlbbCatalogMeta.displaySkinName(rep),
                variants = sortedVariants,
                representative = rep,
            )
        }.sortedWith(
            compareByDescending<TargetSkinGroup> { it.isInstalled }
                .thenByDescending { it.variants.size }
                .thenBy { it.targetName.lowercase() },
        )
    }

    private fun sourceOrder(label: String?): Int {
        if (label == null) return 0
        val low = label.lowercase()
        return when {
            low.startsWith("default") -> 1
            low.startsWith("basic") -> 2
            low.startsWith("elite") -> 3
            low.startsWith("special") -> 4
            low.startsWith("starlight") -> 5
            low.startsWith("season") -> 6
            low.startsWith("epic") -> 7
            else -> 8
        }
    }

    /**
     * Returns ONLY the real MLBB base skin slots this hero actually owns (`supported == true`).
     * Never exposes non-existent tiers (e.g. Starlight on a hero that has no Starlight skin).
     */
    fun supportedSlotsFor(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        selectedScript: SkinScript? = null,
    ): List<HeroReplaceSlot> {
        val heroQuery = selectedScript?.hero?.trim()?.takeIf { it.isNotEmpty() } ?: wardrobe.rawHero
        val real = api.replaceSlots(heroQuery).filter { it.supported }
        return real.ifEmpty {
            listOf(HeroReplaceSlot(id = "basic", label = "Basic (Default)", supported = true))
        }
    }

    fun replaceSkin(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        slotId: String,
        target: SkinScript,
        onLog: (String) -> Unit,
    ): Boolean {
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
