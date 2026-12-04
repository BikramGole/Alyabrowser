package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.net.URI
import java.util.Base64
import java.util.UUID

data class WebAppManifest(
    val name: String?,
    val shortName: String?,
    val startUrl: String?,
    val themeColor: String?,
    val display: String?,
) {
    val displayName: String?
        get() = shortName?.takeIf(String::isNotBlank)
            ?: name?.takeIf(String::isNotBlank)

    companion object {
        fun fromJson(json: JSONObject, pageUrl: String?): WebAppManifest = WebAppManifest(
            name = json.optString("name").trim().takeIf(String::isNotBlank),
            shortName = json.optString("short_name").trim().takeIf(String::isNotBlank),
            startUrl = normalizeWebAppUrl(json.optString("start_url"), pageUrl),
            themeColor = json.optString("theme_color").trim().takeIf(String::isNotBlank),
            display = json.optString("display").trim().takeIf(String::isNotBlank),
        )
    }
}

data class WebAppInstallRequest(
    val name: String,
    val startUrl: String,
    val themeColor: String? = null,
)

data class WebAppEntry(
    val id: String,
    val name: String,
    val startUrl: String,
    val themeColor: String?,
    val installedAt: Long,
)

fun webAppInstallRequest(
    manifest: WebAppManifest?,
    pageUrl: String?,
    title: String,
): WebAppInstallRequest? {
    val startUrl = manifest?.startUrl?.takeIf(String::isNotBlank)
        ?: normalizeWebAppUrl(pageUrl, null)
        ?: return null
    val name = manifest?.displayName
        ?: title.trim().takeIf(String::isNotBlank)
        ?: runCatching { URI(startUrl).host }.getOrNull()
        ?: return null
    return WebAppInstallRequest(
        name = name.take(80),
        startUrl = startUrl,
        themeColor = manifest?.themeColor,
    )
}

class WebAppStore(private val prefs: SharedPreferences) {
    var entries by mutableStateOf(load())
        private set

    fun install(request: WebAppInstallRequest): WebAppEntry? {
        val startUrl = normalizeWebAppUrl(request.startUrl, null) ?: return null
        val name = request.name.trim().take(MAX_NAME_LENGTH).ifBlank {
            runCatching { URI(startUrl).host }.getOrNull() ?: return null
        }
        val existing = entries.firstOrNull { it.startUrl == startUrl }
        val entry = WebAppEntry(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = name,
            startUrl = startUrl,
            themeColor = request.themeColor?.trim()?.takeIf(String::isNotBlank)?.take(32),
            installedAt = System.currentTimeMillis(),
        )
        entries = (listOf(entry) + entries.filterNot {
            it.id == entry.id || it.startUrl == startUrl
        }).take(MAX_ENTRIES)
        persist()
        return entry
    }

    fun remove(id: String) {
        val updated = entries.filterNot { it.id == id }
        if (updated.size == entries.size) return
        entries = updated
        persist()
    }

    fun clear() {
        if (entries.isEmpty()) return
        entries = emptyList()
        prefs.edit().remove(KEY_WEB_APPS).apply()
    }

    private fun persist() {
        if (entries.isEmpty()) {
            prefs.edit().remove(KEY_WEB_APPS).apply()
        } else {
            prefs.edit().putString(KEY_WEB_APPS, encodeWebApps(entries)).apply()
        }
    }

    private fun load(): List<WebAppEntry> =
        decodeWebApps(prefs.getString(KEY_WEB_APPS, null))

    companion object {
        const val MAX_ENTRIES = 50
        const val MAX_NAME_LENGTH = 80
        private const val KEY_WEB_APPS = "installed_web_apps"
    }
}

fun normalizeWebAppUrl(raw: String?, baseUrl: String? = null): String? {
    val value = raw?.trim()?.takeIf(String::isNotBlank)
        ?: baseUrl?.trim()?.takeIf(String::isNotBlank)
        ?: return null
    val withScheme = if ("://" in value) value else if (baseUrl.isNullOrBlank()) "https://$value" else value
    val uri = runCatching {
        if (baseUrl.isNullOrBlank()) {
            URI(withScheme)
        } else {
            URI(baseUrl).resolve(withScheme)
        }
    }.getOrNull() ?: return null
    if (!uri.scheme.equals("http", ignoreCase = true) &&
        !uri.scheme.equals("https", ignoreCase = true)
    ) {
        return null
    }
    if (uri.host.isNullOrBlank() || !uri.userInfo.isNullOrBlank()) return null
    return uri.toString()
}

internal fun encodeWebApps(entries: List<WebAppEntry>): String =
    entries.joinToString(separator = "\n") { entry ->
        listOf(
            entry.installedAt.toString(),
            encodeWebAppField(entry.id),
            encodeWebAppField(entry.name),
            encodeWebAppField(entry.startUrl),
            encodeWebAppField(entry.themeColor.orEmpty()),
        ).joinToString(separator = "\t")
    }

internal fun decodeWebApps(raw: String?): List<WebAppEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 5) return@mapNotNull null
            val installedAt = parts[0].toLongOrNull() ?: return@mapNotNull null
            val id = decodeWebAppField(parts[1])?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            val name = decodeWebAppField(parts[2])?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            val startUrl = normalizeWebAppUrl(decodeWebAppField(parts[3]), null)
                ?: return@mapNotNull null
            val themeColor = decodeWebAppField(parts[4])?.takeIf(String::isNotBlank)
            WebAppEntry(
                id = id,
                name = name.take(WebAppStore.MAX_NAME_LENGTH),
                startUrl = startUrl,
                themeColor = themeColor,
                installedAt = installedAt,
            )
        }
        .sortedByDescending { it.installedAt }
        .take(WebAppStore.MAX_ENTRIES)
        .toList()
}

private fun encodeWebAppField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodeWebAppField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()
