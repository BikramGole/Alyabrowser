package com.alya.browser

import android.Manifest
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.alya.browser.ai.AiConfig
import com.alya.browser.ai.AiOrchestrator
import com.alya.browser.ai.AiOutcome
import com.alya.browser.ai.OpenRouterClient
import com.alya.browser.browser.BrowserAction
import com.alya.browser.browser.BrowserActionParser
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.browser.BrowsingHistory
import com.alya.browser.browser.Bookmarks
import com.alya.browser.browser.DesktopMode
import com.alya.browser.browser.Downloads
import com.alya.browser.browser.HomeLinks
import com.alya.browser.browser.PasswordStore
import com.alya.browser.browser.PermissionManager
import com.alya.browser.browser.PrivacySettings
import com.alya.browser.browser.ReadingList
import com.alya.browser.browser.SidebarSettings
import com.alya.browser.browser.SiteBlocklist
import com.alya.browser.browser.AlyaGeckoRuntime
import com.alya.browser.browser.SearchEngine
import com.alya.browser.browser.SearchEngineSettings
import com.alya.browser.browser.WebAppStore
import com.alya.browser.browser.WebCaptures
import com.alya.browser.browser.WebNotificationCenter
import com.alya.browser.browser.normalizeWebAppUrl
import com.alya.browser.ui.AssistantEntry
import com.alya.browser.ui.BrowserScreen
import com.alya.browser.ui.TabLayout
import com.alya.browser.ui.theme.AlyaPaletteId
import com.alya.browser.ui.theme.AlyaTheme
import com.alya.browser.voice.SpeechSpeed
import com.alya.browser.voice.VoiceController
import kotlinx.coroutines.launch

private data class PendingLaunch(
    val token: Long,
    val url: String?,
    val notificationKey: String? = null,
    val notificationAction: String? = null,
)

class MainActivity : ComponentActivity() {
    private var pendingLaunch by mutableStateOf<PendingLaunch?>(null)
    private var launchToken = 0L
    private var isInPip by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleLaunchIntent(intent)
        setContent {
            val prefs = remember {
                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            }
            var paletteId by remember {
                mutableStateOf(
                    runCatching {
                        AlyaPaletteId.valueOf(prefs.getString(KEY_THEME, "") ?: "")
                    }.getOrDefault(AlyaPaletteId.MIDNIGHT),
                )
            }
            var searchEngine by remember {
                mutableStateOf(SearchEngine.fromId(prefs.getString(KEY_SEARCH_ENGINE, null)))
            }
            AlyaTheme(paletteId = paletteId) {
                AlyaBrowser(
                    activity = this,
                    paletteId = paletteId,
                    onPaletteChange = { selected ->
                        paletteId = selected
                        prefs.edit().putString(KEY_THEME, selected.name).apply()
                    },
                    searchEngine = searchEngine,
                    onSearchEngineChange = { selected ->
                        searchEngine = selected
                        prefs.edit().putString(KEY_SEARCH_ENGINE, selected.id).apply()
                    },
                    isInPictureInPicture = isInPip,
                    onEnterPictureInPicture = { enterBrowserPictureInPicture() },
                    pendingLaunch = pendingLaunch,
                    onPendingLaunchConsumed = { pendingLaunch = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPip = isInPictureInPictureMode
    }

    private fun enterBrowserPictureInPicture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isInPip) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            WebAppShortcuts.ACTION_OPEN_WEBAPP -> {
                val url = intent.getStringExtra(WebAppShortcuts.EXTRA_WEBAPP_URL)
                if (!url.isNullOrBlank()) {
                    pendingLaunch = PendingLaunch(++launchToken, url)
                }
            }
            WebNotificationCenter.ACTION_OPEN_NOTIFICATION -> {
                pendingLaunch = PendingLaunch(
                    token = ++launchToken,
                    url = intent.getStringExtra(WebNotificationCenter.EXTRA_NOTIFICATION_URL),
                    notificationKey = intent.getStringExtra(WebNotificationCenter.EXTRA_NOTIFICATION_KEY),
                    notificationAction = intent.getStringExtra(
                        WebNotificationCenter.EXTRA_NOTIFICATION_ACTION,
                    ),
                )
            }
        }
    }
}

private const val PREFS_NAME = "alya_ai_settings"
private const val KEY_API_KEY = "openrouter_api_key"
private const val KEY_MODEL = "openrouter_model"
private const val KEY_THEME = "theme_palette"
private const val KEY_SEARCH_ENGINE = "search_engine"
private const val KEY_SIDEBAR_EXPANDED = "sidebar_expanded"
private const val KEY_TAB_LAYOUT = "tab_layout"

@Composable
private fun AlyaBrowser(
    activity: Activity,
    paletteId: AlyaPaletteId,
    onPaletteChange: (AlyaPaletteId) -> Unit,
    searchEngine: SearchEngine,
    onSearchEngineChange: (SearchEngine) -> Unit,
    isInPictureInPicture: Boolean,
    onEnterPictureInPicture: () -> Unit,
    pendingLaunch: PendingLaunch?,
    onPendingLaunchConsumed: () -> Unit,
) {
    SideEffect { SearchEngineSettings.current = searchEngine }
    val prefs = remember(activity) {
        activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    val history = remember(prefs) { BrowsingHistory(prefs) }
    val bookmarks = remember(prefs) { Bookmarks(prefs) }
    val readingList = remember(prefs) { ReadingList(prefs) }
    val sidebarSettings = remember(prefs) { SidebarSettings(prefs) }
    val homeLinks = remember(prefs) { HomeLinks(prefs) }
    val downloads = remember(activity) { Downloads(activity) }
    val privacySettings = remember(prefs) { PrivacySettings(prefs) }
    val permissionManager = remember(prefs) { PermissionManager(prefs) }
    val passwordStore = remember(prefs) { PasswordStore(prefs) }
    val siteBlocklist = remember(prefs) { SiteBlocklist(prefs) }
    val desktopMode = remember(prefs) { DesktopMode(prefs) }
    val webAppStore = remember(prefs) { WebAppStore(prefs) }
    var notificationPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationPermissionGranted = granted
    }
    var androidPermissionContinuation by remember {
        mutableStateOf<((Map<String, Boolean>) -> Unit)?>(null)
    }
    val androidPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        androidPermissionContinuation?.invoke(grants)
        androidPermissionContinuation = null
    }
    val browser = remember(activity, history, downloads, privacySettings, permissionManager, passwordStore, siteBlocklist, desktopMode) {
        BrowserSessionHost(
            activity,
            privacySettings = privacySettings,
            permissionManager = permissionManager,
            passwordStore = passwordStore,
            siteBlocklist = siteBlocklist,
            desktopMode = desktopMode,
            onPageVisited = { url, title -> history.record(url, title) },
            onDownload = downloads::enqueue,
            androidPermissionRequester = { permissions, onResult ->
                androidPermissionContinuation = onResult
                androidPermissionLauncher.launch(permissions)
            },
        )
    }
    LaunchedEffect(pendingLaunch?.token) {
        val launch = pendingLaunch ?: return@LaunchedEffect
        if (!launch.notificationKey.isNullOrBlank()) {
            AlyaGeckoRuntime.handleWebNotificationClick(
                launch.notificationKey,
                launch.notificationAction,
            )
        }
        normalizeWebAppUrl(launch.url)?.let { url ->
            browser.navigate(browser.activeTabId, url)
        }
        onPendingLaunchConsumed()
    }
    LaunchedEffect(paletteId) {
        AlyaGeckoRuntime.setPreferredColorScheme(paletteId == AlyaPaletteId.LIGHT)
    }
    LaunchedEffect(
        privacySettings.cookiePolicy,
        privacySettings.httpsOnly,
        privacySettings.doNotTrack,
        privacySettings.secureDns,
    ) {
        browser.applyPrivacySettings(privacySettings)
    }
    LaunchedEffect(desktopMode.enabled) {
        browser.applyDesktopMode()
    }
    var sidebarExpanded by remember {
        mutableStateOf(
            prefs.getBoolean(
                KEY_SIDEBAR_EXPANDED,
                activity.resources.configuration.screenWidthDp >= 600,
            ),
        )
    }
    var tabLayout by remember {
        mutableStateOf(TabLayout.fromId(prefs.getString(KEY_TAB_LAYOUT, null)))
    }
    val orchestrator = remember { AiOrchestrator(OpenRouterClient()) }
    val scope = rememberCoroutineScope()
    var aiConfig by remember {
        mutableStateOf(
            AiConfig(
                apiKey = prefs.getString(KEY_API_KEY, "").orEmpty(),
                model = prefs.getString(KEY_MODEL, AiConfig.DEFAULT_MODEL) ?: AiConfig.DEFAULT_MODEL,
            ),
        )
    }
    var assistantEntries by remember { mutableStateOf(listOf<AssistantEntry>()) }
    var nextEntryId by remember { mutableLongStateOf(1L) }
    var isAiBusy by remember { mutableStateOf(false) }

    fun appendEntry(fromUser: Boolean, text: String) {
        val id = nextEntryId++
        assistantEntries = (assistantEntries + AssistantEntry(id, fromUser, text)).takeLast(40)
    }

    fun executeAction(action: BrowserAction) {
        val tabId = browser.activeTabId
        when (action) {
            is BrowserAction.Back -> browser.goBack(tabId)
            is BrowserAction.Forward -> browser.goForward(tabId)
            is BrowserAction.Reload -> browser.reload(tabId)
            is BrowserAction.NewTab -> browser.openTab()
            is BrowserAction.CloseTab -> browser.closeTab(tabId)
            is BrowserAction.Navigate -> browser.navigate(tabId, action.destination)
            is BrowserAction.Scroll -> browser.scroll(tabId, action.direction, action.speed)
            is BrowserAction.StartAutoScroll -> browser.startAutoScroll(action.speed)
            is BrowserAction.StopAutoScroll -> browser.stopAutoScroll()
            is BrowserAction.SummarizePage,
            is BrowserAction.ExtractKeyPoints,
            is BrowserAction.TranslatePage,
            -> Unit
        }
    }

    lateinit var voiceController: VoiceController

    fun handleNaturalCommand(rawInput: String, recordInAssistant: Boolean, speakOutcome: Boolean) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        if (recordInAssistant) appendEntry(fromUser = true, text = trimmed)

        val quickParsed = BrowserActionParser.parse(trimmed)
        val needsPageContext = quickParsed is BrowserAction.SummarizePage ||
            quickParsed is BrowserAction.ExtractKeyPoints ||
            quickParsed is BrowserAction.TranslatePage ||
            (quickParsed is BrowserAction.Navigate && aiConfig.isConfigured && trimmed.endsWith("?"))

        if (!needsPageContext && quickParsed !is BrowserAction.Navigate) {
            executeAction(quickParsed)
            val feedback = when (quickParsed) {
                is BrowserAction.StartAutoScroll -> "Auto-scroll started (${quickParsed.speed.label.lowercase()})."
                is BrowserAction.StopAutoScroll -> "Auto-scroll stopped."
                is BrowserAction.Scroll -> "Scrolling ${quickParsed.direction.name.lowercase()}."
                is BrowserAction.Back -> "Going back."
                is BrowserAction.Forward -> "Going forward."
                is BrowserAction.Reload -> "Reloading."
                is BrowserAction.NewTab -> "Opened a new tab."
                is BrowserAction.CloseTab -> "Closed tab."
                else -> ""
            }
            if (recordInAssistant && feedback.isNotEmpty()) appendEntry(fromUser = false, text = feedback)
            if (speakOutcome && feedback.isNotEmpty()) voiceController.speak(feedback)
            return
        }

        val tabId = browser.activeTabId
        val tab = browser.activeTab
        isAiBusy = true
        browser.extractVisiblePageText(tabId) { pageText ->
            scope.launch {
                try {
                    val outcome = orchestrator.handleCommand(
                        input = trimmed,
                        config = aiConfig,
                        pageTitle = tab?.title,
                        pageUrl = tab?.url,
                        pageText = pageText,
                    )
                    when (outcome) {
                        is AiOutcome.ExecuteAction -> {
                            executeAction(outcome.action)
                            if (recordInAssistant) appendEntry(fromUser = false, text = outcome.message)
                            if (speakOutcome) voiceController.speak(outcome.message)
                        }
                        is AiOutcome.ShowReply -> {
                            appendEntry(fromUser = false, text = outcome.message)
                            if (speakOutcome) voiceController.speak(outcome.message)
                        }
                    }
                } finally {
                    isAiBusy = false
                }
            }
        }
    }

    voiceController = remember(activity) {
        VoiceController(activity) { phrase ->
            handleNaturalCommand(phrase, recordInAssistant = true, speakOutcome = true)
        }
    }

    DisposableEffect(browser) {
        onDispose { browser.destroy() }
    }
    DisposableEffect(voiceController) {
        onDispose { voiceController.destroy() }
    }

    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            voiceController.startListening()
        } else {
            voiceController.onPermissionDenied()
        }
    }

    val startVoice = {
        if (!voiceController.isRecognitionAvailable) {
            voiceController.startListening()
        } else if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            voiceController.startListening()
        } else {
            voiceController.onPermissionRequested()
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler(enabled = browser.activeTab?.canGoBack == true) {
        browser.activeTabId.let(browser::goBack)
    }

    val voiceUi = voiceController.uiState
    BrowserScreen(
        browser = browser,
        paletteId = paletteId,
        onPaletteChange = onPaletteChange,
        searchEngine = searchEngine,
        onSearchEngineChange = onSearchEngineChange,
        historyEntries = history.entries,
        onClearHistory = history::clear,
        bookmarkEntries = bookmarks.entries,
        onToggleBookmark = { url, title -> bookmarks.toggle(url, title) },
        onRemoveBookmark = bookmarks::remove,
        onClearBookmarks = bookmarks::clear,
        readingEntries = readingList.entries,
        onToggleReading = { url, title -> readingList.toggle(url, title) },
        onRemoveReading = readingList::remove,
        downloadEntries = downloads.entries,
        onClearDownloads = downloads::clearFinished,
        privacySettings = privacySettings,
        permissionManager = permissionManager,
        passwordStore = passwordStore,
        siteBlocklist = siteBlocklist,
        desktopMode = desktopMode.enabled,
        onDesktopModeChange = desktopMode::update,
        onClearBrowsingData = { options ->
            if (options.history) history.clear()
            if (options.downloads) downloads.clearAll()
            if (options.cache || options.cookies) {
                browser.clearBrowsingData(options) { }
            }
        },
        webApps = webAppStore.entries,
        onInstallWebApp = { request ->
            val entry = webAppStore.install(request)
            when {
                entry == null -> "Could not install this page."
                WebAppShortcuts.pin(activity, entry) ->
                    "Installed ${entry.name}. Shortcut requested."
                else ->
                    "Installed ${entry.name}. Shortcuts are not supported by this launcher."
            }
        },
        onRemoveWebApp = { entry ->
            webAppStore.remove(entry.id)
            WebAppShortcuts.remove(activity, entry)
        },
        onClearWebApps = {
            webAppStore.entries.toList().forEach { entry ->
                WebAppShortcuts.remove(activity, entry)
            }
            webAppStore.clear()
        },
        onSaveCapture = { bitmap ->
            WebCaptures.save(activity, bitmap, browser.activeTab?.title.orEmpty())
        },
        notificationPermissionGranted = notificationPermissionGranted,
        onRequestNotificationPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                notificationPermissionGranted = true
            }
        },
        onClearActiveNotifications = { AlyaGeckoRuntime.clearWebNotifications() },
        isInPictureInPicture = isInPictureInPicture,
        onEnterPictureInPicture = onEnterPictureInPicture,
        homeLinks = homeLinks.entries,
        onAddHomeLink = homeLinks::add,
        onUpdateHomeLink = homeLinks::update,
        onMoveHomeLink = homeLinks::move,
        onRemoveHomeLink = homeLinks::remove,
        onResetHomeLinks = homeLinks::reset,
        voiceStatus = voiceUi.statusText,
        isListening = voiceUi.isListening,
        isSpeaking = voiceUi.isSpeaking,
        isSpeechPaused = voiceUi.isSpeechPaused,
        speechProgress = voiceUi.speechProgress,
        speechSpeed = voiceUi.speechSpeed,
        ttsEnabled = voiceUi.ttsEnabled,
        assistantEntries = assistantEntries,
        isAiBusy = isAiBusy,
        aiConfig = aiConfig,
        onVoiceClick = {
            if (voiceUi.isListening) {
                voiceController.stopListening()
            } else {
                startVoice()
            }
        },
        onToggleTts = { voiceController.toggleTts() },
        onSpeechPlayPause = {
            val lastReply = assistantEntries.lastOrNull { !it.fromUser }?.text
            voiceController.resumeOrPlay(lastReply)
        },
        onStopSpeaking = { voiceController.stopSpeaking() },
        onSpeechSpeedChange = { speed: SpeechSpeed -> voiceController.setSpeechSpeed(speed) },
        onSubmit = { input ->
            voiceController.resetStatus()
            if (input.isNotBlank()) {
                val action = BrowserActionParser.parse(input)
                if (action is BrowserAction.SummarizePage ||
                    action is BrowserAction.ExtractKeyPoints ||
                    action is BrowserAction.TranslatePage
                ) {
                    handleNaturalCommand(input, recordInAssistant = true, speakOutcome = false)
                } else {
                    executeAction(action)
                }
            }
        },
        onAssistantPrompt = { prompt ->
            handleNaturalCommand(prompt, recordInAssistant = true, speakOutcome = voiceUi.ttsEnabled)
        },
        onSaveAiConfig = { updated ->
            aiConfig = updated
            prefs.edit()
                .putString(KEY_API_KEY, updated.apiKey)
                .putString(KEY_MODEL, updated.model.ifBlank { AiConfig.DEFAULT_MODEL })
                .apply()
            appendEntry(
                fromUser = false,
                text = if (updated.isConfigured) {
                    "Saved OpenRouter settings (${updated.model.ifBlank { AiConfig.DEFAULT_MODEL }})."
                } else {
                    "Cleared OpenRouter API key. Local preview mode active."
                },
            )
        },
        sidebarExpanded = sidebarExpanded,
        onSidebarExpandedChange = { expanded ->
            sidebarExpanded = expanded
            prefs.edit().putBoolean(KEY_SIDEBAR_EXPANDED, expanded).apply()
        },
        tabLayout = tabLayout,
        onTabLayoutChange = { selected ->
            tabLayout = selected
            prefs.edit().putString(KEY_TAB_LAYOUT, selected.name).apply()
        },
        sidebarSettings = sidebarSettings,
    )
}
