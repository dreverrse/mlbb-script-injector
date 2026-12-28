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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Lightweight, offline-first MLBB skin artwork loader backed by compressed WebP splash images
 * bundled in assets/art/ with an in-memory LRU cache for silky scrolling.
 */
object HeroArtLoader {
    private const val ART_DIR = "art"
    private const val MANIFEST_PATH = "art/manifest.json"

    private data class ArtManifest(
        val scripts: Map<String, String>,
        val heroes: Map<String, String>,
    )

    @Volatile
    private var manifest: ArtManifest? = null

    private val bitmapCache = object : LruCache<String, ImageBitmap>(72) {}

    private fun getManifest(ctx: Context): ArtManifest {
        manifest?.let { return it }
        return synchronized(this) {
            manifest?.let { return it }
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
                ArtManifest(scriptsMap, heroesMap)
            }.getOrDefault(ArtManifest(emptyMap(), emptyMap()))
            manifest = loaded
            loaded
        }
    }

    private fun resolveFilename(ctx: Context, scriptId: String, hero: String): String? {
        val m = getManifest(ctx)
        m.scripts[scriptId]?.takeIf { it.isNotBlank() }?.let { return it }
        val hKey = hero.trim().lowercase()
        if (hKey.isNotEmpty()) {
            m.heroes[hKey]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return null
    }

    fun peekCached(ctx: Context, scriptId: String, hero: String): ImageBitmap? {
        val m = manifest ?: return null
        val file = m.scripts[scriptId]?.takeIf { it.isNotBlank() }
            ?: m.heroes[hero.trim().lowercase()]?.takeIf { it.isNotBlank() }
            ?: return null
        return bitmapCache.get(file)
    }

    fun loadSync(ctx: Context, scriptId: String, hero: String): ImageBitmap? {
        val file = resolveFilename(ctx, scriptId, hero) ?: return null
        bitmapCache.get(file)?.let { return it }
        val decoded = runCatching {
            ctx.assets.open("$ART_DIR/$file").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull() ?: return null
        bitmapCache.put(file, decoded)
        return decoded
    }
}

@Composable
fun rememberSkinArtwork(scriptId: String, hero: String): ImageBitmap? {
    val ctx = LocalContext.current
    var artwork by remember(scriptId, hero) {
        mutableStateOf(HeroArtLoader.peekCached(ctx, scriptId, hero))
    }
    LaunchedEffect(scriptId, hero) {
        if (artwork == null) {
            artwork = withContext(Dispatchers.IO) {
                HeroArtLoader.loadSync(ctx, scriptId, hero)
            }
        }
    }
    return artwork
}
