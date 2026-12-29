package com.dreverrse.shurascript

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FileServicePathTest {

    @get:Rule
    val tmp = TemporaryFolder()

    /** Simulates Android 11+ `/storage/emulated` having `0711` (traverse ok, listFiles == null). */
    private class NonListableDir(path: String) : File(path) {
        override fun listFiles(): Array<File>? = null
    }

    @Test
    fun findsPrimaryMlbbWhenEmulatedRootIsNotListable() {
        val emulated = tmp.newFolder("emulated")
        val assets = File(emulated, "0/Android/data/com.mobile.legends/files/dragon2017/assets")
        assertTrue(assets.mkdirs())

        val found = MlbbStorageLocator.findMlbbAssetsDirs(
            emulatedRoot = NonListableDir(emulated.absolutePath),
            extraRoots = emptyList(),
        )
        assertEquals(listOf(assets.absolutePath), found)
    }

    @Test
    fun findsRegionalAndDualAppPackages() {
        val emulated = tmp.newFolder("emulated")
        val usaAssets = File(emulated, "0/Android/data/com.mobile.legends.usa/files/dragon2017/assets")
        val dualAssets = File(emulated, "999/Android/data/com.mobile.legends/files/dragon2017/assets")
        assertTrue(usaAssets.mkdirs())
        assertTrue(dualAssets.mkdirs())

        val found = MlbbStorageLocator.findMlbbAssetsDirs(
            emulatedRoot = NonListableDir(emulated.absolutePath),
            extraRoots = emptyList(),
        )
        assertEquals(listOf(usaAssets.absolutePath, dualAssets.absolutePath), found)
    }

    @Test
    fun findsUnknownPackageCarryingDragon2017AndDeduplicatesRoots() {
        val emulated = tmp.newFolder("emulated")
        val user0 = File(emulated, "0")
        val custom = File(user0, "Android/data/com.custom.mlbb.clone/files/dragon2017/assets")
        assertTrue(custom.mkdirs())

        val found = MlbbStorageLocator.findMlbbAssetsDirs(
            emulatedRoot = emulated,
            extraRoots = listOf(user0),
        )
        assertEquals(listOf(custom.absolutePath), found)
    }

    @Test
    fun fallsBackToDragon2017WhenAssetsSubdirNotYetCreated() {
        val emulated = tmp.newFolder("emulated")
        val dragon = File(emulated, "0/Android/data/com.vng.mlbbvn/files/dragon2017")
        assertTrue(dragon.mkdirs())

        val found = MlbbStorageLocator.findMlbbAssetsDirs(
            emulatedRoot = NonListableDir(emulated.absolutePath),
            extraRoots = emptyList(),
        )
        assertEquals(listOf(File(dragon, "assets").absolutePath), found)
    }
}
