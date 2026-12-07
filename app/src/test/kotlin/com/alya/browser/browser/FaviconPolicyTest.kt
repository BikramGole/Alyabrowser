package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FaviconPolicyTest {
    @Test
    fun derivesOriginAndDefaultIcon() {
        assertEquals("https://www.youtube.com", FaviconPolicy.originFor("https://www.youtube.com/watch?v=1"))
        assertEquals(
            "https://www.youtube.com/favicon.ico",
            FaviconPolicy.defaultIconUrl("https://www.youtube.com/watch?v=1"),
        )
        assertEquals("https://example.com:8443", FaviconPolicy.originFor("https://example.com:8443/a"))
    }

    @Test
    fun rejectsInsecureOrMalformedPages() {
        assertNull(FaviconPolicy.originFor("http://example.com"))
        assertNull(FaviconPolicy.originFor("about:blank"))
        assertNull(FaviconPolicy.originFor(""))
        assertNull(FaviconPolicy.originFor("not a url"))
        assertNull(FaviconPolicy.defaultIconUrl("file:///tmp/page.html"))
    }

    @Test
    fun resolvesRelativeAndProtocolRelativeIcons() {
        assertEquals(
            "https://www.youtube.com/s/desktop/favicon.png",
            FaviconPolicy.resolveIconUrl("https://www.youtube.com/watch?v=1", "/s/desktop/favicon.png"),
        )
        assertEquals(
            "https://cdn.example.com/icon.png",
            FaviconPolicy.resolveIconUrl("https://www.example.com/page", "//cdn.example.com/icon.png"),
        )
        assertNull(FaviconPolicy.resolveIconUrl("https://www.example.com", "data:image/png;base64,AA=="))
        assertNull(FaviconPolicy.resolveIconUrl("https://www.example.com", "http://cdn.example.com/icon.png"))
    }

    @Test
    fun prefersPngIconsAndSkipsSvg() {
        val html = """
            <link rel="shortcut icon" href="/favicon.ico" type="image/x-icon">
            <link rel="icon" sizes="16x16" href="/icon-16.png" type="image/png">
            <link rel="icon" sizes="32x32" href="/icon-32.png" type="image/png">
            <link rel="icon" href="/vector.svg" type="image/svg+xml">
        """.trimIndent()

        val candidates = FaviconPolicy.iconCandidatesFromHtml(html, "https://www.youtube.com/watch?v=1")

        assertEquals(
            listOf(
                "https://www.youtube.com/icon-32.png",
                "https://www.youtube.com/icon-16.png",
                "https://www.youtube.com/favicon.ico",
            ),
            candidates,
        )
    }

    @Test
    fun readsUnquotedAndAppleTouchIcons() {
        val html = """
            <LINK REL=apple-touch-icon HREF=https://cdn.example.com/touch.png>
            <link rel=icon href=/unquoted.png>
        """.trimIndent()

        val candidates = FaviconPolicy.iconCandidatesFromHtml(html, "https://example.com/")

        assertTrue(candidates.contains("https://cdn.example.com/touch.png"))
        assertTrue(candidates.contains("https://example.com/unquoted.png"))
    }

    @Test
    fun comparesOrigins() {
        assertTrue(FaviconPolicy.sameOrigin("https://example.com/a", "https://example.com/b"))
        assertFalse(FaviconPolicy.sameOrigin("https://example.com/a", "https://cdn.example.com/b"))
    }
}
