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

    @Test
    fun movesLinksAndRejectsOutOfBounds() {
        val links = HomeLinks.DEFAULT_LINKS.take(3)

        assertEquals(
            listOf(links[1], links[0], links[2]),
            movedHomeLinks(links, links[1].url, -1),
        )
        assertEquals(
            listOf(links[0], links[2], links[1]),
            movedHomeLinks(links, links[1].url, 1),
        )
        assertNull(movedHomeLinks(links, links[0].url, -1))
        assertNull(movedHomeLinks(links, links.last().url, 1))
        assertNull(movedHomeLinks(links, "https://missing.test/", 1))
    }

    @Test
    fun updatesLinksAndValidatesInput() {
        val links = HomeLinks.DEFAULT_LINKS.take(2)

        assertEquals(
            listOf(HomeLink("Renamed", "https://new.example/"), links[1]),
            updatedHomeLinks(links, links[0].url, "Renamed", "https://new.example/"),
        )
        assertEquals(
            listOf(HomeLink("github.com", "https://github.com"), links[1]),
            updatedHomeLinks(links, links[0].url, " ", "github.com"),
        )
        assertNull(updatedHomeLinks(links, links[0].url, "Dup", links[1].url))
        assertNull(updatedHomeLinks(links, "https://missing.test/", "X", "https://x.test/"))
        assertNull(updatedHomeLinks(links, links[0].url, "Bad", "not a url"))
    }
}
