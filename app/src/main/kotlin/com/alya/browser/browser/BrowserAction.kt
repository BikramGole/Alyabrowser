package com.alya.browser.browser

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed interface BrowserAction {
    data class Navigate(val destination: String) : BrowserAction
    data object Back : BrowserAction
    data object Forward : BrowserAction
    data object Reload : BrowserAction
    data object NewTab : BrowserAction
    data object CloseTab : BrowserAction
}

/** Interprets direct user input only; model output is not executed by this parser. */
object BrowserActionParser {
    fun parse(input: String): BrowserAction {
        val command = input.trim()
        return when (command.lowercase()) {
            "back", "go back", "previous page" -> BrowserAction.Back
            "forward", "go forward", "next page" -> BrowserAction.Forward
            "reload", "refresh", "reload page" -> BrowserAction.Reload
            "new tab", "open new tab" -> BrowserAction.NewTab
            "close tab", "close this tab" -> BrowserAction.CloseTab
            else -> BrowserAction.Navigate(destinationFor(command))
        }
    }

    fun destinationFor(input: String): String {
        val value = input.trim()
        if (value.isEmpty()) return "https://www.google.com"
        val hasWhitespace = value.any(Char::isWhitespace)
        val hasScheme = value.contains("://")
        val looksLikeHost = !hasWhitespace && value.contains('.')
        return when {
            hasScheme -> value
            looksLikeHost -> "https://$value"
            else -> "https://www.google.com/search?q=${
                URLEncoder.encode(value, StandardCharsets.UTF_8)
            }"
        }
    }
}
