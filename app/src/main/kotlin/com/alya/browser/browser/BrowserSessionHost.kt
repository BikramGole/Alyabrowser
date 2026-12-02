package com.alya.browser.browser

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONTokener

data class BrowserTab(
    val id: Long,
    val title: String = "New tab",
    val url: String = "",
    val loading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val lastError: String? = null,
    val favicon: Bitmap? = null,
    val incognito: Boolean = false,
)

/** Owns independent WebView instances and their navigation state for each tab. */
class BrowserSessionHost(
    context: Context,
    private val onPageVisited: ((url: String, title: String) -> Unit)? = null,
) {
    private val context = context
    private val webViews = mutableMapOf<Long, WebView>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val recentTabIds = mutableListOf<Long>()
    private var nextId = 1L

    var tabs by mutableStateOf(listOf<BrowserTab>())
        private set
    var activeTabId by mutableStateOf(0L)
        private set
    var isAutoScrolling by mutableStateOf(false)
        private set
    var autoScrollSpeed by mutableStateOf(ScrollSpeed.MEDIUM)
        private set

    private val autoScrollTick = object : Runnable {
        override fun run() {
            if (!isAutoScrolling) return
            val view = webViews[activeTabId]
            if (view == null || !view.canScrollVertically(1)) {
                isAutoScrolling = false
                return
            }
            view.scrollBy(0, autoScrollSpeed.pixelsPerTick)
            mainHandler.postDelayed(this, AUTO_SCROLL_INTERVAL_MS)
        }
    }

    init {
        openTab()
    }

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId }

    fun openTab(incognito: Boolean = false): Long {
        stopAutoScroll()
        val id = nextId++
        tabs = tabs + BrowserTab(id, incognito = incognito)
        activeTabId = id
        markRecent(id)
        return id
    }

    fun selectTab(id: Long) {
        if (tabs.any { it.id == id }) {
            if (activeTabId != id) stopAutoScroll()
            activeTabId = id
            markRecent(id)
        }
    }

    fun selectNextTab() = cycleTab(1)

    fun selectPreviousTab() = cycleTab(-1)

    private fun cycleTab(step: Int) {
        val next = adjacentTabId(tabs.map { it.id }, activeTabId, step) ?: return
        if (next == activeTabId) return
        stopAutoScroll()
        activeTabId = next
        markRecent(next)
    }

    fun closeTab(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        if (tabs.size == 1) {
            val onlyId = tabs.first().id
            webViews.remove(onlyId)?.destroy()
            tabs = listOf(BrowserTab(onlyId))
            activeTabId = onlyId
            recentTabIds.clear()
            recentTabIds += onlyId
            return
        }

        val closingIndex = tabs.indexOfFirst { it.id == id }
        if (closingIndex < 0) return
        webViews.remove(id)?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
            view.stopLoading()
            view.destroy()
        }
        tabs = tabs.filterNot { it.id == id }
        recentTabIds.remove(id)
        if (activeTabId == id) {
            val next = chooseTabAfterClose(tabs.map { it.id }, recentTabIds, closingIndex)
                ?: return
            activeTabId = next
            markRecent(next)
        }
    }

    fun webViewFor(id: Long): WebView = webViews[id] ?: createWebView(id)

    fun detachWebView(id: Long) {
        (webViews[id]?.parent as? ViewGroup)?.removeView(webViews[id])
    }

    fun navigate(id: Long, destination: String) {
        val uri = Uri.parse(destination)
        if (uri.scheme !in setOf("http", "https") || uri.host.isNullOrBlank()) return
        if (id == activeTabId) stopAutoScroll()
        update(id) {
            it.copy(
                url = uri.toString(),
                title = hostFor(uri.toString()),
                loading = true,
                progress = 0,
                lastError = null,
            )
        }
        webViewFor(id).loadUrl(uri.toString())
    }

    fun goBack(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val view = webViews[id]?.takeIf(WebView::canGoBack) ?: return
        update(id) { it.copy(loading = true, progress = 0) }
        view.goBack()
    }

    fun goForward(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val view = webViews[id]?.takeIf(WebView::canGoForward) ?: return
        update(id) { it.copy(loading = true, progress = 0) }
        view.goForward()
    }

    fun reload(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val view = webViews[id] ?: return
        update(id) { it.copy(lastError = null, loading = true, progress = 0) }
        view.reload()
    }

    fun stopLoading(id: Long) {
        webViews[id]?.stopLoading()
        update(id) { it.copy(loading = false) }
    }

    fun scroll(id: Long, direction: ScrollDirection, speed: ScrollSpeed = ScrollSpeed.MEDIUM) {
        val view = webViews[id] ?: return
        val viewport = (view.height.takeIf { it > 0 } ?: 800)
        val stepFactor = when (speed) {
            ScrollSpeed.SLOW -> 0.4f
            ScrollSpeed.MEDIUM -> 0.75f
            ScrollSpeed.FAST -> 1.15f
        }
        val delta = (viewport * stepFactor).toInt().coerceAtLeast(180)
        when (direction) {
            ScrollDirection.DOWN -> {
                stopAutoScroll()
                view.evaluateJavascript("window.scrollBy({top:$delta,behavior:'smooth'});", null)
            }
            ScrollDirection.UP -> {
                stopAutoScroll()
                view.evaluateJavascript("window.scrollBy({top:-$delta,behavior:'smooth'});", null)
            }
            ScrollDirection.TOP -> {
                stopAutoScroll()
                view.evaluateJavascript("window.scrollTo({top:0,behavior:'smooth'});", null)
            }
            ScrollDirection.BOTTOM -> {
                stopAutoScroll()
                view.evaluateJavascript(
                    "window.scrollTo({top:document.body?document.body.scrollHeight:0,behavior:'smooth'});",
                    null,
                )
            }
        }
    }

    fun startAutoScroll(speed: ScrollSpeed = autoScrollSpeed) {
        autoScrollSpeed = speed
        val view = webViews[activeTabId] ?: return
        if (!view.canScrollVertically(1)) {
            isAutoScrolling = false
            return
        }
        mainHandler.removeCallbacks(autoScrollTick)
        isAutoScrolling = true
        mainHandler.post(autoScrollTick)
    }

    fun stopAutoScroll() {
        isAutoScrolling = false
        mainHandler.removeCallbacks(autoScrollTick)
    }

    fun toggleAutoScroll() {
        if (isAutoScrolling) stopAutoScroll() else startAutoScroll(autoScrollSpeed)
    }

    fun extractVisiblePageText(id: Long, maxChars: Int = 8000, onResult: (String?) -> Unit) {
        val view = webViews[id]
        if (view == null) {
            onResult(null)
            return
        }
        val bounded = maxChars.coerceIn(500, 12000)
        val script = "(function(){var t=(document.body&&document.body.innerText)||'';return t.slice(0,$bounded);})();"
        view.evaluateJavascript(script) { raw ->
            val text = runCatching {
                if (raw.isNullOrBlank() || raw == "null") null
                else JSONTokener(raw).nextValue() as? String
            }.getOrNull()?.trim()?.takeIf(String::isNotEmpty)
            onResult(text)
        }
    }

    fun destroy() {
        stopAutoScroll()
        webViews.values.toList().forEach { view ->
            (view.parent as? ViewGroup)?.removeView(view)
            view.stopLoading()
            view.destroy()
        }
        webViews.clear()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(id: Long): WebView {
        return WebView(context).apply {
            setBackgroundColor(android.graphics.Color.WHITE)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                safeBrowsingEnabled = true
                setGeolocationEnabled(false)
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest,
                ): Boolean = request.url.scheme !in setOf("http", "https")

                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                    update(id) {
                        it.copy(
                            url = url.orEmpty(),
                            loading = true,
                            progress = 0,
                            lastError = null,
                            favicon = null,
                        )
                    }
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    update(id) {
                        it.copy(
                            url = url.orEmpty(),
                            title = view.title?.takeIf(String::isNotBlank) ?: hostFor(url),
                            loading = false,
                            progress = 100,
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward(),
                        )
                    }
                    val tab = tabs.firstOrNull { it.id == id } ?: return
                    if (!tab.incognito && tab.lastError == null && tab.url.isNotBlank()) {
                        onPageVisited?.invoke(tab.url, tab.title)
                    }
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError,
                ) {
                    if (!request.isForMainFrame) return
                    val message = error.description?.toString()?.takeIf(String::isNotBlank)
                        ?: "Unable to load page"
                    update(id) { it.copy(loading = false, lastError = message) }
                }

                override fun onReceivedSslError(
                    view: WebView,
                    handler: SslErrorHandler,
                    error: android.net.http.SslError,
                ) {
                    handler.cancel()
                    update(id) {
                        it.copy(
                            loading = false,
                            lastError = "Connection blocked: invalid SSL certificate",
                        )
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onReceivedTitle(view: WebView, title: String?) {
                    if (!title.isNullOrBlank()) update(id) { it.copy(title = title) }
                }

                override fun onReceivedIcon(view: WebView, icon: Bitmap?) {
                    if (icon != null) update(id) { it.copy(favicon = icon) }
                }

                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    update(id) { it.copy(progress = newProgress, loading = newProgress < 100) }
                }
            }
        }.also { webViews[id] = it }
    }

    private fun markRecent(id: Long) {
        recentTabIds.remove(id)
        recentTabIds.add(0, id)
        while (recentTabIds.size > tabs.size) recentTabIds.removeAt(recentTabIds.lastIndex)
    }

    private fun update(id: Long, transform: (BrowserTab) -> BrowserTab) {
        tabs = tabs.map { tab -> if (tab.id == id) transform(tab) else tab }
    }

    private fun hostFor(url: String?): String = runCatching { Uri.parse(url).host }
        .getOrNull()
        ?.takeIf(String::isNotBlank)
        ?: "New tab"

    private companion object {
        const val AUTO_SCROLL_INTERVAL_MS = 32L
    }
}
