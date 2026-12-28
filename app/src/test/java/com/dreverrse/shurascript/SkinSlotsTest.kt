package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Slot contract (docs/FRONTEND_TO_BACKEND.md): every owned skin slot is deployable. A script put on
 * a non-basic slot is remapped onto that skin variant, so e.g. the Starlight skin renders the
 * script's assets instead of the default look.
 */
class SkinSlotsTest {

    private val entries = listOf(
        BuiltinEntry("script-skin-chou-kof", "Kof", "Chou", 39, 6_807_583L, "library/x.zip"),
        BuiltinEntry("script-skin-chou-stun", "Stun", "Chou", 36, 8_275_626L, "library/y.zip"),
        BuiltinEntry("script-skin-aamon-soul-vessel", "Soul Vessel", "Aamon", 123, 11_595_042L, "library/z.zip"),
    )

    @Test
    fun everyKnownSlotIsDeployable() {
        val slots = SkinSlots.slotsFor("Chou", entries)
        assertEquals(listOf("basic", "elite", "special", "starlight"), slots.map { it.id })
        // The hero has scripts, so all four slots are offered and supported.
        assertTrue(slots.all { it.supported })
        assertTrue(slots.all { it.label.isNotBlank() })
    }

    @Test
    fun unknownHeroStillAdvertisesSlotsButNoneAreDeployable() {
        val slots = SkinSlots.slotsFor("Nonexistent", entries)
        assertEquals(listOf("basic", "elite", "special", "starlight"), slots.map { it.id })
        assertTrue(slots.none { it.supported })
    }

    @Test
    fun isSupportedMatchesWhatTheBackendCanDo() {
        assertTrue(SkinSlots.isSupported("basic"))
        assertTrue(SkinSlots.isSupported("Basic"))
        assertTrue(SkinSlots.isSupported("default"))
        assertTrue(SkinSlots.isSupported("elite"))
        assertTrue(SkinSlots.isSupported("special"))
        assertTrue(SkinSlots.isSupported("starlight"))
        assertFalse(SkinSlots.isSupported("myherslot"))
        assertFalse(SkinSlots.isSupported(""))
        assertEquals("basic", SkinSlots.normalize("Default"))
        assertEquals("starlight", SkinSlots.normalize("  Starlight "))
    }

    @Test
    fun skinCodeDrivesTheRemapToken() {
        assertEquals("", SkinSlots.skinCode("basic"))
        assertEquals("elite", SkinSlots.skinCode("elite"))
        assertEquals("starlight", SkinSlots.skinCode("starlight"))
        // Unknown slots fall back to their own id as the token.
        assertEquals("mythic", SkinSlots.skinCode("mythic"))
    }

    @Test
    fun remapMovesAssetsOntoTheSkinVariant() {
        val paths = listOf(
            "Art/android/h/hero_kongfu_skin.unity3d",
            "Art/android/k/kongfu_attack01.unity3d",
            "Audio/android/kongfu_voice.bnk",
        )
        // Base slot keeps the archive's own names.
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "basic"))
        // Starlight slot gets the token before the extension, directory preserved.
        assertEquals(
            listOf(
                "Art/android/h/hero_kongfu_skin_starlight.unity3d",
                "Art/android/k/kongfu_attack01_starlight.unity3d",
                "Audio/android/kongfu_voice_starlight.bnk",
            ),
            ScriptLayout.remapForSlot(paths, "starlight"),
        )
        // Case/whitespace-insensitive slot id.
        assertEquals(ScriptLayout.remapForSlot(paths, "Elite"), ScriptLayout.remapForSlot(paths, "elite"))
    }

    @Test
    fun remapHandlesExtensionlessFiles() {
        val paths = listOf("Art/android/h/hero_x", "UI/android/button")
        assertEquals(
            listOf("Art/android/h/hero_x_elite", "UI/android/button_elite"),
            ScriptLayout.remapForSlot(paths, "elite"),
        )
    }

    @Test
    fun everyCatalogEntryTargetsTheBaseSlot() {
        val catalog = listOf(
            """{"scripts":[{"id":"a","name":"Kof","hero":"Chou","files":1,"size":2,""" +
                """"segment":"seg_00","offset":0,"length":2,"sha256":"aa","replaces":"basic"}]}""",
            // A catalog row without the optional field still defaults to the base slot.
            """{"scripts":[{"id":"a","name":"Kof","hero":"Chou","files":1,"size":2,""" +
                """"segment":"seg_00","offset":0,"length":2,"sha256":"aa"}]}""",
        )
        for (text in catalog) {
            val entry = BuiltinIndex.parse(text).entry("a")!!
            assertEquals("basic", entry.replaces)
            // Rows that omit supportedSlots can be deployed onto every known slot.
            assertEquals(SkinSlots.allSlots(), entry.supportedSlots)
            assertTrue(SkinSlots.isSupported(entry.replaces))
        }
    }

    @Test
    fun activeReplacementsAreKeyedByLowercaseHero() {
        val slotById = mapOf(
            "script-skin-chou-kof" to "basic",
            "script-skin-aamon-soul-vessel" to "starlight",
        )
        val active = SkinSlots.activeMap(entries, slotById)
        assertEquals(2, active.size)
        assertEquals("basic" to "script-skin-chou-kof", active["chou"])
        assertEquals("starlight" to "script-skin-aamon-soul-vessel", active["aamon"])

        // Nothing installed -> nothing reported; unknown ids are ignored rather than invented.
        assertTrue(SkinSlots.activeMap(entries, emptyMap()).isEmpty())
        assertTrue(SkinSlots.activeMap(entries, mapOf("ghost" to "basic")).isEmpty())
    }
}
