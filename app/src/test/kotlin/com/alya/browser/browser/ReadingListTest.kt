package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingListTest {
    @Test
    fun roundTripsEntriesWithSpecialCharacters() {
        val entries = listOf(
            ReadingItem(
                url = "https://example.com/a?b=1&c=two words",
                title = "Hello\tWorld — ünïcode",
                addedAt = 1_700_000_000_000L,
            ),
            ReadingItem(
                url = "https://alya.app/read",
                title = "Read later",
                addedAt = 1_700_000_100_000L,
            ),
        )

        assertEquals(entries, decodeReadingList(encodeReadingList(entries)))
    }

    @Test
    fun decodeSkipsMalformedAndNonHttpEntries() {
        val encoded = encodeReadingList(
            listOf(
                ReadingItem("https://alya.app", "Alya", 10L),
                ReadingItem("file:///tmp/secret", "Local", 20L),
            ),
        )
        val raw = "not a record\nbad\tline\n$encoded"

        assertEquals(
            listOf(ReadingItem("https://alya.app", "Alya", 10L)),
            decodeReadingList(raw),
        )
    }

    @Test
    fun decodeTruncatesToMaximumEntries() {
        val entries = (0 until ReadingList.MAX_ENTRIES + 20).map { index ->
            ReadingItem("https://alya.app/$index", "Page $index", index.toLong())
        }

        assertEquals(
            ReadingList.MAX_ENTRIES,
            decodeReadingList(encodeReadingList(entries)).size,
        )
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertEquals(emptyList<ReadingItem>(), decodeReadingList(null))
        assertEquals(emptyList<ReadingItem>(), decodeReadingList(""))
    }
}
