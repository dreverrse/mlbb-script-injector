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
    fun starlightSlotMatchesMobaskinSlotPackageNames() {
        // Filenames taken from Mobaskin's "Novaria Collector" bundle (Default → Starlight, ordinal 2).
        val paths = listOf(
            "Art/android/h/hero_jufa_skin.unity3d",
            "Art/android/h/hero_jufa_skin_extlow_add.unity3d",
            "Art/android/h/hero_jufa_skin_high_add.unity3d",
            "Art/android/h/hero_jufa_skin_shadow_high_add.unity3d",
            "Art/android/h/hero_Novaria_bianshen_skin.unity3d",
            "Art/android/n/Novaria_attack_bullet.unity3d",
            "Art/android/n/Novaria_CityAction_Pro1_add.unity3d",
            "Art/android/zzp1_n/zzp1_Novaria_attack_bullet_skin02_add.unity3d",
            "Art/android/h/heroshow_ip06_add.unity3d",
            "Audio/android/Novaria_voice.bnk",
        )
        assertEquals(
            listOf(
                "Art/android/h/hero_jufa_skin02_add.unity3d",
                "Art/android/h/hero_jufa_skin02_extlow_add.unity3d",
                "Art/android/h/hero_jufa_skin02_high_add.unity3d",
                "Art/android/h/hero_jufa_skin02_shadow_high_add.unity3d",
                "Art/android/h/hero_Novaria_bianshen_skin_skin02_add.unity3d",
                "Art/android/n/Novaria_attack_bullet_skin02_add.unity3d",
                "Art/android/n/Novaria_CityAction_Pro1_add.unity3d",
                "Art/android/zzp1_n/zzp1_Novaria_attack_bullet_skin02_add.unity3d",
                "Art/android/h/heroshow_ip06_add.unity3d",
                "Audio/android/Novaria_voice.bnk",
            ),
            ScriptLayout.remapForSlot(paths, "starlight", "Novaria"),
        )
    }

    @Test
    fun specialSlotUsesTheHeroOrdinal() {
        // Novaria's Special skin is the 5th in release order → _skin04.
        val paths = listOf(
            "Art/android/h/hero_Novaria_bianshen_skin.unity3d",
            "Art/android/h/hero_jufa_skin.unity3d",
            "Art/android/n/Novaria_attack_bullet.unity3d",
        )
        assertEquals(
            listOf(
                "Art/android/h/hero_Novaria_bianshen_skin_skin04_add.unity3d",
                "Art/android/h/hero_jufa_skin04_add.unity3d",
                "Art/android/n/Novaria_attack_bullet_skin04_add.unity3d",
            ),
            ScriptLayout.remapForSlot(paths, "special", "Novaria"),
        )
    }

    @Test
    fun baseSlotKeepsTheArchiveNames() {
        val paths = listOf(
            "Art/android/h/hero_jufa_skin.unity3d",
            "Art/android/n/Novaria_attack_bullet.unity3d",
            "Audio/android/Novaria_voice.bnk",
        )
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "basic", "Novaria"))
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "Default", "Novaria"))
    }

    @Test
    fun slotTheHeroDoesNotHaveLeavesPathsUntouched() {
        // Nolan has no Elite skin in the catalog table, so nothing gets renamed for it.
        val paths = listOf("Art/android/h/hero_NolanOsborne_skin.unity3d")
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "elite", "Nolan"))
    }

    @Test
    fun deployPlanKeepsSourceUnchangedWhileRemappingDestination() {
        val paths = listOf(
            "Default - Nolan Starlight/Art/android/h/hero_NolanOsborne_skin.unity3d",
            "Default - Nolan Starlight/Art/android/a/astar_skill01_01.unity3d",
            "Default - Nolan Starlight/Audio/android/show_2221.2021.bnk",
        )
        val root = ScriptLayout.detectRoot(paths)
        val plan = ScriptLayout.deployPlan(paths, root, "starlight", "Nolan")
        assertEquals(
            listOf(
                "Art/android/a/astar_skill01_01.unity3d" to "Art/android/a/astar_skill01_01_skin02_add.unity3d",
                "Art/android/h/hero_NolanOsborne_skin.unity3d" to "Art/android/h/hero_NolanOsborne_skin02_add.unity3d",
                "Audio/android/show_2221.2021.bnk" to "Audio/android/show_2221.2021.bnk",
            ),
            plan,
        )
        // Every source pair element must still resolve back to an existing archive file.
        assertEquals(paths.toSet(), plan.map { (src, _) -> root + src }.toSet())

        val basicPlan = ScriptLayout.deployPlan(paths, root, "basic", "Nolan")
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
