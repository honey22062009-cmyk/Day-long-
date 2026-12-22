package dev.ubs.assistant

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

data class ChatLine(
    val id: String = UUID.randomUUID().toString(),
    val role: String,
    val text: String
)

data class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New chat",
    val updatedAt: Long = System.currentTimeMillis(),
    val messages: List<ChatLine> = emptyList()
)

data class KnowledgeFile(val id: String, val name: String, val text: String)

object LocalData {
    private const val PREFS = "ubs_private_data"

    fun loadThreads(context: Context): List<ChatThread> = runCatching {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString("threads", null)
        if (raw.isNullOrBlank()) {
            val legacy = loadLegacyChat(context)
            if (legacy.isEmpty()) return@runCatching listOf(ChatThread())
            val firstPrompt = legacy.firstOrNull { it.role == "user" }?.text.orEmpty()
            val migrated = ChatThread(
                title = firstPrompt.ifBlank { "Previous chat" }.take(48),
                messages = legacy
            )
            saveThreads(context, listOf(migrated))
            return@runCatching listOf(migrated)
        }
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val messageArray = item.optJSONArray("messages") ?: JSONArray()
                val messages = buildList {
                    for (j in 0 until messageArray.length()) {
                        val line = messageArray.optJSONObject(j) ?: continue
                        val role = line.optString("role", "assistant")
                        if (role == "user" || role == "assistant") {
                            add(ChatLine(
                                id = line.optString("id", UUID.randomUUID().toString()),
                                role = role,
                                text = line.optString("text", "")
                            ))
                        }
                    }
                }
                add(ChatThread(
                    id = item.optString("id", UUID.randomUUID().toString()),
                    title = item.optString("title", "New chat"),
                    updatedAt = item.optLong("updatedAt", 0L),
                    messages = messages
                ))
            }
        }.ifEmpty { listOf(ChatThread()) }.sortedByDescending { it.updatedAt }
    }.getOrDefault(listOf(ChatThread()))

    private fun loadLegacyChat(context: Context): List<ChatLine> = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("chat", "[]") ?: "[]"
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val role = item.optString("role", "assistant")
                if (role == "user" || role == "assistant") {
                    add(ChatLine(
                        id = item.optString("id", UUID.randomUUID().toString()),
                        role = role,
                        text = item.optString("text", "")
                    ))
                }
            }
        }
    }.getOrDefault(emptyList())

    fun saveThreads(context: Context, threads: List<ChatThread>) {
        val array = JSONArray()
        threads.sortedByDescending { it.updatedAt }.take(100).forEach { thread ->
            val messages = JSONArray()
            thread.messages.takeLast(120).forEach { line ->
                messages.put(JSONObject().apply {
                    put("id", line.id)
                    put("role", line.role)
                    put("text", line.text)
                })
            }
            array.put(JSONObject().apply {
                put("id", thread.id)
                put("title", thread.title)
                put("updatedAt", thread.updatedAt)
                put("messages", messages)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("threads", array.toString()).apply()
    }

    fun loadChat(context: Context): List<ChatLine> = loadThreads(context).firstOrNull()?.messages ?: emptyList()

    fun saveChat(context: Context, chat: List<ChatLine>) {
        val current = loadThreads(context).toMutableList()
        val thread = current.firstOrNull() ?: ChatThread()
        val title = thread.title.takeIf { it != "New chat" }
            ?: chat.firstOrNull { it.role == "user" }?.text?.take(48)?.ifBlank { "New chat" }
            ?: "New chat"
        val updated = thread.copy(title = title, updatedAt = System.currentTimeMillis(), messages = chat.toList())
        current.removeAll { it.id == updated.id }
        current.add(0, updated)
        saveThreads(context, current)
    }

    fun loadMemory(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString("memory", "") ?: ""

    fun saveMemory(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("memory", value.take(12_000)).apply()
    }

    fun loadWebContextEnabled(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean("web_context_enabled", false)

    fun saveWebContextEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("web_context_enabled", enabled).apply()
    }

    fun loadUpdatesRepo(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString("updates_repo", "honey22062009-cmyk/Day-long-") ?: "honey22062009-cmyk/Day-long-"

    fun saveUpdatesRepo(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("updates_repo", value.trim()).apply()
    }

    fun loadUseCpuOnly(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("use_cpu_only", false)

    fun saveUseCpuOnly(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("use_cpu_only", enabled).apply()
    }

    fun loadProfileName(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("profile_name", "Personal profile") ?: "Personal profile"

    fun saveProfileName(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("profile_name", value.trim().take(32)).apply()
    }

}

object KnowledgeVault {
    private const val MAX_BYTES = 1_500_000

    private fun directory(context: Context): File = File(context.noBackupFilesDir, "knowledge").apply { mkdirs() }

    fun importText(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                require(total <= MAX_BYTES) { "That file is over 1.5 MB. Split it into smaller text files." }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        } ?: error("Android could not open this file.")
        val text = bytes.toString(Charsets.UTF_8).trim()
        require(text.length >= 20) { "This file does not contain enough readable text." }
        val title = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')
            ?.takeIf { it.isNotBlank() } ?: "Imported notes"
        val file = File(directory(context), "${UUID.randomUUID()}.txt")
        file.writeText("# $title\n\n$text", Charsets.UTF_8)
        return title
    }

    fun list(context: Context): List<KnowledgeFile> = directory(context).listFiles()
        ?.filter { it.isFile && it.extension == "txt" }
        ?.sortedBy { it.name }
        ?.map { file ->
            val content = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
            KnowledgeFile(file.nameWithoutExtension, content.lineSequence().firstOrNull()?.removePrefix("# ") ?: "Notes", content)
        } ?: emptyList()

    fun remove(context: Context, id: String) {
        File(directory(context), "$id.txt").delete()
    }

    /** Lightweight local retrieval. This is a private document index, not model fine-tuning. */
    fun retrieve(context: Context, query: String, maxChars: Int = 3_600): String {
        val terms = query.lowercase(Locale.ROOT)
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length >= 3 }
            .toSet()
        if (terms.isEmpty()) return ""

        val ranked = list(context).flatMap { doc ->
            doc.text.split(Regex("\\n\\s*\\n"))
                .map { paragraph -> paragraph.trim() }
                .filter { it.isNotBlank() }
                .map { paragraph ->
                    val lower = paragraph.lowercase(Locale.ROOT)
                    val score = terms.count { lower.contains(it) }
                    Triple(doc.name, paragraph, score)
                }
        }.filter { it.third > 0 }
            .sortedByDescending { it.third }
            .take(5)

        var remaining = maxChars
        return buildString {
            ranked.forEach { (source, paragraph, _) ->
                if (remaining <= 0) return@forEach
                val snippet = paragraph.take(remaining.coerceAtMost(1_000))
                append("[Source: ").append(source).append("]\n")
                append(snippet).append("\n\n")
                remaining -= snippet.length + source.length + 12
            }
        }.trim()
    }
}
