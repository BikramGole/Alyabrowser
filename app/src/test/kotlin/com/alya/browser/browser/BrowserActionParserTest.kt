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
}
