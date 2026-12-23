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
import org.json.JSONArray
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

sealed interface UpdateCheckResult {
    data object NoPublishedRelease : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Available(val release: UpdateRelease) : UpdateCheckResult
}

object AppUpdater {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatest(repository: String, currentVersionCode: Int): UpdateCheckResult = withContext(Dispatchers.IO) {
        val clean = repository.trim()
        require(Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(clean)) {
            "Enter your GitHub repository as owner/repository."
        }
        val request = Request.Builder()
            .url("https://api.github.com/repos/$clean/releases?per_page=10")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "UBS-Android-Updater")
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                when (response.code) {
                    403 -> throw IOException(
                        "GitHub rate-limited the update check. Wait a little and try again."
                    )
                    404 -> throw IOException(
                        "GitHub could not find this public repository. Check the owner/repository field."
                    )
                    else -> throw IOException(
                        "GitHub update check failed (HTTP ${response.code}). ${body.take(160)}"
                    )
                }
            }

            val releases = JSONArray(body)
            var latest: JSONObject? = null
            for (index in 0 until releases.length()) {
                val release = releases.optJSONObject(index) ?: continue
                if (!release.optBoolean("draft", false) && !release.optBoolean("prerelease", false)) {
                    latest = release
                    break
                }
            }
            val json = latest ?: return@withContext UpdateCheckResult.NoPublishedRelease

            val tag = json.optString("tag_name").removePrefix("v")
            require(Regex("^\\d+\\.\\d+\\.\\d+$").matches(tag)) {
                "The newest release tag must use semantic versioning, such as v0.9.1."
            }
            val parts = tag.split('.')
            val major = parts[0].toLongOrNull() ?: throw IOException("The release version is invalid.")
            val minor = parts[1].toLongOrNull() ?: throw IOException("The release version is invalid.")
            val patch = parts[2].toLongOrNull() ?: throw IOException("The release version is invalid.")
            require(minor < 1_000 && patch < 1_000) {
                "The release version is outside the supported range."
            }
            val codeLong = major * 1_000_000L + minor * 1_000L + patch
            require(codeLong in 1L..2_100_000_000L) {
                "The release version code is outside Android's supported range."
            }
            val code = codeLong.toInt()
            if (code <= currentVersionCode) return@withContext UpdateCheckResult.UpToDate

            val assets = json.optJSONArray("assets") ?: JSONArray()
            var apk: String? = null
            var checksum: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                when (asset.optString("name")) {
                    "ubs-release.apk" -> apk = asset.optString("browser_download_url")
                    "ubs-release.apk.sha256" -> checksum = asset.optString("browser_download_url")
                }
            }
            UpdateCheckResult.Available(
                UpdateRelease(
                    versionName = tag,
                    versionCode = code,
                    title = json.optString("name").ifBlank { "UBS $tag" },
                    notes = json.optString("body").take(2_500),
                    apkUrl = apk ?: throw IOException(
                        "UBS $tag is published, but it has no ubs-release.apk asset."
                    ),
                    checksumUrl = checksum ?: throw IOException(
                        "UBS $tag is missing its SHA-256 checksum file. This release cannot be installed safely."
                    )
                )
            )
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
