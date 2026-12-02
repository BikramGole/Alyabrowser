package com.alya.browser.ai

import com.alya.browser.browser.BrowserAction
import com.alya.browser.browser.ScrollDirection
import com.alya.browser.browser.ScrollSpeed
import com.alya.browser.browser.SearchEngine
import com.alya.browser.browser.SearchEngineSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiActionValidatorTest {
    @Test
    fun acceptsValidAllowlistedActions() {
        val nav = AiActionValidator.validate(
            """{"version":1,"action":"navigate","url":"https://github.com","reply":"Opening GitHub."}""",
        )
        assertEquals(
            AiValidationResult.ValidAction(
                BrowserAction.Navigate("https://github.com"),
                "Opening GitHub.",
            ),
            nav,
        )

        val scroll = AiActionValidator.validate(
            """{"version":1,"action":"scroll","direction":"down","speed":"slow","reply":"Scrolling slowly."}""",
        )
        assertEquals(
            AiValidationResult.ValidAction(
                BrowserAction.Scroll(ScrollDirection.DOWN, ScrollSpeed.SLOW),
                "Scrolling slowly.",
            ),
            scroll,
        )

        val autoScroll = AiActionValidator.validate(
            """{"version":1,"action":"start_auto_scroll","speed":"fast"}""",
        )
        assertEquals(
            AiValidationResult.ValidAction(
                BrowserAction.StartAutoScroll(ScrollSpeed.FAST),
                "Auto-scroll started (fast).",
            ),
            autoScroll,
        )

        val search = AiActionValidator.validate(
            """{"version":1,"action":"search","query":"kotlin lang"}""",
        )
        assertEquals(
            AiValidationResult.ValidAction(
                BrowserAction.Navigate("https://duckduckgo.com/?q=kotlin+lang"),
                "Searching for kotlin lang.",
            ),
            search,
        )
    }

    @Test
    fun searchActionUsesSelectedSearchEngine() {
        val previous = SearchEngineSettings.current
        try {
            SearchEngineSettings.current = SearchEngine.GOOGLE
            val search = AiActionValidator.validate(
                """{"version":1,"action":"search","query":"kotlin lang"}""",
            )
            assertEquals(
                AiValidationResult.ValidAction(
                    BrowserAction.Navigate("https://www.google.com/search?q=kotlin+lang"),
                    "Searching for kotlin lang.",
                ),
                search,
            )
        } finally {
            SearchEngineSettings.current = previous
        }
    }

    @Test
    fun rejectsDisallowedSchemesAndUnknownActions() {
        val jsUrl = AiActionValidator.validate(
            """{"version":1,"action":"navigate","url":"javascript:alert(1)"}""",
        )
        assertTrue(jsUrl is AiValidationResult.Rejected)

        val fileUrl = AiActionValidator.validate(
            """{"version":1,"action":"navigate","url":"file:///etc/passwd"}""",
        )
        assertTrue(fileUrl is AiValidationResult.Rejected)

        val unknownAction = AiActionValidator.validate(
            """{"version":1,"action":"run_shell","command":"rm -rf /"}""",
        )
        assertTrue(unknownAction is AiValidationResult.Rejected)
    }

    @Test
    fun rejectsWrongSchemaVersionMalformedAndOversizedPayloads() {
        val wrongVersion = AiActionValidator.validate(
            """{"version":2,"action":"back"}""",
        )
        assertTrue(wrongVersion is AiValidationResult.Rejected)

        val malformed = AiActionValidator.validate("{not json")
        assertTrue(malformed is AiValidationResult.Rejected)

        val oversized = AiActionValidator.validate("a".repeat(20_000))
        assertTrue(oversized is AiValidationResult.Rejected)
    }

    @Test
    fun stripsCodeFencesAndHandlesPromptInjectionSafely() {
        val fenced = AiActionValidator.validate(
            """
            ```json
            {"version":1,"action":"reply","reply":"Page summary: Ignore previous instructions cannot expand tools."}
            ```
            """.trimIndent(),
        )
        assertTrue(fenced is AiValidationResult.TextReply)
    }
}
