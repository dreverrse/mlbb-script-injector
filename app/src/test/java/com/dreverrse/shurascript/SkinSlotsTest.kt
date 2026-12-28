package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Slot contract (docs/FRONTEND_TO_BACKEND.md): the backend may advertise only the slots it can
 * really deploy. Every archive in this library writes the hero's base asset paths, so "basic" is
 * the only slot that is genuinely supported; the others must stay advertised-but-disabled.
 */
class SkinSlotsTest {

    private val entries = listOf(
        BuiltinEntry("script-skin-chou-kof", "Kof", "Chou", 39, 6_807_583L, "library/x.zip"),
        BuiltinEntry("script-skin-chou-stun", "Stun", "Chou", 36, 8_275_626L, "library/y.zip"),
        BuiltinEntry("script-skin-aamon-soul-vessel", "Soul Vessel", "Aamon", 123, 11_595_042L, "library/z.zip"),
    )

    @Test
    fun onlyTheBaseSlotIsDeployable() {
        val slots = SkinSlots.slotsFor("Chou", entries)
        assertEquals(listOf("basic", "elite", "special", "starlight"), slots.map { it.id })
        assertTrue(slots.first().supported)
        assertTrue(slots.drop(1).none { it.supported })
        assertTrue(slots.all { it.label.isNotBlank() })
    }

    @Test
    fun isSupportedMatchesWhatTheBackendCanDo() {
        assertTrue(SkinSlots.isSupported("basic"))
        assertTrue(SkinSlots.isSupported("Basic"))
        assertTrue(SkinSlots.isSupported("default"))
        assertFalse(SkinSlots.isSupported("elite"))
        assertFalse(SkinSlots.isSupported("special"))
        assertFalse(SkinSlots.isSupported(""))
        assertEquals("basic", SkinSlots.normalize("Default"))
        assertEquals("starlight", SkinSlots.normalize("  Starlight "))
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
            assertEquals(listOf("basic"), entry.supportedSlots)
            assertTrue(SkinSlots.isSupported(entry.replaces))
        }
    }

    @Test
    fun activeReplacementsAreKeyedByLowercaseHero() {
        val slotById = mapOf(
            "script-skin-chou-kof" to "basic",
            "script-skin-aamon-soul-vessel" to "basic",
        )
        val active = SkinSlots.activeMap(entries, slotById)
        assertEquals(2, active.size)
        assertEquals("basic" to "script-skin-chou-kof", active["chou"])
        assertEquals("basic" to "script-skin-aamon-soul-vessel", active["aamon"])

        // Nothing installed -> nothing reported; unknown ids are ignored rather than invented.
        assertTrue(SkinSlots.activeMap(entries, emptyMap()).isEmpty())
        assertTrue(SkinSlots.activeMap(entries, mapOf("ghost" to "basic")).isEmpty())
    }
}
