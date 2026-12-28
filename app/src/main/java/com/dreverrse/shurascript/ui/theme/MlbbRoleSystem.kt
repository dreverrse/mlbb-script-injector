package com.dreverrse.shurascript.ui.theme

import androidx.compose.ui.graphics.Color
import com.dreverrse.shurascript.SkinScript

/**
 * Latest official Mobile Legends: Bang Bang 5-lane role categories
 * (Jungler, EXP Lane, Mid Lane, Gold Lane, Roam) matching the modern MLBB role icons.
 */
enum class MlbbRole(
    val label: String,
    val primary: Color,
    val glow: Color,
    val surfaceTint: Color,
    val border: Color,
    val onBadge: Color,
) {
    JUNGLER(
        label = "Jungler",
        primary = Color(0xFF38BDF8),
        glow = Color(0xFF7CE8FF),
        surfaceTint = Color(0xFF132D48),
        border = Color(0x9938BDF8),
        onBadge = Color(0xFFEAF9FF),
    ),
    EXP_LANE(
        label = "EXP Lane",
        primary = Color(0xFFFF7646),
        glow = Color(0xFFFFA870),
        surfaceTint = Color(0xFF3A1E1E),
        border = Color(0x99FF7646),
        onBadge = Color(0xFFFFF0E9),
    ),
    MID_LANE(
        label = "Mid Lane",
        primary = Color(0xFFA855F7),
        glow = Color(0xFFD8A8FF),
        surfaceTint = Color(0xFF2B1B4A),
        border = Color(0x99A855F7),
        onBadge = Color(0xFFF6ECFF),
    ),
    GOLD_LANE(
        label = "Gold Lane",
        primary = Color(0xFFF5B731),
        glow = Color(0xFFFDE07A),
        surfaceTint = Color(0xFF382A14),
        border = Color(0x99F5B731),
        onBadge = Color(0xFFFFF8E3),
    ),
    ROAM(
        label = "Roam",
        primary = Color(0xFF34D399),
        glow = Color(0xFF6EE7B7),
        surfaceTint = Color(0xFF123630),
        border = Color(0x9934D399),
        onBadge = Color(0xFFE9FFF6),
    ),
}

/**
 * MLBB skin tier styling derived from the skin name.
 */
enum class SkinTier(
    val rank: Int,
    val label: String,
    val startColor: Color,
    val endColor: Color,
    val badgeBg: Color,
    val textColor: Color,
) {
    LEGEND(
        rank = 3,
        label = "Collector / Legend",
        startColor = Color(0xFFF59E0B),
        endColor = Color(0xFFFDE68A),
        badgeBg = Color(0xFF3E2D12),
        textColor = Color(0xFFFFE7A3),
    ),
    EPIC(
        rank = 2,
        label = "Epic / Limited",
        startColor = Color(0xFF9333EA),
        endColor = Color(0xFFE879F9),
        badgeBg = Color(0xFF31194D),
        textColor = Color(0xFFF3D4FF),
    ),
    SPECIAL(
        rank = 1,
        label = "Special",
        startColor = Color(0xFF0284C7),
        endColor = Color(0xFF67E8F9),
        badgeBg = Color(0xFF13304A),
        textColor = Color(0xFFD1F4FF),
    ),
}

object MlbbCatalogMeta {
    private val canonicalHeroAliases: Map<String, String> = mapOf(
        "hayabusha" to "hayabusa",
        "minssithar" to "minsitthar",
        "lapu" to "lapu-lapu",
        "luo" to "luo yi",
        "popol" to "popol and kupa",
        "change" to "chang'e",
        "yss" to "yi sun-shin",
        "yuzhong" to "yu zhong",
    )

    private val heroDisplayNames: Map<String, String> = mapOf(
        "chang'e" to "Chang'e",
        "change" to "Chang'e",
        "hayabusa" to "Hayabusa",
        "hayabusha" to "Hayabusa",
        "lapu-lapu" to "Lapu-Lapu",
        "lapu" to "Lapu-Lapu",
        "luo yi" to "Luo Yi",
        "luo" to "Luo Yi",
        "minsitthar" to "Minsitthar",
        "minssithar" to "Minsitthar",
        "popol and kupa" to "Popol & Kupa",
        "popol" to "Popol & Kupa",
        "yi sun-shin" to "Yi Sun-shin",
        "yss" to "Yi Sun-shin",
        "yu zhong" to "Yu Zhong",
        "yuzhong" to "Yu Zhong",
    )

    private val skinNameOverrides: Map<String, String> = mapOf(
        "script-skin-luo-yi-epic" to "Epic",
        "script-skin-lapu-lapu-collector" to "Collector",
        "script-skin-popol-kupa-collector" to "Collector",
        "script-skin-gloo-patrick-no-password-mediafire" to "Patrick",
        "kumpulan-script-skin-badang" to "Paket Skin",
        "script-skin-hayabusha-kakashi" to "Kakashi Hatake",
        "script-skin-layla-unity2019" to "Unity",
        "script-skin-joy-onic-ph-m6-world-championship" to "ONIC PH M6",
        "script-skin-lancelot-bren-esport" to "Bren Esports",
        "script-skin-dyrroth-v-e-n-o-m" to "V.E.N.O.M.",
        "script-skin-dyrroth-gon-hxh" to "HxH Gon",
        "script-skin-julian-hxh-kurapika" to "HxH Kurapika",
        "script-skin-harith-killua-hunter-x-hunter" to "HxH Killua",
        "script-skin-cecilion-hisoka" to "HxH Hisoka",
        "script-skin-gusion-11-11" to "11.11",
        "script-skin-hayabusa-shura" to "Shura (11.11)",
        "script-skin-fanny-attack-on-titan-mikasa" to "AoT Mikasa",
        "script-skin-martis-levi" to "AoT Levi",
        "script-skin-aurora-kof-revamp" to "KOF Revamp",
        "script-skin-alpha-legend-revenant-of-rose" to "Legend Revenant of Rose",
        "script-skin-bane-epic-soul-defiler" to "Epic Soul Defiler",
        "script-skin-ling-kungfu-panda-lord-shen" to "Kung Fu Panda",
        "script-skin-akai-kungfu-panda" to "Kung Fu Panda",
        "script-skin-selena-butterfly" to "Gothic Butterfly",
    )

    /**
     * Primary modern MLBB Lane Role for every hero in the catalog.
     */
    private val heroRoleMap: Map<String, MlbbRole> = mapOf(
        // Jungler
        "aamon" to MlbbRole.JUNGLER,
        "alpha" to MlbbRole.JUNGLER,
        "alucard" to MlbbRole.JUNGLER,
        "aulus" to MlbbRole.JUNGLER,
        "balmond" to MlbbRole.JUNGLER,
        "bane" to MlbbRole.JUNGLER,
        "barats" to MlbbRole.JUNGLER,
        "baxia" to MlbbRole.JUNGLER,
        "fanny" to MlbbRole.JUNGLER,
        "fredrinn" to MlbbRole.JUNGLER,
        "gusion" to MlbbRole.JUNGLER,
        "hanzo" to MlbbRole.JUNGLER,
        "harley" to MlbbRole.JUNGLER,
        "hayabusa" to MlbbRole.JUNGLER,
        "hayabusha" to MlbbRole.JUNGLER,
        "helcurt" to MlbbRole.JUNGLER,
        "joy" to MlbbRole.JUNGLER,
        "julian" to MlbbRole.JUNGLER,
        "karina" to MlbbRole.JUNGLER,
        "lancelot" to MlbbRole.JUNGLER,
        "leomord" to MlbbRole.JUNGLER,
        "ling" to MlbbRole.JUNGLER,
        "martis" to MlbbRole.JUNGLER,
        "nolan" to MlbbRole.JUNGLER,
        "roger" to MlbbRole.JUNGLER,
        "saber" to MlbbRole.JUNGLER,
        "suyou" to MlbbRole.JUNGLER,
        "yin" to MlbbRole.JUNGLER,
        "yss" to MlbbRole.JUNGLER,
        "yi sun-shin" to MlbbRole.JUNGLER,

        // EXP Lane
        "aldous" to MlbbRole.EXP_LANE,
        "alice" to MlbbRole.EXP_LANE,
        "argus" to MlbbRole.EXP_LANE,
        "arlott" to MlbbRole.EXP_LANE,
        "badang" to MlbbRole.EXP_LANE,
        "benedetta" to MlbbRole.EXP_LANE,
        "chou" to MlbbRole.EXP_LANE,
        "cici" to MlbbRole.EXP_LANE,
        "dyrroth" to MlbbRole.EXP_LANE,
        "edith" to MlbbRole.EXP_LANE,
        "esmeralda" to MlbbRole.EXP_LANE,
        "freya" to MlbbRole.EXP_LANE,
        "gatotkaca" to MlbbRole.EXP_LANE,
        "gloo" to MlbbRole.EXP_LANE,
        "guinevere" to MlbbRole.EXP_LANE,
        "hilda" to MlbbRole.EXP_LANE,
        "jawhead" to MlbbRole.EXP_LANE,
        "khaleed" to MlbbRole.EXP_LANE,
        "lapu" to MlbbRole.EXP_LANE,
        "lapu-lapu" to MlbbRole.EXP_LANE,
        "lukas" to MlbbRole.EXP_LANE,
        "masha" to MlbbRole.EXP_LANE,
        "minssithar" to MlbbRole.EXP_LANE,
        "minsitthar" to MlbbRole.EXP_LANE,
        "paquito" to MlbbRole.EXP_LANE,
        "phoveus" to MlbbRole.EXP_LANE,
        "ruby" to MlbbRole.EXP_LANE,
        "silvanna" to MlbbRole.EXP_LANE,
        "sun" to MlbbRole.EXP_LANE,
        "terizla" to MlbbRole.EXP_LANE,
        "thamuz" to MlbbRole.EXP_LANE,
        "uranus" to MlbbRole.EXP_LANE,
        "x.borg" to MlbbRole.EXP_LANE,
        "yuzhong" to MlbbRole.EXP_LANE,
        "yu zhong" to MlbbRole.EXP_LANE,
        "zilong" to MlbbRole.EXP_LANE,

        // Mid Lane
        "aurora" to MlbbRole.MID_LANE,
        "cecilion" to MlbbRole.MID_LANE,
        "change" to MlbbRole.MID_LANE,
        "chang'e" to MlbbRole.MID_LANE,
        "cyclops" to MlbbRole.MID_LANE,
        "eudora" to MlbbRole.MID_LANE,
        "faramis" to MlbbRole.MID_LANE,
        "gord" to MlbbRole.MID_LANE,
        "harith" to MlbbRole.MID_LANE,
        "kadita" to MlbbRole.MID_LANE,
        "kagura" to MlbbRole.MID_LANE,
        "lunox" to MlbbRole.MID_LANE,
        "luo" to MlbbRole.MID_LANE,
        "luo yi" to MlbbRole.MID_LANE,
        "lylia" to MlbbRole.MID_LANE,
        "nana" to MlbbRole.MID_LANE,
        "novaria" to MlbbRole.MID_LANE,
        "odette" to MlbbRole.MID_LANE,
        "pharsa" to MlbbRole.MID_LANE,
        "selena" to MlbbRole.MID_LANE,
        "vale" to MlbbRole.MID_LANE,
        "valentina" to MlbbRole.MID_LANE,
        "valir" to MlbbRole.MID_LANE,
        "vexana" to MlbbRole.MID_LANE,
        "xavier" to MlbbRole.MID_LANE,
        "yve" to MlbbRole.MID_LANE,
        "zhask" to MlbbRole.MID_LANE,
        "zhuxin" to MlbbRole.MID_LANE,

        // Gold Lane
        "beatrix" to MlbbRole.GOLD_LANE,
        "brody" to MlbbRole.GOLD_LANE,
        "bruno" to MlbbRole.GOLD_LANE,
        "claude" to MlbbRole.GOLD_LANE,
        "clint" to MlbbRole.GOLD_LANE,
        "granger" to MlbbRole.GOLD_LANE,
        "hanabi" to MlbbRole.GOLD_LANE,
        "irithel" to MlbbRole.GOLD_LANE,
        "ixia" to MlbbRole.GOLD_LANE,
        "karrie" to MlbbRole.GOLD_LANE,
        "kimmy" to MlbbRole.GOLD_LANE,
        "layla" to MlbbRole.GOLD_LANE,
        "lesley" to MlbbRole.GOLD_LANE,
        "melissa" to MlbbRole.GOLD_LANE,
        "miya" to MlbbRole.GOLD_LANE,
        "moskov" to MlbbRole.GOLD_LANE,
        "natan" to MlbbRole.GOLD_LANE,
        "popol" to MlbbRole.GOLD_LANE,
        "popol and kupa" to MlbbRole.GOLD_LANE,
        "wanwan" to MlbbRole.GOLD_LANE,

        // Roam
        "akai" to MlbbRole.ROAM,
        "angela" to MlbbRole.ROAM,
        "atlas" to MlbbRole.ROAM,
        "belerick" to MlbbRole.ROAM,
        "carmilla" to MlbbRole.ROAM,
        "chip" to MlbbRole.ROAM,
        "diggie" to MlbbRole.ROAM,
        "estes" to MlbbRole.ROAM,
        "floryn" to MlbbRole.ROAM,
        "franco" to MlbbRole.ROAM,
        "grock" to MlbbRole.ROAM,
        "hylos" to MlbbRole.ROAM,
        "johnson" to MlbbRole.ROAM,
        "kaja" to MlbbRole.ROAM,
        "khufra" to MlbbRole.ROAM,
        "lolita" to MlbbRole.ROAM,
        "mathilda" to MlbbRole.ROAM,
        "minotaur" to MlbbRole.ROAM,
        "natalia" to MlbbRole.ROAM,
        "rafaela" to MlbbRole.ROAM,
        "tigreal" to MlbbRole.ROAM,
    )

    private val legendKeywords = listOf(
        "collector", "legend", "kof", "prime", "allstar", "all star", "abyss",
        "zenith", "star wars", "jujutsu", "attack on titan", "mikasa", "levi",
        "hunter x hunter", "hxh", "hisoka", "killua", "gon", "saint seiya", "kungfu",
        "ducati", "sanrio", "kishin", "dawning star", "kakashi", "sanji", "11 11",
        "shura", "transformer", "metro zero", "sword master",
    )

    private val epicKeywords = listOf(
        "epic", "zodiac", "zodiak", "starlight", "aspirant", "m1", "m5", "m6", "m7",
        "m world", "lucky box", "exorcist", "soul vessel", "mistbender",
        "neo beast", "neobeast", "lightborn", "dragon tamer", "venom", "v e n o m",
        "blazing", "sparkle", "clouds", "stun", "valentine", "echo", "blacklist",
        "bren", "onic", "mpl", "nexus", "ice talon", "butterfly", "lunar", "lifeguard",
    )

    fun canonicalHeroKey(rawHero: String): String {
        val clean = rawHero.trim().lowercase()
        return canonicalHeroAliases[clean] ?: clean
    }

    fun displayHeroName(rawHero: String): String {
        val clean = rawHero.trim()
        if (clean.isEmpty()) return "Custom"
        val key = canonicalHeroKey(clean)
        return heroDisplayNames[key] ?: heroDisplayNames[clean.lowercase()] ?: clean
    }

    fun displaySkinName(script: SkinScript): String {
        skinNameOverrides[script.id]?.let { return it }
        return when (script.name.trim().lowercase()) {
            "kof" -> "KOF"
            "zodiak" -> "Zodiac"
            "allstar", "all star" -> "ALLSTAR"
            "mpl" -> "MPL"
            "mpl hydromancer" -> "MPL Hydromancer"
            "neobeast", "neo beast" -> "NeoBeast"
            "stun" -> "S.T.U.N."
            "venom", "v e n o m" -> "V.E.N.O.M."
            "legends" -> "Legend"
            else -> script.name.trim()
        }
    }

    fun roleFor(hero: String, fallbackKey: String = ""): MlbbRole {
        val key = canonicalHeroKey(hero)
        if (key.isNotEmpty()) {
            heroRoleMap[key]?.let { return it }
        }
        val clean = hero.trim().lowercase()
        if (clean.isNotEmpty()) {
            heroRoleMap[clean]?.let { return it }
        }
        val seed = (key.ifEmpty { fallbackKey.lowercase() }).hashCode()
        val roles = MlbbRole.entries
        val idx = ((seed % roles.size) + roles.size) % roles.size
        return roles[idx]
    }

    fun tierFor(script: SkinScript): SkinTier {
        val lower = script.name.lowercase()
        if (legendKeywords.any { lower.contains(it) }) return SkinTier.LEGEND
        if (epicKeywords.any { lower.contains(it) }) return SkinTier.EPIC
        return SkinTier.SPECIAL
    }

    fun scriptTypeLabel(type: String): String = when (type.trim().lowercase()) {
        "skin", "" -> "Skin"
        "button" -> "Tombol"
        "walkanim" -> "Animasi"
        "effect" -> "Efek"
        "emote" -> "Emote"
        "map" -> "Map"
        else -> type.replaceFirstChar { it.uppercase() }
    }
}
