package com.dreverrse.shurascript

import android.os.ParcelFileDescriptor
import com.dreverrse.shurascript.IFileService
import java.io.File
import kotlin.system.exitProcess

/**
 * Shizuku UserService implementation. Instantiated by Shizuku in its own process and
 * bound to the ADB shell identity, which is the only uid besides root that can still
 * write inside another app's Android/data on Android 11+.
 * This is NOT an Android Service.
 */
class FileService : IFileService.Stub() {

    companion object {
        private val MLBB_PACKAGES = listOf("com.mobile.legends", "com.mobilelegends.mi")
        private const val ASSETS_SUFFIX = "/files/dragon2017/assets"
    }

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
        val found = ArrayList<String>()
        try {
            val emulatedRoot = File("/storage/emulated")
            val users = emulatedRoot.listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name.toIntOrNull() ?: Int.MAX_VALUE }
            for (userDir in users) {
                for (pkg in MLBB_PACKAGES) {
                    val assets = File(userDir, "Android/data/$pkg$ASSETS_SUFFIX")
                    if (assets.isDirectory) found.add(assets.absolutePath)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return found.toTypedArray()
    }
}
