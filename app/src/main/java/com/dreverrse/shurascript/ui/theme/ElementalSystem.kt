package com.dreverrse.shurascript.ui.theme

import androidx.compose.ui.graphics.Color
import com.dreverrse.shurascript.SkinScript

/**
 * The seven elemental visions of Teyvat.
 * Every hero in the catalog resonates with a vivid elemental color palette so the library feels
 * alive, colorful, and effortlessly scannable.
 */
enum class GenshinElement(
    val label: String,
    val regionTag: String,
    val primary: Color,
    val glow: Color,
    val surfaceTint: Color,
    val border: Color,
    val onBadge: Color,
) {
    PYRO(
        label = "Pyro",
        regionTag = "Api",
        primary = Color(0xFFFF6B4A),
        glow = Color(0xFFFF9F5A),
        surfaceTint = Color(0xFF3A1E29),
        border = Color(0x99FF7A59),
        onBadge = Color(0xFFFFEFEA),
    ),
    HYDRO(
        label = "Hydro",
        regionTag = "Air",
        primary = Color(0xFF38BDF8),
        glow = Color(0xFF7DD3FC),
        surfaceTint = Color(0xFF152E4D),
        border = Color(0x9938BDF8),
        onBadge = Color(0xFFEAF7FF),
    ),
    ANEMO(
        label = "Anemo",
        regionTag = "Angin",
        primary = Color(0xFF3EE6B5),
        glow = Color(0xFF7CF5D0),
        surfaceTint = Color(0xFF13373B),
        border = Color(0x993EE6B5),
        onBadge = Color(0xFFE8FFF8),
    ),
    ELECTRO(
        label = "Electro",
        regionTag = "Petir",
        primary = Color(0xFFC084FC),
        glow = Color(0xFFE879F9),
        surfaceTint = Color(0xFF2E1C4F),
        border = Color(0x99C084FC),
        onBadge = Color(0xFFF8EEFF),
    ),
    DENDRO(
        label = "Dendro",
        regionTag = "Alam",
        primary = Color(0xFF84E042),
        glow = Color(0xFFBEF264),
        surfaceTint = Color(0xFF1D3822),
        border = Color(0x9984E042),
        onBadge = Color(0xFFF1FFE6),
    ),
    CRYO(
        label = "Cryo",
        regionTag = "Es",
        primary = Color(0xFF67E8F9),
        glow = Color(0xFFCFFAFE),
        surfaceTint = Color(0xFF16354C),
        border = Color(0x9967E8F9),
        onBadge = Color(0xFFECFEFF),
    ),
    GEO(
        label = "Geo",
        regionTag = "Bumi",
        primary = Color(0xFFF5BE4F),
        glow = Color(0xFFFDE047),
        surfaceTint = Color(0xFF3A2C16),
        border = Color(0x99F5BE4F),
        onBadge = Color(0xFFFFF8E6),
    ),
}

/**
 * Wish rarity tier derived strictly from the skin's display name for visual styling.
 */
enum class WishRarity(
    val stars: Int,
    val label: String,
    val startColor: Color,
    val endColor: Color,
    val badgeBg: Color,
    val textColor: Color,
) {
    FIVE_STAR(
        stars = 5,
        label = "5★ Legendaris",
        startColor = Color(0xFFF59E0B),
        endColor = Color(0xFFFDE68A),
        badgeBg = Color(0xFF423012),
        textColor = Color(0xFFFFE7A3),
    ),
    FOUR_STAR(
        stars = 4,
        label = "4★ Epik",
        startColor = Color(0xFF9333EA),
        endColor = Color(0xFFE879F9),
        badgeBg = Color(0xFF321A4F),
        textColor = Color(0xFFF3D4FF),
    ),
    THREE_STAR(
        stars = 3,
        label = "3★ Khusus",
        startColor = Color(0xFF0284C7),
        endColor = Color(0xFF67E8F9),
        badgeBg = Color(0xFF13304A),
        textColor = Color(0xFFD1F4FF),
    ),
}

object ElementalResolver {
    private val heroElementMap: Map<String, GenshinElement> = mapOf(
        // Pyro — blazing fighters, assassins & flame mages
        "valir" to GenshinElement.PYRO,
        "thamuz" to GenshinElement.PYRO,
        "dyrroth" to GenshinElement.PYRO,
        "balmond" to GenshinElement.PYRO,
        "chou" to GenshinElement.PYRO,
        "paquito" to GenshinElement.PYRO,
        "sun" to GenshinElement.PYRO,
        "masha" to GenshinElement.PYRO,
        "claude" to GenshinElement.PYRO,
        "clint" to GenshinElement.PYRO,
        "roger" to GenshinElement.PYRO,
        "martis" to GenshinElement.PYRO,
        "yin" to GenshinElement.PYRO,
        "yuzhong" to GenshinElement.PYRO,
        "yu zhong" to GenshinElement.PYRO,
        "zilong" to GenshinElement.PYRO,

        // Hydro — oceanic, celestial water, healers & support
        "kadita" to GenshinElement.HYDRO,
        "odette" to GenshinElement.HYDRO,
        "angela" to GenshinElement.HYDRO,
        "gloo" to GenshinElement.HYDRO,
        "bruno" to GenshinElement.HYDRO,
        "kagura" to GenshinElement.HYDRO,
        "freya" to GenshinElement.HYDRO,
        "layla" to GenshinElement.HYDRO,
        "natan" to GenshinElement.HYDRO,
        "cyclops" to GenshinElement.HYDRO,
        "bane" to GenshinElement.HYDRO,
        "yss" to GenshinElement.HYDRO,
        "yi sun-shin" to GenshinElement.HYDRO,

        // Anemo — wind-swift mobility, blades & aerial agility
        "vale" to GenshinElement.ANEMO,
        "fanny" to GenshinElement.ANEMO,
        "ling" to GenshinElement.ANEMO,
        "lancelot" to GenshinElement.ANEMO,
        "hayabusa" to GenshinElement.ANEMO,
        "hayabusha" to GenshinElement.ANEMO,
        "harith" to GenshinElement.ANEMO,
        "benedetta" to GenshinElement.ANEMO,
        "arlott" to GenshinElement.ANEMO,
        "joy" to GenshinElement.ANEMO,
        "julian" to GenshinElement.ANEMO,
        "xavier" to GenshinElement.ANEMO,
        "zhuxin" to GenshinElement.ANEMO,

        // Electro — lightning, twilight abyss, cyber & arcane burst
        "gusion" to GenshinElement.ELECTRO,
        "aamon" to GenshinElement.ELECTRO,
        "selena" to GenshinElement.ELECTRO,
        "lunox" to GenshinElement.ELECTRO,
        "alpha" to GenshinElement.ELECTRO,
        "saber" to GenshinElement.ELECTRO,
        "karrie" to GenshinElement.ELECTRO,
        "moskov" to GenshinElement.ELECTRO,
        "nolan" to GenshinElement.ELECTRO,
        "beatrix" to GenshinElement.ELECTRO,
        "brody" to GenshinElement.ELECTRO,
        "edith" to GenshinElement.ELECTRO,
        "johnson" to GenshinElement.ELECTRO,
        "lylia" to GenshinElement.ELECTRO,
        "helcurt" to GenshinElement.ELECTRO,
        "ixia" to GenshinElement.ELECTRO,
        "novaria" to GenshinElement.ELECTRO,
        "esmeralda" to GenshinElement.ELECTRO,

        // Dendro — forest, nature, spirits & marksmen
        "estes" to GenshinElement.DENDRO,
        "nana" to GenshinElement.DENDRO,
        "miya" to GenshinElement.DENDRO,
        "hanabi" to GenshinElement.DENDRO,
        "irithel" to GenshinElement.DENDRO,
        "melissa" to GenshinElement.DENDRO,
        "popol" to GenshinElement.DENDRO,
        "ruby" to GenshinElement.DENDRO,
        "vexana" to GenshinElement.DENDRO,
        "lesley" to GenshinElement.DENDRO,
        "akai" to GenshinElement.DENDRO,
        "change" to GenshinElement.DENDRO,
        "chang'e" to GenshinElement.DENDRO,

        // Cryo — frost, twilight moon, shadow feathers & mystic chill
        "franco" to GenshinElement.CRYO,
        "alice" to GenshinElement.CRYO,
        "cecilion" to GenshinElement.CRYO,
        "pharsa" to GenshinElement.CRYO,
        "granger" to GenshinElement.CRYO,
        "luo" to GenshinElement.CRYO,
        "gord" to GenshinElement.CRYO,
        "guinevere" to GenshinElement.CRYO,
        "leomord" to GenshinElement.CRYO,
        "aurora" to GenshinElement.CRYO,

        // Geo — golden paladins, earthen titans & sovereign warriors
        "aldous" to GenshinElement.GEO,
        "alucard" to GenshinElement.GEO,
        "argus" to GenshinElement.GEO,
        "badang" to GenshinElement.GEO,
        "fredrinn" to GenshinElement.GEO,
        "lapu" to GenshinElement.GEO,
        "minssithar" to GenshinElement.GEO,
        "terizla" to GenshinElement.GEO,
        "tigreal" to GenshinElement.GEO,
        "khaleed" to GenshinElement.GEO,
        "silvanna" to GenshinElement.GEO,
    )

    private val fiveStarKeywords = listOf(
        "collector", "legend", "kof", "prime", "allstar", "all star", "abyss",
        "zenith", "star wars", "jujutsu", "attack on titan", "mikasa", "levi",
        "hunter x hunter", "hxh", "hisoka", "killua", "gon", "saint seiya", "kungfu",
        "ducati", "sanrio", "kishin", "dawning star", "kakashi", "sanji", "11 11",
        "shura", "transformer", "metro zero",
    )

    private val fourStarKeywords = listOf(
        "epic", "zodiac", "zodiak", "starlight", "aspirant", "m1", "m5", "m6", "m7",
        "m world", "lucky box", "exorcist", "soul vessel", "mistbender",
        "neo beast", "neobeast", "lightborn", "dragon tamer", "venom", "v e n o m",
        "blazing", "sparkle", "clouds", "stun", "valentine", "echo", "blacklist",
        "bren", "onic", "mpl", "nexus", "ice talon", "butterfly", "lunar",
    )

    fun elementFor(hero: String, fallbackKey: String = ""): GenshinElement {
        val clean = hero.trim().lowercase()
        if (clean.isNotEmpty()) {
            heroElementMap[clean]?.let { return it }
        }
        val seed = (clean.ifEmpty { fallbackKey.lowercase() }).hashCode()
        val values = GenshinElement.entries
        val idx = ((seed % values.size) + values.size) % values.size
        return values[idx]
    }

    fun rarityFor(script: SkinScript): WishRarity {
        val lower = script.name.lowercase()
        if (fiveStarKeywords.any { lower.contains(it) }) return WishRarity.FIVE_STAR
        if (fourStarKeywords.any { lower.contains(it) }) return WishRarity.FOUR_STAR
        return WishRarity.THREE_STAR
    }
}
