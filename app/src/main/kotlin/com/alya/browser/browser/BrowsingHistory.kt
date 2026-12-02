package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Base64

data class HistoryEntry(
    val url: String,
    val title: String,
    val visitedAt: Long,
)

class BrowsingHistory(private val prefs: SharedPreferences) {
    var entries by mutableStateOf(load())
        private set

    fun record(
        url: String,
        title: String,
        visitedAt: Long = System.currentTimeMillis(),
    ) {
        if (!url.isHttpUrl()) return
        val entry = HistoryEntry(
            url = url,
            title = title.trim().ifBlank { url },
            visitedAt = visitedAt,
        )
        entries = (listOf(entry) + entries.filterNot { it.url == url }).take(MAX_ENTRIES)
        prefs.edit().putString(KEY_HISTORY, encodeHistory(entries)).apply()
    }

    fun clear() {
        entries = emptyList()
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun load(): List<HistoryEntry> = decodeHistory(prefs.getString(KEY_HISTORY, null))

    companion object {
        const val MAX_ENTRIES = 200
        private const val KEY_HISTORY = "browsing_history"
    }
}

internal fun encodeHistory(entries: List<HistoryEntry>): String =
    entries.joinToString(separator = "\n") { entry ->
        listOf(
            entry.visitedAt.toString(),
            encodeField(entry.url),
            encodeField(entry.title),
        ).joinToString(separator = "\t")
    }

internal fun decodeHistory(raw: String?): List<HistoryEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) return@mapNotNull null
            val visitedAt = parts[0].toLongOrNull() ?: return@mapNotNull null
            val url = decodeField(parts[1]) ?: return@mapNotNull null
            val title = decodeField(parts[2]) ?: return@mapNotNull null
            if (!url.isHttpUrl()) return@mapNotNull null
            HistoryEntry(url = url, title = title, visitedAt = visitedAt)
        }
        .take(BrowsingHistory.MAX_ENTRIES)
        .toList()
}

private fun encodeField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodeField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()

private fun String.isHttpUrl(): Boolean =
    startsWith("http://", ignoreCase = true) || startsWith("https://", ignoreCase = true)
