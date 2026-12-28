package com.dreverrse.shurascript.ui.bridge

import com.dreverrse.shurascript.ShuraApi
import com.dreverrse.shurascript.SkinScript
import com.dreverrse.shurascript.ui.theme.ElementalResolver
import com.dreverrse.shurascript.ui.theme.GenshinElement
import com.dreverrse.shurascript.ui.theme.WishRarity

/**
 * Represents a base skin slot on a hero that can be replaced by a script (e.g. Chou Basic -> Chou Kof).
 *
 * Today, Hermes's current ShuraApi deploys archive paths as packaged (targeting "basic" / default).
 * Additional slots (Elite / Special / Starlight) are modelled here so the UI already speaks the
 * exact handoff contract defined in docs/FRONTEND_TO_BACKEND.md and becomes live the moment
 * Hermes adds ShuraApi.replace(sourceSlotId, target, onLog).
 */
data class ReplaceSlot(
    val id: String,
    val label: String,
    val subtitle: String,
    val supportedByBackend: Boolean,
)

/**
 * Neat per-hero grouping shown in the Genshin Wardrobe grid.
 */
data class HeroWardrobe(
    val hero: String,
    val element: GenshinElement,
    val scripts: List<SkinScript>,
    val installedScripts: List<SkinScript>,
    val showcaseScript: SkinScript,
    val highestRarity: WishRarity,
) {
    val activeScript: SkinScript? get() = installedScripts.firstOrNull()
    val hasInstalled: Boolean get() = installedScripts.isNotEmpty()
    val skinCount: Int get() = scripts.size
}

/**
 * Single frontend-to-backend bridge communicating exclusively with Hermes's [ShuraApi].
 *
 * When Hermes adds native slot remapping (`ShuraApi.replace`, `ShuraApi.replaceSlots`,
 * `ShuraApi.restoreHero`), only this adapter needs to delegate to those methods.
 */
object HermesSkinBridge {

    const val CONTRACT_VERSION = "v1-wardrobe"
    const val DEFAULT_SLOT_ID = "basic"

    /**
     * Groups the flat catalog into clean, ordered per-hero wardrobes following Hermes's hero order.
     */
    fun buildWardrobes(
        catalog: List<SkinScript>,
        heroOrder: List<Pair<String, Int>>,
        shelf: List<SkinScript>,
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
            val displayHero = list.first().hero.trim()
            val sortedSkins = list.sortedWith(
                compareByDescending<SkinScript> { it.installed }
                    .thenByDescending { ElementalResolver.rarityFor(it).stars }
                    .thenBy { it.name.lowercase() },
            )
            val installed = sortedSkins.filter { it.installed }
            val showcase = installed.firstOrNull()
                ?: shelfByHero[key]
                ?: sortedSkins.first()
            val topRarity = sortedSkins
                .maxByOrNull { ElementalResolver.rarityFor(it).stars }
                ?.let { ElementalResolver.rarityFor(it) }
                ?: WishRarity.THREE_STAR

            HeroWardrobe(
                hero = displayHero,
                element = ElementalResolver.elementFor(displayHero, showcase.id),
                scripts = sortedSkins,
                installedScripts = installed,
                showcaseScript = showcase,
                highestRarity = topRarity,
            )
        }.sortedWith(
            compareByDescending<HeroWardrobe> { it.hasInstalled }
                .thenBy { rankMap[it.hero.lowercase()] ?: 10_000 }
                .thenByDescending { it.skinCount }
                .thenBy { it.hero.lowercase() },
        )
    }

    /**
     * Returns selectable source skin slots for [wardrobe], derived from the backend slot
     * metadata ([SkinScript.defaultSourceSlot] / [SkinScript.supportedSourceSlots]) so the UI
     * enables exactly what the backend can deploy.
     */
    fun sourceSlotsFor(wardrobe: HeroWardrobe): List<ReplaceSlot> {
        val supported = wardrobe.scripts.flatMap { it.supportedSourceSlots }.distinct()
        val labels = mapOf(
            "basic" to "Basic / Default",
            "elite" to "Elite",
            "special" to "Special / Starlight",
            "starlight" to "Starlight",
        )
        return listOf("basic", "elite", "special", "starlight").map { id ->
            val live = id in supported
            ReplaceSlot(
                id = id,
                label = labels.getValue(id),
                subtitle = if (live) {
                    "Siap di-replace langsung lewat backend Shura"
                } else {
                    "Menunggu remap slot ID dari backend Hermes"
                },
                supportedByBackend = live,
            )
        }
    }

    /**
     * Executes a clean per-hero skin replacement via Hermes's [ShuraApi]:
     * delegates to [ShuraApi.replace], which restores any other script on the same hero first,
     * then deploys [target] onto [sourceSlot]. Returns false for an unsupported slot.
     *
     * Must be called off the main thread (Dispatchers.IO).
     */
    fun replaceHeroSkin(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        sourceSlot: ReplaceSlot,
        target: SkinScript,
        onLog: (String) -> Unit,
    ): Boolean {
        if (!sourceSlot.supportedByBackend) {
            onLog("[Hermes Contract] Slot '${sourceSlot.label}' untuk ${wardrobe.hero} belum aktif di backend.")
            return false
        }
        return api.replace(sourceSlot.id, target, onLog)
    }

    /**
     * Restores all active skin scripts belonging to [wardrobe.hero] back to original MLBB Basic/Default.
     * Delegates to [ShuraApi.restoreHero]; must be called off the main thread (Dispatchers.IO).
     */
    fun restoreHero(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        onLog: (String) -> Unit,
    ): Boolean = api.restoreHero(wardrobe.hero, onLog)
}
