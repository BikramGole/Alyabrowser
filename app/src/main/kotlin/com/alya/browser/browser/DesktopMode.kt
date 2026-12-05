package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.GeckoSessionSettings

/** Persists whether pages should load their desktop layout by default. */
class DesktopMode(private val prefs: SharedPreferences) {
    var enabled by mutableStateOf(prefs.getBoolean(KEY_ENABLED, DEFAULT_ENABLED))
        private set

    fun update(enabled: Boolean) {
        if (this.enabled == enabled) return
        this.enabled = enabled
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    companion object {
        const val DEFAULT_ENABLED = true
        private const val KEY_ENABLED = "desktop_mode_enabled"

        fun userAgentMode(enabled: Boolean): Int =
            if (enabled) {
                GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
            } else {
                GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            }

        fun viewportMode(enabled: Boolean): Int =
            if (enabled) {
                GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
            } else {
                GeckoSessionSettings.VIEWPORT_MODE_MOBILE
            }
    }
}
