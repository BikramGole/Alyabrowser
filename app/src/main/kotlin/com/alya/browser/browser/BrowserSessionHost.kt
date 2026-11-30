package com.alya.browser.browser

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class BrowserTab(
    val id: Long,
    val title: String = "New tab",
    val url: String = "",
    val loading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
)

/** Owns independent WebView instances and their navigation state for each tab. */
class BrowserSessionHost(context: Context) {
    private val context = context
    private val webViews = mutableMapOf<Long, WebView>()
    private var nextId = 1L

    var tabs by mutableStateOf(listOf<BrowserTab>())
        private set
    var activeTabId by mutableStateOf(0L)
        private set

    init {
        openTab()
    }

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId }

    fun openTab(): Long {
        val id = nextId++
        tabs = tabs + BrowserTab(id)
        activeTabId = id
        createWebView(id)
        navigate(id, "https://www.google.com")
        return id
    }

    fun selectTab(id: Long) {
        if (tabs.any { it.id == id }) activeTabId = id
    }

    fun closeTab(id: Long) {
        if (tabs.size == 1) {
            val onlyId = tabs.first().id
            webViews.remove(onlyId)?.destroy()
            tabs = listOf(BrowserTab(onlyId))
            activeTabId = onlyId
            createWebView(onlyId)
            navigate(onlyId, "https://www.google.com")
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
        if (activeTabId == id) activeTabId = tabs[closingIndex.coerceAtMost(tabs.lastIndex)].id
    }

    fun webViewFor(id: Long): WebView = webViews[id] ?: createWebView(id)

    fun detachWebView(id: Long) {
        (webViews[id]?.parent as? ViewGroup)?.removeView(webViews[id])
    }

    fun navigate(id: Long, destination: String) {
        val uri = Uri.parse(destination)
        if (uri.scheme !in setOf("http", "https") || uri.host.isNullOrBlank()) return
        webViewFor(id).loadUrl(uri.toString())
    }

    fun goBack(id: Long) {
        webViews[id]?.takeIf(WebView::canGoBack)?.goBack()
    }

    fun goForward(id: Long) {
        webViews[id]?.takeIf(WebView::canGoForward)?.goForward()
    }

    fun reload(id: Long) {
        webViews[id]?.reload()
    }

    fun stopLoading(id: Long) {
        webViews[id]?.stopLoading()
        update(id) { it.copy(loading = false) }
    }

    fun destroy() {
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
                    update(id) { it.copy(url = url.orEmpty(), loading = true, progress = 0) }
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
                }

                override fun onReceivedSslError(
                    view: WebView,
                    handler: SslErrorHandler,
                    error: android.net.http.SslError,
                ) {
                    handler.cancel()
                    update(id) { it.copy(loading = false) }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onReceivedTitle(view: WebView, title: String?) {
                    if (!title.isNullOrBlank()) update(id) { it.copy(title = title) }
                }

                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    update(id) { it.copy(progress = newProgress, loading = newProgress < 100) }
                }
            }
        }.also { webViews[id] = it }
    }

    private fun update(id: Long, transform: (BrowserTab) -> BrowserTab) {
        tabs = tabs.map { tab -> if (tab.id == id) transform(tab) else tab }
    }

    private fun hostFor(url: String?): String = runCatching { Uri.parse(url).host }
        .getOrNull()
        ?.takeIf(String::isNotBlank)
        ?: "New tab"
}
