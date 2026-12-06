package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Base64

data class ReadingItem(
    val url: String,
    val title: String,
    val addedAt: Long,
)

class ReadingList(private val prefs: SharedPreferences) {
    var entries by mutableStateOf(load())
        private set

    fun isSaved(url: String): Boolean = entries.any { it.url == url }

    fun toggle(url: String, title: String): Boolean {
        if (!url.isWebUrl()) return false
        return if (isSaved(url)) {
            remove(url)
            false
        } else {
            add(url, title)
            true
        }
    }

    fun add(url: String, title: String) {
        if (!url.isWebUrl()) return
        val entry = ReadingItem(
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
        prefs.edit().remove(KEY_READING_LIST).apply()
    }

    private fun persist() {
        prefs.edit().putString(KEY_READING_LIST, encodeReadingList(entries)).apply()
    }

    private fun load(): List<ReadingItem> = decodeReadingList(prefs.getString(KEY_READING_LIST, null))

    companion object {
        const val MAX_ENTRIES = 200
        private const val KEY_READING_LIST = "reading_list"
    }
}

internal fun encodeReadingList(entries: List<ReadingItem>): String =
    entries.joinToString(separator = "\n") { entry ->
        listOf(
            entry.addedAt.toString(),
            encodeReadingField(entry.url),
            encodeReadingField(entry.title),
        ).joinToString(separator = "\t")
    }

internal fun decodeReadingList(raw: String?): List<ReadingItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) return@mapNotNull null
            val addedAt = parts[0].toLongOrNull() ?: return@mapNotNull null
            val url = decodeReadingField(parts[1]) ?: return@mapNotNull null
            val title = decodeReadingField(parts[2]) ?: return@mapNotNull null
            if (!url.isWebUrl()) return@mapNotNull null
            ReadingItem(url = url, title = title, addedAt = addedAt)
        }
        .take(ReadingList.MAX_ENTRIES)
        .toList()
}

private fun encodeReadingField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodeReadingField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()

private fun String.isWebUrl(): Boolean =
    startsWith("http://", ignoreCase = true) || startsWith("https://", ignoreCase = true)
