package com.dreverrse.shurascript

/**
 * The safety / ban-avoidance guard for every script Shura Script deploys.
 *
 * Two jobs:
 *  1. Virus/malware gate — reject archives that carry executables or other non-asset files, so a
 *     script can never drag code onto the device or into the game.
 *  2. Ban-risk honesty — Moonton's terms prohibit unauthorised modification, so no script can be
 *     *guaranteed* ban-free. What the guard *can* do is keep every change cosmetic (asset files
 *     only), fully reversible (backups), and free of the patterns that most often trip anti-cheat
 *     (executables, gameplay-logic edits, corrupt writes). [banRisk] scores a script and
 *     [advice] tells the UI what to show the user.
 */
object ScriptSafety {

    /** File extensions a cosmetic MLBB asset script may legitimately contain. */
    val SAFE_EXTENSIONS = setOf(
        "unity3d", "bnk", "png", "jpg", "jpeg", "ogg", "mp3", "wav", "txt", "json", "xml",
        "asset", "mat", "anim", "controller", "prefab", "fbx", "fbxsq", "tga", "dds", "bytes",
        "csv", "shader", "md", "ini", "cfg", "dat",
    )

    /** Extensions that should never ship inside a skin script — they imply code or installers. */
    val RISKY_EXTENSIONS = setOf(
        "exe", "apk", "aab", "dex", "so", "jar", "bat", "sh", "vbs", "dll", "class", "py",
        "php", "msi", "com", "scr", "vba", "ps1", "cmd", "lnk", "elf", "o", "a", "dylib",
        "js", "ts", "lua", "javascript", "html", "htm",
    )

    enum class Risk { LOW, MEDIUM, HIGH }

    data class Finding(val file: String, val reason: String)

    data class Report(
        val files: Int,
        val risky: List<Finding>,
        val unknownExtension: List<Finding>,
        val risk: Risk,
        val cosmeticOnly: Boolean,
    )

    /**
     * Scans a list of archive-relative paths. Pure and allocation-light so it runs on the IO
     * dispatcher before anything is written to the game.
     */
    fun scan(paths: List<String>): Report {
        val risky = ArrayList<Finding>()
        val unknown = ArrayList<Finding>()
        var cosmetic = true
        for (p in paths) {
            val ext = extensionOf(p).lowercase()
            when {
                ext in RISKY_EXTENSIONS -> risky.add(Finding(p, "executable/code file .$ext"))
                ext in SAFE_EXTENSIONS -> { /* fine */ }
                else -> {
                    unknown.add(Finding(p, "unrecognised extension .$ext"))
                    // An unrecognised extension is only "cosmetic" if it is not obviously code.
                    if (looksLikeCode(ext)) cosmetic = false
                }
            }
            if (isGameplayFile(p)) cosmetic = false
        }
        val risk = when {
            risky.isNotEmpty() -> Risk.HIGH
            unknown.size > paths.size / 2 -> Risk.MEDIUM
            else -> Risk.LOW
        }
        return Report(paths.size, risky, unknown, risk, cosmetic && risky.isEmpty())
    }

    /**
     * Ban-risk score for a script. Cosmetic-only asset replacement with backups stays LOW;
     * anything touching gameplay logic or carrying executables climbs.
     */
    fun banRisk(report: Report): Risk = when {
        report.risky.isNotEmpty() -> Risk.HIGH
        !report.cosmeticOnly -> Risk.MEDIUM
        report.unknownExtension.isNotEmpty() -> Risk.MEDIUM
        else -> Risk.LOW
    }

    /** One-line, UI-ready guidance. Honest: no script can promise zero ban risk. */
    fun advice(report: Report): String = when (report.risk) {
        Risk.HIGH -> "Script mengandung file executable/kode — bersihkan sebelum dipasang."
        Risk.MEDIUM -> "Perubahan cosmetic, tapi ada file non-standar — backup aktif, bisa di-restore."
        Risk.LOW -> "Asset cosmetic saja, backup otomatis, bisa di-restore kapan saja."
    }

    private fun extensionOf(path: String): String {
        val name = path.substringAfterLast('/')
        val dot = name.lastIndexOf('.')
        return if (dot in 0 until name.length) name.substring(dot + 1) else ""
    }

    private fun looksLikeCode(ext: String): Boolean =
        ext in setOf("js", "ts", "lua", "cs", "java", "kt", "swift", "rb", "go", "rs")

    /**
     * Heuristic: paths that smell like gameplay/logic rather than cosmetic assets. MLBB keeps
     * logic in config/data files; cosmetic mods live under Art/UI/Audio/Scenes.
     */
    private fun isGameplayFile(path: String): Boolean {
        val p = path.lowercase()
        val gameplayMarkers = listOf(
            "battleconfig", "config.json", "stats", "balance", "heroconfig", "skillconfig",
            "gameconfig", "damage", "cooldown",
        )
        return gameplayMarkers.any { it in p }
    }
}
