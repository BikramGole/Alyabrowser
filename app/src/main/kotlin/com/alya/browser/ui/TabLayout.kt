package com.alya.browser.ui

enum class TabLayout(val label: String) {
    SIDEBAR("Sidebar"),
    TOP("Top"),
    ;

    companion object {
        fun fromId(id: String?): TabLayout =
            entries.firstOrNull { it.name.equals(id, ignoreCase = true) } ?: SIDEBAR
    }
}
