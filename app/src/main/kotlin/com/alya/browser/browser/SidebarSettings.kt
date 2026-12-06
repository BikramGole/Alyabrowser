package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class SidebarSection(val label: String) {
    BOOKMARKS("Bookmarks"),
    HISTORY("History"),
    SYNCED_TABS("Synced tabs"),
    READING_LIST("Reading list"),
    EXTENSIONS("Extensions"),
    ;

    companion object {
        fun fromId(id: String?): SidebarSection =
            entries.firstOrNull { it.name == id } ?: BOOKMARKS
    }
}

/** Persisted open state, width, and active section for the browser sidebar. */
class SidebarSettings(private val prefs: SharedPreferences) {
    var open by mutableStateOf(prefs.getBoolean(KEY_OPEN, false))
        private set

    var width by mutableStateOf(clampWidth(prefs.getFloat(KEY_WIDTH, DEFAULT_WIDTH)))
        private set

    var section by mutableStateOf(SidebarSection.fromId(prefs.getString(KEY_SECTION, null)))
        private set

    fun updateOpen(value: Boolean) {
        if (open == value) return
        open = value
        prefs.edit().putBoolean(KEY_OPEN, value).apply()
    }

    fun updateWidth(value: Float) {
        val clamped = clampWidth(value)
        if (width == clamped) return
        width = clamped
        prefs.edit().putFloat(KEY_WIDTH, clamped).apply()
    }

    fun updateSection(value: SidebarSection) {
        if (section == value) return
        section = value
        prefs.edit().putString(KEY_SECTION, value.name).apply()
    }

    companion object {
        const val MIN_WIDTH = 240f
        const val MAX_WIDTH = 520f
        const val DEFAULT_WIDTH = 300f

        private const val KEY_OPEN = "sidebar_open"
        private const val KEY_WIDTH = "sidebar_width"
        private const val KEY_SECTION = "sidebar_section"

        fun clampWidth(value: Float): Float = value.coerceIn(MIN_WIDTH, MAX_WIDTH)
    }
}
