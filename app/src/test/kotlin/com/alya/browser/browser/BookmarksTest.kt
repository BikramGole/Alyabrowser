package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarksTest {
    @Test
    fun roundTripsEntriesWithSpecialCharacters() {
        val entries = listOf(
            BookmarkEntry(
                url = "https://example.com/a?b=1&c=two words",
                title = "Hello\tWorld — ünïcode",
                addedAt = 1_700_000_000_000L,
            ),
            BookmarkEntry(
                url = "https://github.com/BikramGole/Alyabrowser",
                title = "GitHub",
                addedAt = 1_700_000_100_000L,
            ),
        )

        assertEquals(entries, decodeBookmarks(encodeBookmarks(entries)))
    }

    @Test
    fun decodeSkipsMalformedAndNonHttpEntries() {
        val encoded = encodeBookmarks(
            listOf(
                BookmarkEntry("https://alya.app", "Alya", 10L),
                BookmarkEntry("file:///tmp/secret", "Local", 20L),
            ),
        )
        val raw = "not a record\n" +
            "bad\tline\n" +
            encoded

        assertEquals(
            listOf(BookmarkEntry("https://alya.app", "Alya", 10L)),
            decodeBookmarks(raw),
        )
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertTrue(decodeBookmarks(null).isEmpty())
        assertTrue(decodeBookmarks("").isEmpty())
    }
}
