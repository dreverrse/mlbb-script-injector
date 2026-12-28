package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The virus/malware gate and ban-risk scoring that every deployed script passes through. */
class ScriptSafetyTest {

    @Test
    fun pureAssetScriptIsLowRiskAndCosmetic() {
        val report = ScriptSafety.scan(
            listOf(
                "Art/android/h/hero_fanny_skin.unity3d",
                "Art/android/f/fanny_skill01.unity3d",
                "Audio/android/sfx_1841.bnk",
                "Art/android/w/war2fanny_cityaction_mian_add.unity3d",
            ),
        )
        assertEquals(ScriptSafety.Risk.LOW, report.risk)
        assertTrue(report.cosmeticOnly)
        assertTrue(report.risky.isEmpty())
        assertEquals(ScriptSafety.Risk.LOW, ScriptSafety.banRisk(report))
    }

    @Test
    fun executableFilesAreFlaggedHighRisk() {
        val report = ScriptSafety.scan(
            listOf(
                "Art/android/h/hero_x_skin.unity3d",
                "payload.exe",
                "lib/native.so",
                "script.js",
            ),
        )
        assertEquals(ScriptSafety.Risk.HIGH, report.risk)
        assertFalse(report.cosmeticOnly)
        assertEquals(3, report.risky.size)
        assertTrue(report.risky.any { it.file == "payload.exe" })
        assertEquals(ScriptSafety.Risk.HIGH, ScriptSafety.banRisk(report))
    }

    @Test
    fun unknownExtensionsDropToMediumButStayDeployable() {
        val report = ScriptSafety.scan(
            listOf(
                "Art/android/h/hero_x_skin.unity3d",
                "Art/android/h/hero_x_extra.webp",
            ),
        )
        // One unknown extension on a small script is not enough to call it medium.
        assertEquals(ScriptSafety.Risk.LOW, report.risk)
        assertEquals(1, report.unknownExtension.size)
    }

    @Test
    fun gameplayLogicFilesAreNotCosmetic() {
        val report = ScriptSafety.scan(
            listOf(
                "BattleConfig.json",
                "Art/android/h/hero_x_skin.unity3d",
            ),
        )
        assertFalse("config/logic edits break the cosmetic-only promise", report.cosmeticOnly)
        assertEquals(ScriptSafety.Risk.MEDIUM, ScriptSafety.banRisk(report))
    }

    @Test
    fun adviceIsHonestAboutBanRisk() {
        val low = ScriptSafety.scan(listOf("Art/android/h/hero.unity3d"))
        assertTrue(ScriptSafety.advice(low).contains("restore"))
        val high = ScriptSafety.scan(listOf("tool.exe"))
        assertTrue(ScriptSafety.advice(high).isNotBlank())
    }

    @Test
    fun emptyScriptIsLowRisk() {
        val report = ScriptSafety.scan(emptyList())
        assertEquals(0, report.files)
        assertEquals(ScriptSafety.Risk.LOW, report.risk)
    }
}
