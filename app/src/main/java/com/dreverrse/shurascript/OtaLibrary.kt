package com.dreverrse.shurascript

import android.content.Context
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Out-of-band library transport. Every script archive is a byte range inside a numbered
 * segment hosted next to a release (or any static host); the app downloads only the ranges
 * it needs, verifies the SHA-256 from the catalog, and caches segments on disk up to a cap.
 */
object OtaLibrary {

    const val DEFAULT_BASE = "https://github.com/dreverrse/mlbb-script-injector/releases/download/library/"

    /** Segments are tens of MB each; keep two around so switching skins rarely re-downloads. */
    private const val SEGMENT_CACHE_BUDGET = 160L * 1024 * 1024

    fun cacheDir(ctx: Context): File = File(ctx.filesDir, "library").apply { mkdirs() }

    fun baseUrl(): String {
        val stored = runCatching { BuildConfig.LIBRARY_BASE_URL }.getOrNull()
        val base = if (!stored.isNullOrBlank()) stored else DEFAULT_BASE
        return if (base.endsWith("/")) base else "$base/"
    }

    fun sha256(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(bytes).joinToString("") { "%02x".format(it) }
    }

    /** Full script archive for [entry], from cache, from a local segment, or from HTTP. */
    fun fetch(ctx: Context, entry: BuiltinEntry, onLog: (String) -> Unit = {}): ByteArray? {
        val blob = entry.blob ?: return null
        val want = blob.length.toInt()
        if (want <= 0 || blob.length > Int.MAX_VALUE) {
            onLog("Ukuran arsip tidak masuk akal: ${blob.length}")
            return null
        }
        val bytes = ByteArray(want)
        var got = 0
        while (got < want) {
            val chunk = mutableChunk(want - got)
            val n = readChunk(ctx, blob, got.toLong(), chunk)
            if (n <= 0) {
                onLog("Unduhan terputus di ${got}/${want} byte (${blob.segment})")
                return null
            }
            System.arraycopy(chunk, 0, bytes, got, n)
            got += n
        }
        if (blob.sha256.isNotBlank() && sha256(bytes) != blob.sha256) {
            onLog("Checksum gagal untuk ${entry.hero} ${entry.name}")
            return null
        }
        return bytes
    }

    /**
     * One slice of an archive as an HTTP range. A segment is served whole (chunk of [want] bytes,
     * or the rest of the archive when that is shorter); [offsetDelta] is how much of the archive
     * has already been downloaded, so a retry resumes instead of starting over.
     */
    fun rangeFor(blob: SegmentBlob, segmentSize: Long, offsetDelta: Long, want: Long): LongRange {
        val start = blob.offset + offsetDelta.coerceAtLeast(0L)
        val last = blob.offset + blob.length - 1
        val end = minOf(start + want.coerceAtLeast(1L) - 1L, last)
        return start..minOf(end, segmentSize - 1L)
    }

    /** Reads a range, preferring a complete cached segment and falling back to an HTTP range. */
    fun readRange(ctx: Context, segment: String, offset: Long, length: Long): ByteArray? {
        val f = File(cacheDir(ctx), segment)
        if (f.isFile && f.length() >= offset + length) {
            return runCatching {
                RandomAccessFile(f, "r").use { raf ->
                    val buf = ByteArray(length.toInt())
                    raf.seek(offset)
                    raf.readFully(buf)
                    buf
                }
            }.getOrNull()
        }
        return httpRange(segment, offset, length)
    }

    /** Same as [readRange] but appends into a caller buffer, so big archives stay chunked. */
    fun readChunk(ctx: Context, blob: SegmentBlob, offsetDelta: Long, into: ByteArray): Int {
        val segmentSize = blob.offset + blob.length
        val range = rangeFor(blob, segmentSize, offsetDelta, into.size.toLong())
        if (range.isEmpty()) return 0
        val want = (range.last - range.first + 1).toInt()
        val f = File(cacheDir(ctx), blob.segment)
        if (f.isFile && f.length() > range.last) {
            return runCatching {
                RandomAccessFile(f, "r").use { raf ->
                    raf.seek(range.first)
                    raf.readFully(into, 0, want)
                    want
                }
            }.getOrDefault(0)
        }
        val bytes = httpRange(blob.segment, range.first, want.toLong()) ?: return 0
        System.arraycopy(bytes, 0, into, 0, bytes.size)
        return bytes.size
    }

    private fun mutableChunk(size: Int): ByteArray = ByteArray(size.coerceIn(1, 4 * 1024 * 1024))

    /**
     * Opens an HTTP connection following 301/302/303/307/308 redirects explicitly so custom
     * headers (especially `Range` across GitHub Releases -> CDN host redirects) are preserved.
     */
    private fun openWithRedirects(
        startUrl: String,
        rangeHeader: String? = null,
        readTimeoutMs: Int = 60_000,
    ): HttpURLConnection? {
        var current = startUrl
        for (hop in 0 until 6) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "ShuraScript/3.0")
                setRequestProperty("Accept-Encoding", "identity")
                if (rangeHeader != null) setRequestProperty("Range", rangeHeader)
            }
            val code = conn.responseCode
            if (code in setOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) return null
                current = URL(URL(current), loc).toString()
                continue
            }
            return conn
        }
        return null
    }

    private fun httpRange(segment: String, offset: Long, length: Long): ByteArray? {
        val range = "bytes=$offset-${offset + length - 1}"
        val url = baseUrl() + segment
        for (attempt in 0 until 3) {
            var conn: HttpURLConnection? = null
            try {
                conn = openWithRedirects(url, rangeHeader = range, readTimeoutMs = 60_000) ?: continue
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    if (code in 400..499 && code != 429) return null
                    continue
                }
                val result = conn.inputStream.use { input ->
                    // If a mirror ignored Range and returned 200 OK from byte 0, skip to offset first.
                    if (code == 200 && offset > 0L) {
                        var toSkip = offset
                        val sink = ByteArray(16 * 1024)
                        while (toSkip > 0L) {
                            val n = input.read(sink, 0, minOf(sink.size.toLong(), toSkip).toInt())
                            if (n < 0) return@use null
                            toSkip -= n
                        }
                    }
                    val buf = ByteArray(length.toInt())
                    var read = 0
                    while (read < buf.size) {
                        val n = input.read(buf, read, buf.size - read)
                        if (n < 0) break
                        read += n
                    }
                    if (read == buf.size) buf else null
                }
                if (result != null) return result
            } catch (_: IOException) {
                if (attempt < 2) runCatching { Thread.sleep(350L * (attempt + 1)) }
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    /**
     * Pulls a whole segment into the cache (used to warm the library in the background).
     * Reports progress as 0..1.
     */
    fun downloadSegment(ctx: Context, segment: String, onProgress: (Float) -> Unit = {}): File? {
        val dest = File(cacheDir(ctx), segment)
        if (dest.isFile && dest.length() > 0) return dest
        val tmp = File(cacheDir(ctx), "$segment.part")
        var conn: HttpURLConnection? = null
        return try {
            conn = openWithRedirects(baseUrl() + segment, readTimeoutMs = 120_000) ?: return null
            if (conn.responseCode !in 200..299) return null
            val total = conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (dest.exists()) dest.delete()
            if (!tmp.renameTo(dest)) return null
            trimCache(ctx)
            dest
        } catch (e: IOException) {
            tmp.delete()
            null
        } finally {
            conn?.disconnect()
        }
    }

    /** Drops the oldest segments once the cache passes its budget. */
    fun trimCache(ctx: Context) {
        val files = cacheDir(ctx).listFiles()?.filter { it.isFile && !it.name.endsWith(".part") }.orEmpty()
        var total = files.sumOf { it.length() }
        if (total <= SEGMENT_CACHE_BUDGET) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= SEGMENT_CACHE_BUDGET) break
            total -= f.length()
            f.delete()
        }
    }

    /** Speeds up a download for small files: pulls the pinned script's segment up front. */
    fun prefetch(ctx: Context, entry: BuiltinEntry, onProgress: (Float) -> Unit = {}) {
        entry.blob?.let { downloadSegment(ctx, it.segment, onProgress) }
    }
}
