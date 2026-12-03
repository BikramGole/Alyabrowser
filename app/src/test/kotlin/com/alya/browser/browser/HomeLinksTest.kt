package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLinksTest {
    @Test
    fun roundTripsLinksWithSpecialCharacters() {
        val links = listOf(
            HomeLink("ChatGPT", "https://chatgpt.com/"),
            HomeLink("Wörk — Tools", "https://example.com/a?b=two words"),
        )

        assertEquals(links, decodeHomeLinks(encodeHomeLinks(links)))
    }

    @Test
    fun missingDataFallsBackToDefaults() {
        assertNull(decodeHomeLinks(null))
    }

    @Test
    fun clearedDataStaysEmpty() {
        assertTrue(decodeHomeLinks("").orEmpty().isEmpty())
    }

    @Test
    fun decodeSkipsMalformedRecords() {
        val raw = "not a record\n" +
            "bad\tline\textra\n" +
            encodeHomeLinks(listOf(HomeLink("Alya", "https://alya.app")))

        assertEquals(
            listOf(HomeLink("Alya", "https://alya.app")),
            decodeHomeLinks(raw),
        )
    }
}
