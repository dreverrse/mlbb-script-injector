package com.dreverrse.shurascript.ui.bridge

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.dreverrse.shurascript.BuildConfig
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

/**
 * Real GitHub Releases update checker & in-app APK updater for Shura Script.
 */
object AppUpdater {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/dreverrse/mlbb-script-injector/releases/latest"
    private const val RELEASES_PAGE =
        "https://github.com/dreverrse/mlbb-script-injector/releases/latest"
    private const val SHIZUKU_PLAY_URL =
        "https://play.google.com/store/apps/details?id=moe.shizuku.manager"

    // 15-minute grace window so the freshly built CI artifact doesn't flag itself as an update.
    private const val BUILD_GRACE_SECONDS = 900L

    data class UpdateInfo(
        val versionTag: String,
        val apkName: String,
        val downloadUrl: String,
        val sizeBytes: Long,
        val notes: String,
        val updatedAtEpoch: Long,
    )

    sealed class CheckResult {
        data class Available(val info: UpdateInfo) : CheckResult()
        data class UpToDate(val currentVersion: String) : CheckResult()
        data class Error(val message: String) : CheckResult()
    }

    sealed class InstallOutcome {
        data object LaunchedInstaller : InstallOutcome()
        data object NeedsInstallPermission : InstallOutcome()
        data class Failed(val message: String) : InstallOutcome()
    }

    fun checkForUpdate(): CheckResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ShuraScript/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return CheckResult.Error("Server merespons kode $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim().ifBlank { "v${BuildConfig.VERSION_NAME}" }
            val notes = json.optString("body").trim()
            val assets = json.optJSONArray("assets") ?: return CheckResult.UpToDate(BuildConfig.VERSION_NAME)

            var apkObj: JSONObject? = null
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apkObj = a
                    break
                }
            }
            if (apkObj == null) return CheckResult.UpToDate(BuildConfig.VERSION_NAME)

            val downloadUrl = apkObj.optString("browser_download_url").trim()
            if (downloadUrl.isBlank()) return CheckResult.UpToDate(BuildConfig.VERSION_NAME)

            val apkName = apkObj.optString("name", "shura-script.apk")
            val sizeBytes = apkObj.optLong("size", 0L)
            val updatedIso = apkObj.optString("updated_at").trim()
            val updatedEpoch = runCatching { Instant.parse(updatedIso).epochSecond }.getOrDefault(0L)

            val versionCompare = compareSemVer(tag, BuildConfig.VERSION_NAME)
            val hasNewerBuildOnSameTag = versionCompare == 0 &&
                updatedEpoch > BuildConfig.BUILD_TIME_EPOCH + BUILD_GRACE_SECONDS

            if (versionCompare > 0 || hasNewerBuildOnSameTag) {
                CheckResult.Available(
                    UpdateInfo(
                        versionTag = tag,
                        apkName = apkName,
                        downloadUrl = downloadUrl,
                        sizeBytes = sizeBytes,
                        notes = notes.ifBlank { "Pembaruan terbaru Shura Script siap dipasang." },
                        updatedAtEpoch = updatedEpoch,
                    ),
                )
            } else {
                CheckResult.UpToDate(BuildConfig.VERSION_NAME)
            }
        } catch (e: Exception) {
            CheckResult.Error(e.message ?: "Tidak dapat memeriksa pembaruan")
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Downloads the release APK with live progress (0f..1f) into `cacheDir/updates/`.
     * Follows redirects cleanly (GitHub Releases 302 -> CDN).
     */
    fun downloadApk(
        ctx: Context,
        info: UpdateInfo,
        onProgress: (Float) -> Unit,
    ): Result<File> = runCatching {
        val dir = File(ctx.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "shura-update.apk")
        val tmp = File(dir, "shura-update.apk.part")
        if (tmp.exists()) tmp.delete()

        var current = info.downloadUrl
        var conn: HttpURLConnection? = null
        try {
            for (hop in 0 until 6) {
                conn = (URL(current).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 25_000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "ShuraScript/${BuildConfig.VERSION_NAME}")
                }
                val code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val loc = conn.getHeaderField("Location")
                        ?: error("Redirect lokasi kosong")
                    conn.disconnect()
                    conn = null
                    current = URL(URL(current), loc).toString()
                    continue
                }
                if (code !in 200..299) {
                    error("Gagal mengunduh APK (HTTP $code)")
                }
                val total = conn.contentLengthLong.takeIf { it > 0L } ?: info.sizeBytes
                var downloaded = 0L
                val buf = ByteArray(16 * 1024)
                conn.inputStream.use { input ->
                    tmp.outputStream().use { out ->
                        while (true) {
                            val n = input.read(buf)
                            if (n <= 0) break
                            out.write(buf, 0, n)
                            downloaded += n
                            if (total > 0L) {
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                break
            }
        } finally {
            conn?.disconnect()
        }

        if (!tmp.isFile || tmp.length() < 100_000L) {
            tmp.delete()
            error("File APK unduhan tidak lengkap")
        }
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        onProgress(1f)
        target
    }

    /**
     * Launches Android's native package installer for the downloaded APK.
     * Requests "Install unknown apps" permission first on Android 8+ when needed.
     */
    fun launchApkInstaller(ctx: Context, apkFile: File): InstallOutcome {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !ctx.packageManager.canRequestPackageInstalls()
            ) {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${ctx.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(permIntent)
                return InstallOutcome.NeedsInstallPermission
            }

            val apkUri = FileProvider.getUriForFile(
                ctx,
                "${ctx.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            InstallOutcome.LaunchedInstaller
        } catch (e: Exception) {
            InstallOutcome.Failed(e.message ?: "Gagal membuka installer Android")
        }
    }

    fun openExternalUrl(ctx: Context, url: String = RELEASES_PAGE): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openShizukuStore(ctx: Context): Boolean = openExternalUrl(ctx, SHIZUKU_PLAY_URL)

    internal fun compareSemVer(remote: String, local: String): Int {
        val r = parseVersionParts(remote)
        val l = parseVersionParts(local)
        val len = maxOf(r.size, l.size)
        for (i in 0 until len) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv.compareTo(lv)
        }
        return 0
    }

    private fun parseVersionParts(raw: String): List<Int> =
        raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: 0 }
}
