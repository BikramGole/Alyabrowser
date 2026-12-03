package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Base64

data class BookmarkEntry(
    val url: String,
    val title: String,
    val addedAt: Long,
)

class Bookmarks(private val prefs: SharedPreferences) {
    var entries by mutableStateOf(load())
        private set

    fun isBookmarked(url: String): Boolean = entries.any { it.url == url }

    fun toggle(url: String, title: String): Boolean {
        if (!url.isHttpUrl()) return false
        return if (isBookmarked(url)) {
            remove(url)
            false
        } else {
            add(url, title)
            true
        }
    }

    fun add(url: String, title: String) {
        if (!url.isHttpUrl()) return
        val entry = BookmarkEntry(
            url = url,
            title = title.trim().ifBlank { url },
            addedAt = System.currentTimeMillis(),
        )
        entries = (listOf(entry) + entries.filterNot { it.url == url }).take(MAX_ENTRIES)
        persist()
    }

    fun remove(url: String) {
        val updated = entries.filterNot { it.url == url }
        if (updated.size == entries.size) return
        entries = updated
        persist()
    }

    fun clear() {
        entries = emptyList()
        prefs.edit().remove(KEY_BOOKMARKS).apply()
    }

    private fun persist() {
        prefs.edit().putString(KEY_BOOKMARKS, encodeBookmarks(entries)).apply()
    }

    private fun load(): List<BookmarkEntry> = decodeBookmarks(prefs.getString(KEY_BOOKMARKS, null))

    companion object {
        const val MAX_ENTRIES = 500
        private const val KEY_BOOKMARKS = "bookmarks"
    }
}

internal fun encodeBookmarks(entries: List<BookmarkEntry>): String =
    entries.joinToString(separator = "\n") { entry ->
        listOf(
            entry.addedAt.toString(),
            encodeBookmarkField(entry.url),
            encodeBookmarkField(entry.title),
        ).joinToString(separator = "\t")
    }

internal fun decodeBookmarks(raw: String?): List<BookmarkEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) return@mapNotNull null
            val addedAt = parts[0].toLongOrNull() ?: return@mapNotNull null
            val url = decodeBookmarkField(parts[1]) ?: return@mapNotNull null
            val title = decodeBookmarkField(parts[2]) ?: return@mapNotNull null
            if (!url.isHttpUrl()) return@mapNotNull null
            BookmarkEntry(url = url, title = title, addedAt = addedAt)
        }
        .take(Bookmarks.MAX_ENTRIES)
        .toList()
}

private fun encodeBookmarkField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodeBookmarkField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()

private fun String.isHttpUrl(): Boolean =
    startsWith("http://", ignoreCase = true) || startsWith("https://", ignoreCase = true)
