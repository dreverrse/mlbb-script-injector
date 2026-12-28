package com.dreverrse.shurascript.ui.theme

import androidx.compose.ui.graphics.Color
import com.dreverrse.shurascript.SkinScript

/**
 * Official Mobile Legends: Bang Bang hero roles paired with vibrant, distinct accent palettes.
 */
enum class MlbbRole(
    val label: String,
    val primary: Color,
    val glow: Color,
    val surfaceTint: Color,
    val border: Color,
    val onBadge: Color,
) {
    ASSASSIN(
        label = "Assassin",
        primary = Color(0xFFF43F8E),
        glow = Color(0xFFFF7ABA),
        surfaceTint = Color(0xFF391730),
        border = Color(0x99F43F8E),
        onBadge = Color(0xFFFFEAF4),
    ),
    FIGHTER(
        label = "Fighter",
        primary = Color(0xFFFF7646),
        glow = Color(0xFFFFA870),
        surfaceTint = Color(0xFF3A1E1E),
        border = Color(0x99FF7646),
        onBadge = Color(0xFFFFF0E9),
    ),
    MAGE(
        label = "Mage",
        primary = Color(0xFFA855F7),
        glow = Color(0xFFD8A8FF),
        surfaceTint = Color(0xFF2B1B4A),
        border = Color(0x99A855F7),
        onBadge = Color(0xFFF6ECFF),
    ),
    MARKSMAN(
        label = "Marksman",
        primary = Color(0xFFF5B731),
        glow = Color(0xFFFDE07A),
        surfaceTint = Color(0xFF382A14),
        border = Color(0x99F5B731),
        onBadge = Color(0xFFFFF8E3),
    ),
    TANK(
        label = "Tank",
        primary = Color(0xFF38BDF8),
        glow = Color(0xFF7DD3FC),
        surfaceTint = Color(0xFF142D49),
        border = Color(0x9938BDF8),
        onBadge = Color(0xFFEAF7FF),
    ),
    SUPPORT(
        label = "Support",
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
    /**
     * Merges alternate spellings from the catalog (e.g. "Hayabusha" -> "hayabusa")
     * so every hero appears once cleanly in the UI.
     */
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

    /**
     * Exact polished skin names for catalog entries with raw slug artifacts.
     */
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

    private val heroRoleMap: Map<String, MlbbRole> = mapOf(
        // Assassin
        "aamon" to MlbbRole.ASSASSIN,
        "benedetta" to MlbbRole.ASSASSIN,
        "fanny" to MlbbRole.ASSASSIN,
        "gusion" to MlbbRole.ASSASSIN,
        "hanzo" to MlbbRole.ASSASSIN,
        "hayabusa" to MlbbRole.ASSASSIN,
        "hayabusha" to MlbbRole.ASSASSIN,
        "helcurt" to MlbbRole.ASSASSIN,
        "joy" to MlbbRole.ASSASSIN,
        "karina" to MlbbRole.ASSASSIN,
        "lancelot" to MlbbRole.ASSASSIN,
        "ling" to MlbbRole.ASSASSIN,
        "natalia" to MlbbRole.ASSASSIN,
        "nolan" to MlbbRole.ASSASSIN,
        "saber" to MlbbRole.ASSASSIN,
        "selena" to MlbbRole.ASSASSIN,
        "suyou" to MlbbRole.ASSASSIN,
        "yss" to MlbbRole.ASSASSIN,
        "yi sun-shin" to MlbbRole.ASSASSIN,

        // Fighter
        "aldous" to MlbbRole.FIGHTER,
        "alpha" to MlbbRole.FIGHTER,
        "alucard" to MlbbRole.FIGHTER,
        "argus" to MlbbRole.FIGHTER,
        "arlott" to MlbbRole.FIGHTER,
        "aulus" to MlbbRole.FIGHTER,
        "badang" to MlbbRole.FIGHTER,
        "balmond" to MlbbRole.FIGHTER,
        "bane" to MlbbRole.FIGHTER,
        "chou" to MlbbRole.FIGHTER,
        "cici" to MlbbRole.FIGHTER,
        "dyrroth" to MlbbRole.FIGHTER,
        "freya" to MlbbRole.FIGHTER,
        "guinevere" to MlbbRole.FIGHTER,
        "jawhead" to MlbbRole.FIGHTER,
        "julian" to MlbbRole.FIGHTER,
        "khaleed" to MlbbRole.FIGHTER,
        "lapu" to MlbbRole.FIGHTER,
        "lapu-lapu" to MlbbRole.FIGHTER,
        "leomord" to MlbbRole.FIGHTER,
        "lukas" to MlbbRole.FIGHTER,
        "martis" to MlbbRole.FIGHTER,
        "masha" to MlbbRole.FIGHTER,
        "minssithar" to MlbbRole.FIGHTER,
        "minsitthar" to MlbbRole.FIGHTER,
        "paquito" to MlbbRole.FIGHTER,
        "phoveus" to MlbbRole.FIGHTER,
        "roger" to MlbbRole.FIGHTER,
        "ruby" to MlbbRole.FIGHTER,
        "silvanna" to MlbbRole.FIGHTER,
        "sun" to MlbbRole.FIGHTER,
        "terizla" to MlbbRole.FIGHTER,
        "thamuz" to MlbbRole.FIGHTER,
        "x.borg" to MlbbRole.FIGHTER,
        "yin" to MlbbRole.FIGHTER,
        "yuzhong" to MlbbRole.FIGHTER,
        "yu zhong" to MlbbRole.FIGHTER,
        "zilong" to MlbbRole.FIGHTER,

        // Mage
        "aurora" to MlbbRole.MAGE,
        "cecilion" to MlbbRole.MAGE,
        "change" to MlbbRole.MAGE,
        "chang'e" to MlbbRole.MAGE,
        "cyclops" to MlbbRole.MAGE,
        "eudora" to MlbbRole.MAGE,
        "gord" to MlbbRole.MAGE,
        "harith" to MlbbRole.MAGE,
        "harley" to MlbbRole.MAGE,
        "kadita" to MlbbRole.MAGE,
        "kagura" to MlbbRole.MAGE,
        "lunox" to MlbbRole.MAGE,
        "luo" to MlbbRole.MAGE,
        "luo yi" to MlbbRole.MAGE,
        "lylia" to MlbbRole.MAGE,
        "nana" to MlbbRole.MAGE,
        "novaria" to MlbbRole.MAGE,
        "odette" to MlbbRole.MAGE,
        "pharsa" to MlbbRole.MAGE,
        "vale" to MlbbRole.MAGE,
        "valentina" to MlbbRole.MAGE,
        "valir" to MlbbRole.MAGE,
        "vexana" to MlbbRole.MAGE,
        "xavier" to MlbbRole.MAGE,
        "yve" to MlbbRole.MAGE,
        "zhask" to MlbbRole.MAGE,
        "zhuxin" to MlbbRole.MAGE,

        // Marksman
        "beatrix" to MlbbRole.MARKSMAN,
        "brody" to MlbbRole.MARKSMAN,
        "bruno" to MlbbRole.MARKSMAN,
        "claude" to MlbbRole.MARKSMAN,
        "clint" to MlbbRole.MARKSMAN,
        "granger" to MlbbRole.MARKSMAN,
        "hanabi" to MlbbRole.MARKSMAN,
        "irithel" to MlbbRole.MARKSMAN,
        "ixia" to MlbbRole.MARKSMAN,
        "karrie" to MlbbRole.MARKSMAN,
        "kimmy" to MlbbRole.MARKSMAN,
        "layla" to MlbbRole.MARKSMAN,
        "lesley" to MlbbRole.MARKSMAN,
        "melissa" to MlbbRole.MARKSMAN,
        "miya" to MlbbRole.MARKSMAN,
        "moskov" to MlbbRole.MARKSMAN,
        "natan" to MlbbRole.MARKSMAN,
        "popol" to MlbbRole.MARKSMAN,
        "popol and kupa" to MlbbRole.MARKSMAN,
        "wanwan" to MlbbRole.MARKSMAN,

        // Tank
        "akai" to MlbbRole.TANK,
        "alice" to MlbbRole.TANK,
        "atlas" to MlbbRole.TANK,
        "barats" to MlbbRole.TANK,
        "baxia" to MlbbRole.TANK,
        "belerick" to MlbbRole.TANK,
        "edith" to MlbbRole.TANK,
        "esmeralda" to MlbbRole.TANK,
        "franco" to MlbbRole.TANK,
        "fredrinn" to MlbbRole.TANK,
        "gatotkaca" to MlbbRole.TANK,
        "gloo" to MlbbRole.TANK,
        "grock" to MlbbRole.TANK,
        "hilda" to MlbbRole.TANK,
        "hylos" to MlbbRole.TANK,
        "johnson" to MlbbRole.TANK,
        "khufra" to MlbbRole.TANK,
        "lolita" to MlbbRole.TANK,
        "minotaur" to MlbbRole.TANK,
        "tigreal" to MlbbRole.TANK,
        "uranus" to MlbbRole.TANK,

        // Support
        "angela" to MlbbRole.SUPPORT,
        "carmilla" to MlbbRole.SUPPORT,
        "chip" to MlbbRole.SUPPORT,
        "diggie" to MlbbRole.SUPPORT,
        "estes" to MlbbRole.SUPPORT,
        "faramis" to MlbbRole.SUPPORT,
        "floryn" to MlbbRole.SUPPORT,
        "kaja" to MlbbRole.SUPPORT,
        "mathilda" to MlbbRole.SUPPORT,
        "rafaela" to MlbbRole.SUPPORT,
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
