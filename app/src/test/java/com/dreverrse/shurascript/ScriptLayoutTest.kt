package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScriptLayoutTest {

    @Test
    fun fullAndroidPathIsStripped() {
        val paths = listOf(
            "Android/data/com.mobile.legends/files/dragon2017/assets/Art/android/fanny.unity3d",
            "Android/data/com.mobile.legends/files/dragon2017/assets/Audio/android/fanny.bytes",
        )
        val root = ScriptLayout.detectRoot(paths)
        assertEquals("Android/data/com.mobile.legends/files/dragon2017/assets/", root)
        assertEquals(
            listOf("Art/android/fanny.unity3d", "Audio/android/fanny.bytes"),
            ScriptLayout.deployPaths(paths, root),
        )
    }

    @Test
    fun wrappedFolderWithArtBecomesRoot() {
        val paths = listOf("fanny-script/Art/android/a.unity3d", "fanny-script/Audio/android/b.bytes")
        val root = ScriptLayout.detectRoot(paths)
        assertEquals("fanny-script/", root)
        assertEquals(listOf("Art/android/a.unity3d", "Audio/android/b.bytes"), ScriptLayout.deployPaths(paths, root))
    }

    @Test
    fun bareArtFolderUsesArchiveRoot() {
        val paths = listOf("Art/android/a.unity3d", "UI/android/c.unity3d")
        val root = ScriptLayout.detectRoot(paths)
        assertEquals("", root)
        assertEquals(paths, ScriptLayout.deployPaths(paths, root))
    }

    @Test
    fun unrelatedFilesFallBackToArchiveRoot() {
        assertEquals("", ScriptLayout.detectRoot(listOf("readme.txt", "notes/a.txt")))
    }

    @Test
    fun deployPathsPrefixBackToTheSourceFile() {
        // The installer reads the source as content/<root> + <deployed rel>; that must resolve
        // to a path that exists in the archive for every deployed file.
        val paths = listOf(
            "Default - Aamon Soul Vessel/Art/android/a/Aamon_attack_01.unity3d",
            "Default - Aamon Soul Vessel/UI/android/a/icon.unity3d",
        )
        val root = ScriptLayout.detectRoot(paths)
        assertEquals("Default - Aamon Soul Vessel/", root)
        val deployed = ScriptLayout.deployPaths(paths, root)
        assertEquals(paths, deployed.map { root + it })
    }

    @Test
    fun deployPlanKeepsSourceUnchangedWhileRemappingDestination() {
        val paths = listOf(
            "Default - Chou Kof/Art/android/h/hero_kongfu.unity3d",
            "Default - Chou Kof/Audio/android/sfx.bnk",
        )
        val root = ScriptLayout.detectRoot(paths)
        val starlightPlan = ScriptLayout.deployPlan(paths, root, "starlight")
        assertEquals(
            listOf(
                "Art/android/h/hero_kongfu.unity3d" to "Art/android/h/hero_kongfu_starlight.unity3d",
                "Audio/android/sfx.bnk" to "Audio/android/sfx_starlight.bnk",
            ),
            starlightPlan,
        )
        // Every source pair element must still resolve back to an existing archive file.
        assertEquals(paths, starlightPlan.map { (src, _) -> root + src })

        val basicPlan = ScriptLayout.deployPlan(paths, root, "basic")
        assertEquals(basicPlan.map { it.first }, basicPlan.map { it.second })
    }

    @Test
    fun lowercaseAssetFoldersAreDetectedAndCanonicalised() {
        val paths = listOf(
            "Deafult - Ruby Aspirant/art/android/h/hero_ruby.unity3d",
            "Deafult - Ruby Aspirant/audio/android/sfx.bnk",
        )
        val root = ScriptLayout.detectRoot(paths)
        assertEquals("Deafult - Ruby Aspirant/", root)
        val plan = ScriptLayout.deployPlan(paths, root, "basic")
        assertEquals(
            listOf(
                "art/android/h/hero_ruby.unity3d" to "Art/android/h/hero_ruby.unity3d",
                "audio/android/sfx.bnk" to "Audio/android/sfx.bnk",
            ),
            plan,
        )
        assertEquals(paths, plan.map { (src, _) -> root + src })
    }

    @Test
    fun unsafePathsAreRejected() {
        assertNull(ScriptLayout.normalize("../escape.unity3d"))
        assertNull(ScriptLayout.normalize("/system/x"))
        assertNull(ScriptLayout.normalize("a/../b"))
        assertEquals("Art/android/a.unity3d", ScriptLayout.normalize("\\Art/android/a.unity3d"))
    }
}
