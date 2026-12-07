package com.alya.browser.browser

import java.net.URI

internal object FaviconPolicy {
    private const val DEFAULT_ICON_PATH = "/favicon.ico"
    private val LINK_TAG = Regex("<link\\b[^>]*>", RegexOption.IGNORE_CASE)
    private val SIZE_TAG = Regex("(\\d+)x(\\d+)", RegexOption.IGNORE_CASE)

    fun originFor(pageUrl: String): String? {
        val uri = parse(pageUrl) ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https") return null
        val host = uri.host?.takeIf { it.isNotBlank() } ?: return null
        val port = if (uri.port == -1) "" else ":${uri.port}"
        return "$scheme://$host$port"
    }

    fun defaultIconUrl(pageUrl: String): String? =
        originFor(pageUrl)?.let { "$it$DEFAULT_ICON_PATH" }

    fun resolveIconUrl(pageUrl: String, href: String): String? {
        val trimmed = href.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("data:", ignoreCase = true)) return null
        val base = parse(pageUrl) ?: return null
        val resolved = runCatching { base.resolve(trimmed) }.getOrNull() ?: return null
        if (resolved.scheme?.lowercase() != "https") return null
        if (resolved.host.isNullOrBlank()) return null
        return runCatching {
            URI(
                resolved.scheme,
                null,
                resolved.host,
                resolved.port,
                resolved.path,
                resolved.query,
                null,
            ).toString()
        }.getOrNull()
    }

    fun iconCandidatesFromHtml(html: String, pageUrl: String): List<String> {
        val scored = mutableListOf<Pair<Int, String>>()
        for (match in LINK_TAG.findAll(html)) {
            val tag = match.value
            val rel = attribute(tag, "rel")?.lowercase() ?: continue
            val relTokens = rel.split(Regex("\\s+"))
            val isIcon = relTokens.any {
                it == "icon" || it == "apple-touch-icon" || it == "apple-touch-icon-precomposed"
            }
            if (!isIcon) continue
            val href = attribute(tag, "href") ?: continue
            val type = attribute(tag, "type")?.lowercase().orEmpty()
            val resolved = resolveIconUrl(pageUrl, href) ?: continue
            val path = resolved.substringBefore('?').lowercase()
            if (type == "image/svg+xml" || path.endsWith(".svg")) continue
            if (type.isNotEmpty() && !type.startsWith("image/")) continue
            val typeScore = when {
                type == "image/png" || path.endsWith(".png") -> 40
                type == "image/webp" || path.endsWith(".webp") -> 30
                type == "image/x-icon" || type == "image/vnd.microsoft.icon" -> 20
                path.endsWith(".ico") -> 20
                else -> 10
            }
            scored += (typeScore + sizeScore(tag)) to resolved
        }
        return scored
            .sortedByDescending { it.first }
            .map { it.second }
            .distinct()
    }

    fun sameOrigin(first: String, second: String): Boolean {
        val a = originFor(first) ?: return false
        return a == originFor(second)
    }

    private fun parse(url: String): URI? = runCatching { URI(url) }.getOrNull()

    private fun sizeScore(tag: String): Int {
        val sizes = attribute(tag, "sizes")?.lowercase() ?: return 0
        val largest = SIZE_TAG.findAll(sizes)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .maxOrNull() ?: return 0
        return largest.coerceAtMost(256) / 16
    }

    private fun attribute(tag: String, name: String): String? {
        val match = Regex(
            "(?i)(?:^|[\\s\"'])${Regex.escape(name)}\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'>]+))",
        ).find(tag) ?: return null
        return match.groupValues[1].takeIf(String::isNotEmpty)
            ?: match.groupValues[2].takeIf(String::isNotEmpty)
            ?: match.groupValues[3].takeIf(String::isNotEmpty)
    }
}
