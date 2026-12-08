package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Base64

data class HomeLink(
    val label: String,
    val url: String,
)

class HomeLinks(private val prefs: SharedPreferences) {
    var entries by mutableStateOf(load())
        private set

    fun add(label: String, url: String): Boolean {
        val normalized = normalize(url) ?: return false
        if (entries.size >= MAX_LINKS) return false
        val entry = HomeLink(
            label = label.trim().ifBlank { hostOf(normalized) },
            url = normalized,
        )
        entries = (entries.filterNot { it.url == normalized } + entry).take(MAX_LINKS)
        persist()
        return true
    }

    fun remove(url: String) {
        val updated = entries.filterNot { it.url == url }
        if (updated.size == entries.size) return
        entries = updated
        persist()
    }

    fun update(url: String, label: String, newUrl: String): Boolean {
        val updated = updatedHomeLinks(entries, url, label, newUrl) ?: return false
        entries = updated
        persist()
        return true
    }

    fun move(url: String, delta: Int): Boolean {
        val updated = movedHomeLinks(entries, url, delta) ?: return false
        entries = updated
        persist()
        return true
    }

    fun reset() {
        entries = DEFAULT_LINKS
        prefs.edit().remove(KEY_HOME_LINKS).apply()
    }

    private fun persist() {
        prefs.edit().putString(KEY_HOME_LINKS, encodeHomeLinks(entries)).apply()
    }

    private fun load(): List<HomeLink> =
        decodeHomeLinks(prefs.getString(KEY_HOME_LINKS, null)) ?: DEFAULT_LINKS

    companion object {
        const val MAX_LINKS = 12
        private const val KEY_HOME_LINKS = "home_links"

        val DEFAULT_LINKS = listOf(
            HomeLink("ChatGPT", "https://chatgpt.com/"),
            HomeLink("YouTube", "https://youtube.com/"),
            HomeLink("GitHub", "https://github.com/"),
            HomeLink("Reddit", "https://reddit.com/"),
            HomeLink("Yandex", "https://yandex.com/"),
            HomeLink("Abyssal", "https://abyssal-oath.vercel.app/"),
        )
    }
}

internal fun movedHomeLinks(
    links: List<HomeLink>,
    url: String,
    delta: Int,
): List<HomeLink>? {
    val index = links.indexOfFirst { it.url == url }
    if (index < 0) return null
    val target = index + delta
    if (target !in links.indices) return null
    val updated = links.toMutableList()
    val entry = updated.removeAt(index)
    updated.add(target, entry)
    return updated
}

internal fun updatedHomeLinks(
    links: List<HomeLink>,
    url: String,
    label: String,
    newUrl: String,
): List<HomeLink>? {
    val normalized = normalize(newUrl) ?: return null
    val index = links.indexOfFirst { it.url == url }
    if (index < 0) return null
    if (links.any { it.url == normalized && it.url != url }) return null
    val entry = HomeLink(
        label = label.trim().ifBlank { hostOf(normalized) },
        url = normalized,
    )
    return links.toMutableList().also { it[index] = entry }
}

private fun normalize(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val withScheme = if (
        trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
    val uri = runCatching { java.net.URI(withScheme) }.getOrNull() ?: return null
    if (uri.host.isNullOrBlank()) return null
    return withScheme
}

private fun hostOf(url: String): String =
    runCatching { java.net.URI(url).host.removePrefix("www.") }
        .getOrNull()
        .orEmpty()
        .ifBlank { url }

internal fun encodeHomeLinks(links: List<HomeLink>): String =
    links.joinToString(separator = "\n") { link ->
        listOf(
            encodeHomeField(link.label),
            encodeHomeField(link.url),
        ).joinToString(separator = "\t")
    }

internal fun decodeHomeLinks(raw: String?): List<HomeLink>? {
    if (raw == null) return null
    if (raw.isBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 2) return@mapNotNull null
            val label = decodeHomeField(parts[0]) ?: return@mapNotNull null
            val url = decodeHomeField(parts[1]) ?: return@mapNotNull null
            HomeLink(label = label, url = url)
        }
        .take(HomeLinks.MAX_LINKS)
        .toList()
}

private fun encodeHomeField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodeHomeField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()
