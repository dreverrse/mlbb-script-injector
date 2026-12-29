package com.dreverrse.shurascript

import android.os.Environment
import android.os.ParcelFileDescriptor
import com.dreverrse.shurascript.IFileService
import java.io.File
import kotlin.system.exitProcess

/**
 * Pure-JVM storage discovery helper for MLBB assets directories.
 *
 * Does NOT rely on `File("/storage/emulated").listFiles()`, which returns `null` for ADB shell
 * (uid 2000) on Android 11-15 devices where `/storage/emulated` is `0711` (`drwx--x--x`).
 */
internal object MlbbStorageLocator {
    val MLBB_PACKAGES = listOf(
        "com.mobile.legends",
        "com.mobilelegends.mi",
        "com.mobile.legends.usa",
        "com.vng.mlbbvn",
        "com.mobile.legends.hwag",
        "com.mobile.legends.tap",
    )
    const val DRAGON_SUFFIX = "files/dragon2017"
    const val ASSETS_SUFFIX = "$DRAGON_SUFFIX/assets"
    private val COMMON_USER_IDS = listOf("0", "10", "11", "12", "95", "150", "999")

    fun findMlbbAssetsDirs(
        emulatedRoot: File = File("/storage/emulated"),
        extraRoots: List<File> = defaultExtraStorageRoots(),
    ): List<String> {
        val candidateUserDirs = LinkedHashMap<String, File>()

        fun addRoot(dir: File?) {
            if (dir == null) return
            candidateUserDirs.putIfAbsent(dir.absolutePath, dir)
        }

        // 1. Direct primary user path first — works even when /storage/emulated is 0711 (non-listable).
        addRoot(File(emulatedRoot, "0"))

        // 2. Any user directories visible if /storage/emulated is listable.
        val listedUsers = runCatching { emulatedRoot.listFiles() }.getOrNull()
            .orEmpty()
            .filter { it.isDirectory }
            .sortedBy { it.name.toIntOrNull() ?: Int.MAX_VALUE }
        for (u in listedUsers) addRoot(u)

        // 3. Common multi-user / Dual Apps / Secure Folder IDs when emulatedRoot isn't listable.
        for (uid in COMMON_USER_IDS) {
            addRoot(File(emulatedRoot, uid))
        }

        // 4. Symlink / OEM / root mount fallbacks (/sdcard, external storage, /data/media/0).
        for (root in extraRoots) addRoot(root)

        val exactAssets = LinkedHashMap<String, String>()
        val dragonFallback = LinkedHashMap<String, String>()

        fun record(map: LinkedHashMap<String, String>, dir: File) {
            val canonical = runCatching { dir.canonicalPath }.getOrDefault(dir.absolutePath)
            map.putIfAbsent(canonical, dir.absolutePath)
        }

        for (userDir in candidateUserDirs.values) {
            val androidData = File(userDir, "Android/data")

            // Direct probe for every known MLBB package (works even when Android/data isn't listable).
            for (pkg in MLBB_PACKAGES) {
                val pkgDir = File(androidData, pkg)
                val assets = File(pkgDir, ASSETS_SUFFIX)
                if (assets.isDirectory) {
                    record(exactAssets, assets)
                    continue
                }
                val dragon = File(pkgDir, DRAGON_SUFFIX)
                if (dragon.isDirectory) {
                    record(dragonFallback, assets)
                }
            }

            // Dynamic scan of Android/data/* for any regional or cloned MLBB package carrying dragon2017.
            val dataChildren = runCatching { androidData.listFiles() }.getOrNull().orEmpty()
            for (pkgDir in dataChildren) {
                if (!pkgDir.isDirectory) continue
                val assets = File(pkgDir, ASSETS_SUFFIX)
                if (assets.isDirectory) {
                    record(exactAssets, assets)
                } else if (File(pkgDir, DRAGON_SUFFIX).isDirectory) {
                    record(dragonFallback, assets)
                }
            }
        }

        val merged = LinkedHashMap<String, String>()
        merged.putAll(exactAssets)
        for ((k, v) in dragonFallback) {
            merged.putIfAbsent(k, v)
        }
        return merged.values.toList()
    }

    private fun defaultExtraStorageRoots(): List<File> {
        val out = ArrayList<File>(4)
        runCatching { Environment.getExternalStorageDirectory() }.getOrNull()?.let { out.add(it) }
        out.add(File("/sdcard"))
        out.add(File("/mnt/user/0/emulated/0"))
        out.add(File("/data/media/0"))
        return out
    }
}

/**
 * Shizuku UserService implementation. Instantiated by Shizuku in its own process and
 * bound to the ADB shell identity, which is the only uid besides root that can still
 * write inside another app's Android/data on Android 11+.
 * This is NOT an Android Service.
 */
class FileService : IFileService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun openFileForRead(path: String): ParcelFileDescriptor {
        val file = File(path)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun writeFile(source: ParcelFileDescriptor, destPath: String): Boolean {
        return try {
            val dest = File(destPath)
            dest.parentFile?.mkdirs()
            ParcelFileDescriptor.AutoCloseInputStream(source).use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun deleteFile(path: String): Boolean {
        return try {
            File(path).delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun listFiles(path: String): List<String> {
        return try {
            File(path).listFiles()?.map { it.absolutePath } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override fun mkdirs(path: String): Boolean {
        return try {
            val dir = File(path)
            dir.exists() || dir.mkdirs()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun exists(path: String): Boolean {
        return try {
            File(path).exists()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun listMlbbAssetsDirs(): Array<String> {
        return try {
            MlbbStorageLocator.findMlbbAssetsDirs().toTypedArray()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyArray()
        }
    }
}
