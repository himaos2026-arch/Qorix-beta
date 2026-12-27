package com.example.study

import com.example.core.LiveApiClient
import org.json.JSONArray

data class QuizQuestion(val question: String, val options: List<String>, val answer: Int, val why: String)

/** AI requests for the Study screen. Everything goes through the QORIX backend. */
object StudyAi {
    private const val SAFE = "You are QORIX, a study helper. Keep content suitable for students. If unsure, say so."

    suspend fun quiz(topic: String, count: Int, hindi: Boolean): List<QuizQuestion> {
        val language = if (hindi) "Hindi" else "English"
        val reply = LiveApiClient.generateWithGeminiRest(
            "$SAFE Reply with a JSON array only. Each item: {\"question\": string, \"options\": [4 strings], \"answer\": index 0-3, \"why\": string}.",
            "Write $count multiple-choice practice questions in $language about: $topic"
        )
        return parseQuiz(reply)
    }

    fun parseQuiz(reply: String): List<QuizQuestion> {
        val start = reply.indexOf('[')
        val end = reply.lastIndexOf(']')
        require(start >= 0 && end > start) { "No questions in the reply" }
        val items = JSONArray(reply.substring(start, end + 1))
        val questions = (0 until items.length()).mapNotNull { i ->
            val item = items.optJSONObject(i) ?: return@mapNotNull null
            val options = item.optJSONArray("options") ?: return@mapNotNull null
            val answer = item.optInt("answer", -1)
            if (options.length() != 4 || answer !in 0..3) return@mapNotNull null
            QuizQuestion(item.optString("question"), List(4) { options.optString(it) }, answer, item.optString("why"))
        }
        require(questions.isNotEmpty()) { "No usable questions in the reply" }
        return questions
    }

    suspend fun solvePhoto(imageBase64: String, hindi: Boolean): String =
        LiveApiClient.generateWithGeminiRest(
            "$SAFE Explain step by step in simple ${if (hindi) "Hindi" else "English"}. If the photo is unclear, ask for a clearer one.",
            "Solve the question in this photo and explain each step.",
            imageBase64 = imageBase64,
            imageMimeType = "image/jpeg"
        )

    suspend fun hindiReply(history: String): String =
        LiveApiClient.generateWithGeminiRest(
            "$SAFE Always reply in simple spoken Hindi (Devanagari), in at most 4 sentences, without symbols or lists.",
            history.takeLast(6000)
        )
}
