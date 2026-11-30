package com.alya.browser.ai

import com.alya.browser.browser.BrowserAction
import com.alya.browser.browser.BrowserActionParser
import com.alya.browser.browser.ScrollDirection
import com.alya.browser.browser.ScrollSpeed
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed interface AiValidationResult {
    data class ValidAction(
        val action: BrowserAction,
        val spokenReply: String,
    ) : AiValidationResult

    data class TextReply(val reply: String) : AiValidationResult

    data class Rejected(val reason: String) : AiValidationResult
}

/**
 * Validates untrusted model JSON responses against schema version 1 and an explicit action allowlist.
 * Never executes arbitrary URLs, shell commands, or unvalidated model text.
 */
object AiActionValidator {
    const val SCHEMA_VERSION = 1
    private const val MAX_PAYLOAD_CHARS = 16_000
    private const val MAX_REPLY_CHARS = 4_000
    private const val MAX_URL_CHARS = 2_048
    private const val MAX_QUERY_CHARS = 256
    private val languageRegex = Regex("""^[a-zA-Z][a-zA-Z\s-]{1,29}$""")

    fun validate(rawModelOutput: String): AiValidationResult {
        val trimmed = rawModelOutput.trim()
        if (trimmed.isEmpty()) return AiValidationResult.Rejected("Empty model response")
        if (trimmed.length > MAX_PAYLOAD_CHARS) {
            return AiValidationResult.Rejected("Model response exceeded size limit")
        }

        val jsonText = stripCodeFences(trimmed)
        val obj = runCatching { JSONObject(jsonText) }.getOrNull()
            ?: return AiValidationResult.Rejected("Malformed JSON from model")

        val version = obj.optInt("version", -1)
        if (version != SCHEMA_VERSION) {
            return AiValidationResult.Rejected("Unsupported schema version: $version")
        }

        val actionName = obj.optString("action", "").trim().lowercase()
        if (actionName.isEmpty()) {
            return AiValidationResult.Rejected("Missing action field")
        }

        val reply = obj.optString("reply", "").trim().take(MAX_REPLY_CHARS)

        return when (actionName) {
            "reply" -> {
                if (reply.isEmpty()) AiValidationResult.Rejected("Empty reply")
                else AiValidationResult.TextReply(reply)
            }

            "navigate" -> {
                val url = obj.optString("url", "").trim()
                val safeUrl = validateHttpUrl(url)
                    ?: return AiValidationResult.Rejected("Disallowed or invalid navigation URL")
                AiValidationResult.ValidAction(
                    action = BrowserAction.Navigate(safeUrl),
                    spokenReply = reply.ifEmpty { "Opening page." },
                )
            }

            "search" -> {
                val query = obj.optString("query", "").trim()
                if (query.isEmpty() || query.length > MAX_QUERY_CHARS) {
                    return AiValidationResult.Rejected("Invalid search query")
                }
                val destination = "https://www.google.com/search?q=${
                    URLEncoder.encode(query, StandardCharsets.UTF_8)
                }"
                AiValidationResult.ValidAction(
                    action = BrowserAction.Navigate(destination),
                    spokenReply = reply.ifEmpty { "Searching for $query." },
                )
            }

            "back" -> AiValidationResult.ValidAction(BrowserAction.Back, reply.ifEmpty { "Going back." })
            "forward" -> AiValidationResult.ValidAction(BrowserAction.Forward, reply.ifEmpty { "Going forward." })
            "reload" -> AiValidationResult.ValidAction(BrowserAction.Reload, reply.ifEmpty { "Reloading page." })
            "new_tab" -> AiValidationResult.ValidAction(BrowserAction.NewTab, reply.ifEmpty { "Opened a new tab." })
            "close_tab" -> AiValidationResult.ValidAction(BrowserAction.CloseTab, reply.ifEmpty { "Closed tab." })

            "scroll" -> {
                val direction = when (obj.optString("direction", "").trim().lowercase()) {
                    "up" -> ScrollDirection.UP
                    "down" -> ScrollDirection.DOWN
                    "top" -> ScrollDirection.TOP
                    "bottom" -> ScrollDirection.BOTTOM
                    else -> return AiValidationResult.Rejected("Invalid scroll direction")
                }
                val speed = parseSpeed(obj.optString("speed", "medium"))
                AiValidationResult.ValidAction(
                    action = BrowserAction.Scroll(direction, speed),
                    spokenReply = reply.ifEmpty { "Scrolling ${direction.name.lowercase()}." },
                )
            }

            "start_auto_scroll" -> {
                val speed = parseSpeed(obj.optString("speed", "medium"))
                AiValidationResult.ValidAction(
                    action = BrowserAction.StartAutoScroll(speed),
                    spokenReply = reply.ifEmpty { "Auto-scroll started (${speed.label.lowercase()})." },
                )
            }

            "stop_auto_scroll" -> AiValidationResult.ValidAction(
                action = BrowserAction.StopAutoScroll,
                spokenReply = reply.ifEmpty { "Auto-scroll stopped." },
            )

            "summarize" -> AiValidationResult.ValidAction(
                action = BrowserAction.SummarizePage,
                spokenReply = reply.ifEmpty { "Summarizing this page." },
            )

            "translate" -> {
                val language = obj.optString("language", "").trim()
                if (!languageRegex.matches(language)) {
                    return AiValidationResult.Rejected("Invalid translation language")
                }
                AiValidationResult.ValidAction(
                    action = BrowserAction.TranslatePage(language),
                    spokenReply = reply.ifEmpty { "Translating page into $language." },
                )
            }

            else -> AiValidationResult.Rejected("Unknown action: $actionName")
        }
    }

    fun validateHttpUrl(rawUrl: String): String? {
        if (rawUrl.isEmpty() || rawUrl.length > MAX_URL_CHARS) return null
        val candidateUri = runCatching { URI(rawUrl) }.getOrNull()
        val candidateScheme = candidateUri?.scheme?.lowercase()
        if (candidateScheme != null && candidateScheme !in setOf("http", "https")) {
            return null
        }
        val normalized = if (rawUrl.contains("://")) rawUrl else BrowserActionParser.destinationFor(rawUrl)
        val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme !in setOf("http", "https")) return null
        if (uri.host.isNullOrBlank()) return null
        return uri.toString()
    }

    private fun parseSpeed(raw: String): ScrollSpeed = when (raw.trim().lowercase()) {
        "slow" -> ScrollSpeed.SLOW
        "fast" -> ScrollSpeed.FAST
        else -> ScrollSpeed.MEDIUM
    }

    private fun stripCodeFences(raw: String): String {
        if (!raw.startsWith("```")) return raw
        val firstNewline = raw.indexOf('\n')
        val lastFence = raw.lastIndexOf("```")
        if (firstNewline <= 0 || lastFence <= firstNewline) return raw
        return raw.substring(firstNewline + 1, lastFence).trim()
    }
}
