package com.alya.browser.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.Autocomplete
import org.mozilla.geckoview.BasicSelectionActionDelegate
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
import org.mozilla.geckoview.StorageController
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
    val groupId: Long? = null,
    val webAppManifest: WebAppManifest? = null,
)

data class TabGroup(
    val id: Long,
    val name: String,
)

private data class TabEngine(
    val view: GeckoView,
    val session: GeckoSession,
)

data class PermissionPrompt(
    val id: Long,
    val host: String,
    val kinds: Set<PermissionKind>,
) {
    val title: String
        get() = kinds.joinToString(" and ") { it.label }
}

private data class PendingPermission(
    val prompt: PermissionPrompt,
    val requireAndroidPermission: Boolean,
    val onDecision: (Boolean) -> Unit,
)

private class PermissionAwareSelectionDelegate(
    activity: Activity,
    private val permissionManager: PermissionManager,
) : BasicSelectionActionDelegate(activity) {
    override fun onShowClipboardPermissionRequest(
        session: GeckoSession,
        permission: GeckoSession.SelectionActionDelegate.ClipboardPermission,
    ): GeckoResult<AllowOrDeny> {
        val host = PermissionManager.normalizePermissionHost(permission.uri)
            ?: return GeckoResult.deny()
        return if (
            permissionManager.decisionFor(host, PermissionKind.CLIPBOARD) == PermissionDecision.ALLOW
        ) {
            GeckoResult.allow()
        } else {
            GeckoResult.deny()
        }
    }
}

data class BlockedNavigation(
    val tabId: Long,
    val url: String,
    val host: String,
)

/** Owns independent GeckoView sessions and their navigation state for each tab. */
@androidx.annotation.OptIn(markerClass = [ExperimentalGeckoViewApi::class])
class BrowserSessionHost(
    context: Context,
    private val privacySettings: PrivacySettings,
    private val permissionManager: PermissionManager,
    private val passwordStore: PasswordStore,
    private val siteBlocklist: SiteBlocklist,
    private val desktopMode: DesktopMode,
    private val androidPermissionRequester: ((
        Array<String>,
        (Map<String, Boolean>) -> Unit,
    ) -> Unit)? = null,
    private val onPageVisited: ((url: String, title: String) -> Unit)? = null,
    private val onDownload: ((WebResponse) -> Unit)? = null,
) {
    private val activityContext = context as? Activity
    private val context = context.applicationContext
    private val runtime: GeckoRuntime = AlyaGeckoRuntime.get(this.context)
    private val engines = mutableMapOf<Long, TabEngine>()
    private val faviconLoader = FaviconLoader()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val recentTabIds = mutableListOf<Long>()
    private val lastCommittedPages = mutableMapOf<Long, BrowserTab>()
    private val rememberedDownloadUrls = LinkedHashSet<String>()
    private val downloadingTabIds = mutableSetOf<Long>()
    private var nextId = 1L
    private var nextGroupId = 1L
    private var nextPermissionId = 1L
    private var pendingPermission: PendingPermission? = null

    var tabs by mutableStateOf(listOf<BrowserTab>())
        private set
    var activeTabId by mutableStateOf(0L)
        private set
    var isAutoScrolling by mutableStateOf(false)
        private set
    var autoScrollSpeed by mutableStateOf(ScrollSpeed.MEDIUM)
        private set
    var permissionPrompt by mutableStateOf<PermissionPrompt?>(null)
        private set
    var splitTabId by mutableStateOf<Long?>(null)
        private set
    var contentFullScreen by mutableStateOf(false)
        private set
    var blockedNavigation by mutableStateOf<BlockedNavigation?>(null)
        private set
    var tabGroups by mutableStateOf(listOf<TabGroup>())
        private set
    var collapsedGroups by mutableStateOf(setOf<Long>())
        private set

    private var fullScreenSession: GeckoSession? = null

    val splitTab: BrowserTab?
        get() = splitTabId?.let { id -> tabs.firstOrNull { it.id == id } }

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
        applyPrivacySettings(privacySettings)
        installAutofillDelegate()
        openTab()
    }

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId }

    fun openTab(incognito: Boolean = false, groupId: Long? = null): Long {
        blockedNavigation = null
        if (contentFullScreen) exitContentFullScreen()
        stopAutoScroll()
        splitTabId = null
        val id = nextId++
        val group = groupId?.takeIf { candidate -> tabGroups.any { it.id == candidate } }
        tabs = tabs + BrowserTab(id, incognito = incognito, groupId = group)
        activeTabId = id
        markRecent(id)
        syncActiveState()
        return id
    }

    fun selectTab(id: Long) {
        val selected = tabs.firstOrNull { it.id == id } ?: return
        blockedNavigation = null
        if (contentFullScreen) exitContentFullScreen()
        if (activeTabId != id) stopAutoScroll()
        if (splitTabId == id) splitTabId = activeTabId
        if (selected.url.isBlank()) splitTabId = null
        activeTabId = id
        markRecent(id)
        syncActiveState()
    }

    fun selectNextTab() = cycleTab(1)

    fun selectPreviousTab() = cycleTab(-1)

    private fun cycleTab(step: Int) {
        val next = adjacentTabId(tabs.map { it.id }, activeTabId, step) ?: return
        if (next == activeTabId) return
        stopAutoScroll()
        if (splitTabId == next) splitTabId = activeTabId
        if (tabs.firstOrNull { it.id == next }?.url.isNullOrBlank()) splitTabId = null
        activeTabId = next
        markRecent(next)
        syncActiveState()
    }

    fun toggleSplitScreen() {
        if (splitTabId != null) {
            splitTabId = null
            syncActiveState()
            return
        }
        val current = activeTab ?: return
        if (current.url.isBlank()) return
        val candidate = (
            recentTabIds.filter { it != current.id } + tabs.map { it.id }
            )
            .distinct()
            .mapNotNull { id -> tabs.firstOrNull { it.id == id } }
            .firstOrNull { it.id != current.id && it.url.isNotBlank() }
            ?: return
        splitTabId = candidate.id
        syncActiveState()
    }

    fun closeTab(id: Long) {
        if (blockedNavigation?.tabId == id) blockedNavigation = null
        if (contentFullScreen && engines[id]?.session == fullScreenSession) {
            exitContentFullScreen()
        }
        if (id == activeTabId) stopAutoScroll()
        if (splitTabId == id) splitTabId = null
        if (tabs.size == 1) {
            val onlyId = tabs.first().id
            engines.remove(onlyId)?.let { engine ->
                detach(engine.view)
                engine.session.close()
            }
            tabs = listOf(BrowserTab(onlyId))
            activeTabId = onlyId
            splitTabId = null
            recentTabIds.clear()
            recentTabIds += onlyId
            lastCommittedPages.remove(onlyId)
            downloadingTabIds.remove(onlyId)
            pruneGroups()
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
        lastCommittedPages.remove(id)
        downloadingTabIds.remove(id)
        if (activeTabId == id) {
            splitTabId = null
            val next = chooseTabAfterClose(tabs.map { it.id }, recentTabIds, closingIndex)
                ?: return
            activeTabId = next
            markRecent(next)
        }
        pruneGroups()
        syncActiveState()
    }

    fun moveTab(draggedId: Long, targetId: Long) {
        val target = tabs.firstOrNull { it.id == targetId } ?: return
        val order = reorderTabIds(tabs.map { it.id }, draggedId, targetId) ?: return
        val byId = tabs.associateBy { it.id }
        tabs = order.mapNotNull { id ->
            val tab = byId[id] ?: return@mapNotNull null
            if (id == draggedId) tab.copy(groupId = target.groupId) else tab
        }
        pruneGroups()
    }

    fun createGroup(name: String, tabId: Long): Long? {
        if (tabs.none { it.id == tabId }) return null
        val id = nextGroupId++
        val label = name.trim().ifBlank { "Group ${tabGroups.size + 1}" }
        tabGroups = tabGroups + TabGroup(id, label)
        tabs = tabs.map { if (it.id == tabId) it.copy(groupId = id) else it }
        return id
    }

    fun renameGroup(groupId: Long, name: String) {
        val label = name.trim()
        if (label.isEmpty()) return
        tabGroups = tabGroups.map { if (it.id == groupId) it.copy(name = label) else it }
    }

    fun ungroup(groupId: Long) {
        if (tabGroups.none { it.id == groupId }) return
        tabs = tabs.map { if (it.groupId == groupId) it.copy(groupId = null) else it }
        tabGroups = tabGroups.filterNot { it.id == groupId }
        collapsedGroups = collapsedGroups - groupId
    }

    fun setTabGroup(tabId: Long, groupId: Long?) {
        if (groupId != null && tabGroups.none { it.id == groupId }) return
        tabs = tabs.map { if (it.id == tabId) it.copy(groupId = groupId) else it }
        pruneGroups()
    }

    fun toggleGroupCollapsed(groupId: Long) {
        if (tabGroups.none { it.id == groupId }) return
        collapsedGroups = if (groupId in collapsedGroups) {
            collapsedGroups - groupId
        } else {
            collapsedGroups + groupId
        }
    }

    fun exitContentFullScreen() {
        val session = fullScreenSession
        fullScreenSession = null
        contentFullScreen = false
        session?.exitFullScreen()
        requestContentFocus()
    }

    fun requestContentFocus(id: Long = activeTabId) {
        val engine = engines[id] ?: return
        engine.session.setFocused(id == activeTabId)
        engine.view.requestFocus()
    }

    fun dismissBlockedNavigation() {
        blockedNavigation = null
    }

    fun browserViewFor(id: Long): View {
        val view = engines[id]?.view ?: createEngine(id).view
        (view.parent as? ViewGroup)?.removeView(view)
        return view
    }

    fun navigate(id: Long, destination: String) {
        val uri = Uri.parse(destination)
        if (uri.scheme !in setOf("http", "https") || uri.host.isNullOrBlank()) return
        if (siteBlocklist.isBlocked(uri.toString())) {
            blockedNavigation = BlockedNavigation(id, uri.toString(), uri.host.orEmpty())
            return
        }
        blockedNavigation = null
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

    fun capturePage(id: Long, onResult: (Bitmap?) -> Unit) {
        val engine = engines[id]
        if (engine == null) {
            onResult(null)
            return
        }
        engine.view.capturePixels().accept(
            { bitmap -> onResult(bitmap) },
            { onResult(null) },
        )
    }

    fun applyPrivacySettings(settings: PrivacySettings) {
        runtime.settings
            .setAllowInsecureConnections(settings.httpsOnly.geckoValue)
            .setTrustedRecursiveResolverMode(settings.secureDns.geckoMode)
            .setTrustedRecursiveResolverUri(PrivacySettings.SECURE_DNS_URI)
            .setGlobalPrivacyControl(true)
        runtime.settings.contentBlocking
            .setCookieBehavior(settings.cookiePolicy.geckoValue)
            .setCookieBehaviorPrivateMode(settings.cookiePolicy.geckoValue)
        GeckoPreferenceController.setGeckoPref(
            "privacy.donottrackheader.enabled",
            settings.doNotTrack,
            GeckoPreferenceController.PREF_BRANCH_USER,
        )
        GeckoPreferenceController.setGeckoPref(
            "privacy.donottrackheader.value",
            1,
            GeckoPreferenceController.PREF_BRANCH_USER,
        )
    }

    fun applyDesktopMode() {
        val userAgentMode = DesktopMode.userAgentMode(desktopMode.enabled)
        val viewportMode = DesktopMode.viewportMode(desktopMode.enabled)
        engines.values.forEach { engine ->
            val settings = engine.session.settings
            settings.userAgentMode = userAgentMode
            settings.viewportMode = viewportMode
        }
        val active = tabs.firstOrNull { it.id == activeTabId }
        if (active != null && active.url.isNotBlank()) {
            engines[activeTabId]?.session?.reload()
        }
    }

    fun clearBrowsingData(
        options: ClearBrowsingDataOptions,
        onResult: (Result<Unit>) -> Unit,
    ) {
        if (options.cache) faviconLoader.clear()
        var flags = 0L
        if (options.cookies) {
            flags = flags or StorageController.ClearFlags.COOKIES or StorageController.ClearFlags.DOM_STORAGES
        }
        if (options.cache) {
            flags = flags or StorageController.ClearFlags.ALL_CACHES
        }
        if (flags == 0L) {
            onResult(Result.success(Unit))
            return
        }
        runtime.storageController.clearData(flags).accept(
            { onResult(Result.success(Unit)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Could not clear data"))) },
        )
    }

    fun clearSiteData(host: String, onResult: (Result<Unit>) -> Unit) {
        val normalized = PermissionManager.normalizePermissionHost(host) ?: run {
            onResult(Result.failure(IllegalArgumentException("Invalid site")))
            return
        }
        val flags = StorageController.ClearFlags.COOKIES or
            StorageController.ClearFlags.DOM_STORAGES or
            StorageController.ClearFlags.SITE_DATA
        runtime.storageController.clearDataFromHost(normalized, flags).accept(
            { onResult(Result.success(Unit)) },
            { error -> onResult(Result.failure(error ?: IllegalStateException("Could not clear site data"))) },
        )
    }

    fun resolvePermissionPrompt(allow: Boolean, remember: Boolean) {
        val pending = pendingPermission ?: return
        pendingPermission = null
        permissionPrompt = null

        if (!allow) {
            if (remember) rememberDecision(pending.prompt, PermissionDecision.BLOCK)
            pending.onDecision(false)
            return
        }

        if (pending.requireAndroidPermission) {
            requestAndroidPermissions(pending.prompt.kinds) { granted ->
                if (granted && remember) rememberDecision(pending.prompt, PermissionDecision.ALLOW)
                pending.onDecision(granted)
            }
        } else {
            if (remember) rememberDecision(pending.prompt, PermissionDecision.ALLOW)
            pending.onDecision(true)
        }
    }

    fun dismissPermissionPrompt() = resolvePermissionPrompt(allow = false, remember = false)

    private fun rememberDecision(prompt: PermissionPrompt, decision: PermissionDecision) {
        prompt.kinds.forEach { kind ->
            permissionManager.setSiteDecision(prompt.host, kind, decision)
        }
    }

    private fun installAutofillDelegate() {
        runtime.autocompleteStorageDelegate = object : Autocomplete.StorageDelegate {
            override fun onLoginFetch(origin: String): GeckoResult<Array<Autocomplete.LoginEntry>> {
                val entries = passwordStore.loginsFor(origin)
                    .map(::toLoginEntry)
                    .toTypedArray()
                return GeckoResult.fromValue(entries)
            }

            override fun onLoginFetch(): GeckoResult<Array<Autocomplete.LoginEntry>> =
                GeckoResult.fromValue(passwordStore.entries.map(::toLoginEntry).toTypedArray())

            override fun onLoginSave(login: Autocomplete.LoginEntry) {
                passwordStore.save(
                    origin = login.origin.orEmpty(),
                    username = login.username.orEmpty(),
                    password = login.password.orEmpty(),
                )
            }
        }
    }

    private fun toLoginEntry(entry: SavedLogin): Autocomplete.LoginEntry =
        Autocomplete.LoginEntry.Builder()
            .guid(entry.id)
            .origin(entry.origin)
            .formActionOrigin(entry.origin)
            .username(entry.username)
            .password(entry.password)
            .build()

    private fun authorize(
        uri: String?,
        kinds: Set<PermissionKind>,
        requireAndroidPermission: Boolean,
        onDecision: (Boolean) -> Unit,
    ) {
        if (kinds.isEmpty()) {
            onDecision(false)
            return
        }
        val host = PermissionManager.normalizePermissionHost(uri)
        if (host == null) {
            onDecision(false)
            return
        }
        val decisions = kinds.map { permissionManager.decisionFor(host, it) }
        if (decisions.any { it == PermissionDecision.BLOCK }) {
            onDecision(false)
            return
        }
        if (decisions.all { it == PermissionDecision.ALLOW }) {
            if (requireAndroidPermission) {
                requestAndroidPermissions(kinds, onDecision)
            } else {
                onDecision(true)
            }
            return
        }

        if (pendingPermission != null) {
            onDecision(false)
            return
        }
        val prompt = PermissionPrompt(nextPermissionId++, host, kinds)
        pendingPermission = PendingPermission(prompt, requireAndroidPermission, onDecision)
        permissionPrompt = prompt
    }

    private fun requestAndroidPermissions(
        kinds: Set<PermissionKind>,
        onResult: (Boolean) -> Unit,
    ) {
        val needed = kinds
            .flatMap { it.androidPermissions }
            .distinct()
            .filterNot {
                it == android.Manifest.permission.POST_NOTIFICATIONS && Build.VERSION.SDK_INT < 33
            }
            .filter { context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (needed.isEmpty()) {
            onResult(true)
            return
        }
        val requester = androidPermissionRequester
        if (requester == null) {
            onResult(false)
            return
        }
        requester(needed.toTypedArray()) { grants ->
            onResult(needed.all { grants[it] == true })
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
        faviconLoader.close()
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
            .userAgentMode(DesktopMode.userAgentMode(desktopMode.enabled))
            .viewportMode(DesktopMode.viewportMode(desktopMode.enabled))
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
        activityContext?.let { activity ->
            session.selectionActionDelegate = PermissionAwareSelectionDelegate(activity, permissionManager)
        }
        session.setActive(id == activeTabId || id == splitTabId)
        session.setFocused(id == activeTabId)
        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(attached: View) {
                if (id == activeTabId) {
                    attached.requestFocus()
                    session.setFocused(true)
                }
            }

            override fun onViewDetachedFromWindow(attached: View) = Unit
        })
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
            val target = url.orEmpty()
            if (target.isNotBlank() && target in rememberedDownloadUrls) return
            update(id) {
                it.copy(url = target)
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
            val parsed = runCatching { Uri.parse(request.uri) }.getOrNull()
            val scheme = parsed?.scheme
            if (scheme !in setOf("http", "https", "about")) return GeckoResult.deny()
            if (scheme != "about" && siteBlocklist.isBlocked(request.uri)) {
                blockedNavigation = BlockedNavigation(id, request.uri, parsed?.host.orEmpty())
                return GeckoResult.deny()
            }
            return GeckoResult.allow()
        }

        override fun onNewSession(
            session: GeckoSession,
            uri: String,
        ): GeckoResult<GeckoSession>? {
            val newId = openTab(incognito)
            if (siteBlocklist.isBlocked(uri)) {
                blockedNavigation = BlockedNavigation(newId, uri, hostFor(uri))
                return GeckoResult.fromValue(engineFor(newId).session)
            }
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
            if (url in rememberedDownloadUrls) return
            downloadingTabIds.remove(id)
            update(id) {
                it.copy(
                    url = url,
                    loading = true,
                    progress = 0,
                    lastError = null,
                    favicon = null,
                    webAppManifest = null,
                )
            }
        }

        override fun onPageStop(session: GeckoSession, success: Boolean) {
            val tab = tabs.firstOrNull { it.id == id }
            if (tab != null && tab.url in rememberedDownloadUrls) {
                update(id) {
                    it.copy(loading = false, progress = 100, lastError = null)
                }
                return
            }
            update(id) {
                it.copy(
                    loading = false,
                    progress = 100,
                    lastError = if (success) null else it.lastError ?: "Unable to load page",
                )
            }
            if (success && tab != null && tab.url.isNotBlank()) {
                lastCommittedPages[id] = tab.copy(loading = false, progress = 100, lastError = null)
                if (!tab.incognito) onPageVisited?.invoke(tab.url, tab.title)
                loadFavicon(id, tab.url)
            }
        }

        override fun onProgressChange(session: GeckoSession, progress: Int) {
            update(id) { it.copy(progress = progress, loading = progress < 100) }
        }
    }

    private fun contentDelegate(id: Long) = object : GeckoSession.ContentDelegate {
        override fun onTitleChange(session: GeckoSession, title: String?) {
            if (id in downloadingTabIds) return
            if (!title.isNullOrBlank()) {
                update(id) { it.copy(title = title) }
                lastCommittedPages[id]?.let { lastCommittedPages[id] = it.copy(title = title) }
            }
        }

        override fun onCrash(session: GeckoSession) {
            update(id) { it.copy(loading = false, lastError = "The page process crashed") }
        }

        override fun onKill(session: GeckoSession) {
            update(id) { it.copy(loading = false, lastError = "The page process was closed") }
        }

        override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
            val previous = lastCommittedPages[id]
            rememberDownload(response.uri)
            downloadingTabIds.add(id)
            update(id) { current ->
                val restored = if (previous != null && previous.url.isNotBlank()) {
                    current.copy(
                        title = previous.title,
                        url = previous.url,
                        favicon = previous.favicon,
                        webAppManifest = previous.webAppManifest,
                    )
                } else {
                    current.copy(title = "New tab", url = "", favicon = null, webAppManifest = null)
                }
                restored.copy(loading = false, progress = 100, lastError = null)
            }
            onDownload?.invoke(response)
        }

        override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
            fullScreenSession = if (fullScreen) session else null
            contentFullScreen = fullScreen
        }

        override fun onWebAppManifest(session: GeckoSession, manifest: org.json.JSONObject) {
            val pageUrl = tabs.firstOrNull { it.id == id }?.url
            update(id) {
                it.copy(webAppManifest = WebAppManifest.fromJson(manifest, pageUrl))
            }
        }
    }

    private fun permissionDelegate() = object : GeckoSession.PermissionDelegate {
        override fun onContentPermissionRequest(
            session: GeckoSession,
            permission: GeckoSession.PermissionDelegate.ContentPermission,
        ): GeckoResult<Int> {
            val kind = when (permission.permission) {
                GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION -> PermissionKind.LOCATION
                GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION -> PermissionKind.NOTIFICATIONS
                else -> null
            }
            if (kind == null) {
                val value = when (permission.permission) {
                    GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE ->
                        GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                    else -> GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                }
                return GeckoResult.fromValue(value)
            }

            val result = GeckoResult<Int>()
            authorize(
                uri = permission.uri,
                kinds = setOf(kind),
                requireAndroidPermission = true,
            ) { allowed ->
                result.complete(
                    if (allowed) {
                        GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
                    } else {
                        GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY
                    },
                )
            }
            return result
        }

        override fun onMediaPermissionRequest(
            session: GeckoSession,
            uri: String,
            videoSources: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
            audioSources: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
            callback: GeckoSession.PermissionDelegate.MediaCallback,
        ) {
            val videos = videoSources.orEmpty()
            val audios = audioSources.orEmpty()
            if (videos.any { it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_SCREEN }) {
                callback.reject()
                return
            }
            val kinds = buildSet {
                if (videos.any { it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_CAMERA }) {
                    add(PermissionKind.CAMERA)
                }
                if (audios.any {
                        it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_MICROPHONE ||
                            it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_AUDIOCAPTURE
                    }
                ) {
                    add(PermissionKind.MICROPHONE)
                }
            }
            if (kinds.isEmpty()) {
                callback.reject()
                return
            }
            authorize(uri, kinds, requireAndroidPermission = true) { allowed ->
                if (!allowed) {
                    callback.reject()
                    return@authorize
                }
                val video = videos.firstOrNull {
                    it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_CAMERA
                }
                val audio = audios.firstOrNull {
                    it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_MICROPHONE ||
                        it.source == GeckoSession.PermissionDelegate.MediaSource.SOURCE_AUDIOCAPTURE
                }
                if (video == null && audio == null) {
                    callback.reject()
                } else {
                    callback.grant(video, audio)
                }
            }
        }

        override fun onAndroidPermissionsRequest(
            session: GeckoSession,
            permissions: Array<out String>?,
            callback: GeckoSession.PermissionDelegate.Callback,
        ) {
            val kinds = permissions.orEmpty()
                .mapNotNull(PermissionKind::fromAndroidPermission)
                .toSet()
            if (kinds.isEmpty() || kinds.any { permissionManager.defaultFor(it) == PermissionDecision.BLOCK }) {
                callback.reject()
                return
            }
            requestAndroidPermissions(kinds) { granted ->
                if (granted) callback.grant() else callback.reject()
            }
        }
    }

    private fun engineFor(id: Long): TabEngine = engines[id] ?: createEngine(id)

    private fun activeTab(id: Long): BrowserTab? = tabs.firstOrNull { it.id == id }

    private fun Boolean?.orFalse(): Boolean = this == true

    private fun syncActiveState() {
        engines.forEach { (id, engine) ->
            engine.session.setActive(id == activeTabId || id == splitTabId)
            engine.session.setFocused(id == activeTabId)
            if (id == activeTabId) engine.view.requestFocus()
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

    private fun rememberDownload(url: String) {
        if (url.isBlank()) return
        rememberedDownloadUrls.add(url)
        while (rememberedDownloadUrls.size > MAX_REMEMBERED_DOWNLOADS) {
            rememberedDownloadUrls.remove(rememberedDownloadUrls.first())
        }
    }

    private fun loadFavicon(id: Long, pageUrl: String) {
        faviconLoader.load(pageUrl) { bitmap ->
            if (bitmap == null) return@load
            val current = tabs.firstOrNull { it.id == id } ?: return@load
            if (!FaviconPolicy.sameOrigin(current.url, pageUrl)) return@load
            update(id) { it.copy(favicon = bitmap) }
            lastCommittedPages[id]?.let { committed ->
                if (committed.url == pageUrl) lastCommittedPages[id] = committed.copy(favicon = bitmap)
            }
        }
    }

    private fun update(id: Long, transform: (BrowserTab) -> BrowserTab) {
        tabs = tabs.map { tab -> if (tab.id == id) transform(tab) else tab }
    }

    private fun pruneGroups() {
        val used = tabs.mapNotNull { it.groupId }.toSet()
        if (tabGroups.any { it.id !in used }) tabGroups = tabGroups.filter { it.id in used }
        if (collapsedGroups.any { it !in used }) collapsedGroups = collapsedGroups.intersect(used)
    }

    private fun hostFor(url: String?): String = runCatching { Uri.parse(url).host }
        .getOrNull()
        ?.takeIf(String::isNotBlank)
        ?: "New tab"

    private companion object {
        const val AUTO_SCROLL_INTERVAL_MS = 32L
        const val MAX_REMEMBERED_DOWNLOADS = 64
    }
}

/** Creates the single GeckoRuntime for the process and configures WebExtension support. */
@androidx.annotation.OptIn(markerClass = [ExperimentalGeckoViewApi::class])
object AlyaGeckoRuntime {
    @Volatile
    private var runtime: GeckoRuntime? = null
    @Volatile
    private var userApprovedInstall = false
    @Volatile
    private var notificationCenter: WebNotificationCenter? = null

    fun approveNextInstall() {
        userApprovedInstall = true
    }

    fun handleWebNotificationClick(key: String?, action: String?) {
        notificationCenter?.handleClick(key, action)
    }

    fun clearWebNotifications() {
        notificationCenter?.clearActive()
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
            .globalPrivacyControlEnabled(true)
            .loginAutofillEnabled(true)
            .fissionEnabled(true)
            .contentBlocking(contentBlocking)
            .build()
        val created = GeckoRuntime.create(context, settings)
        val notifications = WebNotificationCenter(context)
        notificationCenter = notifications
        created.webNotificationDelegate = notifications
        created.settings.setWebContentIsolationStrategy(
            GeckoRuntimeSettings.STRATEGY_ISOLATE_HIGH_VALUE,
        )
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
