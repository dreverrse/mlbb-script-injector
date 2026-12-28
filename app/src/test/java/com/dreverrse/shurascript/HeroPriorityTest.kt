package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The shelf shows one script per hero; these tests pin how that one is chosen. */
class HeroPriorityTest {

    private fun entry(id: String, hero: String, name: String, files: Int = 40, size: Long = 1_000_000) =
        BuiltinEntry(id, name, hero, files, size, "library/$id.zip")

    @Test
    fun collectorBeatsDefaultForTheSameHero() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("a", "Fanny", "Default"),
                entry("b", "Fanny", "Collector"),
                entry("c", "Fanny", "Starlight"),
            )
        )
        assertEquals(1, best.size)
        assertEquals("Collector", best.first().name)
    }

    @Test
    fun oneEntryPerHeroAcrossMixedSpellings() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("a", "Gusion", "Kungfu Panda"),
                entry("b", "Gusion", "Epic"),
                entry("c", "Ling", "Collector"),
                entry("d", "Ling", "Default"),
            )
        )
        assertEquals(2, best.size)
        assertEquals(setOf("Gusion", "Ling"), best.map { it.hero }.toSet())
        assertEquals("Epic", best.first { it.hero == "Gusion" }.name)
    }

    @Test
    fun heroesFollowPickRateOrder() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("a", "Zilong", "Collector"),
                entry("b", "Fanny", "Default"),
                entry("c", "Ling", "Default"),
            )
        )
        assertEquals(listOf("Fanny", "Ling", "Zilong"), best.map { it.hero })
    }

    @Test
    fun penaltyWordsLoseToCleanNames() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("a", "Chou", "Collector Full Efek Stun"),
                entry("b", "Chou", "Epic"),
            )
        )
        assertEquals("Epic", best.first().name)
    }

    @Test
    fun tiesPreferTheSmallerDownload() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("big", "Nana", "Collector", size = 9_000_000),
                entry("small", "Nana", "Collector", size = 6_000_000),
            )
        )
        assertEquals("small", best.first().id)
    }

    @Test
    fun unknownHeroesSortAfterKnownOnesWithoutDropping() {
        val best = HeroPriority.pickBest(
            listOf(
                entry("a", "Nobody", "Collector"),
                entry("b", "Fanny", "Default"),
            )
        )
        assertEquals(2, best.size)
        assertEquals("Fanny", best.first().hero)
        assertTrue(HeroPriority.rank("nobody") > HeroPriority.rank("fanny"))
    }

    @Test
    fun everyHeroSurvivesTheFilter() {
        val all = (1..40).map { entry("h$it", "Hero$it", "Default") }
        assertEquals(all.size, HeroPriority.pickBest(all).size)
    }
}
