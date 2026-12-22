package dev.ubs.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Lightweight, opt-in public web context retrieval.
 * This is not a cloud LLM or a general-purpose search engine: it retrieves
 * short encyclopaedia extracts from the public Wikimedia API for the local model.
 */
object WebContextSearch {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun retrieve(query: String): String = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().replace(Regex("\\s+"), " ").take(140)
        require(cleanQuery.length >= 2) { "Enter a longer topic for web context search." }

        val searchUrl = HttpUrl.Builder()
            .scheme("https")
            .host("en.wikipedia.org")
            .addPathSegment("w")
            .addPathSegment("api.php")
            .addQueryParameter("action", "query")
            .addQueryParameter("list", "search")
            .addQueryParameter("srsearch", cleanQuery)
            .addQueryParameter("srnamespace", "0")
            .addQueryParameter("srlimit", "4")
            .addQueryParameter("format", "json")
            .addQueryParameter("utf8", "1")
            .build()

        val searchJson = execute(searchUrl)
        val results = searchJson.optJSONObject("query")?.optJSONArray("search")
            ?: throw IOException("The reference search returned no result list.")
        val ids = buildList {
            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                val id = item.optInt("pageid", 0)
                if (id > 0) add(id.toString())
            }
        }
        if (ids.isEmpty()) return@withContext "No matching public reference pages were found."

        val pageUrl = HttpUrl.Builder()
            .scheme("https")
            .host("en.wikipedia.org")
            .addPathSegment("w")
            .addPathSegment("api.php")
            .addQueryParameter("action", "query")
            .addQueryParameter("prop", "extracts")
            .addQueryParameter("explaintext", "1")
            .addQueryParameter("exchars", "1500")
            .addQueryParameter("pageids", ids.joinToString("|"))
            .addQueryParameter("format", "json")
            .addQueryParameter("utf8", "1")
            .build()

        val pageJson = execute(pageUrl)
        val pages = pageJson.optJSONObject("query")?.optJSONObject("pages")
            ?: throw IOException("The reference pages could not be read.")
        val excerpts = buildList {
            val iterator = pages.keys()
            while (iterator.hasNext()) {
                val page = pages.optJSONObject(iterator.next()) ?: continue
                val title = page.optString("title").trim()
                val extract = page.optString("extract").trim()
                if (title.isNotBlank() && extract.isNotBlank()) {
                    add("[$title]\n${extract.take(1_500)}")
                }
            }
        }
        excerpts.joinToString("\n\n---\n\n").ifBlank { "No readable extracts were available." }
    }

    private fun execute(url: HttpUrl): JSONObject {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "UBS-Android/0.6 (on-device assistant reference lookup)")
            .header("Accept", "application/json")
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Public reference lookup failed (${response.code}).")
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("The reference service returned an empty response.")
            JSONObject(body)
        }
    }
}
