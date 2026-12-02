package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserActionParserTest {
    @Test
    fun parsesNavigationAndTabCommandsWithWakePhrase() {
        assertEquals(BrowserAction.Back, BrowserActionParser.parse("Hey Alya, go back"))
        assertEquals(BrowserAction.Forward, BrowserActionParser.parse("Alya, go forward"))
        assertEquals(BrowserAction.Reload, BrowserActionParser.parse("reload page"))
        assertEquals(BrowserAction.NewTab, BrowserActionParser.parse("Hey Alya, open a new tab."))
        assertEquals(BrowserAction.CloseTab, BrowserActionParser.parse("close this tab"))
    }

    @Test
    fun parsesSearchAndOpenCommands() {
        val search = BrowserActionParser.parse("Hey Alya, search for Python tutorials.")
        assertTrue(search is BrowserAction.Navigate)
        assertEquals(
            "https://duckduckgo.com/?q=Python+tutorials",
            (search as BrowserAction.Navigate).destination,
        )

        val openKnown = BrowserActionParser.parse("Open GitHub.")
        assertEquals(BrowserAction.Navigate("https://github.com"), openKnown)

        val openHost = BrowserActionParser.parse("visit developer.android.com")
        assertEquals(BrowserAction.Navigate("https://developer.android.com"), openHost)
    }

    @Test
    fun parsesScrollAndAutoScrollCommands() {
        assertEquals(
            BrowserAction.StartAutoScroll(ScrollSpeed.MEDIUM),
            BrowserActionParser.parse("Turn on auto-scroll."),
        )
        assertEquals(
            BrowserAction.StartAutoScroll(ScrollSpeed.SLOW),
            BrowserActionParser.parse("Hey Alya, start auto scroll slowly"),
        )
        assertEquals(
            BrowserAction.StopAutoScroll,
            BrowserActionParser.parse("stop auto-scroll"),
        )
        assertEquals(
            BrowserAction.Scroll(ScrollDirection.DOWN, ScrollSpeed.SLOW),
            BrowserActionParser.parse("Scroll down slowly."),
        )
        assertEquals(
            BrowserAction.Scroll(ScrollDirection.UP, ScrollSpeed.FAST),
            BrowserActionParser.parse("scroll up fast"),
        )
        assertEquals(
            BrowserAction.Scroll(ScrollDirection.TOP),
            BrowserActionParser.parse("scroll to top"),
        )
        assertEquals(
            BrowserAction.Scroll(ScrollDirection.BOTTOM),
            BrowserActionParser.parse("scroll to bottom"),
        )
    }

    @Test
    fun parsesAiPageCommands() {
        assertEquals(
            BrowserAction.SummarizePage,
            BrowserActionParser.parse("Summarize this webpage."),
        )
        assertEquals(
            BrowserAction.ExtractKeyPoints,
            BrowserActionParser.parse("Extract the key points from this page."),
        )
        assertEquals(
            BrowserAction.TranslatePage("Nepali"),
            BrowserActionParser.parse("Translate this page into Nepali."),
        )
    }

    @Test
    fun usesDuckDuckGoForUnknownQueries() {
        assertEquals(
            BrowserAction.Navigate("https://duckduckgo.com/?q=android+browser"),
            BrowserActionParser.parse("android browser"),
        )
    }

    @Test
    fun usesSelectedSearchEngineForQueries() {
        val previous = SearchEngineSettings.current
        try {
            SearchEngineSettings.current = SearchEngine.GOOGLE
            assertEquals(
                BrowserAction.Navigate("https://www.google.com/search?q=python+tutorials"),
                BrowserActionParser.parse("search for python tutorials"),
            )

            SearchEngineSettings.current = SearchEngine.BING
            assertEquals(
                BrowserAction.Navigate("https://www.bing.com/search?q=android+browser"),
                BrowserActionParser.parse("android browser"),
            )

            SearchEngineSettings.current = SearchEngine.BRAVE
            assertEquals(
                BrowserAction.Navigate("https://search.brave.com/search?q=compose+ui"),
                BrowserActionParser.parse("compose ui"),
            )
        } finally {
            SearchEngineSettings.current = previous
        }
    }

    @Test
    fun buildsSearchUrlsForEveryEngine() {
        assertEquals(
            "https://www.google.com/search?q=hello+world",
            SearchEngine.GOOGLE.searchUrl("hello world"),
        )
        assertEquals(
            "https://www.bing.com/search?q=hello+world",
            SearchEngine.BING.searchUrl("hello world"),
        )
        assertEquals(
            "https://duckduckgo.com/?q=hello+world",
            SearchEngine.DUCKDUCKGO.searchUrl("hello world"),
        )
        assertEquals(
            "https://yandex.com/search/?text=hello+world",
            SearchEngine.YANDEX.searchUrl("hello world"),
        )
        assertEquals(
            "https://search.brave.com/search?q=hello+world",
            SearchEngine.BRAVE.searchUrl("hello world"),
        )
        assertEquals(
            "https://www.ecosia.org/search?q=hello+world",
            SearchEngine.ECOSIA.searchUrl("hello world"),
        )
    }

    @Test
    fun resolvesSearchEngineIdsWithDuckDuckGoFallback() {
        assertEquals(SearchEngine.GOOGLE, SearchEngine.fromId("google"))
        assertEquals(SearchEngine.YANDEX, SearchEngine.fromId("yandex"))
        assertEquals(SearchEngine.ECOSIA, SearchEngine.fromId("ecosia"))
        assertEquals(SearchEngine.DEFAULT, SearchEngine.fromId("unknown"))
        assertEquals(SearchEngine.DEFAULT, SearchEngine.fromId(null))
    }
}
