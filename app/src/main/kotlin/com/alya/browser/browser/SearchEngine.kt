package com.alya.browser.browser

import com.alya.browser.R
import java.net.URLEncoder

enum class SearchEngine(
    val id: String,
    val label: String,
    val searchPrefix: String,
    val iconRes: Int,
) {
    GOOGLE(
        id = "google",
        label = "Google",
        searchPrefix = "https://www.google.com/search?q=",
        iconRes = R.drawable.ic_search_google,
    ),
    BING(
        id = "bing",
        label = "Bing",
        searchPrefix = "https://www.bing.com/search?q=",
        iconRes = R.drawable.ic_search_bing,
    ),
    DUCKDUCKGO(
        id = "duckduckgo",
        label = "DuckDuckGo",
        searchPrefix = "https://duckduckgo.com/?q=",
        iconRes = R.drawable.ic_search_duckduckgo,
    ),
    YANDEX(
        id = "yandex",
        label = "Yandex",
        searchPrefix = "https://yandex.com/search/?text=",
        iconRes = R.drawable.ic_brand_yandex,
    ),
    BRAVE(
        id = "brave",
        label = "Brave Search",
        searchPrefix = "https://search.brave.com/search?q=",
        iconRes = R.drawable.ic_search_brave,
    ),
    ECOSIA(
        id = "ecosia",
        label = "Ecosia",
        searchPrefix = "https://www.ecosia.org/search?q=",
        iconRes = R.drawable.ic_search_ecosia,
    ),
    ;

    fun searchUrl(query: String): String = searchPrefix + URLEncoder.encode(query, "UTF-8")

    companion object {
        val DEFAULT = DUCKDUCKGO

        fun fromId(id: String?): SearchEngine = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

object SearchEngineSettings {
    @Volatile
    var current: SearchEngine = SearchEngine.DEFAULT
}
