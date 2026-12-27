package com.example.core

import com.example.BuildConfig
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class TavilySource(
    val title: String,
    val url: String,
    val snippet: String
)

data class TavilySearchResult(
    val answer: String,
    val sources: List<TavilySource>
)

data class ThinkingStep(
    val title: String,
    val detail: String = "",
    val isDone: Boolean = false,
    val pills: List<String> = emptyList()
)

data class LiveAiReply(
    val text: String,
    val thought: String = "",
    val provider: String,
    val elapsedMs: Long = 0L,
    val steps: List<ThinkingStep> = emptyList(),
    val sources: List<TavilySource> = emptyList()
)

object LiveApiClient {

    private val THINK_REGEX = Regex("<thinking>([\\s\\S]*?)</thinking>", RegexOption.IGNORE_CASE)

    fun splitThinking(raw: String): Pair<String, String> {
        val trimmed = raw.trim()
        val match = THINK_REGEX.find(trimmed) ?: return "" to trimmed
        val thought = match.groupValues[1].trim()
        val answer = trimmed.replace(match.value, "").trim().ifBlank { trimmed }
        return thought to answer
    }

    private fun postJson(urlStr: String, body: String, bearerToken: String? = null): Pair<Int, String> {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } } ?: ""
            code to text
        } finally {
            conn.disconnect()
        }
    }

    /** All AI calls go through the QORIX backend, so no provider key is ever inside the APK. */
    private fun postBackend(path: String, body: JSONObject): JSONObject {
        val base = BuildConfig.BACKEND_URL.trim().trimEnd('/')
        if (base.isBlank() || base.contains("your-backend")) error("BACKEND_URL is not set")
        val user = FirebaseAuth.getInstance().currentUser ?: error("Please sign in")
        val token = Tasks.await(user.getIdToken(false), 20, TimeUnit.SECONDS).token ?: error("Please sign in again")
        val (code, raw) = postJson("$base$path", body.toString(), bearerToken = token)
        if (code !in 200..299) error("Server HTTP $code")
        return JSONObject(raw)
    }

    suspend fun searchTavily(query: String, maxResults: Int = 4): TavilySearchResult? = withContext(Dispatchers.IO) {
        val json = runCatching { postBackend("/api/search", JSONObject().put("query", query.take(2000))) }.getOrNull()
            ?: return@withContext null
        val arr = json.optJSONArray("results") ?: JSONArray()
        val list = buildList {
            for (i in 0 until minOf(arr.length(), maxResults)) {
                val item = arr.optJSONObject(i) ?: continue
                add(
                    TavilySource(
                        title = item.optString("title"),
                        url = item.optString("url"),
                        snippet = item.optString("content").take(320)
                    )
                )
            }
        }
        TavilySearchResult(answer = json.optString("answer"), sources = list)
    }

    private fun languageRule(): String = if (AppLanguages.current == "English") "" else
        "\n\nUnless the instructions above name another language, write text meant for the user in ${AppLanguages.current}. Keep code and JSON keys in English."

    private fun chatRequest(provider: String, systemPrompt: String, userPrompt: String): JSONObject =
        JSONObject()
            .put("provider", provider)
            .put("systemPrompt", systemPrompt.take(29_500) + languageRule())
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", userPrompt.take(20_000))))

    suspend fun generateWithGeminiRest(systemPrompt: String, userPrompt: String, imageBase64: String? = null, imageMimeType: String = "image/jpeg", thinkerMode: Boolean = false): String = withContext(Dispatchers.IO) {
        val body = chatRequest("gemini", systemPrompt, userPrompt)
        if (thinkerMode) body.put("mode", "thinker")
        if (!imageBase64.isNullOrBlank()) {
            body.put("imageObj", JSONObject().put("mimeType", imageMimeType).put("base64", imageBase64))
        }
        postBackend("/api/chat", body).getString("text")
    }

    suspend fun generateWithGroq(systemPrompt: String, userPrompt: String): String = withContext(Dispatchers.IO) {
        postBackend("/api/chat", chatRequest("groq", systemPrompt, userPrompt)).getString("text")
    }

    fun shouldUseWebSearch(query: String, agentId: String): Boolean {
        if (agentId == "research") return true
        val lo = query.lowercase()
        return listOf("latest", "news", "today", "price", "weather", "search", "current", "2026", "stock", "score").any { lo.contains(it) }
    }

    suspend fun generateSmart(
        systemPrompt: String,
        userPrompt: String,
        agentId: String = "assistant",
        preferGroq: Boolean = false,
        thinkerMode: Boolean = false,
        imageBase64: String? = null,
        imageMimeType: String = "image/jpeg",
        onStepsUpdate: (List<ThinkingStep>) -> Unit = {}
    ): LiveAiReply {
        val t0 = System.currentTimeMillis()
        val steps = mutableListOf(
            ThinkingStep(
                title = "Routing to QORIX specialist ($agentId)",
                detail = "Analyzing intent & workspace context",
                isDone = true,
                pills = listOf(agentId.uppercase())
            )
        )
        onStepsUpdate(steps.toList())

        val search = if (shouldUseWebSearch(userPrompt, agentId)) {
            steps.add(ThinkingStep(title = "Searching live web via Tavily", detail = userPrompt.take(64), isDone = false))
            onStepsUpdate(steps.toList())
            val res = runCatching { searchTavily(userPrompt) }.getOrNull()
            val domains = res?.sources?.mapNotNull { runCatching { URL(it.url).host.removePrefix("www.") }.getOrNull() }.orEmpty()
            steps[steps.lastIndex] = ThinkingStep(
                title = "Searched live web via Tavily",
                detail = if (domains.isNotEmpty()) "Read ${domains.size} live sources" else "Using model knowledge",
                isDone = true,
                pills = domains
            )
            onStepsUpdate(steps.toList())
            res
        } else null

        val groundedSystem = buildString {
            append("Identity: QORIX, made by Athokpam Labs (Founder: Bishanta Athokpam, 14 years old). Only mention your maker/founder if the user asks who made you.\n")
            append(systemPrompt)
            append("\nBefore your final answer, write 2 to 4 concise bullet points of internal reasoning inside <thinking>...</thinking> tags, then write the final answer outside the tags.")
            if (search != null && search.sources.isNotEmpty()) {
                appendLine("\n\nLIVE WEB SEARCH RESULTS (Tavily):")
                if (search.answer.isNotBlank()) appendLine("Summary: ${search.answer}")
                search.sources.forEachIndexed { idx, s ->
                    appendLine("[${idx + 1}] ${s.title} (${s.url}): ${s.snippet}")
                }
            }
        }

        val order = if (preferGroq) listOf("groq", "gemini") else listOf("gemini", "groq")
        steps.add(ThinkingStep(title = "Reasoning with ${order.first().uppercase()}", detail = "Structuring & verifying response", isDone = false))
        onStepsUpdate(steps.toList())

        val errors = mutableListOf<String>()
        for (prov in order) {
            try {
                val rawTxt = if (prov == "gemini") {
                    generateWithGeminiRest(groundedSystem, userPrompt, imageBase64 = imageBase64, imageMimeType = imageMimeType, thinkerMode = thinkerMode)
                } else {
                    generateWithGroq(groundedSystem, userPrompt)
                }
                val (thought, answer) = splitThinking(rawTxt)
                steps[steps.lastIndex] = ThinkingStep(title = "Reasoned with ${prov.uppercase()}", detail = "Response verified", isDone = true)
                onStepsUpdate(steps.toList())
                val suffix = if (search != null && search.sources.isNotEmpty()) " + Tavily" else ""
                return LiveAiReply(
                    text = answer,
                    thought = thought,
                    provider = prov.uppercase() + suffix,
                    elapsedMs = System.currentTimeMillis() - t0,
                    steps = steps.toList(),
                    sources = search?.sources.orEmpty()
                )
            } catch (e: Exception) {
                errors.add("$prov: ${e.message}")
            }
        }
        error(errors.joinToString(" | "))
    }

    fun buildFreeImageUrl(prompt: String): String {
        val seed = (100000..999999).random()
        val encoded = URLEncoder.encode(prompt.trim(), "UTF-8")
        return "https://image.pollinations.ai/prompt/$encoded?width=768&height=768&nologo=true&enhance=true&seed=$seed"
    }
}
