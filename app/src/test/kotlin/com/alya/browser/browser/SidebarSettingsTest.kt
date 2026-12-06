package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class SidebarSettingsTest {
    @Test
    fun clampsWidthToSupportedRange() {
        assertEquals(SidebarSettings.MIN_WIDTH, SidebarSettings.clampWidth(120f))
        assertEquals(SidebarSettings.MAX_WIDTH, SidebarSettings.clampWidth(900f))
        assertEquals(340f, SidebarSettings.clampWidth(340f))
    }

    @Test
    fun resolvesStoredSection() {
        assertEquals(SidebarSection.HISTORY, SidebarSection.fromId("HISTORY"))
        assertEquals(SidebarSection.EXTENSIONS, SidebarSection.fromId("EXTENSIONS"))
    }

    @Test
    fun fallsBackToBookmarksForUnknownSection() {
        assertEquals(SidebarSection.BOOKMARKS, SidebarSection.fromId(null))
        assertEquals(SidebarSection.BOOKMARKS, SidebarSection.fromId("missing"))
    }
}
