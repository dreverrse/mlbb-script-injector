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
    fun everyKnownSlotIsDeployableWhenTheHeroHasTheTier() {
        // Chou has Elite, Special and Starlight skins in the catalog table, so all four slots work.
        val slots = SkinSlots.slotsFor("Chou", entries)
        assertEquals(listOf("basic", "elite", "special", "starlight"), slots.map { it.id })
        assertTrue(slots.all { it.supported })
        assertTrue(slots.all { it.label.isNotBlank() })
        // The ordinal tags come from the hero's skin list (Chou: Elite 3, Special 4, Starlight 6).
        assertEquals("", slots[0].skinCode)
        assertEquals("skin03", slots[1].skinCode)
    }

    @Test
    fun slotsTheHeroHasNoSkinForAreNotDeployable() {
        // Alpha has no Elite skin → that one slot must stay disabled, the rest stay usable.
        val slots = SkinSlots.slotsFor("Alpha", entries.map { it.copy(hero = "Alpha") })
        assertEquals(listOf("basic", "elite", "special", "starlight"), slots.map { it.id })
        assertEquals(false, slots.first { it.id == "elite" }.supported)
        assertEquals(true, slots.first { it.id == "basic" }.supported)
        assertEquals(true, slots.first { it.id == "starlight" }.supported)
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
    fun skinCodeIsTheHeroOrdinalTag() {
        assertEquals("", SkinSlots.skinCode("Novaria", "basic"))
        assertEquals("skin02", SkinSlots.skinCode("Novaria", "starlight"))
        assertEquals("skin04", SkinSlots.skinCode("Novaria", "special"))
        // Case/whitespace-insensitive slot id, and any hero without the tier gets "".
        assertEquals("skin02", SkinSlots.skinCode("Novaria", "  Starlight "))
        assertEquals("", SkinSlots.skinCode("Novaria", "elite"))
        assertEquals("", SkinSlots.skinCode("Nonexistent", "starlight"))
    }

    @Test
    fun remapMovesAssetsOntoTheSkinOrdinal() {
        val paths = listOf(
            "Art/android/h/hero_jufa_skin.unity3d",
            "Art/android/n/Novaria_attack_bullet.unity3d",
            "Audio/android/Novaria_voice.bnk",
        )
        // Base slot keeps the archive's own names.
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "basic", "Novaria"))
        // Starlight remaps onto Novaria's ordinal 2; audio is never renamed.
        assertEquals(
            listOf(
                "Art/android/h/hero_jufa_skin02_add.unity3d",
                "Art/android/n/Novaria_attack_bullet_skin02_add.unity3d",
                "Audio/android/Novaria_voice.bnk",
            ),
            ScriptLayout.remapForSlot(paths, "starlight", "Novaria"),
        )
        // Case/whitespace-insensitive slot id.
        assertEquals(
            ScriptLayout.remapForSlot(paths, "Special", "Novaria"),
            ScriptLayout.remapForSlot(paths, "  special ", "Novaria"),
        )
    }

    @Test
    fun remapLeavesNonBundlesAlone() {
        val paths = listOf("Art/android/h/hero_x", "UI/android/button", "Art/android/h/heroshow_x_add.unity3d")
        assertEquals(paths, ScriptLayout.remapForSlot(paths, "starlight", "Novaria"))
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
