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
        primary = Color(0xFF4F6DF5),
        glow = Color(0xFF3B5BDB),
        surfaceTint = Color(0xFFEEF2FF),
        border = Color(0x444F6DF5),
        onBadge = Color(0xFF283E9E),
    ),
    EXP_LANE(
        label = "EXP Lane",
        primary = Color(0xFFEA580C),
        glow = Color(0xFFC2410C),
        surfaceTint = Color(0xFFFFF1E8),
        border = Color(0x44EA580C),
        onBadge = Color(0xFF9A3412),
    ),
    MID_LANE(
        label = "Mid Lane",
        primary = Color(0xFF7C3AED),
        glow = Color(0xFF6D28D9),
        surfaceTint = Color(0xFFF3EEFF),
        border = Color(0x447C3AED),
        onBadge = Color(0xFF5B21B6),
    ),
    GOLD_LANE(
        label = "Gold Lane",
        primary = Color(0xFFD97706),
        glow = Color(0xFFB45309),
        surfaceTint = Color(0xFFFEF5E3),
        border = Color(0x44D97706),
        onBadge = Color(0xFF92400E),
    ),
    ROAM(
        label = "Roam",
        primary = Color(0xFF059669),
        glow = Color(0xFF047857),
        surfaceTint = Color(0xFFE6F9F2),
        border = Color(0x44059669),
        onBadge = Color(0xFF065F46),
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
        startColor = Color(0xFFD97706),
        endColor = Color(0xFFF59E0B),
        badgeBg = Color(0xFFFEF3C7),
        textColor = Color(0xFF92400E),
    ),
    EPIC(
        rank = 2,
        label = "Epic / Limited",
        startColor = Color(0xFF7C3AED),
        endColor = Color(0xFFA78BFA),
        badgeBg = Color(0xFFF1EBFF),
        textColor = Color(0xFF5B21B6),
    ),
    SPECIAL(
        rank = 1,
        label = "Special",
        startColor = Color(0xFF4F46E5),
        endColor = Color(0xFF818CF8),
        badgeBg = Color(0xFFEEF2FF),
        textColor = Color(0xFF3730A3),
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
        "yi sun shin" to "yi sun-shin",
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
        "yi sun shin" to "Yi Sun-shin",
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
        "yi sun shin" to MlbbRole.JUNGLER,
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
        "zetian" to MlbbRole.MID_LANE,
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
        "obsidia" to MlbbRole.GOLD_LANE,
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
        "kalea" to MlbbRole.ROAM,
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

    private val sourceSkinRegex = Regex(
        """^(default|basic|elite|special|starlight|season|epic|luckybox|summer|christmas|christmast|valentine|create|venom|saber|lightborn|skylark|imperial|515|blazing|dragon)\b.*""",
        RegexOption.IGNORE_CASE,
    )

    /**
     * Detects Whale/per-source archives named `"Source - Target"` or `"Target - Source"`
     * (e.g. `"Elite - Kof"`, `"Collector - Starlight"`, `"Default - Avatar Aang"`).
     * Returns `Pair(sourceLabel, targetLabel)` when the archive already targets a specific
     * source skin natively (so the app should deploy it directly without double-remapping),
     * or `null` for standard default-look archives that support per-hero slot remapping.
     */
    fun parseDedicatedReplace(script: SkinScript): Pair<String, String>? {
        val raw = script.name.trim()
        val sep = raw.indexOf(" - ")
        if (sep <= 0 || sep >= raw.length - 3) return null
        val left = raw.substring(0, sep).trim()
        val right = raw.substring(sep + 3).trim()
        val cleanLeft = left.replace(Regex("""\s*\(\d+\)$"""), "").trim()
        val cleanRight = right.replace(Regex("""\s*\(\d+\)$"""), "").trim()
        val leftIsSrc = sourceSkinRegex.matches(cleanLeft)
        val rightIsSrc = sourceSkinRegex.matches(cleanRight)
        return when {
            leftIsSrc && !rightIsSrc -> cleanLeft to cleanRight
            rightIsSrc && !leftIsSrc -> cleanRight to cleanLeft
            leftIsSrc && rightIsSrc -> {
                // Both look like tier names (e.g. "Starlight - Basic", "Epic - Elite"):
                // Prefer "Default"/"Basic" side as source.
                val leftBase = cleanLeft.lowercase().startsWith("default") || cleanLeft.lowercase().startsWith("basic")
                val rightBase = cleanRight.lowercase().startsWith("default") || cleanRight.lowercase().startsWith("basic")
                when {
                    rightBase && !leftBase -> cleanRight to cleanLeft
                    leftBase && !rightBase -> cleanLeft to cleanRight
                    else -> cleanRight to cleanLeft
                }
            }
            else -> null
        }
    }

    fun displaySkinName(script: SkinScript): String {
        skinNameOverrides[script.id]?.let { return it }
        val clean = script.name.trim().replace(Regex("""\s*\(\d+\)$"""), "").trim()
        return when (clean.lowercase()) {
            "kof" -> "KOF"
            "zodiak" -> "Zodiac"
            "allstar", "all star" -> "ALLSTAR"
            "mpl" -> "MPL"
            "mpl hydromancer" -> "MPL Hydromancer"
            "neobeast", "neo beast" -> "NeoBeast"
            "stun" -> "S.T.U.N."
            "venom", "v e n o m" -> "V.E.N.O.M."
            "legends" -> "Legend"
            else -> clean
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
