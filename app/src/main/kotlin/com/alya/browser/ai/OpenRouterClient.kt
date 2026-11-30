package com.alya.browser.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

data class AiConfig(
    val apiKey: String = "",
    val model: String = DEFAULT_MODEL,
) {
    val isConfigured: Boolean
        get() = apiKey.isNotBlank()

    companion object {
        const val DEFAULT_MODEL = "openai/gpt-4o-mini"
    }
}

sealed interface AiModelResponse {
    data class Success(val content: String) : AiModelResponse
    data class Failure(val userMessage: String, val retryable: Boolean) : AiModelResponse
}

interface AiModelClient {
    suspend fun complete(
        config: AiConfig,
        systemPrompt: String,
        userPrompt: String,
    ): AiModelResponse
}

/**
 * OpenRouter-compatible HTTPS chat-completions client.
 * Requires a user-supplied runtime API key; never embeds secrets in the package.
 */
class OpenRouterClient(
    private val endpointUrl: String = DEFAULT_ENDPOINT,
) : AiModelClient {
    override suspend fun complete(
        config: AiConfig,
        systemPrompt: String,
        userPrompt: String,
    ): AiModelResponse = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext AiModelResponse.Failure(
                userMessage = "OpenRouter API key is not configured.",
                retryable = false,
            )
        }
        if (!endpointUrl.startsWith("https://")) {
            return@withContext AiModelResponse.Failure(
                userMessage = "Model endpoint must use HTTPS.",
                retryable = false,
            )
        }

        val payload = JSONObject().apply {
            put("model", config.model.ifBlank { AiConfig.DEFAULT_MODEL })
            put("max_tokens", MAX_OUTPUT_TOKENS)
            put("temperature", 0.2)
            put(
                "messages",
                JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt.take(MAX_SYSTEM_CHARS)))
                    put(JSONObject().put("role", "user").put("content", userPrompt.take(MAX_USER_CHARS)))
                },
            )
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer ${config.apiKey.trim()}")
                setRequestProperty("HTTP-Referer", "https://alya.browser.local")
                setRequestProperty("X-Title", "Alya Browser")
            }

            connection.outputStream.use { stream ->
                stream.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            val statusCode = connection.responseCode
            val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val bodyText = bodyStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                val retryable = statusCode == 429 || statusCode >= 500
                val message = when (statusCode) {
                    401, 403 -> "OpenRouter rejected the API key ($statusCode)."
                    429 -> "OpenRouter rate limit reached. Please try again shortly."
                    else -> "AI request failed with status $statusCode."
                }
                return@withContext AiModelResponse.Failure(message, retryable = retryable)
            }

            val content = extractContent(bodyText)
            if (content.isNullOrBlank()) {
                AiModelResponse.Failure("Empty response from AI provider.", retryable = false)
            } else {
                AiModelResponse.Success(content)
            }
        } catch (_: SocketTimeoutException) {
            AiModelResponse.Failure("AI request timed out.", retryable = true)
        } catch (_: IOException) {
            AiModelResponse.Failure("Network error reaching AI provider.", retryable = true)
        } finally {
            connection?.disconnect()
        }
    }

    private fun extractContent(bodyText: String): String? = runCatching {
        val root = JSONObject(bodyText)
        val choices = root.optJSONArray("choices") ?: return@runCatching null
        if (choices.length() == 0) return@runCatching null
        choices.getJSONObject(0)
            .optJSONObject("message")
            ?.optString("content")
            ?.trim()
    }.getOrNull()

    companion object {
        const val DEFAULT_ENDPOINT = "https://openrouter.ai/api/v1/chat/completions"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 25_000
        private const val MAX_OUTPUT_TOKENS = 500
        private const val MAX_SYSTEM_CHARS = 3_000
        private const val MAX_USER_CHARS = 7_500
    }
}
