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
     * Returns selectable source skin slots for [hero].
     * Currently "basic" is live on Hermes's backend; extra slots are surfaced as planned contract
     * targets so Hermes's backend team can enable them seamlessly via `ShuraApi.replaceSlots`.
     */
    fun sourceSlotsFor(wardrobe: HeroWardrobe): List<ReplaceSlot> {
        val activeName = wardrobe.activeScript?.name
        return listOf(
            ReplaceSlot(
                id = DEFAULT_SLOT_ID,
                label = "Basic / Default",
                subtitle = if (activeName != null) {
                    "Saat ini diganti $activeName — akan otomatis di-swap rapi"
                } else {
                    "Siap di-replace langsung lewat backend Shura"
                },
                supportedByBackend = true,
            ),
            ReplaceSlot(
                id = "elite",
                label = "Elite",
                subtitle = "Menunggu remap slot ID dari backend Hermes",
                supportedByBackend = false,
            ),
            ReplaceSlot(
                id = "special",
                label = "Special / Starlight",
                subtitle = "Menunggu remap slot ID dari backend Hermes",
                supportedByBackend = false,
            ),
        )
    }

    /**
     * Executes a clean per-hero skin replacement via Hermes's [ShuraApi]:
     * 1. If another script is already installed on the same hero, restores it first so MLBB backups
     *    stay clean and never overlap.
     * 2. Installs the chosen [target] script.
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

        val othersOnHero = wardrobe.installedScripts.filter { it.id != target.id }
        if (othersOnHero.isNotEmpty()) {
            onLog("[Replace ${wardrobe.hero}] Merapikan skin lama sebelum pasang ${target.name}…")
            for (old in othersOnHero) {
                onLog("[Swap] Restore ${wardrobe.hero} · ${old.name} terlebih dahulu")
                val restored = api.restore(old, onLog)
                if (!restored) {
                    onLog("[Replace ${wardrobe.hero}] Gagal restore skin lama ${old.name}, dibatalkan demi keamanan backup.")
                    return false
                }
            }
        }

        onLog("[Replace ${wardrobe.hero}] ${sourceSlot.label} → ${target.name}")
        return api.install(target, onLog)
    }

    /**
     * Restores all active skin scripts belonging to [wardrobe.hero] back to original MLBB Basic/Default.
     * Must be called off the main thread (Dispatchers.IO).
     */
    fun restoreHero(
        api: ShuraApi,
        wardrobe: HeroWardrobe,
        onLog: (String) -> Unit,
    ): Boolean {
        if (wardrobe.installedScripts.isEmpty()) {
            onLog("[Restore ${wardrobe.hero}] Hero sudah memakai skin asli (Basic).")
            return true
        }
        onLog("[Restore ${wardrobe.hero}] Mengembalikan ${wardrobe.installedScripts.size} skin aktif ke asli…")
        var allOk = true
        for (active in wardrobe.installedScripts) {
            if (!api.restore(active, onLog)) {
                allOk = false
            }
        }
        return allOk
    }
}
