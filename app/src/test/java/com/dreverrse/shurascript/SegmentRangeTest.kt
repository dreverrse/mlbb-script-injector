package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Range arithmetic keeps the APK small; a wrong range corrupts every archive. */
class SegmentRangeTest {

    private fun blob(offset: Long, length: Long) = SegmentBlob("seg_00", offset, length, "aa")

    @Test
    fun chunkCoversExactlyTheArchive() {
        val b = blob(1_000_000L, 7_340_032L)
        val segmentSize = b.offset + b.length
        val range = OtaLibrary.rangeFor(b, segmentSize, offsetDelta = 0L, want = 7_340_032L)
        assertEquals(1_000_000L, range.first)
        assertEquals(8_340_031L, range.last)
        assertEquals(7_340_032L, range.last - range.first + 1)
    }

    @Test
    fun chunksWalkTheArchiveContiguously() {
        val b = blob(5L, 10L)
        val segmentSize = b.offset + b.length
        val covered = mutableListOf<Long>()
        var delta = 0L
        while (delta < b.length) {
            val r = OtaLibrary.rangeFor(b, segmentSize, delta, want = 4L)
            for (x in r.first..r.last) covered += x
            delta += r.last - r.first + 1
        }
        assertEquals((5L..14L).toList(), covered)
    }

    @Test
    fun neverReadsPastTheArchiveOrTheSegment() {
        val segSize = 44L * 1024 * 1024
        val tail = blob(segSize - 10, 10)
        assertEquals(segSize - 1, OtaLibrary.rangeFor(tail, segSize, 0L, want = 64L).last)

        // An archive claiming more bytes than the segment holds is clamped to the byte that is
        // still readable, so a bad catalog can never trigger an out-of-range request.
        val over = blob(100L, 2 * segSize)
        assertEquals(segSize - 1, OtaLibrary.rangeFor(over, segSize, 0L, 3L * segSize).last)
    }

    @Test
    fun finishedArchiveAsksForNothing() {
        val b = blob(10L, 10L)
        assertTrue(
            "a complete archive must not issue a request",
            OtaLibrary.rangeFor(b, 20L, offsetDelta = 10L, want = 64L).isEmpty(),
        )
    }

    @Test
    fun resumeStartsWhereTheLastChunkStopped() {
        val b = blob(100L, 1000L)
        val r = OtaLibrary.rangeFor(b, 1100L, offsetDelta = 400L, want = 512L)
        assertEquals(500L, r.first)
        assertEquals(1011L, r.last)
        // want longer than what is left: clamped to the archive end.
        assertEquals(1099L, OtaLibrary.rangeFor(b, 1100L, 400L, 5000L).last)
    }

    @Test
    fun segmentsAreAddressableByName() {
        val index = BuiltinIndex(
            listOf(
                BuiltinEntry(
                    id = "b_x", name = "Collector", hero = "Fanny", fileCount = 3,
                    sizeBytes = 10L, zip = "library/b_x.zip",
                    blob = SegmentBlob("seg_07", 0L, 10L, "aa"),
                ),
            ),
        )
        assertEquals("seg_07", index.entry("b_x")?.blob?.segment)
        assertEquals("aa", index.entry("b_x")?.checksum)
    }
}
