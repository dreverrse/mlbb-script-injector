package com.dreverrse.shurascript.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.dreverrse.shurascript.ui.theme.MlbbCatalogMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.math.max

/**
 * Dual-tier compressed HD/4K MLBB artwork loader:
 * 1. Instant offline placeholder from bundled WebP assets (`assets/art/skin_XXX.webp`).
 * 2. Automatic upgrade to crisp HD/4K hero portraits & official skin previews from
 *    `assets/art/hd_manifest.json`, compressed on disk as high-quality WebP (~86%) and
 *    decoded at adaptive resolution (lightweight card decode vs full unscaled 4K preview)
 *    with a memory-budgeted RAM LRU cache so scrolling 840+ skins stays silky smooth.
 */
object HeroArtLoader {
    private const val ART_DIR = "art"
    private const val MANIFEST_PATH = "art/manifest.json"
    private const val HD_MANIFEST_PATH = "art/hd_manifest.json"
    private const val CARD_MAX_DIM = 720
    private const val PREVIEW_MAX_DIM = 2400
    private const val DISK_COMPRESS_THRESHOLD_BYTES = 320 * 1024
    private const val DISK_MAX_CACHE_BYTES = 80L * 1024L * 1024L

    private data class LocalManifest(
        val scripts: Map<String, String>,
        val heroes: Map<String, String>,
    )

    data class HdHeroInfo(
        val portraitUrl: String,
        val iconUrl: String,
        val title: String,
    )

    data class HdSkinInfo(
        val imageUrl: String,
        val officialName: String,
    )

    private data class HdManifest(
        val heroes: Map<String, HdHeroInfo>,
        val scripts: Map<String, HdSkinInfo>,
    )

    @Volatile
    private var localManifest: LocalManifest? = null

    @Volatile
    private var hdManifest: HdManifest? = null

    private data class CachedEntry(val bitmap: ImageBitmap, val sizeKb: Int)

    private val ramBudgetKb: Int = run {
        val maxMemKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        (maxMemKb / 7).coerceIn(12 * 1024, 36 * 1024)
    }

    private val memCache = object : LruCache<String, CachedEntry>(ramBudgetKb) {
        override fun sizeOf(key: String, value: CachedEntry): Int = value.sizeKb.coerceAtLeast(1)
    }

    private fun getLocalManifest(ctx: Context): LocalManifest {
        localManifest?.let { return it }
        return synchronized(this) {
            localManifest?.let { return it }
            val loaded = runCatching {
                val raw = ctx.assets.open(MANIFEST_PATH).bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                val scriptsMap = HashMap<String, String>()
                root.optJSONObject("scripts")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        scriptsMap[k] = obj.optString(k)
                    }
                }
                val heroesMap = HashMap<String, String>()
                root.optJSONObject("heroes")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        heroesMap[k] = obj.optString(k)
                    }
                }
                LocalManifest(scriptsMap, heroesMap)
            }.getOrDefault(LocalManifest(emptyMap(), emptyMap()))
            localManifest = loaded
            loaded
        }
    }

    private fun getHdManifest(ctx: Context): HdManifest {
        hdManifest?.let { return it }
        return synchronized(this) {
            hdManifest?.let { return it }
            val loaded = runCatching {
                val raw = ctx.assets.open(HD_MANIFEST_PATH).bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                val heroesMap = HashMap<String, HdHeroInfo>()
                root.optJSONObject("heroes")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = obj.optJSONObject(k) ?: continue
                        heroesMap[k] = HdHeroInfo(
                            portraitUrl = item.optString("portrait"),
                            iconUrl = item.optString("icon"),
                            title = item.optString("title"),
                        )
                    }
                }
                val scriptsMap = HashMap<String, HdSkinInfo>()
                root.optJSONObject("scripts")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = obj.optJSONObject(k) ?: continue
                        scriptsMap[k] = HdSkinInfo(
                            imageUrl = item.optString("image"),
                            officialName = item.optString("officialName"),
                        )
                    }
                }
                HdManifest(heroesMap, scriptsMap)
            }.getOrDefault(HdManifest(emptyMap(), emptyMap()))
            hdManifest = loaded
            loaded
        }
    }

    fun heroTitle(ctx: Context, rawHero: String): String {
        val key = MlbbCatalogMeta.canonicalHeroKey(rawHero)
        return getHdManifest(ctx).heroes[key]?.title.orEmpty()
    }

    fun officialSkinName(ctx: Context, scriptId: String): String =
        getHdManifest(ctx).scripts[scriptId]?.officialName.orEmpty()

    private fun resolveLocalFilename(ctx: Context, scriptId: String, hero: String): String? {
        val m = getLocalManifest(ctx)
        m.scripts[scriptId]?.takeIf { it.isNotBlank() }?.let { return it }
        val cKey = MlbbCatalogMeta.canonicalHeroKey(hero)
        if (cKey.isNotEmpty()) {
            m.heroes[cKey]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val hKey = hero.trim().lowercase()
        if (hKey.isNotEmpty()) {
            m.heroes[hKey]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return null
    }

    private fun resolveHdUrl(
        ctx: Context,
        scriptId: String,
        hero: String,
        preferPortrait: Boolean,
        preferIcon: Boolean,
    ): String? {
        val hm = getHdManifest(ctx)
        val cKey = MlbbCatalogMeta.canonicalHeroKey(hero)
        val heroInfo = hm.heroes[cKey]
        if (preferIcon) {
            return heroInfo?.iconUrl?.takeIf { it.isNotBlank() }
                ?: heroInfo?.portraitUrl?.takeIf { it.isNotBlank() }
                ?: hm.scripts[scriptId]?.imageUrl?.takeIf { it.isNotBlank() }
        }
        return if (preferPortrait) {
            heroInfo?.portraitUrl?.takeIf { it.isNotBlank() }
                ?: hm.scripts[scriptId]?.imageUrl?.takeIf { it.isNotBlank() }
        } else {
            hm.scripts[scriptId]?.imageUrl?.takeIf { it.isNotBlank() }
                ?: heroInfo?.portraitUrl?.takeIf { it.isNotBlank() }
        }
    }

    private fun cacheKey(urlOrFile: String, highRes: Boolean): String =
        if (highRes) "hi:$urlOrFile" else "lo:$urlOrFile"

    fun peekCached(
        ctx: Context,
        scriptId: String,
        hero: String,
        preferPortrait: Boolean = false,
        preferIcon: Boolean = false,
        highRes: Boolean = false,
    ): ImageBitmap? {
        val hdUrl = resolveHdUrl(ctx, scriptId, hero, preferPortrait, preferIcon)
        if (hdUrl != null) {
            memCache.get(cacheKey(hdUrl, highRes))?.let { return it.bitmap }
            if (!highRes) {
                memCache.get(cacheKey(hdUrl, true))?.let { return it.bitmap }
            }
        }
        val m = localManifest ?: return null
        val file = m.scripts[scriptId]?.takeIf { it.isNotBlank() }
            ?: m.heroes[MlbbCatalogMeta.canonicalHeroKey(hero)]?.takeIf { it.isNotBlank() }
            ?: m.heroes[hero.trim().lowercase()]?.takeIf { it.isNotBlank() }
            ?: return null
        return memCache.get("loc:$file")?.bitmap
    }

    fun loadLocalSync(ctx: Context, scriptId: String, hero: String): ImageBitmap? {
        val file = resolveLocalFilename(ctx, scriptId, hero) ?: return null
        val k = "loc:$file"
        memCache.get(k)?.let { return it.bitmap }
        val bmp = runCatching {
            ctx.assets.open("$ART_DIR/$file").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull() ?: return null
        val entry = CachedEntry(bmp.asImageBitmap(), (bmp.byteCount / 1024).coerceAtLeast(1))
        memCache.put(k, entry)
        return entry.bitmap
    }

    fun loadHdSync(
        ctx: Context,
        scriptId: String,
        hero: String,
        preferPortrait: Boolean,
        preferIcon: Boolean = false,
        highRes: Boolean = false,
    ): ImageBitmap? {
        val url = resolveHdUrl(ctx, scriptId, hero, preferPortrait, preferIcon) ?: return null
        val key = cacheKey(url, highRes)
        memCache.get(key)?.let { return it.bitmap }

        val dir = File(ctx.cacheDir, "hd_art").apply { mkdirs() }
        val hash = sha1(url)
        val cachedFile = File(dir, "$hash.webp")

        val bytes = if (cachedFile.isFile && cachedFile.length() > 800L) {
            cachedFile.setLastModified(System.currentTimeMillis())
            runCatching { cachedFile.readBytes() }.getOrNull()
        } else {
            fetchBytes(url)?.let { downloaded ->
                if (downloaded.size > 800) {
                    val optimized = compressToWebpIfHeavy(downloaded)
                    runCatching {
                        val tmp = File(dir, "$hash.tmp")
                        tmp.writeBytes(optimized)
                        tmp.renameTo(cachedFile)
                        trimDiskCacheIfNeeded(dir)
                    }
                    optimized
                } else {
                    null
                }
            }
        } ?: return null

        val maxDim = if (highRes) PREVIEW_MAX_DIM else CARD_MAX_DIM
        val bmp = decodeSampled(bytes, maxDim, highRes) ?: return null
        val entry = CachedEntry(bmp.asImageBitmap(), (bmp.byteCount / 1024).coerceAtLeast(1))
        memCache.put(key, entry)
        return entry.bitmap
    }

    /**
     * Keeps downloaded HD/4K images crisp while compressing heavy PNG/JPEG sources into
     * lightweight lossy WebP (~86% quality) so disk usage and app smoothness stay optimal.
     */
    @Suppress("DEPRECATION")
    private fun compressToWebpIfHeavy(raw: ByteArray): ByteArray {
        if (raw.size <= DISK_COMPRESS_THRESHOLD_BYTES) return raw
        return runCatching {
            val decoded = decodeSampled(raw, PREVIEW_MAX_DIM, highRes = true) ?: return raw
            val out = ByteArrayOutputStream()
            val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }
            decoded.compress(fmt, 86, out)
            decoded.recycle()
            val compressed = out.toByteArray()
            if (compressed.size in 1024 until raw.size) compressed else raw
        }.getOrDefault(raw)
    }

    private fun decodeSampled(bytes: ByteArray, maxDim: Int, highRes: Boolean): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val w = bounds.outWidth
        val h = bounds.outHeight
        if (w <= 0 || h <= 0) return null

        var sample = 1
        val longest = max(w, h)
        while (longest / (sample * 2) >= maxDim) {
            sample *= 2
        }

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = if (highRes) Bitmap.Config.ARGB_8888 else Bitmap.Config.RGB_565
        }
        return runCatching {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }.getOrNull()
    }

    private fun trimDiskCacheIfNeeded(dir: File) {
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".webp") } ?: return
        var total = files.sumOf { it.length() }
        if (total <= DISK_MAX_CACHE_BYTES) return
        val target = (DISK_MAX_CACHE_BYTES * 3L) / 4L
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= target) break
            val len = f.length()
            if (f.delete()) total -= len
        }
    }

    private fun fetchBytes(urlStr: String): ByteArray? {
        var current = urlStr
        for (hop in 0 until 5) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(current).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 14_000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "ShuraScript/3.0")
                    setRequestProperty("Accept", "image/webp,image/*,*/*;q=0.8")
                }
                val code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val loc = conn.getHeaderField("Location") ?: return null
                    current = URL(URL(current), loc).toString()
                    continue
                }
                return if (code in 200..299) {
                    conn.inputStream.use { it.readBytes() }
                } else {
                    null
                }
            } catch (_: Exception) {
                return null
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun sha1(input: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }.take(20)
    }
}

/**
 * Loads instant local bundled artwork first, then seamlessly upgrades to crisp compressed HD/4K artwork.
 */
@Composable
fun rememberSkinArtwork(
    scriptId: String,
    hero: String,
    preferHeroPortrait: Boolean = false,
    preferHeroIcon: Boolean = false,
    highRes: Boolean = false,
): ImageBitmap? {
    val ctx = LocalContext.current
    var artwork by remember(scriptId, hero, preferHeroPortrait, preferHeroIcon, highRes) {
        mutableStateOf(
            HeroArtLoader.peekCached(
                ctx = ctx,
                scriptId = scriptId,
                hero = hero,
                preferPortrait = preferHeroPortrait,
                preferIcon = preferHeroIcon,
                highRes = highRes,
            ),
        )
    }
    LaunchedEffect(scriptId, hero, preferHeroPortrait, preferHeroIcon, highRes) {
        if (artwork == null) {
            val local = withContext(Dispatchers.IO) {
                HeroArtLoader.loadLocalSync(ctx, scriptId, hero)
            }
            if (local != null) artwork = local
        }
        val hd = withContext(Dispatchers.IO) {
            HeroArtLoader.loadHdSync(
                ctx = ctx,
                scriptId = scriptId,
                hero = hero,
                preferPortrait = preferHeroPortrait,
                preferIcon = preferHeroIcon,
                highRes = highRes,
            )
        }
        if (hd != null) artwork = hd
    }
    return artwork
}
