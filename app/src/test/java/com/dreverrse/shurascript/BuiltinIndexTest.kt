package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuiltinIndexTest {

    private val sample = """
        {"version":2,"scripts":[
          {"id":"b_fanny_aspirant","name":"Aspirant","hero":"Fanny","files":63,"size":7340032,"zip":"library/b_fanny_aspirant.zip"},
          {"id":"b_akai_kungfu","name":"Kungfu Panda","hero":"Akai","files":31,"size":1048576,"zip":"library/b_akai_kungfu.zip","password":"shura"},
          {"id":"","name":"broken"}
        ]}
    """.trimIndent()

    @Test
    fun parsesEntriesAndSkipsBlankIds() {
        val index = BuiltinIndex.parse(sample)
        assertEquals(2, index.entries.size)
        assertEquals("Aspirant", index.entry("b_fanny_aspirant")?.name)
        assertEquals("Fanny", index.entry("b_fanny_aspirant")?.hero)
        assertEquals(63, index.entry("b_fanny_aspirant")?.fileCount)
        assertEquals("library/b_akai_kungfu.zip", index.entry("b_akai_kungfu")?.zip)
        assertEquals("shura", index.entry("b_akai_kungfu")?.password)
    }

    @Test
    fun totalsCoverEntries() {
        val index = BuiltinIndex.parse(sample)
        assertEquals(2, index.heroes)
        assertEquals(8388608L, index.totalBytes)
    }

    @Test
    fun missingFieldsFallBack() {
        val index = BuiltinIndex.parse("""{"scripts":[{"id":"b_x"}]}""")
        val entry = index.entry("b_x")
        assertEquals("b_x", entry?.name)
        assertEquals("library/b_x.zip", entry?.zip)
        assertEquals(0L, entry?.sizeBytes)
    }

    @Test
    fun emptyOrMalformedIndexIsEmpty() {
        assertTrue(BuiltinIndex.parse("""{"version":2,"scripts":[]}""").entries.isEmpty())
        assertTrue(BuiltinIndex.parse("{}").entries.isEmpty())
        assertNull(BuiltinIndex.parse("{}").entry("nope"))
    }
}
