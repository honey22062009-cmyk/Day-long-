package dev.ubs.assistant

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * First-run model provisioning. UBS downloads the compatible LiteRT-LM model
 * into app-private storage; users do not need to find or import a model file.
 */
object ModelBootstrap {
    const val DISPLAY_NAME = "SmolLM2 1.7B Instruct"
    const val APPROX_SIZE = "1.73 GB"

    private const val MIN_MODEL_BYTES = 1_500_000_000L
    private const val MAX_MODEL_BYTES = 2_300_000_000L
    private const val MIN_FREE_BYTES = 2_000_000_000L
    private const val MODEL_URL =
        "https://huggingface.co/litert-community/SmolLM2-1.7B-Instruct/resolve/main/SmolLM2-1_7B-Instruct_dynamic_wi8_afp32.litertlm"

    fun modelFile(context: Context): File =
        File(context.noBackupFilesDir, "ubs-local-model.litertlm")

    fun isWifiConnected(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun download(
        context: Context,
        onProgress: suspend (receivedBytes: Long, totalBytes: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val destination = modelFile(context)
        if (destination.exists() && destination.length() in MIN_MODEL_BYTES..MAX_MODEL_BYTES) {
            return@withContext destination
        }

        val available = StatFs(context.noBackupFilesDir.absolutePath).availableBytes
        require(available >= MIN_FREE_BYTES) {
            "UBS needs at least 2 GB of free internal storage to set up its starter model."
        }

        val temporary = File(context.noBackupFilesDir, "ubs-local-model.litertlm.part")
        temporary.delete()
        val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "UBS-Android/0.9.0")
            setRequestProperty("Accept", "application/octet-stream")
        }

        try {
            connection.connect()
            val code = connection.responseCode
            require(code in 200..299) {
                "The starter model server returned HTTP $code. Check the connection and try again."
            }

            val declaredLength = connection.contentLengthLong
            if (declaredLength > 0L) {
                require(declaredLength in MIN_MODEL_BYTES..MAX_MODEL_BYTES) {
                    "The downloaded model size did not match the expected file."
                }
            }

            var received = 0L
            var lastReported = 0L
            withContext(Dispatchers.Main.immediate) {
                onProgress(0L, declaredLength)
            }
            BufferedInputStream(connection.inputStream).use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(1024 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        require(received <= MAX_MODEL_BYTES) {
                            "The model download exceeded the expected maximum size."
                        }
                        output.write(buffer, 0, count)
                        if (received - lastReported >= 8_000_000L) {
                            lastReported = received
                            withContext(Dispatchers.Main.immediate) {
                                onProgress(received, declaredLength)
                            }
                        }
                    }
                }
            }

            require(received in MIN_MODEL_BYTES..MAX_MODEL_BYTES) {
                "The model download was incomplete. Delete the partial file and try again."
            }
            if (destination.exists()) check(destination.delete()) {
                "UBS could not replace the previous model file."
            }
            check(temporary.renameTo(destination)) {
                "UBS could not move the downloaded model into app storage."
            }
            withContext(Dispatchers.Main.immediate) {
                onProgress(received, received)
            }
            destination
        } catch (error: Exception) {
            temporary.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }
}
