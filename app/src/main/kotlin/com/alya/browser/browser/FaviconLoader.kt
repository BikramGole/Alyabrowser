package com.alya.browser.browser

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import org.mozilla.geckoview.GeckoSession
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import java.util.concurrent.Executors
import java.util.zip.GZIPInputStream

internal class FaviconLoader {
    private val executor = Executors.newFixedThreadPool(3) { runnable ->
        Thread(runnable, "alya-favicon").apply { isDaemon = true }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val cache = HashMap<String, Bitmap>()
    private val failedOrigins = HashSet<String>()
    private val inFlight = Collections.synchronizedSet(HashSet<String>())
    private val userAgent: String by lazy { GeckoSession.getDefaultUserAgent() }

    fun load(pageUrl: String, onLoaded: (Bitmap?) -> Unit) {
        val origin = FaviconPolicy.originFor(pageUrl)
        if (origin == null) {
            onLoaded(null)
            return
        }
        cache[origin]?.let {
            onLoaded(it)
            return
        }
        if (origin in failedOrigins) {
            onLoaded(null)
            return
        }
        if (!inFlight.add(origin)) {
            onLoaded(null)
            return
        }
        val page = pageUrl
        val submitted = runCatching {
            executor.execute {
                val bitmap = runCatching { fetch(origin, page) }.getOrNull()
                mainHandler.post {
                    inFlight.remove(origin)
                    if (bitmap != null) cache[origin] = bitmap else failedOrigins.add(origin)
                    onLoaded(bitmap)
                }
            }
        }.isSuccess
        if (!submitted) {
            inFlight.remove(origin)
            onLoaded(null)
        }
    }

    fun clear() {
        cache.clear()
        failedOrigins.clear()
    }

    fun close() {
        clear()
        executor.shutdownNow()
    }

    private fun fetch(origin: String, pageUrl: String): Bitmap? {
        val defaultIcon = "$origin/favicon.ico"
        val attempted = mutableSetOf(defaultIcon)
        decode(fetchBytes(defaultIcon, IMAGE_ACCEPT))?.let { return it }
        val page = fetchBytes(pageUrl, PAGE_ACCEPT)?.let { String(it, Charsets.UTF_8) } ?: return null
        for (candidate in FaviconPolicy.iconCandidatesFromHtml(page, pageUrl)) {
            if (!attempted.add(candidate)) continue
            decode(fetchBytes(candidate, IMAGE_ACCEPT))?.let { return it }
        }
        return null
    }

    private fun fetchBytes(target: String, accept: String): ByteArray? {
        var current = target
        repeat(4) {
            val url = runCatching { URL(current) }.getOrNull() ?: return null
            if (!url.protocol.equals("https", ignoreCase = true)) return null
            val connection = runCatching {
                url.openConnection() as? HttpURLConnection
            }.getOrNull() ?: return null
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", accept)
                connection.setRequestProperty("Accept-Encoding", "identity")
                connection.setRequestProperty("User-Agent", userAgent)
                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location") ?: return null
                    val next = runCatching { URL(url, location).toString() }.getOrNull() ?: return null
                    if (!next.startsWith("https://", ignoreCase = true)) return null
                    current = next
                    return@repeat
                }
                if (code !in 200..299) return null
                if (connection.contentLengthLong > MAX_BYTES) return null
                val raw = connection.inputStream ?: return null
                val stream = if (connection.contentEncoding.equals("gzip", ignoreCase = true)) {
                    GZIPInputStream(raw)
                } else {
                    raw
                }
                val limit = if (accept == PAGE_ACCEPT) MAX_HTML_BYTES else MAX_BYTES
                return stream.use { readBounded(it, limit) }
            } finally {
                connection.disconnect()
            }
        }
        return null
    }

    private fun decode(bytes: ByteArray?): Bitmap? {
        if (bytes == null || bytes.isEmpty()) return null
        decodeBitmapBounded(bytes)?.let { return it }
        return IcoDecoder.decode(bytes)
    }

    private fun readBounded(stream: InputStream, limit: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private companion object {
        const val TIMEOUT_MS = 6_000
        const val MAX_BYTES = 512 * 1024
        const val MAX_HTML_BYTES = 192 * 1024
        const val IMAGE_ACCEPT = "image/png,image/webp,image/x-icon,image/*;q=0.8,*/*;q=0.5"
        const val PAGE_ACCEPT = "text/html,application/xhtml+xml"
    }
}
