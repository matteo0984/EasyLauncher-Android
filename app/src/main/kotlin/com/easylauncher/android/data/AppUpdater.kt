package com.easylauncher.android.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.easylauncher.android.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val version: String,
    val tag: String,
    val notes: String,
    val downloadUrl: String,
    val htmlUrl: String,
    val sizeBytes: Long
)

object AppUpdater {
    private const val GITHUB_LATEST_API =
        "https://api.github.com/repos/matteo0984/EasyLauncher-Android/releases/latest"
    const val GITHUB_RELEASES_URL =
        "https://github.com/matteo0984/EasyLauncher-Android/releases"

    private fun parseVersion(ver: String): List<Int> {
        val nums = Regex("""\d+""").findAll(ver).mapNotNull { it.value.toIntOrNull() }.toList()
        return nums.ifEmpty { listOf(0) }
    }

    fun isNewerVersion(remoteVer: String, currentVer: String = BuildConfig.VERSION_NAME): Boolean {
        val r = parseVersion(remoteVer)
        val c = parseVersion(currentVer)
        val n = maxOf(r.size, c.size)
        for (i in 0 until n) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv > cv) return true
            if (rv < cv) return false
        }
        return false
    }

    suspend fun checkForUpdates(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val conn = (URL(GITHUB_LATEST_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "EasyLauncher-Android-Updater")
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext null
            val body = conn.inputStream.bufferedReader().readText()
            val obj = JSONObject(body)
            val tag = obj.optString("tag_name", "").trim()
            val cleanVer = tag.removePrefix("v").removePrefix("V").trim()
            if (cleanVer.isBlank() || !isNewerVersion(cleanVer)) return@withContext null

            var dlUrl = ""
            var dlSize = 0L
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.optJSONObject(i) ?: continue
                    val name = a.optString("name", "").lowercase()
                    if (name.endsWith(".apk")) {
                        dlUrl = a.optString("browser_download_url", "")
                        dlSize = a.optLong("size", 0L)
                        break
                    }
                }
            }
            AppUpdateInfo(
                version = cleanVer,
                tag = tag,
                notes = obj.optString("body", "").trim(),
                downloadUrl = dlUrl,
                htmlUrl = obj.optString("html_url", GITHUB_RELEASES_URL),
                sizeBytes = dlSize
            )
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        url: String,
        onProgress: (done: Long, total: Long) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val outFile = File(updatesDir, "EasyLauncher-update.apk")
        if (outFile.exists()) outFile.delete()

        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "EasyLauncher-Android-Updater")
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext null
            val total = conn.contentLengthLong.coerceAtLeast(0L)
            var done = 0L
            val buf = ByteArray(64 * 1024)
            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { fos ->
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        done += n
                        withContext(Dispatchers.Main) {
                            onProgress(done, total)
                        }
                    }
                }
            }
            if (outFile.isFile && outFile.length() > 100_000L) outFile else null
        } catch (_: Throwable) {
            runCatching { if (outFile.exists()) outFile.delete() }
            null
        } finally {
            conn.disconnect()
        }
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
