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
    private val heroDisplayNames: Map<String, String> = mapOf(
        "change" to "Chang'e",
        "hayabusha" to "Hayabusa",
        "lapu" to "Lapu-Lapu",
        "luo" to "Luo Yi",
        "minssithar" to "Minsitthar",
        "popol" to "Popol & Kupa",
        "yss" to "Yi Sun-shin",
        "yuzhong" to "Yu Zhong",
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

    fun displayHeroName(rawHero: String): String {
        val clean = rawHero.trim()
        if (clean.isEmpty()) return "Custom"
        return heroDisplayNames[clean.lowercase()] ?: clean
    }

    fun roleFor(hero: String, fallbackKey: String = ""): MlbbRole {
        val clean = hero.trim().lowercase()
        if (clean.isNotEmpty()) {
            heroRoleMap[clean]?.let { return it }
        }
        val seed = (clean.ifEmpty { fallbackKey.lowercase() }).hashCode()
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
