package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuiltinIndexTest {

    private val sample = """
        {"version":3,"segments":[{"name":"seg_00","size":47469382}],"scripts":[
          {"id":"b_fanny_aspirant","name":"Aspirant","hero":"Fanny","files":63,"size":7340032,"segment":"seg_00","offset":0,"length":7340032,"sha256":"aa"},
          {"id":"b_akai_kungfu","name":"Kungfu Panda","hero":"Akai","files":31,"size":1048576,"segment":"seg_00","offset":7340032,"length":1048576,"sha256":"bb","password":"shura"},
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
        assertEquals("shura", index.entry("b_akai_kungfu")?.password)
    }

    @Test
    fun segmentRangesAreParsed() {
        val blob = BuiltinIndex.parse(sample).entry("b_akai_kungfu")?.blob
        assertEquals("seg_00", blob?.segment)
        assertEquals(7340032L, blob?.offset)
        assertEquals(1048576L, blob?.length)
        assertEquals("bb", blob?.sha256)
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
        assertNull(entry?.blob)
    }

    @Test
    fun emptyOrMalformedIndexIsEmpty() {
        assertTrue(BuiltinIndex.parse("""{"version":3,"scripts":[]}""").entries.isEmpty())
        assertTrue(BuiltinIndex.parse("{}").entries.isEmpty())
        assertNull(BuiltinIndex.parse("{}").entry("nope"))
    }
}
