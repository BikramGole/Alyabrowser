package com.alya.browser.browser

import java.net.URLEncoder

const val ALYA_HOME_URL = "https://duckduckgo.com"
const val ALYA_SEARCH_URL_PREFIX = "https://duckduckgo.com/?q="

enum class ScrollDirection {
    UP,
    DOWN,
    TOP,
    BOTTOM,
}

enum class ScrollSpeed(val pixelsPerTick: Int, val label: String) {
    SLOW(pixelsPerTick = 3, label = "Slow"),
    MEDIUM(pixelsPerTick = 7, label = "Medium"),
    FAST(pixelsPerTick = 14, label = "Fast"),
}

sealed interface BrowserAction {
    data class Navigate(val destination: String) : BrowserAction
    data object Back : BrowserAction
    data object Forward : BrowserAction
    data object Reload : BrowserAction
    data object NewTab : BrowserAction
    data object CloseTab : BrowserAction
    data class Scroll(
        val direction: ScrollDirection,
        val speed: ScrollSpeed = ScrollSpeed.MEDIUM,
    ) : BrowserAction

    data class StartAutoScroll(
        val speed: ScrollSpeed = ScrollSpeed.MEDIUM,
    ) : BrowserAction

    data object StopAutoScroll : BrowserAction
    data object SummarizePage : BrowserAction
    data object ExtractKeyPoints : BrowserAction
    data class TranslatePage(val targetLanguage: String) : BrowserAction
}

/** Interprets direct user input only; untrusted model output must use AiActionValidator. */
object BrowserActionParser {
    private val wakePrefixRegex = Regex("""^(?:hey\s+alya|alya)[\s,.:!?-]+""", RegexOption.IGNORE_CASE)
    private val searchPrefixRegex = Regex(
        """^(?:search\s+(?:for\s+)?|google\s+|duckduckgo\s+|look\s+up\s+)(.+)$""",
        RegexOption.IGNORE_CASE,
    )
    private val openPrefixRegex = Regex("""^(?:open|go\s+to|visit|navigate\s+to)\s+(.+)$""", RegexOption.IGNORE_CASE)
    private val translateRegex = Regex(
        """^translate\s+(?:this\s+)?(?:page|webpage|site)?\s*(?:into|to)\s+([a-zA-Z][a-zA-Z\s-]{1,30})$""",
        RegexOption.IGNORE_CASE,
    )

    private val knownSites = mapOf(
        "github" to "https://github.com",
        "google" to "https://www.google.com",
        "youtube" to "https://www.youtube.com",
        "wikipedia" to "https://www.wikipedia.org",
        "reddit" to "https://www.reddit.com",
        "stack overflow" to "https://stackoverflow.com",
        "stackoverflow" to "https://stackoverflow.com",
        "duckduckgo" to "https://duckduckgo.com",
    )

    fun stripWakePhrase(input: String): String {
        val trimmed = input.trim()
        return wakePrefixRegex.replaceFirst(trimmed, "").trim()
    }

    fun parse(input: String): BrowserAction {
        val raw = stripWakePhrase(input).trimEnd('.', '!', '?').trim()
        val normalized = raw.lowercase()
        val speed = detectSpeed(normalized)

        return when {
            normalized in setOf("back", "go back", "previous page") -> BrowserAction.Back
            normalized in setOf("forward", "go forward", "next page") -> BrowserAction.Forward
            normalized in setOf("reload", "refresh", "reload page", "refresh page") -> BrowserAction.Reload
            normalized in setOf("new tab", "open new tab", "open a new tab") -> BrowserAction.NewTab
            normalized in setOf("close tab", "close this tab", "close the tab") -> BrowserAction.CloseTab

            normalized in setOf(
                "turn off auto-scroll",
                "turn off auto scroll",
                "stop auto-scroll",
                "stop auto scroll",
                "disable auto-scroll",
                "disable auto scroll",
                "pause auto-scroll",
                "pause auto scroll",
            ) -> BrowserAction.StopAutoScroll

            normalized.contains("auto-scroll") || normalized.contains("auto scroll") -> {
                BrowserAction.StartAutoScroll(speed)
            }

            normalized in setOf("scroll to top", "go to top", "top of page") -> {
                BrowserAction.Scroll(ScrollDirection.TOP)
            }

            normalized in setOf("scroll to bottom", "go to bottom", "bottom of page") -> {
                BrowserAction.Scroll(ScrollDirection.BOTTOM)
            }

            normalized.startsWith("scroll up") || normalized == "page up" -> {
                BrowserAction.Scroll(ScrollDirection.UP, speed)
            }

            normalized.startsWith("scroll down") || normalized == "scroll" || normalized == "page down" -> {
                BrowserAction.Scroll(ScrollDirection.DOWN, speed)
            }

            normalized in setOf(
                "summarize",
                "summarize this page",
                "summarize this webpage",
                "summarize page",
                "summarize the page",
            ) -> BrowserAction.SummarizePage

            normalized in setOf(
                "extract key points",
                "extract the key points",
                "extract the key points from this page",
                "key points",
                "main points",
            ) -> BrowserAction.ExtractKeyPoints

            translateRegex.matches(raw) -> {
                val language = translateRegex.matchEntire(raw)!!.groupValues[1].trim()
                BrowserAction.TranslatePage(language)
            }

            searchPrefixRegex.matches(raw) -> {
                val query = searchPrefixRegex.matchEntire(raw)!!.groupValues[1].trim()
                BrowserAction.Navigate(searchUrl(query))
            }

            openPrefixRegex.matches(raw) -> {
                val target = openPrefixRegex.matchEntire(raw)!!.groupValues[1].trim()
                val known = knownSites[target.lowercase()]
                BrowserAction.Navigate(known ?: destinationFor(target))
            }

            else -> {
                val known = knownSites[normalized]
                BrowserAction.Navigate(known ?: destinationFor(raw))
            }
        }
    }

    fun destinationFor(input: String): String {
        val value = input.trim()
        if (value.isEmpty()) return ALYA_HOME_URL
        val hasWhitespace = value.any(Char::isWhitespace)
        val hasScheme = value.contains("://")
        val looksLikeHost = !hasWhitespace && value.contains('.')
        return when {
            hasScheme -> value
            looksLikeHost -> "https://$value"
            else -> searchUrl(value)
        }
    }

    private fun searchUrl(query: String): String =
        "$ALYA_SEARCH_URL_PREFIX${URLEncoder.encode(query, "UTF-8")}"

    private fun detectSpeed(normalized: String): ScrollSpeed = when {
        "slow" in normalized -> ScrollSpeed.SLOW
        "fast" in normalized || "quick" in normalized -> ScrollSpeed.FAST
        else -> ScrollSpeed.MEDIUM
    }
}
