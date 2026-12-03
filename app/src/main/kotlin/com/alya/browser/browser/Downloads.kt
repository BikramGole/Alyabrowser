package com.alya.browser.browser

import android.content.Context
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.WebResponse
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder

enum class DownloadStatus {
    RUNNING,
    COMPLETE,
    FAILED,
}

data class DownloadEntry(
    val id: Long,
    val fileName: String,
    val url: String,
    val bytesReceived: Long = 0L,
    val totalBytes: Long = -1L,
    val status: DownloadStatus = DownloadStatus.RUNNING,
    val path: String? = null,
    val error: String? = null,
)

class Downloads(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var nextId = 1L

    var entries by mutableStateOf(listOf<DownloadEntry>())
        private set

    fun enqueue(response: WebResponse) {
        val url = response.uri
        if (!url.isHttpUrl()) return
        val fileName = fileNameFor(response)
        val entry = DownloadEntry(
            id = nextId++,
            fileName = fileName,
            url = url,
            totalBytes = header(response, "content-length")?.toLongOrNull() ?: -1L,
        )
        entries = entries + entry
        Thread(
            { download(entry, response) },
            "alya-download-${entry.id}",
        ).start()
    }

    fun clearFinished() {
        val remaining = entries.filter { it.status == DownloadStatus.RUNNING }
        if (remaining.size == entries.size) return
        entries = remaining
    }

    fun clearAll() {
        val removed = entries
        if (removed.isEmpty()) return
        entries = emptyList()
        Thread(
            {
                removed.mapNotNull { it.path }.distinct().forEach { path ->
                    runCatching { File(path).delete() }
                }
            },
            "alya-download-clear",
        ).start()
    }

    private fun download(entry: DownloadEntry, response: WebResponse) {
        val directory = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: appContext.filesDir
        if (!directory.exists() && !directory.mkdirs()) {
            fail(entry.id, "Could not create download folder")
            return
        }
        val target = uniqueFile(directory, entry.fileName)
        var received = 0L
        var lastUpdate = 0L

        try {
            val input = response.body ?: throw IllegalStateException("No download data")
            input.use { source ->
                FileOutputStream(target).use { sink ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        sink.write(buffer, 0, read)
                        received += read
                        val now = SystemClock.uptimeMillis()
                        if (now - lastUpdate >= 200L) {
                            lastUpdate = now
                            update(entry.id) { it.copy(bytesReceived = received) }
                        }
                    }
                    sink.flush()
                }
            }
            update(entry.id) {
                it.copy(
                    bytesReceived = received,
                    totalBytes = if (it.totalBytes > 0) it.totalBytes else received,
                    status = DownloadStatus.COMPLETE,
                    path = target.absolutePath,
                )
            }
        } catch (error: Throwable) {
            target.delete()
            fail(entry.id, error.message ?: "Download failed")
        }
    }

    private fun fail(id: Long, message: String) {
        update(id) {
            it.copy(
                status = DownloadStatus.FAILED,
                error = message,
            )
        }
    }

    private fun update(id: Long, transform: (DownloadEntry) -> DownloadEntry) {
        mainHandler.post {
            entries = entries.map { entry ->
                if (entry.id == id) transform(entry) else entry
            }
        }
    }

    private fun fileNameFor(response: WebResponse): String {
        val disposition = header(response, "content-disposition")
        if (!disposition.isNullOrBlank()) {
            val encoded = Regex(
                """filename\*=(?:UTF-8'')?["']?([^;"']+)""",
                RegexOption.IGNORE_CASE,
            ).find(disposition)?.groupValues?.getOrNull(1)
            val plain = Regex(
                """filename=["']?([^;"']+)""",
                RegexOption.IGNORE_CASE,
            ).find(disposition)?.groupValues?.getOrNull(1)
            val candidate = encoded ?: plain
            if (!candidate.isNullOrBlank()) {
                val decoded = runCatching {
                    URLDecoder.decode(candidate.trim(), Charsets.UTF_8.name())
                }.getOrDefault(candidate)
                return sanitizeFileName(decoded)
            }
        }
        val path = runCatching {
            java.net.URI(response.uri).path.substringAfterLast('/')
        }.getOrNull()
        return sanitizeFileName(path?.takeIf { it.isNotBlank() } ?: "download")
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("""[\\/:*?"<>|\u0000-\u001F]"""), "_")
            .trim()
            .trim('.')
            .take(140)
        return cleaned.ifBlank { "download" }
    }

    private fun uniqueFile(directory: File, fileName: String): File {
        val direct = File(directory, fileName)
        if (!direct.exists()) return direct
        val stem = fileName.substringBeforeLast('.', fileName)
        val extension = fileName.substringAfterLast('.', "")
        var index = 1
        while (true) {
            val suffix = if (extension.isBlank()) "" else ".$extension"
            val candidate = File(directory, "$stem ($index)$suffix")
            if (!candidate.exists()) return candidate
            index++
        }
    }

    private fun header(response: WebResponse, name: String): String? =
        response.headers.entries
            .firstOrNull { it.key.equals(name, ignoreCase = true) }
            ?.value

    private fun String.isHttpUrl(): Boolean =
        startsWith("http://", ignoreCase = true) || startsWith("https://", ignoreCase = true)
}
