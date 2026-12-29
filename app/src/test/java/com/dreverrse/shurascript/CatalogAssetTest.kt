package com.dreverrse.shurascript

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the shipped catalog: the APK only carries metadata, so a broken index means the shelf is
 * empty on every phone. Runs against the real asset, not a fixture.
 */
class CatalogAssetTest {

    private fun readAsset(): String {
        // Gradle runs unit tests with the module dir as CWD.
        val candidates = listOf(
            File("src/main/assets/library/index.json"),
            File("app/src/main/assets/library/index.json"),
        )
        val f = candidates.firstOrNull { it.exists() }
            ?: error("catalog asset not found from ${File(".").absolutePath}")
        return f.readText()
    }

    @Test
    fun catalogShipsEveryScriptAndFitsTheBudget() {
        val text = readAsset()
        val index = BuiltinIndex.parse(text)
        assertTrue("catalog must not be empty", index.entries.isNotEmpty())
        // ~290 KB with the sfile.co library merged in; still trivial next to the 50 MB APK budget.
        assertTrue("catalog json should stay tiny", text.length < 400_000)
        // Every entry must point at a real range in a declared segment.
        val segments = JSONObject(text).getJSONArray("segments")
        val names = (0 until segments.length()).map { segments.getJSONObject(it).getString("name") }.toSet()
        val ids = mutableSetOf<String>()
        for (e in index.entries) {
            assertTrue("duplicate id ${e.id}", ids.add(e.id))
            val blob = e.blob ?: error("${e.id} has no segment")
            assertTrue("${e.id} segment ${blob.segment} undeclared", blob.segment in names)
            assertTrue("${e.id} empty range", blob.length > 0)
            assertTrue("${e.id} missing sha256", blob.sha256.length == 64)
            assertEquals("${e.id} size/range mismatch", e.sizeBytes, blob.length)
        }
        assertTrue("expected >= 100 heroes", index.heroes >= 100)
        assertTrue("expected >= 800 scripts", index.entries.size >= 800)
        // Supplier range: GitHub caps single release assets, segments stay well under it.
        // Archives over the 44 MB packing target get a segment of their own, up to 96 MB.
        for (i in 0 until segments.length()) {
            val size = segments.getJSONObject(i).getLong("size")
            assertTrue("segment ${i} is $size bytes", size <= 96L * 1024 * 1024)
        }
    }

    @Test
    fun everyHeroHasABestPick() {
        val index = BuiltinIndex.parse(readAsset())
        val best = HeroPriority.pickBest(index.entries)
        assertEquals(index.heroes, best.size)
        assertTrue(best.all { it.name.isNotBlank() })
    }
}
