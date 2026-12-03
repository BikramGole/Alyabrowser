package com.alya.browser.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.ExperimentalGeckoViewApi
import org.mozilla.geckoview.GeckoPreferenceController
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.PageExtractionController
import org.mozilla.geckoview.PanZoomController
import org.mozilla.geckoview.ScreenLength
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController
import org.mozilla.geckoview.WebRequestError
import org.mozilla.geckoview.WebResponse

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

private data class TabEngine(
    val view: GeckoView,
    val session: GeckoSession,
)

/** Owns independent GeckoView sessions and their navigation state for each tab. */
@androidx.annotation.OptIn(markerClass = [ExperimentalGeckoViewApi::class])
class BrowserSessionHost(
    context: Context,
    private val onPageVisited: ((url: String, title: String) -> Unit)? = null,
    private val onDownload: ((WebResponse) -> Unit)? = null,
) {
    private val context = context.applicationContext
    private val runtime: GeckoRuntime = AlyaGeckoRuntime.get(this.context)
    private val engines = mutableMapOf<Long, TabEngine>()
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
            val engine = engines[activeTabId]
            if (engine == null) {
                isAutoScrolling = false
                return
            }
            engine.view.panZoomController.scrollBy(
                ScreenLength.zero(),
                ScreenLength.fromPixels(autoScrollSpeed.pixelsPerTick.toDouble()),
                PanZoomController.SCROLL_BEHAVIOR_AUTO,
            )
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
        syncActiveState()
        return id
    }

    fun selectTab(id: Long) {
        if (tabs.any { it.id == id }) {
            if (activeTabId != id) stopAutoScroll()
            activeTabId = id
            markRecent(id)
            syncActiveState()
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
        syncActiveState()
    }

    fun closeTab(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        if (tabs.size == 1) {
            val onlyId = tabs.first().id
            engines.remove(onlyId)?.let { engine ->
                detach(engine.view)
                engine.session.close()
            }
            tabs = listOf(BrowserTab(onlyId))
            activeTabId = onlyId
            recentTabIds.clear()
            recentTabIds += onlyId
            syncActiveState()
            return
        }

        val closingIndex = tabs.indexOfFirst { it.id == id }
        if (closingIndex < 0) return
        engines.remove(id)?.let { engine ->
            detach(engine.view)
            engine.session.close()
        }
        tabs = tabs.filterNot { it.id == id }
        recentTabIds.remove(id)
        if (activeTabId == id) {
            val next = chooseTabAfterClose(tabs.map { it.id }, recentTabIds, closingIndex)
                ?: return
            activeTabId = next
            markRecent(next)
        }
        syncActiveState()
    }

    fun browserViewFor(id: Long): View = engines[id]?.view ?: createEngine(id).view

    fun detachView(id: Long) {
        engines[id]?.view?.let(::detach)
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
        engineFor(id).session.loadUri(uri.toString())
    }

    fun goBack(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val engine = engines[id] ?: return
        if (!activeTab(id)?.canGoBack.orFalse()) return
        update(id) { it.copy(loading = true, progress = 0) }
        engine.session.goBack()
    }

    fun goForward(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val engine = engines[id] ?: return
        if (!activeTab(id)?.canGoForward.orFalse()) return
        update(id) { it.copy(loading = true, progress = 0) }
        engine.session.goForward()
    }

    fun reload(id: Long) {
        if (id == activeTabId) stopAutoScroll()
        val engine = engines[id] ?: return
        update(id) { it.copy(lastError = null, loading = true, progress = 0) }
        engine.session.reload()
    }

    fun stopLoading(id: Long) {
        engines[id]?.session?.stop()
        update(id) { it.copy(loading = false) }
    }

    fun scroll(id: Long, direction: ScrollDirection, speed: ScrollSpeed = ScrollSpeed.MEDIUM) {
        val engine = engines[id] ?: return
        val viewport = (engine.view.height.takeIf { it > 0 } ?: 800)
        val stepFactor = when (speed) {
            ScrollSpeed.SLOW -> 0.4f
            ScrollSpeed.MEDIUM -> 0.75f
            ScrollSpeed.FAST -> 1.15f
        }
        val delta = (viewport * stepFactor).toInt().coerceAtLeast(180)
        stopAutoScroll()
        val controller = engine.view.panZoomController
        when (direction) {
            ScrollDirection.DOWN -> controller.scrollBy(
                ScreenLength.zero(),
                ScreenLength.fromPixels(delta.toDouble()),
                PanZoomController.SCROLL_BEHAVIOR_SMOOTH,
            )
            ScrollDirection.UP -> controller.scrollBy(
                ScreenLength.zero(),
                ScreenLength.fromPixels(-delta.toDouble()),
                PanZoomController.SCROLL_BEHAVIOR_SMOOTH,
            )
            ScrollDirection.TOP -> controller.scrollTo(
                ScreenLength.zero(),
                ScreenLength.top(),
                PanZoomController.SCROLL_BEHAVIOR_SMOOTH,
            )
            ScrollDirection.BOTTOM -> controller.scrollTo(
                ScreenLength.zero(),
                ScreenLength.bottom(),
                PanZoomController.SCROLL_BEHAVIOR_SMOOTH,
            )
        }
    }

    fun startAutoScroll(speed: ScrollSpeed = autoScrollSpeed) {
        autoScrollSpeed = speed
        if (engines[activeTabId] == null) {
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
        val engine = engines[id]
        if (engine == null) {
            onResult(null)
            return
        }
        val bounded = maxChars.coerceIn(500, 12000)
        engine.session.sessionPageExtractor
            .getPageContent(PageExtractionController.ContentParams(true))
            .accept { content ->
                val text = content?.trim()?.takeIf(String::isNotEmpty)?.take(bounded)
                onResult(text)
            }
    }

    fun installExtension(uri: String, onResult: (Result<WebExtension?>) -> Unit) {
        AlyaGeckoRuntime.approveNextInstall()
        runtime.webExtensionController
            .install(uri, WebExtensionController.INSTALLATION_METHOD_FROM_FILE)
            .accept(
                { extension -> onResult(Result.success(extension)) },
                { error -> onResult(Result.failure(error ?: IllegalStateException("Install failed"))) },
            )
    }

    fun installBuiltInExtension(uri: String, onResult: (Result<WebExtension?>) -> Unit) {
        AlyaGeckoRuntime.approveNextInstall()
        runtime.webExtensionController.installBuiltIn(uri).accept(
            { extension -> onResult(Result.success(extension)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Install failed"))) },
        )
    }

    fun listExtensions(onResult: (Result<List<WebExtension>?>) -> Unit) {
        runtime.webExtensionController.list().accept(
            { extensions -> onResult(Result.success(extensions)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Could not list extensions"))) },
        )
    }

    fun setExtensionEnabled(
        extension: WebExtension,
        enabled: Boolean,
        onResult: (Result<WebExtension?>) -> Unit,
    ) {
        val controller = runtime.webExtensionController
        val source = if (extension.isBuiltIn) {
            WebExtensionController.EnableSource.APP
        } else {
            WebExtensionController.EnableSource.USER
        }
        val result = if (enabled) {
            controller.enable(extension, source)
        } else {
            controller.disable(extension, source)
        }
        result.accept(
            { updated -> onResult(Result.success(updated)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Could not update extension"))) },
        )
    }

    fun uninstallExtension(extension: WebExtension, onResult: (Result<Unit>) -> Unit) {
        runtime.webExtensionController.uninstall(extension).accept(
            { onResult(Result.success(Unit)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Could not uninstall extension"))) },
        )
    }

    fun destroy() {
        stopAutoScroll()
        engines.values.toList().forEach { engine ->
            detach(engine.view)
            engine.session.close()
        }
        engines.clear()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createEngine(id: Long): TabEngine {
        val tab = tabs.firstOrNull { it.id == id } ?: BrowserTab(id)
        val settings = GeckoSessionSettings.Builder()
            .usePrivateMode(tab.incognito)
            .useTrackingProtection(true)
            .suspendMediaWhenInactive(true)
            .allowJavascript(true)
            .build()
        val session = GeckoSession(settings)
        session.open(runtime)
        val view = GeckoView(context).apply {
            setBackgroundColor(android.graphics.Color.WHITE)
            setSession(session)
        }
        val engine = TabEngine(view, session)
        engines[id] = engine
        session.navigationDelegate = navigationDelegate(id, tab.incognito)
        session.progressDelegate = progressDelegate(id)
        session.contentDelegate = contentDelegate(id)
        session.permissionDelegate = permissionDelegate()
        session.setActive(id == activeTabId)
        return engine
    }

    private fun navigationDelegate(id: Long, incognito: Boolean) = object : GeckoSession.NavigationDelegate {
        override fun onLocationChange(
            session: GeckoSession,
            url: String?,
            perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
            isTopLevel: Boolean,
        ) {
            if (!isTopLevel) return
            update(id) {
                it.copy(url = url.orEmpty())
            }
        }

        override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
            update(id) { it.copy(canGoBack = canGoBack) }
        }

        override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
            update(id) { it.copy(canGoForward = canGoForward) }
        }

        override fun onLoadRequest(
            session: GeckoSession,
            request: GeckoSession.NavigationDelegate.LoadRequest,
        ): GeckoResult<AllowOrDeny> {
            val scheme = runCatching { Uri.parse(request.uri).scheme }.getOrNull()
            return if (scheme in setOf("http", "https", "about")) {
                GeckoResult.allow()
            } else {
                GeckoResult.deny()
            }
        }

        override fun onNewSession(
            session: GeckoSession,
            uri: String,
        ): GeckoResult<GeckoSession>? {
            val newId = openTab(incognito)
            update(newId) { it.copy(url = uri, title = hostFor(uri), loading = true) }
            val newSession = engineFor(newId).session
            newSession.loadUri(uri)
            return GeckoResult.fromValue(newSession)
        }

        override fun onLoadError(
            session: GeckoSession,
            uri: String?,
            error: WebRequestError,
        ): GeckoResult<String>? {
            val message = error.message?.takeIf(String::isNotBlank)
                ?: "Unable to load page"
            update(id) { it.copy(loading = false, lastError = message) }
            return null
        }
    }

    private fun progressDelegate(id: Long) = object : GeckoSession.ProgressDelegate {
        override fun onPageStart(session: GeckoSession, url: String) {
            update(id) {
                it.copy(
                    url = url,
                    loading = true,
                    progress = 0,
                    lastError = null,
                    favicon = null,
                )
            }
        }

        override fun onPageStop(session: GeckoSession, success: Boolean) {
            val tab = tabs.firstOrNull { it.id == id }
            update(id) {
                it.copy(
                    loading = false,
                    progress = 100,
                    lastError = if (success) null else it.lastError ?: "Unable to load page",
                )
            }
            if (success && tab != null && !tab.incognito && tab.url.isNotBlank()) {
                onPageVisited?.invoke(tab.url, tab.title)
            }
        }

        override fun onProgressChange(session: GeckoSession, progress: Int) {
            update(id) { it.copy(progress = progress, loading = progress < 100) }
        }
    }

    private fun contentDelegate(id: Long) = object : GeckoSession.ContentDelegate {
        override fun onTitleChange(session: GeckoSession, title: String?) {
            if (!title.isNullOrBlank()) update(id) { it.copy(title = title) }
        }

        override fun onCrash(session: GeckoSession) {
            update(id) { it.copy(loading = false, lastError = "The page process crashed") }
        }

        override fun onKill(session: GeckoSession) {
            update(id) { it.copy(loading = false, lastError = "The page process was closed") }
        }

        override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
            onDownload?.invoke(response)
        }
    }

    private fun permissionDelegate() = object : GeckoSession.PermissionDelegate {
        override fun onContentPermissionRequest(
            session: GeckoSession,
            permission: GeckoSession.PermissionDelegate.ContentPermission,
        ): GeckoResult<Int> {
            val result = when (permission.permission) {
                GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE ->
                    GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                else -> GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
            }
            return GeckoResult.fromValue(result)
        }
    }

    private fun engineFor(id: Long): TabEngine = engines[id] ?: createEngine(id)

    private fun activeTab(id: Long): BrowserTab? = tabs.firstOrNull { it.id == id }

    private fun Boolean?.orFalse(): Boolean = this == true

    private fun syncActiveState() {
        engines.forEach { (id, engine) ->
            engine.session.setActive(id == activeTabId)
        }
    }

    private fun detach(view: View) {
        (view.parent as? ViewGroup)?.removeView(view)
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

/** Creates the single GeckoRuntime for the process and configures WebExtension support. */
@androidx.annotation.OptIn(markerClass = [ExperimentalGeckoViewApi::class])
object AlyaGeckoRuntime {
    @Volatile
    private var runtime: GeckoRuntime? = null
    @Volatile
    private var userApprovedInstall = false

    fun approveNextInstall() {
        userApprovedInstall = true
    }

    fun setPreferredColorScheme(isLight: Boolean) {
        runtime?.settings?.setPreferredColorScheme(
            if (isLight) {
                GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
            } else {
                GeckoRuntimeSettings.COLOR_SCHEME_DARK
            },
        )
    }

    fun get(context: Context): GeckoRuntime {
        runtime?.let { return it }
        return synchronized(this) {
            runtime ?: create(context.applicationContext).also { runtime = it }
        }
    }

    private fun create(context: Context): GeckoRuntime {
        val contentBlocking = ContentBlocking.Settings.Builder()
            .enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.STRICT)
            .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS)
            .build()
        val settings = org.mozilla.geckoview.GeckoRuntimeSettings.Builder()
            .javaScriptEnabled(true)
            .webFontsEnabled(true)
            .extensionsProcessEnabled(true)
            .extensionsWebAPIEnabled(true)
            .contentBlocking(contentBlocking)
            .build()
        val created = GeckoRuntime.create(context, settings)
        if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            GeckoPreferenceController.setGeckoPref(
                "xpinstall.signatures.required",
                false,
                GeckoPreferenceController.PREF_BRANCH_USER,
            )
        }
        created.webExtensionController.setPromptDelegate(object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>,
            ): GeckoResult<WebExtension.PermissionPromptResponse> {
                val approved = userApprovedInstall
                userApprovedInstall = false
                return GeckoResult.fromValue(
                    WebExtension.PermissionPromptResponse(
                        approved,
                        false,
                        false,
                    ),
                )
            }

            override fun onUpdatePrompt(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>,
            ): GeckoResult<AllowOrDeny> = if (
                permissions.isEmpty() && origins.isEmpty() && dataCollectionPermissions.isEmpty()
            ) {
                GeckoResult.allow()
            } else {
                GeckoResult.deny()
            }

            override fun onOptionalPrompt(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>,
                dataCollectionPermissions: Array<out String>,
            ): GeckoResult<AllowOrDeny> = GeckoResult.deny()
        })
        return created
    }
}
