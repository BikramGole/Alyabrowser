package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mozilla.geckoview.GeckoSessionSettings

class DesktopModeTest {
    @Test
    fun mapsEnabledToDesktopModes() {
        assertEquals(
            GeckoSessionSettings.USER_AGENT_MODE_DESKTOP,
            DesktopMode.userAgentMode(true),
        )
        assertEquals(
            GeckoSessionSettings.VIEWPORT_MODE_DESKTOP,
            DesktopMode.viewportMode(true),
        )
    }

    @Test
    fun mapsDisabledToMobileModes() {
        assertEquals(
            GeckoSessionSettings.USER_AGENT_MODE_MOBILE,
            DesktopMode.userAgentMode(false),
        )
        assertEquals(
            GeckoSessionSettings.VIEWPORT_MODE_MOBILE,
            DesktopMode.viewportMode(false),
        )
    }

    @Test
    fun defaultsToDesktopMode() {
        assertEquals(true, DesktopMode.DEFAULT_ENABLED)
    }
}
