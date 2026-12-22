package dev.ubs.assistant

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

data class UpdateRelease(
    val versionName: String,
    val versionCode: Int,
    val title: String,
    val notes: String,
    val apkUrl: String,
    val checksumUrl: String
)

object AppUpdater {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatest(repository: String, currentVersionCode: Int): UpdateRelease? = withContext(Dispatchers.IO) {
        val clean = repository.trim()
        require(Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(clean)) {
            "Enter your GitHub repository as owner/repository."
        }
        val request = Request.Builder()
            .url("https://api.github.com/repos/$clean/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException("GitHub update check failed (${response.code}). ${body.take(180)}")
            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v")
            require(Regex("^\\d+\\.\\d+\\.\\d+$").matches(tag)) {
                "Release tag must use semantic versioning, such as v0.7.1."
            }
            val parts = tag.split('.')
            val major = parts[0].toLongOrNull() ?: throw IOException("The release version is invalid.")
            val minor = parts[1].toLongOrNull() ?: throw IOException("The release version is invalid.")
            val patch = parts[2].toLongOrNull()
                ?: throw IOException("The release version is invalid.")
            require(minor < 1_000 && patch < 1_000) { "The release version is outside the supported range." }
            val codeLong = major * 1_000_000L + minor * 1_000L + patch
            require(codeLong in 1L..2_100_000_000L) { "The release version code is outside Android's supported range." }
            val code = codeLong.toInt()
            if (code <= currentVersionCode) {
                null
            } else {
                val assets = json.optJSONArray("assets") ?: throw IOException("This release has no downloadable assets.")
                var apk: String? = null
                var checksum: String? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    when (asset.optString("name")) {
                        "ubs-release.apk" -> apk = asset.optString("browser_download_url")
                        "ubs-release.apk.sha256" -> checksum = asset.optString("browser_download_url")
                    }
                }
                UpdateRelease(
                    versionName = tag,
                    versionCode = code,
                    title = json.optString("name").ifBlank { "UBS $tag" },
                    notes = json.optString("body").take(2_500),
                    apkUrl = apk ?: throw IOException("The release is missing ubs-release.apk."),
                    checksumUrl = checksum ?: throw IOException("The release is missing the SHA-256 checksum asset.")
                )
            }
        }
    }

    suspend fun downloadVerified(context: Context, release: UpdateRelease): File = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "app-updates").apply { mkdirs() }
        val apk = File(folder, "ubs-${release.versionName}.apk")
        val checksumFile = File(folder, "ubs-${release.versionName}.sha256")
        try {
            downloadTo(release.apkUrl, apk, minimumBytes = 1_000_000L, maximumBytes = 800_000_000L)
            downloadTo(release.checksumUrl, checksumFile, minimumBytes = 64L, maximumBytes = 256L)
            val checksumText = checksumFile.readText(Charsets.UTF_8).trim()
            val expected = checksumText.split(Regex("\\s+"), limit = 2)
                .first().lowercase(Locale.ROOT)
            require(Regex("^[a-f0-9]{64}$").matches(expected)) { "The release checksum file is invalid." }
            val digest = MessageDigest.getInstance("SHA-256")
            BufferedInputStream(apk.inputStream()).use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val actual = digest.digest().joinToString("") { byte ->
                (byte.toInt() and 0xff).toString(16).padStart(2, '0')
            }
            require(actual.equals(expected, ignoreCase = true)) { "The downloaded update failed its SHA-256 check." }
            checksumFile.delete()
            apk
        } catch (error: Exception) {
            apk.delete()
            checksumFile.delete()
            throw error
        }
    }

    private fun downloadTo(url: String, destination: File, minimumBytes: Long, maximumBytes: Long = Long.MAX_VALUE) {
        val uri = Uri.parse(url)
        require(uri.scheme == "https" && uri.host == "github.com") {
            "The release asset URL is not a trusted GitHub HTTPS download."
        }
        val request = Request.Builder().url(url).header("Accept", "application/octet-stream").build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Download failed (${response.code}).")
            val body = response.body ?: throw IOException("The update server returned an empty file.")
            val declaredLength = body.contentLength()
            if (declaredLength >= 0L) {
                require(declaredLength in minimumBytes..maximumBytes) {
                    "The update asset has an unexpected file size."
                }
            }
            BufferedInputStream(body.byteStream()).use { input ->
                destination.outputStream().buffered().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= maximumBytes) { "The update asset exceeds the allowed download size." }
                        output.write(buffer, 0, count)
                    }
                    require(total >= minimumBytes) { "The downloaded update asset is incomplete." }
                }
            }
        }
    }

    fun canInstallPackages(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
            .setData(Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun installUpdate(context: Context, apk: File) {
        require(apk.exists() && apk.length() > 1_000_000L) { "Update APK is missing or incomplete." }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
