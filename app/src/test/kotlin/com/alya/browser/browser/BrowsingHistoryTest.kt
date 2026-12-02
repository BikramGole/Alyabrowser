package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowsingHistoryTest {
    @Test
    fun roundTripsEntriesWithSpecialCharacters() {
        val entries = listOf(
            HistoryEntry(
                url = "https://example.com/a?b=1&c=two words",
                title = "Hello\tWorld — ünïcode",
                visitedAt = 1_700_000_000_000L,
            ),
            HistoryEntry(
                url = "https://github.com/BikramGole/Alyabrowser",
                title = "GitHub",
                visitedAt = 1_700_000_100_000L,
            ),
        )

        assertEquals(entries, decodeHistory(encodeHistory(entries)))
    }

    @Test
    fun decodeSkipsMalformedAndNonHttpEntries() {
        val encoded = encodeHistory(
            listOf(
                HistoryEntry("https://alya.app", "Alya", 10L),
                HistoryEntry("file:///tmp/secret", "Local", 20L),
            ),
        )
        val raw = "not a record\n" +
            "bad\r\n" +
            encoded

        assertEquals(listOf(HistoryEntry("https://alya.app", "Alya", 10L)), decodeHistory(raw))
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertTrue(decodeHistory(null).isEmpty())
        assertTrue(decodeHistory("").isEmpty())
    }
}
