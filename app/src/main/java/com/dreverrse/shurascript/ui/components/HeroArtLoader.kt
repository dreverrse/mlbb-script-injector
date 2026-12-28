package com.dreverrse.shurascript.ui.components

import android.content.Context
import android.graphics.BitmapFactory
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
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Dual-tier MLBB artwork loader:
 * 1. Instant offline placeholder from bundled WebP assets (`assets/art/skin_XXX.webp`).
 * 2. Automatic upgrade to razor-sharp HD hero portraits & official skin previews from
 *    `assets/art/hd_manifest.json` (`mlbbdex.com`) cached on disk (`cacheDir/hd_art`) + RAM LRU.
 */
object HeroArtLoader {
    private const val ART_DIR = "art"
    private const val MANIFEST_PATH = "art/manifest.json"
    private const val HD_MANIFEST_PATH = "art/hd_manifest.json"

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

    private val localCache = object : LruCache<String, ImageBitmap>(64) {}
    private val hdCache = object : LruCache<String, ImageBitmap>(84) {}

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
        val hKey = hero.trim().lowercase()
        if (hKey.isNotEmpty()) {
            m.heroes[hKey]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return null
    }

    fun peekCached(ctx: Context, scriptId: String, hero: String, preferPortrait: Boolean = false): ImageBitmap? {
        val hdUrl = resolveHdUrl(ctx, scriptId, hero, preferPortrait)
        if (hdUrl != null) {
            hdCache.get(hdUrl)?.let { return it }
        }
        val m = localManifest ?: return null
        val file = m.scripts[scriptId]?.takeIf { it.isNotBlank() }
            ?: m.heroes[hero.trim().lowercase()]?.takeIf { it.isNotBlank() }
            ?: return null
        return localCache.get(file)
    }

    fun loadLocalSync(ctx: Context, scriptId: String, hero: String): ImageBitmap? {
        val file = resolveLocalFilename(ctx, scriptId, hero) ?: return null
        localCache.get(file)?.let { return it }
        val decoded = runCatching {
            ctx.assets.open("$ART_DIR/$file").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull() ?: return null
        localCache.put(file, decoded)
        return decoded
    }

    private fun resolveHdUrl(ctx: Context, scriptId: String, hero: String, preferPortrait: Boolean): String? {
        val hm = getHdManifest(ctx)
        val cKey = MlbbCatalogMeta.canonicalHeroKey(hero)
        return if (preferPortrait) {
            hm.heroes[cKey]?.portraitUrl?.takeIf { it.isNotBlank() }
                ?: hm.scripts[scriptId]?.imageUrl?.takeIf { it.isNotBlank() }
        } else {
            hm.scripts[scriptId]?.imageUrl?.takeIf { it.isNotBlank() }
                ?: hm.heroes[cKey]?.portraitUrl?.takeIf { it.isNotBlank() }
        }
    }

    fun loadHdSync(ctx: Context, scriptId: String, hero: String, preferPortrait: Boolean): ImageBitmap? {
        val url = resolveHdUrl(ctx, scriptId, hero, preferPortrait) ?: return null
        hdCache.get(url)?.let { return it }

        val dir = File(ctx.cacheDir, "hd_art").apply { mkdirs() }
        val hash = sha1(url)
        val cachedFile = File(dir, "$hash.webp")

        val bytes = if (cachedFile.isFile && cachedFile.length() > 800L) {
            runCatching { cachedFile.readBytes() }.getOrNull()
        } else {
            fetchBytes(url)?.also { downloaded ->
                if (downloaded.size > 800) {
                    runCatching {
                        val tmp = File(dir, "$hash.tmp")
                        tmp.writeBytes(downloaded)
                        tmp.renameTo(cachedFile)
                    }
                }
            }
        } ?: return null

        val bmp = runCatching {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull() ?: return null
        hdCache.put(url, bmp)
        return bmp
    }

    private fun fetchBytes(urlStr: String): ByteArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "ShuraScript/3.0")
            }
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun sha1(input: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }.take(20)
    }
}

/**
 * Loads instant local bundled artwork first, then seamlessly upgrades to crisp HD mlbbdex artwork.
 */
@Composable
fun rememberSkinArtwork(
    scriptId: String,
    hero: String,
    preferHeroPortrait: Boolean = false,
): ImageBitmap? {
    val ctx = LocalContext.current
    var artwork by remember(scriptId, hero, preferHeroPortrait) {
        mutableStateOf(HeroArtLoader.peekCached(ctx, scriptId, hero, preferHeroPortrait))
    }
    LaunchedEffect(scriptId, hero, preferHeroPortrait) {
        if (artwork == null) {
            val local = withContext(Dispatchers.IO) {
                HeroArtLoader.loadLocalSync(ctx, scriptId, hero)
            }
            if (local != null) artwork = local
        }
        val hd = withContext(Dispatchers.IO) {
            HeroArtLoader.loadHdSync(ctx, scriptId, hero, preferHeroPortrait)
        }
        if (hd != null) artwork = hd
    }
    return artwork
}
