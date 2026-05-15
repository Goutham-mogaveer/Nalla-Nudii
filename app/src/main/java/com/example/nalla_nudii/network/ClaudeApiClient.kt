package com.example.nalla_nudii.network

import com.example.nalla_nudii.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class ClaudeTermResponse(
    val kannadaWord: String?,
    val explanation: String,
    val example: String?
)

class ClaudeApiClient(
    private val client: OkHttpClient = OkHttpClient()
) {
    suspend fun generateKannadaExplanation(term: String): ClaudeTermResponse? {
        val key = BuildConfig.CLAUDE_API_KEY
        if (key.isBlank()) return null

        val prompt = """
            You are helping Kannada-medium students.
            For the English technical term "$term", return response in this exact 3-line format:
            Kannada: <single best Kannada equivalent>
            Explanation: <simple Kannada explanation in 1-2 sentences>
            Example: <short Kannada sentence using the term>
            Keep all output in Kannada except the English term if needed.
        """.trimIndent()
        val payload = JSONObject()
            .put("model", "claude-3-5-sonnet-latest")
            .put("max_tokens", 220)
            .put(
                "messages",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", prompt)
                )
            )

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", key)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string().orEmpty()
            val json = JSONObject(body)
            val content = json.optJSONArray("content") ?: return null
            if (content.length() == 0) return null
            val text = content.getJSONObject(0).optString("text")
            parseResponse(text)
        }
    }

    private fun parseResponse(text: String): ClaudeTermResponse {
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }
        val kannada = lines.firstOrNull { it.startsWith("Kannada:", ignoreCase = true) }
            ?.substringAfter(":")
            ?.trim()
        val explanation = lines.firstOrNull { it.startsWith("Explanation:", ignoreCase = true) }
            ?.substringAfter(":")
            ?.trim()
            ?: text.trim()
        val example = lines.firstOrNull { it.startsWith("Example:", ignoreCase = true) }
            ?.substringAfter(":")
            ?.trim()
        return ClaudeTermResponse(kannadaWord = kannada, explanation = explanation, example = example)
    }
}
