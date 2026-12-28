package com.dreverrse.shurascript

import android.content.Context
import java.io.File

/**
 * Priority order and quality ranking. The filtered library offers one best pick per hero;
 * this is what "best" means. Pure data + pure functions so it is unit-testable off-device.
 */
object HeroPriority {

    /** Heroes ordered roughly by pick rate in ranked play. Anything missing sorts after, by script count. */
    val ORDER: List<String> = listOf(
        "fanny", "ling", "lancelot", "gusion", "hayabusa", "harith", "granger", "claude",
        "beatrix", "wanwan", "mathilda", "esmeralda", "chou", "badang", "yve", "pharsa",
        "valentina", "kagura", "lylia", "lunox", "cecilion", "nana", "akai", "franco",
        "atlas", "khufra", "mathilda", "melissa", "joy", "julian", "fredrinn", "yu zhong",
        "paquito", "yin", "aulus", "terizla", "dyrroth", "alpha", "argus", "alucard",
        "aldous", "zilong", "balmond", "tigreal", "gatotkaca", "hylos", "uranus", "belerick",
        "estes", "angela", "rafaela", "diggie", "carmilla", "khaleed", "helcurt", "selena",
        "zhask", "kadita", "kaja", "baxia", "lancelot", "lesley", "clint", "brody",
        "irithel", "moskov", "moscov", "hanabi", "layla", "miya", "karrie", "melissa",
        "natan", "roger", "bruno", "odette", "chang'e", "alice", "harley", "vexana",
        "vale", "valir", "aurora", "eudora", "gord", "lux", "zhask", "aamon", "guinevere",
        "silvanna", "leomord", "barats", "gloo", "kimmv", "kimmy", "floryn", "angela",
        "popol", "kupa", "benedetta", "ling", "arlott", "nicholas", "panda", "sun",
        "thamuz", "martis", "lapu", "akai", "grock", "minotaur", "hilda", "chips"
    ).map { it.lowercase() }

    /** Skin families that carry custom effects — the reason people install these at all. */
    private val FAMILY_SCORE = linkedMapOf(
        "collector" to 100,
        "legend" to 95,
        "ko f" to 92, "kof" to 92,
        "allstar" to 88, "all star" to 88,
        "epic" to 85, "zodiak" to 80, "zodiac" to 80,
        "starlight" to 78, "m" to 74, "aspirant" to 72, "aspirant's" to 72,
        "transformer" to 70, "kungfu" to 68, "kung fu" to 68, "sanrio" to 66,
        "collab" to 64, "collaboration" to 64, "mworld" to 62, "m world" to 62,
        "jkt" to 60, "kupa" to 58, "gon" to 56, "hxh" to 56, "underground" to 54,
        "default" to 30
    )

    private val PENALTY_WORDS = listOf(
        "stun", "no password", "full efek", "bug", "fix", "test", "lama", "jadul",
        "backup", "back up", "kumpulan", "paket", "semua hero"
    )

    fun rank(hero: String): Int {
        val key = hero.lowercase().trim()
        val i = ORDER.indexOf(key)
        return if (i >= 0) i else 10_000
    }

    /** Higher is better. Ties are broken by hero rank, then by smaller download. */
    fun score(name: String, files: Int): Int {
        val n = name.lowercase()
        var s = 0
        for ((word, weight) in FAMILY_SCORE) if (n.contains(word)) s = maxOf(s, weight)
        if (files > 0) s += minOf(files / 12, 8) // richer archives usually carry more effects
        for (word in PENALTY_WORDS) if (n.contains(word)) s -= 12
        return s
    }

    /**
     * Picks the single best script per hero. Same hero spelled differently is folded by the
     * hero field, which the build already normalises to a single title-cased word.
     */
    fun pickBest(entries: List<BuiltinEntry>): List<BuiltinEntry> {
        val byHero = entries.groupBy { it.hero.lowercase().ifBlank { "lainnya" } }
        return byHero.map { (hero, pool) ->
            pool.sortedWith(
                compareByDescending<BuiltinEntry> { score(it.name, it.fileCount) }
                    .thenBy { rank(hero) }
                    .thenBy { it.sizeBytes }
            ).first()
        }.sortedWith(compareBy({ rank(it.hero.lowercase()) }, { it.hero.lowercase() }))
    }
}

/**
 * Catalog refresh: a fetched index is written to disk and preferred over the bundled one on the
 * next launch, which lets the script list grow without shipping a new APK.
 */
object LibraryCatalog {
    private const val MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000

    private fun file(ctx: Context) = File(ctx.filesDir, "catalog.json")

    fun load(ctx: Context): BuiltinIndex = runCatching {
        val f = file(ctx)
        if (!f.exists()) return@runCatching BuiltinIndex(emptyList())
        require(System.currentTimeMillis() - f.lastModified() < MAX_AGE_MS) { "katalog kedaluwarsa" }
        BuiltinIndex.parse(f.readText())
    }.getOrDefault(BuiltinIndex(emptyList()))

    fun store(ctx: Context, body: String): Boolean = runCatching {
        require(BuiltinIndex.parse(body).entries.isNotEmpty()) { "katalog kosong" }
        file(ctx).writeText(body)
        true
    }.getOrDefault(false)

    fun clear(ctx: Context) {
        file(ctx).delete()
    }
}

