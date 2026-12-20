package com.alya.browser.ui

import android.app.Activity
import android.graphics.Bitmap
import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.alya.browser.ai.AiConfig
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.browser.BrowserTab
import com.alya.browser.browser.ClearBrowsingDataOptions
import com.alya.browser.browser.PasswordStore
import com.alya.browser.browser.SiteBlocklist
import com.alya.browser.browser.WebAppEntry
import com.alya.browser.browser.WebAppInstallRequest
import com.alya.browser.browser.PermissionManager
import com.alya.browser.browser.PrivacySettings
import com.alya.browser.browser.BookmarkEntry
import com.alya.browser.browser.DownloadEntry
import com.alya.browser.browser.HistoryEntry
import com.alya.browser.browser.HomeLink
import com.alya.browser.browser.ReadingItem
import com.alya.browser.browser.ScrollSpeed
import com.alya.browser.browser.SearchEngine
import com.alya.browser.browser.SidebarSettings
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPaletteId
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSuccess
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTeal
import com.alya.browser.ui.theme.AlyaTextPrime
import com.alya.browser.voice.SpeechSpeed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class AssistantEntry(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
)

// ─────────────────────────────────────────────────────────────────────────────
//  Root
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun BrowserScreen(
    browser: BrowserSessionHost,
    paletteId: AlyaPaletteId,
    onPaletteChange: (AlyaPaletteId) -> Unit,
    searchEngine: SearchEngine,
    onSearchEngineChange: (SearchEngine) -> Unit,
    historyEntries: List<HistoryEntry>,
    onClearHistory: () -> Unit,
    bookmarkEntries: List<BookmarkEntry>,
    onToggleBookmark: (String, String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearBookmarks: () -> Unit,
    readingEntries: List<ReadingItem>,
    onToggleReading: (String, String) -> Unit,
    onRemoveReading: (String) -> Unit,
    downloadEntries: List<DownloadEntry>,
    onClearDownloads: () -> Unit,
    privacySettings: PrivacySettings,
    permissionManager: PermissionManager,
    passwordStore: PasswordStore,
    siteBlocklist: SiteBlocklist,
    desktopMode: Boolean,
    onDesktopModeChange: (Boolean) -> Unit,
    onClearBrowsingData: (ClearBrowsingDataOptions) -> Unit,
    webApps: List<WebAppEntry>,
    onInstallWebApp: (WebAppInstallRequest) -> String,
    onRemoveWebApp: (WebAppEntry) -> Unit,
    onClearWebApps: () -> Unit,
    onSaveCapture: (Bitmap) -> String?,
    notificationPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onClearActiveNotifications: () -> Unit,
    isInPictureInPicture: Boolean,
    onEnterPictureInPicture: () -> Unit,
    homeLinks: List<HomeLink>,
    onAddHomeLink: (String, String) -> Boolean,
    onUpdateHomeLink: (String, String, String) -> Boolean,
    onMoveHomeLink: (String, Int) -> Unit,
    onRemoveHomeLink: (String) -> Unit,
    onResetHomeLinks: () -> Unit,
    voiceStatus: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    isSpeechPaused: Boolean,
    speechProgress: Float,
    speechSpeed: SpeechSpeed,
    ttsEnabled: Boolean,
    assistantEntries: List<AssistantEntry>,
    isAiBusy: Boolean,
    aiConfig: AiConfig,
    onVoiceClick: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeechPlayPause: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeechSpeedChange: (SpeechSpeed) -> Unit,
    onSubmit: (String) -> Unit,
    onAssistantPrompt: (String) -> Unit,
    onSaveAiConfig: (AiConfig) -> Unit,
    sidebarExpanded: Boolean,
    onSidebarExpandedChange: (Boolean) -> Unit,
    tabLayout: TabLayout,
    onTabLayoutChange: (TabLayout) -> Unit,
    sidebarSettings: SidebarSettings,
) {
    val activeTab = browser.activeTab
    val activeId = browser.activeTabId
    val focusRequester = remember { FocusRequester() }
    val rootFocusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val context = LocalContext.current
    var address by rememberSaveable(activeId, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(activeTab?.url.orEmpty()))
    }
    var isEditingAddress by remember(activeId) { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var showDownloads by rememberSaveable { mutableStateOf(false) }
    var showHomeCustomize by rememberSaveable { mutableStateOf(false) }
    var showExtensions by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    var showPermissions by rememberSaveable { mutableStateOf(false) }
    var showPasswords by rememberSaveable { mutableStateOf(false) }
    var showBlockedSites by rememberSaveable { mutableStateOf(false) }
    var showWebApps by rememberSaveable { mutableStateOf(false) }
    var showWebNotifications by rememberSaveable { mutableStateOf(false) }
    var showTranslate by rememberSaveable { mutableStateOf(false) }
    var showChess by rememberSaveable { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showReader by rememberSaveable { mutableStateOf(false) }
    var readerContent by remember { mutableStateOf<String?>(null) }
    var readerLoading by remember { mutableStateOf(false) }
    var compactSidebarOpen by rememberSaveable { mutableStateOf(false) }
    val compactWindow = LocalConfiguration.current.screenWidthDp < 600
    val isHome = activeTab?.url.isNullOrBlank()
    val isCurrentBookmarked = bookmarkEntries.any { it.url == activeTab?.url }
    val splitTab = browser.splitTab
    val canEnterSplit = !isHome && browser.tabs.any { it.id != activeId && it.url.isNotBlank() }
    val capturePage = {
        if (!isHome) {
            browser.capturePage(activeId) { bitmap -> capturedBitmap = bitmap }
        }
    }

    LaunchedEffect(activeTab?.url, isEditingAddress) {
        if (!isEditingAddress) {
            address = TextFieldValue(activeTab?.url.orEmpty())
        }
    }

    LaunchedEffect(Unit) {
        rootFocusRequester.requestFocus()
    }

    val submitAddress = {
        isEditingAddress = false
        keyboard?.hide()
        onSubmit(address.text)
        browser.requestContentFocus(activeId)
    }

    fun loadReader() {
        readerContent = null
        readerLoading = true
        browser.extractVisiblePageText(activeId, maxChars = 12000) { text ->
            readerContent = text
            readerLoading = false
        }
    }

    fun openReader() {
        showAssistant = false
        showSettings = false
        showHistory = false
        showExtensions = false
        showPrivacy = false
        showPermissions = false
        showPasswords = false
        showReader = true
        loadReader()
    }

    if (isInPictureInPicture) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            if (isHome) {
                Text(
                    "Alya",
                    color = AlyaTextPrime,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                WebContent(browser, activeId, Modifier.fillMaxSize())
            }
        }
        return
    }

    LaunchedEffect(browser.contentFullScreen) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(activity.window, view)
        if (browser.contentFullScreen) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    if (browser.contentFullScreen && !isHome) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            WebContent(browser, activeId, Modifier.fillMaxSize())
        }
        BackHandler { browser.exitContentFullScreen() }
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AlyaInk)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    event.isCtrlPressed && event.key == Key.L -> {
                        isEditingAddress = true
                        focusRequester.requestFocus()
                        true
                    }
                    event.isCtrlPressed && event.key == Key.T -> {
                        browser.openTab()
                        true
                    }
                    event.isCtrlPressed && event.key == Key.W -> {
                        browser.closeTab(activeId)
                        true
                    }
                    event.isCtrlPressed && event.key == Key.R -> {
                        browser.reload(activeId)
                        true
                    }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.A -> {
                        browser.toggleAutoScroll()
                        true
                    }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.S -> {
                        showAssistant = !showAssistant
                        true
                    }
                    event.isCtrlPressed && event.key == Key.Comma -> {
                        showSettings = !showSettings
                        if (showSettings) {
                            showHistory = false
                            showExtensions = false
                        }
                        true
                    }
                    event.isCtrlPressed && event.key == Key.H -> {
                        showHistory = !showHistory
                        if (showHistory) showSettings = false
                        true
                    }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.D -> {
                        showBookmarks = !showBookmarks
                        if (showBookmarks) {
                            showSettings = false
                            showHistory = false
                            showExtensions = false
                        }
                        true
                    }
                    event.isCtrlPressed && event.key == Key.D -> {
                        val tab = activeTab
                        if (!tab?.url.isNullOrBlank()) {
                            onToggleBookmark(tab.url, tab.title)
                        }
                        true
                    }
                    event.isCtrlPressed && event.key == Key.J -> {
                        showDownloads = !showDownloads
                        if (showDownloads) {
                            showSettings = false
                            showHistory = false
                            showBookmarks = false
                            showExtensions = false
                        }
                        true
                    }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.N -> {
                        browser.openTab(incognito = true)
                        true
                    }
                    event.isCtrlPressed && event.key == Key.B -> {
                        if (tabLayout == TabLayout.TOP) {
                            onTabLayoutChange(TabLayout.SIDEBAR)
                        } else if (compactWindow) {
                            compactSidebarOpen = !compactSidebarOpen
                            if (compactSidebarOpen) showAssistant = false
                        } else {
                            onSidebarExpandedChange(!sidebarExpanded)
                        }
                        true
                    }
                    event.isCtrlPressed && event.key == Key.Tab -> {
                        if (event.isShiftPressed) {
                            browser.selectPreviousTab()
                        } else {
                            browser.selectNextTab()
                        }
                        true
                    }
                    event.isAltPressed && event.key == Key.DirectionLeft -> {
                        browser.goBack(activeId)
                        true
                    }
                    event.isAltPressed && event.key == Key.DirectionRight -> {
                        browser.goForward(activeId)
                        true
                    }
                    else -> false
                }
            },
    ) {
        val sideAssistant = maxWidth >= 840.dp
        val showForward = maxWidth >= 520.dp
        val compactTabs = maxWidth < 600.dp
        val sidebarMaxWidth = maxOf(240.dp, minOf(520.dp, maxWidth - 48.dp))
        val sidebarWidth = sidebarSettings.width.dp.coerceIn(240.dp, sidebarMaxWidth)
        val compactSidebarWidth =
            sidebarSettings.width.dp.coerceIn(240.dp, maxOf(240.dp, maxWidth - 12.dp))
        val tabsOpen = tabLayout == TabLayout.SIDEBAR &&
            if (compactTabs) compactSidebarOpen else sidebarExpanded
        val toolsSidebarVisible = sidebarSettings.open && (compactTabs || tabsOpen)

        BackHandler(enabled = compactSidebarOpen) { compactSidebarOpen = false }
        BackHandler(enabled = toolsSidebarVisible) { sidebarSettings.updateOpen(false) }
        BackHandler(enabled = showSettings) { showSettings = false }
        BackHandler(enabled = showHistory) { showHistory = false }
        BackHandler(enabled = showBookmarks) { showBookmarks = false }
        BackHandler(enabled = showDownloads) { showDownloads = false }
        BackHandler(enabled = showHomeCustomize) { showHomeCustomize = false }
        BackHandler(enabled = showExtensions) { showExtensions = false }
        BackHandler(enabled = showReader) { showReader = false }
        BackHandler(enabled = showPrivacy) { showPrivacy = false }
        BackHandler(enabled = showPermissions) { showPermissions = false }
        BackHandler(enabled = showPasswords) { showPasswords = false }
        BackHandler(enabled = showBlockedSites) { showBlockedSites = false }
        BackHandler(enabled = showWebApps) { showWebApps = false }
        BackHandler(enabled = showWebNotifications) { showWebNotifications = false }
        BackHandler(enabled = showTranslate) { showTranslate = false }
        BackHandler(enabled = showChess) { showChess = false }
        BackHandler(enabled = capturedBitmap != null) { capturedBitmap = null }
        BackHandler(enabled = showAssistant) { showAssistant = false }
        BackHandler(enabled = browser.permissionPrompt != null) { browser.dismissPermissionPrompt() }
        BackHandler(enabled = browser.blockedNavigation != null) {
            browser.dismissBlockedNavigation()
        }

        val assistantPane: @Composable (Modifier) -> Unit = { modifier ->
            AssistantPane(
                modifier = modifier,
                isSheet = false,
                entries = assistantEntries,
                isBusy = isAiBusy,
                ttsEnabled = ttsEnabled,
                isListening = isListening,
                isSpeaking = isSpeaking,
                isSpeechPaused = isSpeechPaused,
                speechProgress = speechProgress,
                speechSpeed = speechSpeed,
                voiceStatus = voiceStatus,
                isAutoScrolling = browser.isAutoScrolling,
                autoScrollSpeed = browser.autoScrollSpeed,
                aiConfig = aiConfig,
                onVoiceClick = onVoiceClick,
                onToggleTts = onToggleTts,
                onSpeechPlayPause = onSpeechPlayPause,
                onStopSpeaking = onStopSpeaking,
                onSpeechSpeedChange = onSpeechSpeedChange,
                onScrollSpeedChange = { browser.startAutoScroll(it) },
                onToggleAutoScroll = { browser.toggleAutoScroll() },
                onPrompt = onAssistantPrompt,
                onSaveConfig = onSaveAiConfig,
                onClose = { showAssistant = false },
            )
        }

        val sidebarPane: @Composable (Dp, Modifier) -> Unit = { paneWidth, paneModifier ->
            FirefoxSidebar(
                width = paneWidth,
                section = sidebarSettings.section,
                bookmarks = bookmarkEntries,
                history = historyEntries,
                readingList = readingEntries,
                currentPageUrl = activeTab?.url.orEmpty(),
                onSectionChange = sidebarSettings::updateSection,
                onOpenUrl = { url -> browser.navigate(activeId, url) },
                onRemoveBookmark = onRemoveBookmark,
                onClearBookmarks = onClearBookmarks,
                onClearHistory = onClearHistory,
                onToggleReading = {
                    val tab = activeTab
                    if (!tab?.url.isNullOrBlank()) onToggleReading(tab.url, tab.title)
                },
                onRemoveReading = onRemoveReading,
                onOpenExtensions = {
                    showAssistant = false
                    showHistory = false
                    showSettings = false
                    showExtensions = true
                },
                onWidthChange = { sidebarSettings.updateWidth(it.value) },
                onClose = { sidebarSettings.updateOpen(false) },
                modifier = paneModifier,
            )
        }

        val toggleVerticalTabs = {
            when {
                tabLayout == TabLayout.TOP -> {
                    onTabLayoutChange(TabLayout.SIDEBAR)
                    if (compactTabs) {
                        compactSidebarOpen = true
                        showAssistant = false
                        sidebarSettings.updateOpen(false)
                    } else {
                        onSidebarExpandedChange(true)
                    }
                }
                compactTabs -> {
                    compactSidebarOpen = !compactSidebarOpen
                    if (compactSidebarOpen) {
                        showAssistant = false
                        sidebarSettings.updateOpen(false)
                    }
                }
                else -> onSidebarExpandedChange(!sidebarExpanded)
            }
        }

        val toggleToolsSidebar = {
            val opening = !sidebarSettings.open
            sidebarSettings.updateOpen(opening)
            if (opening) {
                compactSidebarOpen = false
                showAssistant = false
            }
        }

        Column(Modifier.fillMaxSize()) {
            AddressToolbar(
                activeTab = activeTab,
                address = address,
                searchEngine = searchEngine,
                isEditing = isEditingAddress,
                showForward = showForward,
                tabsOpen = tabsOpen,
                onToggleTabs = { toggleVerticalTabs() },
                isListening = isListening,
                isAssistantOpen = showAssistant,
                isLightTheme = paletteId == AlyaPaletteId.LIGHT,
                desktopMode = desktopMode,
                focusRequester = focusRequester,
                onAddressChange = {
                    address = it
                    isEditingAddress = true
                },
                onEditingChange = { isEditingAddress = it },
                onSubmit = submitAddress,
                onBack = { browser.goBack(activeId) },
                onForward = { browser.goForward(activeId) },
                onReloadOrStop = {
                    if (activeTab?.loading == true) browser.stopLoading(activeId)
                    else browser.reload(activeId)
                },
                onVoiceClick = onVoiceClick,
                onAssistantClick = {
                    showAssistant = !showAssistant
                },
                onOpenHistory = {
                    showAssistant = false
                    showSettings = false
                    showExtensions = false
                    showBookmarks = false
                    showHistory = true
                },
                isBookmarked = isCurrentBookmarked,
                onToggleBookmark = {
                    val tab = activeTab
                    if (!tab?.url.isNullOrBlank()) {
                        onToggleBookmark(tab.url, tab.title)
                    }
                },
                onOpenBookmarks = {
                    showAssistant = false
                    showHistory = false
                    showSettings = false
                    showExtensions = false
                    showDownloads = false
                    showBookmarks = true
                },
                onOpenDownloads = {
                    showAssistant = false
                    showHistory = false
                    showBookmarks = false
                    showSettings = false
                    showExtensions = false
                    showDownloads = true
                },
                onOpenSettings = {
                    showAssistant = false
                    showHistory = false
                    showExtensions = false
                    showSettings = true
                },
                onOpenExtensions = {
                    showAssistant = false
                    showHistory = false
                    showSettings = false
                    showExtensions = true
                },
                onOpenPrivacy = {
                    showAssistant = false
                    showHistory = false
                    showBookmarks = false
                    showDownloads = false
                    showSettings = false
                    showExtensions = false
                    showPrivacy = true
                },
                showSplit = splitTab != null || canEnterSplit,
                splitActive = splitTab != null,
                onToggleSplitScreen = browser::toggleSplitScreen,
                canPictureInPicture = !isHome,
                onEnterPictureInPicture = onEnterPictureInPicture,
                onOpenWebApps = {
                    showAssistant = false
                    showHistory = false
                    showBookmarks = false
                    showDownloads = false
                    showSettings = false
                    showExtensions = false
                    showWebApps = true
                },
                onCapturePage = capturePage,
                onOpenTranslate = {
                    showAssistant = false
                    showHistory = false
                    showSettings = false
                    showTranslate = true
                },
                onOpenWebNotifications = {
                    showAssistant = false
                    showHistory = false
                    showBookmarks = false
                    showSettings = false
                    showWebNotifications = true
                },
                onOpenReader = { openReader() },
                onOpenChess = {
                    showAssistant = false
                    showSettings = false
                    showHistory = false
                    showBookmarks = false
                    showDownloads = false
                    showHomeCustomize = false
                    showExtensions = false
                    showReader = false
                    showPrivacy = false
                    showPermissions = false
                    showPasswords = false
                    showBlockedSites = false
                    showWebApps = false
                    showWebNotifications = false
                    showTranslate = false
                    showChess = true
                },
                onNewIncognitoTab = { browser.openTab(incognito = true) },
                onToggleDesktopMode = { onDesktopModeChange(!desktopMode) },
                onToggleLightTheme = {
                    onPaletteChange(
                        if (paletteId == AlyaPaletteId.LIGHT) {
                            AlyaPaletteId.MIDNIGHT
                        } else {
                            AlyaPaletteId.LIGHT
                        },
                    )
                },
            )

            if (tabLayout == TabLayout.TOP) {
                HorizontalTabStrip(
                    tabs = browser.tabs,
                    activeId = activeId,
                    onSelect = browser::selectTab,
                    onClose = browser::closeTab,
                    onNewTab = { browser.openTab() },
                )
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                Row(Modifier.fillMaxSize()) {
                    if (tabLayout == TabLayout.SIDEBAR) {
                        VerticalTabRail(
                            tabs = browser.tabs,
                            activeId = activeId,
                            expanded = if (compactTabs) false else sidebarExpanded,
                            compact = compactTabs,
                            overlay = false,
                            groups = browser.tabGroups,
                            collapsedGroups = browser.collapsedGroups,
                            onSelect = browser::selectTab,
                            onClose = browser::closeTab,
                            onNewTab = { browser.openTab() },
                            onNewTabInGroup = { browser.openTab(groupId = it) },
                            onToggleExpanded = {
                                if (!compactTabs) onSidebarExpandedChange(!sidebarExpanded)
                            },
                            onOpenSidebar = { toggleToolsSidebar() },
                            onMoveTab = browser::moveTab,
                            onCreateGroup = browser::createGroup,
                            onRenameGroup = browser::renameGroup,
                            onUngroup = browser::ungroup,
                            onSetTabGroup = browser::setTabGroup,
                            onToggleGroup = browser::toggleGroupCollapsed,
                        )
                    }

                    if (!compactTabs) {
                        AnimatedVisibility(
                            visible = toolsSidebarVisible,
                            enter = expandHorizontally(
                                animationSpec = tween(200, easing = FastOutSlowInEasing),
                                expandFrom = Alignment.Start,
                            ),
                            exit = shrinkHorizontally(
                                animationSpec = tween(160, easing = FastOutLinearInEasing),
                                shrinkTowards = Alignment.Start,
                            ),
                        ) {
                            sidebarPane(sidebarWidth, Modifier)
                        }
                    }

                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        FramedContent(
                            gutter = if (compactTabs) 4.dp else 8.dp,
                            cornerRadius = if (compactTabs) 10.dp else 14.dp,
                            frameColor = AlyaInk,
                            borderColor = AlyaBorder.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (splitTab != null) {
                                SplitWebContent(
                                    browser = browser,
                                    activeId = activeId,
                                    splitId = splitTab.id,
                                    onSelect = browser::selectTab,
                                    onClose = browser::closeTab,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else if (isHome) {
                                AlyaHomeScreen(
                                    modifier = Modifier.fillMaxSize(),
                                    searchEngine = searchEngine,
                                    incognito = activeTab?.incognito == true,
                                    links = homeLinks,
                                    onEditHome = { showHomeCustomize = true },
                                    onOpenChess = {
                                        showAssistant = false
                                        showSettings = false
                                        showHistory = false
                                        showBookmarks = false
                                        showDownloads = false
                                        showHomeCustomize = false
                                        showExtensions = false
                                        showReader = false
                                        showPrivacy = false
                                        showPermissions = false
                                        showPasswords = false
                                        showBlockedSites = false
                                        showWebApps = false
                                        showWebNotifications = false
                                        showTranslate = false
                                        showChess = true
                                    },
                                    onSearch = { query ->
                                        if (query.isNotBlank()) {
                                            isEditingAddress = false
                                            keyboard?.hide()
                                            onSubmit(query)
                                        }
                                    },
                                    onOpenUrl = { url -> browser.navigate(activeId, url) },
                                )
                            } else {
                                WebContent(browser, activeId, Modifier.fillMaxSize())
                            }
                        }

                        val pageError = activeTab?.lastError
                        if (pageError != null && !isHome) {
                            PageErrorCard(
                                message = pageError,
                                onRetry = { browser.reload(activeId) },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(12.dp)
                                    .fillMaxWidth(0.94f)
                                    .widthIn(max = 520.dp),
                            )
                        }

                        if (!sideAssistant) {
                            CompactAssistant(
                                visible = showAssistant,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                isSpeechPaused = isSpeechPaused,
                                speechProgress = speechProgress,
                                speechSpeed = speechSpeed,
                                voiceStatus = voiceStatus,
                                entries = assistantEntries,
                                isBusy = isAiBusy,
                                ttsEnabled = ttsEnabled,
                                isAutoScrolling = browser.isAutoScrolling,
                                autoScrollSpeed = browser.autoScrollSpeed,
                                aiConfig = aiConfig,
                                onDismiss = { showAssistant = false },
                                onVoiceClick = onVoiceClick,
                                onToggleTts = onToggleTts,
                                onSpeechPlayPause = onSpeechPlayPause,
                                onStopSpeaking = onStopSpeaking,
                                onSpeechSpeedChange = onSpeechSpeedChange,
                                onScrollSpeedChange = { browser.startAutoScroll(it) },
                                onToggleAutoScroll = { browser.toggleAutoScroll() },
                                onPrompt = onAssistantPrompt,
                                onSaveConfig = onSaveAiConfig,
                            )
                        }
                    }

                    if (sideAssistant) {
                        AnimatedVisibility(
                            visible = showAssistant,
                            enter = slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                            ) + fadeIn(tween(240)),
                            exit = slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(240, easing = FastOutLinearInEasing),
                            ) + fadeOut(tween(180)),
                        ) {
                            assistantPane(Modifier.width(380.dp).fillMaxHeight())
                        }
                    }
                }

                if (compactTabs && tabLayout == TabLayout.SIDEBAR && compactSidebarOpen) {
                    val scrimInteraction = remember { MutableInteractionSource() }
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(2f)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable(
                                interactionSource = scrimInteraction,
                                indication = null,
                                onClick = { compactSidebarOpen = false },
                            ),
                    )
                    VerticalTabRail(
                        tabs = browser.tabs,
                        activeId = activeId,
                        expanded = true,
                        compact = true,
                        overlay = true,
                        groups = browser.tabGroups,
                        collapsedGroups = browser.collapsedGroups,
                        onSelect = {
                            browser.selectTab(it)
                            compactSidebarOpen = false
                        },
                        onClose = browser::closeTab,
                        onNewTab = {
                            browser.openTab()
                            compactSidebarOpen = false
                        },
                        onNewTabInGroup = {
                            browser.openTab(groupId = it)
                            compactSidebarOpen = false
                        },
                        onToggleExpanded = { compactSidebarOpen = false },
                        onOpenSidebar = { toggleToolsSidebar() },
                        onMoveTab = browser::moveTab,
                        onCreateGroup = browser::createGroup,
                        onRenameGroup = browser::renameGroup,
                        onUngroup = browser::ungroup,
                        onSetTabGroup = browser::setTabGroup,
                        onToggleGroup = browser::toggleGroupCollapsed,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxHeight(),
                    )
                }

                if (compactTabs) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = toolsSidebarVisible,
                        enter = slideInHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            initialOffsetX = { -it },
                        ) + fadeIn(tween(180)),
                        exit = slideOutHorizontally(
                            animationSpec = tween(180, easing = FastOutLinearInEasing),
                            targetOffsetX = { -it },
                        ) + fadeOut(tween(140)),
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(3f),
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            val sidebarScrim = remember { MutableInteractionSource() }
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable(
                                        interactionSource = sidebarScrim,
                                        indication = null,
                                        onClick = { sidebarSettings.updateOpen(false) },
                                    ),
                            )
                            sidebarPane(
                                compactSidebarWidth,
                                Modifier.align(Alignment.CenterStart),
                            )
                        }
                    }
                }
            }
        }

        SettingsOverlay(
            visible = showSettings,
            paletteId = paletteId,
            onPaletteChange = onPaletteChange,
            searchEngine = searchEngine,
            onSearchEngineChange = onSearchEngineChange,
            tabLayout = tabLayout,
            onTabLayoutChange = onTabLayoutChange,
            desktopMode = desktopMode,
            onDesktopModeChange = onDesktopModeChange,
            onOpenPrivacy = {
                showSettings = false
                showPrivacy = true
            },
            onOpenExtensions = {
                showSettings = false
                showExtensions = true
            },
            onOpenAssistant = {
                showSettings = false
                showAssistant = true
            },
            onOpenDownloads = {
                showSettings = false
                showDownloads = true
            },
            onOpenPasswords = {
                showSettings = false
                showPasswords = true
            },
            onOpenBlockedSites = {
                showSettings = false
                showBlockedSites = true
            },
            onOpenHistory = {
                showSettings = false
                showHistory = true
            },
            onDismiss = { showSettings = false },
        )

        PrivacyOverlay(
            visible = showPrivacy,
            settings = privacySettings,
            onDismiss = { showPrivacy = false },
            onClearBrowsingData = onClearBrowsingData,
            onOpenPermissions = {
                showPrivacy = false
                showPermissions = true
            },
            onOpenPasswords = {
                showPrivacy = false
                showPasswords = true
            },
            onOpenNotifications = {
                showPrivacy = false
                showWebNotifications = true
            },
        )

        PermissionsOverlay(
            visible = showPermissions,
            permissionManager = permissionManager,
            onDismiss = { showPermissions = false },
        )

        PasswordsOverlay(
            visible = showPasswords,
            passwordStore = passwordStore,
            onDismiss = { showPasswords = false },
        )

        BlockedSitesOverlay(
            visible = showBlockedSites,
            blocklist = siteBlocklist,
            onDismiss = { showBlockedSites = false },
        )

        ExtensionsOverlay(
            visible = showExtensions,
            browser = browser,
            onDismiss = { showExtensions = false },
        )

        HistoryOverlay(
            visible = showHistory,
            entries = historyEntries,
            onOpen = { entry ->
                showHistory = false
                browser.navigate(activeId, entry.url)
            },
            onClear = onClearHistory,
            onDismiss = { showHistory = false },
        )

        BookmarksOverlay(
            visible = showBookmarks,
            entries = bookmarkEntries,
            onOpen = { entry ->
                showBookmarks = false
                browser.navigate(activeId, entry.url)
            },
            onRemove = onRemoveBookmark,
            onClear = onClearBookmarks,
            onDismiss = { showBookmarks = false },
        )

        DownloadsOverlay(
            visible = showDownloads,
            entries = downloadEntries,
            onClearFinished = onClearDownloads,
            onDismiss = { showDownloads = false },
        )

        HomeCustomizeOverlay(
            visible = showHomeCustomize,
            links = homeLinks,
            onAdd = onAddHomeLink,
            onUpdate = onUpdateHomeLink,
            onMove = onMoveHomeLink,
            onRemove = onRemoveHomeLink,
            onReset = onResetHomeLinks,
            onDismiss = { showHomeCustomize = false },
        )

        ReaderOverlay(
            visible = showReader,
            title = activeTab?.title.orEmpty(),
            url = activeTab?.url.orEmpty(),
            content = readerContent,
            loading = readerLoading,
            onRetry = { loadReader() },
            onDismiss = { showReader = false },
        )

        WebAppsOverlay(
            visible = showWebApps,
            entries = webApps,
            activeTab = activeTab,
            onInstall = onInstallWebApp,
            onOpen = { entry ->
                showWebApps = false
                browser.navigate(activeId, entry.startUrl)
            },
            onRemove = onRemoveWebApp,
            onClear = onClearWebApps,
            onDismiss = { showWebApps = false },
        )

        WebNotificationsOverlay(
            visible = showWebNotifications,
            permissionManager = permissionManager,
            systemPermissionGranted = notificationPermissionGranted,
            onRequestSystemPermission = onRequestNotificationPermission,
            onClearActive = onClearActiveNotifications,
            onDismiss = { showWebNotifications = false },
        )

        TranslateOverlay(
            visible = showTranslate,
            pageTitle = activeTab?.title.orEmpty(),
            onTranslate = { language ->
                showTranslate = false
                showAssistant = true
                onAssistantPrompt(
                    "Translate the visible page content into $language. Keep links and important page structure intact, and summarize the key meaning if the full text is long.",
                )
            },
            onDismiss = { showTranslate = false },
        )

        WebCaptureOverlay(
            bitmap = capturedBitmap,
            pageTitle = activeTab?.title.orEmpty(),
            onSave = onSaveCapture,
            onDismiss = { capturedBitmap = null },
        )

        ChessOverlay(
            visible = showChess,
            onDismiss = { showChess = false },
        )

        BlockedNavigationOverlay(
            blocked = browser.blockedNavigation,
            onDismiss = { browser.dismissBlockedNavigation() },
        )

        PermissionPromptOverlay(
            prompt = browser.permissionPrompt,
            onAllow = { remember -> browser.resolvePermissionPrompt(allow = true, remember = remember) },
            onBlock = { browser.resolvePermissionPrompt(allow = false, remember = false) },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Address toolbar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AddressToolbar(
    activeTab: BrowserTab?,
    address: TextFieldValue,
    searchEngine: SearchEngine,
    isEditing: Boolean,
    showForward: Boolean,
    tabsOpen: Boolean,
    onToggleTabs: () -> Unit,
    isListening: Boolean,
    isAssistantOpen: Boolean,
    isLightTheme: Boolean,
    desktopMode: Boolean,
    focusRequester: FocusRequester,
    onAddressChange: (TextFieldValue) -> Unit,
    onEditingChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onVoiceClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onOpenHistory: () -> Unit,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenPrivacy: () -> Unit,
    showSplit: Boolean,
    splitActive: Boolean,
    onToggleSplitScreen: () -> Unit,
    canPictureInPicture: Boolean,
    onEnterPictureInPicture: () -> Unit,
    onOpenWebApps: () -> Unit,
    onCapturePage: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenWebNotifications: () -> Unit,
    onOpenReader: () -> Unit,
    onOpenChess: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleLightTheme: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val border = AlyaBorder
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(1f)
            .background(AlyaPanel)
            .drawBehind {
                drawLine(
                    color = border,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        IconAction(
            description = if (tabsOpen) "Collapse vertical tabs" else "Expand vertical tabs",
            size = 36.dp,
            tint = if (tabsOpen) AlyaTextPrime else AlyaMuted,
            onClick = onToggleTabs,
        ) {
            SidebarToggleIcon(tint = if (tabsOpen) AlyaTextPrime else AlyaMuted)
        }

        IconAction(
            description = "Back",
            size = 36.dp,
            enabled = activeTab?.canGoBack == true,
            tint = if (activeTab?.canGoBack == true) AlyaTextPrime else AlyaMuted.copy(alpha = 0.35f),
            onClick = onBack,
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(19.dp))
        }

        if (showForward) {
            IconAction(
                description = "Forward",
                size = 36.dp,
                enabled = activeTab?.canGoForward == true,
                tint = if (activeTab?.canGoForward == true) AlyaTextPrime else AlyaMuted.copy(alpha = 0.35f),
                onClick = onForward,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(19.dp))
            }
        }

        AddressField(
            modifier = Modifier.weight(1f),
            address = address,
            searchEngine = searchEngine,
            title = activeTab?.title.orEmpty(),
            url = activeTab?.url.orEmpty(),
            isLoading = activeTab?.loading == true,
            progress = activeTab?.progress ?: 0,
            hasError = activeTab?.lastError != null,
            isEditing = isEditing,
            isIncognito = activeTab?.incognito == true,
            isListening = isListening,
            isAssistantOpen = isAssistantOpen,
            focusRequester = focusRequester,
            onValueChange = onAddressChange,
            onEditingChange = onEditingChange,
            onSubmit = onSubmit,
            onVoiceClick = onVoiceClick,
            onAssistantClick = onAssistantClick,
            onReload = onReloadOrStop,
        )

        IconAction(
            description = if (activeTab?.loading == true) "Stop loading" else "Reload",
            size = 36.dp,
            onClick = onReloadOrStop,
        ) {
            Crossfade(targetState = activeTab?.loading == true, label = "reloadStop") { loading ->
                Icon(
                    if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                    null,
                    Modifier.size(18.dp),
                    tint = AlyaTextPrime,
                )
            }
        }

        Surface(
            onClick = onSubmit,
            color = AlyaAccent,
            contentColor = AlyaInk,
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier
                .size(38.dp)
                .semantics { contentDescription = "Go to address" },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    null,
                    Modifier.size(18.dp),
                    tint = AlyaInk,
                )
            }
        }

        Box {
            IconAction(
                description = "Browser menu",
                size = 36.dp,
                onClick = { menuExpanded = true },
            ) {
                Icon(Icons.Rounded.MoreVert, null, Modifier.size(19.dp), tint = AlyaTextPrime)
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier
                    .widthIn(min = 214.dp)
                    .background(AlyaElevated),
            ) {
                BrowserMenuItem(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "New incognito tab",
                    onClick = {
                        menuExpanded = false
                        onNewIncognitoTab()
                    },
                )
                if (showSplit) {
                    BrowserMenuItem(
                        icon = Icons.Rounded.Splitscreen,
                        label = if (splitActive) "Exit split screen" else "Split screen",
                        onClick = {
                            menuExpanded = false
                            onToggleSplitScreen()
                        },
                    )
                }
                if (canPictureInPicture) {
                    BrowserMenuItem(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        label = "Picture-in-Picture",
                        onClick = {
                            menuExpanded = false
                            onEnterPictureInPicture()
                        },
                    )
                }
                BrowserMenuItem(
                    icon = Icons.Rounded.Apps,
                    label = "Web apps",
                    onClick = {
                        menuExpanded = false
                        onOpenWebApps()
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Offline chess",
                    onClick = {
                        menuExpanded = false
                        onOpenChess()
                    },
                )
                if (!activeTab?.url.isNullOrBlank()) {
                    BrowserMenuItem(
                        icon = Icons.Rounded.PhotoCamera,
                        label = "Capture page",
                        onClick = {
                            menuExpanded = false
                            onCapturePage()
                        },
                    )
                    BrowserMenuItem(
                        icon = Icons.Rounded.Translate,
                        label = "Translate page",
                        onClick = {
                            menuExpanded = false
                            onOpenTranslate()
                        },
                    )
                }
                BrowserMenuItem(
                    icon = Icons.Rounded.History,
                    label = "History",
                    onClick = {
                        menuExpanded = false
                        onOpenHistory()
                    },
                )
                if (!activeTab?.url.isNullOrBlank()) {
                    BrowserMenuItem(
                        icon = if (isBookmarked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        label = if (isBookmarked) "Remove bookmark" else "Bookmark this page",
                        onClick = {
                            menuExpanded = false
                            onToggleBookmark()
                        },
                    )
                }
                BrowserMenuItem(
                    icon = Icons.Rounded.Bookmark,
                    label = "Bookmarks",
                    onClick = {
                        menuExpanded = false
                        onOpenBookmarks()
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.Download,
                    label = "Downloads",
                    onClick = {
                        menuExpanded = false
                        onOpenDownloads()
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.Extension,
                    label = "Extensions",
                    onClick = {
                        menuExpanded = false
                        onOpenExtensions()
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.Shield,
                    label = "Privacy & security",
                    onClick = {
                        menuExpanded = false
                        onOpenPrivacy()
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.Notifications,
                    label = "Website notifications",
                    onClick = {
                        menuExpanded = false
                        onOpenWebNotifications()
                    },
                )
                if (!activeTab?.url.isNullOrBlank()) {
                    BrowserMenuItem(
                        icon = Icons.Rounded.AutoMode,
                        label = "Reader view",
                        onClick = {
                            menuExpanded = false
                            onOpenReader()
                        },
                    )
                }
                BrowserMenuItem(
                    icon = Icons.Rounded.DesktopWindows,
                    label = "Desktop site",
                    selected = desktopMode,
                    onClick = {
                        menuExpanded = false
                        onToggleDesktopMode()
                    },
                    trailing = if (desktopMode) {
                        {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = AlyaAccent,
                            )
                        }
                    } else {
                        null
                    },
                )
                BrowserMenuItem(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    onClick = {
                        menuExpanded = false
                        onOpenSettings()
                    },
                )
                HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
                BrowserMenuItem(
                    icon = Icons.Rounded.LightMode,
                    label = "Light theme",
                    selected = isLightTheme,
                    onClick = {
                        menuExpanded = false
                        onToggleLightTheme()
                    },
                    trailing = if (isLightTheme) {
                        {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = AlyaAccent,
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun BrowserMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = if (selected) AlyaAccent else AlyaMuted,
                )
                Text(
                    label,
                    color = AlyaTextPrime,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                )
                trailing?.invoke()
            }
        },
        onClick = onClick,
    )
}

@Composable
private fun AddressField(
    modifier: Modifier,
    address: TextFieldValue,
    searchEngine: SearchEngine,
    title: String,
    url: String,
    isLoading: Boolean,
    progress: Int,
    hasError: Boolean,
    isEditing: Boolean,
    isIncognito: Boolean,
    isListening: Boolean,
    isAssistantOpen: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (TextFieldValue) -> Unit,
    onEditingChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onVoiceClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onReload: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    var selectAllOnFocus by remember { mutableStateOf(false) }
    var showPageInfo by remember { mutableStateOf(false) }
    LaunchedEffect(isEditing, selectAllOnFocus) {
        if (selectAllOnFocus) {
            if (isEditing && address.text.isNotEmpty()) {
                onValueChange(address.copy(selection = TextRange(0, address.text.length)))
            }
            selectAllOnFocus = false
        }
    }
    val context = LocalContext.current
    val active = focused || isEditing
    val secure = url.startsWith("https://")
    val accent = AlyaAccent
    val borderColor by animateColorAsState(
        when {
            hasError -> AlyaDanger.copy(alpha = 0.7f)
            active -> AlyaAccent.copy(alpha = 0.8f)
            else -> AlyaBorder.copy(alpha = 0.7f)
        },
        tween(200),
        label = "addressBorder",
    )
    val progressFraction by animateFloatAsState(
        targetValue = if (isLoading) (progress.coerceIn(0, 100) / 100f) else 0f,
        animationSpec = tween(250),
        label = "addressProgress",
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(AlyaElevated)
            .border(1.dp, borderColor, RoundedCornerShape(11.dp))
            .drawBehind {
                if (progressFraction > 0f) {
                    drawLine(
                        color = accent,
                        start = Offset(0f, size.height - 1f),
                        end = Offset(size.width * progressFraction, size.height - 1f),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 3.dp, end = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box {
                IconAction(
                    description = "Page information",
                    size = 30.dp,
                    onClick = { showPageInfo = true },
                ) {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp,
                            color = AlyaAccent,
                        )
                        hasError -> Icon(Icons.Rounded.WarningAmber, null, Modifier.size(15.dp), tint = AlyaDanger)
                        isIncognito -> Icon(
                            Icons.Rounded.VisibilityOff,
                            null,
                            Modifier.size(14.dp),
                            tint = AlyaAccent,
                        )
                        url.isBlank() -> Image(
                            painter = painterResource(searchEngine.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            contentScale = ContentScale.Fit,
                        )
                        secure -> Icon(Icons.Rounded.Lock, null, Modifier.size(14.dp), tint = AlyaSuccess)
                        else -> Icon(Icons.Rounded.Public, null, Modifier.size(14.dp), tint = AlyaMuted)
                    }
                }

                DropdownMenu(
                    expanded = showPageInfo,
                    onDismissRequest = { showPageInfo = false },
                    modifier = Modifier
                        .widthIn(min = 240.dp, max = 320.dp)
                        .background(AlyaElevated),
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = title.ifBlank { "New tab" },
                            color = AlyaTextPrime,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (url.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = url,
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when {
                                hasError -> "Connection problem"
                                isIncognito -> "Incognito tab — not saved to history"
                                secure -> "Secure HTTPS connection"
                                url.isBlank() -> "Start page"
                                else -> "Unencrypted HTTP connection"
                            },
                            color = when {
                                hasError -> AlyaDanger
                                isIncognito -> AlyaAccent
                                secure -> AlyaSuccess
                                else -> AlyaMuted
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    HorizontalDivider(color = AlyaBorder)
                    if (url.isNotBlank()) {
                        DropdownMenuItem(
                            text = { Text("Copy link", color = AlyaTextPrime, fontSize = 13.sp) },
                            onClick = {
                                context.getSystemService(ClipboardManager::class.java)
                                    ?.setPrimaryClip(ClipData.newPlainText("Link", url))
                                showPageInfo = false
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isLoading) "Stop loading" else "Reload page",
                                color = AlyaTextPrime,
                                fontSize = 13.sp,
                            )
                        },
                        onClick = {
                            showPageInfo = false
                            onReload()
                        },
                    )
                }
            }

            BasicTextField(
                value = address,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        if (it.isFocused && !focused) selectAllOnFocus = true
                        focused = it.isFocused
                        onEditingChange(it.isFocused)
                    },
                singleLine = true,
                textStyle = TextStyle(
                    color = AlyaTextPrime,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(AlyaAccent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                decorationBox = { inner ->
                    Box {
                        if (address.text.isEmpty()) {
                            Text(
                                if (isIncognito) {
                                    "Search privately or enter address"
                                } else {
                                    "Search ${searchEngine.label} or enter address"
                                },
                                color = AlyaMuted.copy(alpha = 0.75f),
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                },
            )

            if (active && address.text.isNotEmpty()) {
                IconAction(
                    description = "Clear address",
                    size = 28.dp,
                    onClick = { onValueChange(TextFieldValue("")) },
                ) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(14.dp), tint = AlyaMuted)
                }
            } else {
                IconAction(
                    description = if (isListening) "Stop listening" else "Voice search",
                    size = 28.dp,
                    selected = isListening,
                    tint = if (isListening) AlyaDanger else AlyaMuted,
                    onClick = onVoiceClick,
                ) {
                    Icon(
                        if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        null,
                        Modifier.size(15.dp),
                    )
                }
                IconAction(
                    description = if (isAssistantOpen) "Close Alya assistant" else "Ask Alya",
                    size = 28.dp,
                    selected = isAssistantOpen,
                    tint = if (isAssistantOpen) AlyaTeal else AlyaMuted,
                    onClick = onAssistantClick,
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(14.dp))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Web content + error state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WebContent(browser: BrowserSessionHost, activeId: Long, modifier: Modifier) {
    Box(modifier.background(Color.White)) {
        key(activeId) {
            AndroidView(
                factory = { browser.browserViewFor(activeId) },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SplitWebContent(
    browser: BrowserSessionHost,
    activeId: Long,
    splitId: Long,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = browser.tabs.firstOrNull { it.id == activeId }
    val split = browser.tabs.firstOrNull { it.id == splitId }
    if (active == null || split == null) {
        WebContent(browser, activeId, modifier)
        return
    }
    val vertical = LocalConfiguration.current.screenWidthDp < 700
    if (vertical) {
        Column(modifier) {
            SplitPane(
                browser = browser,
                tab = active,
                selected = true,
                onSelect = { onSelect(active.id) },
                onClose = { onClose(active.id) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(AlyaBorder))
            SplitPane(
                browser = browser,
                tab = split,
                selected = false,
                onSelect = { onSelect(split.id) },
                onClose = { onClose(split.id) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    } else {
        Row(modifier) {
            SplitPane(
                browser = browser,
                tab = active,
                selected = true,
                onSelect = { onSelect(active.id) },
                onClose = { onClose(active.id) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            Box(Modifier.fillMaxHeight().width(1.dp).background(AlyaBorder))
            SplitPane(
                browser = browser,
                tab = split,
                selected = false,
                onSelect = { onSelect(split.id) },
                onClose = { onClose(split.id) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun SplitPane(
    browser: BrowserSessionHost,
    tab: BrowserTab,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(if (selected) AlyaElevated else AlyaPanel)
                .clickable(onClick = onSelect)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(5.dp)
                    .background(if (selected) AlyaAccent else AlyaMuted, CircleShape),
            )
            Text(
                text = tab.title.ifBlank { tab.url }.ifBlank { "New tab" },
                color = if (selected) AlyaTextPrime else AlyaMuted,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Close split pane",
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onClose)
                    .padding(4.dp),
                tint = AlyaMuted,
            )
        }
        WebContent(browser, tab.id, Modifier.weight(1f).fillMaxWidth())
    }
}

@Composable
private fun PageErrorCard(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = AlyaElevated,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaDanger.copy(alpha = 0.35f)),
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Rounded.WarningAmber, null, Modifier.size(20.dp), tint = AlyaDanger)
            Column(Modifier.weight(1f)) {
                Text("Page couldn't load", color = AlyaTextPrime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    message,
                    color = AlyaMuted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                onClick = onRetry,
                color = AlyaAccentSoft,
                shape = RoundedCornerShape(9.dp),
            ) {
                Text(
                    "Retry",
                    color = AlyaAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  AI Assistant
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CompactAssistant(
    visible: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    isSpeechPaused: Boolean,
    speechProgress: Float,
    speechSpeed: SpeechSpeed,
    voiceStatus: String,
    entries: List<AssistantEntry>,
    isBusy: Boolean,
    ttsEnabled: Boolean,
    isAutoScrolling: Boolean,
    autoScrollSpeed: ScrollSpeed,
    aiConfig: AiConfig,
    onDismiss: () -> Unit,
    onVoiceClick: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeechPlayPause: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeechSpeedChange: (SpeechSpeed) -> Unit,
    onScrollSpeedChange: (ScrollSpeed) -> Unit,
    onToggleAutoScroll: () -> Unit,
    onPrompt: (String) -> Unit,
    onSaveConfig: (AiConfig) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(160)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(340, easing = FastOutSlowInEasing),
            ) + fadeIn(tween(220)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(240, easing = FastOutLinearInEasing),
            ) + fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            AssistantPane(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.84f),
                isSheet = true,
                entries = entries,
                isBusy = isBusy,
                ttsEnabled = ttsEnabled,
                isListening = isListening,
                isSpeaking = isSpeaking,
                isSpeechPaused = isSpeechPaused,
                speechProgress = speechProgress,
                speechSpeed = speechSpeed,
                voiceStatus = voiceStatus,
                isAutoScrolling = isAutoScrolling,
                autoScrollSpeed = autoScrollSpeed,
                aiConfig = aiConfig,
                onVoiceClick = onVoiceClick,
                onToggleTts = onToggleTts,
                onSpeechPlayPause = onSpeechPlayPause,
                onStopSpeaking = onStopSpeaking,
                onSpeechSpeedChange = onSpeechSpeedChange,
                onScrollSpeedChange = onScrollSpeedChange,
                onToggleAutoScroll = onToggleAutoScroll,
                onPrompt = onPrompt,
                onSaveConfig = onSaveConfig,
                onClose = onDismiss,
            )
        }
    }
}

@Composable
private fun AssistantPane(
    modifier: Modifier,
    isSheet: Boolean,
    entries: List<AssistantEntry>,
    isBusy: Boolean,
    ttsEnabled: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    isSpeechPaused: Boolean,
    speechProgress: Float,
    speechSpeed: SpeechSpeed,
    voiceStatus: String,
    isAutoScrolling: Boolean,
    autoScrollSpeed: ScrollSpeed,
    aiConfig: AiConfig,
    onVoiceClick: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeechPlayPause: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeechSpeedChange: (SpeechSpeed) -> Unit,
    onScrollSpeedChange: (ScrollSpeed) -> Unit,
    onToggleAutoScroll: () -> Unit,
    onPrompt: (String) -> Unit,
    onSaveConfig: (AiConfig) -> Unit,
    onClose: () -> Unit,
) {
    var promptText by rememberSaveable { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var apiKeyInput by remember(aiConfig.apiKey) { mutableStateOf(aiConfig.apiKey) }
    var modelInput by remember(aiConfig.model) { mutableStateOf(aiConfig.model) }
    val listState = rememberLazyListState()
    val composerFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val lastReply = entries.lastOrNull { !it.fromUser }?.text
    val canControlSpeech = isSpeaking || isSpeechPaused || !lastReply.isNullOrBlank()

    LaunchedEffect(entries.size, isBusy) {
        val itemCount = entries.size + if (isBusy) 1 else 0
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1, scrollOffset = 10_000)
        }
    }

    val shape = if (isSheet) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(0.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(AlyaPanel)
            .border(1.dp, AlyaBorder.copy(alpha = 0.8f), shape)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isSheet) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(AlyaSurface2),
                )
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }

        AssistantHeader(
            aiConfig = aiConfig,
            showSettings = showSettings,
            onToggleSettings = { showSettings = !showSettings },
            onClose = onClose,
            isSheet = isSheet,
        )

        AnimatedVisibility(
            visible = showSettings,
            enter = expandVertically(tween(260, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200, easing = FastOutLinearInEasing)) + fadeOut(tween(160)),
        ) {
            SettingsCard(
                apiKeyInput = apiKeyInput,
                modelInput = modelInput,
                onApiKeyChange = { apiKeyInput = it },
                onModelChange = { modelInput = it },
                onSave = {
                    onSaveConfig(AiConfig(apiKey = apiKeyInput.trim(), model = modelInput.trim()))
                    showSettings = false
                },
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                QuickAction(
                    icon = Icons.Rounded.Summarize,
                    label = "Summarize",
                    onClick = { onPrompt("Summarize this webpage") },
                )
            }
            item {
                QuickAction(
                    icon = Icons.Rounded.Translate,
                    label = "Translate to Nepali",
                    onClick = { onPrompt("Translate this page into Nepali") },
                )
            }
            item {
                QuickAction(
                    icon = if (isAutoScrolling) Icons.Rounded.Stop else Icons.Rounded.AutoMode,
                    label = if (isAutoScrolling) "Stop scroll" else "Auto-scroll",
                    selected = isAutoScrolling,
                    onClick = onToggleAutoScroll,
                )
            }
            item {
                QuickAction(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    label = "Ask about page",
                    onClick = {
                        promptText = "What is this page about?"
                        composerFocus.requestFocus()
                        scope.launch {
                            delay(80)
                            keyboard?.show()
                        }
                    },
                )
            }
            item {
                QuickAction(
                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    label = "Key points",
                    onClick = { onPrompt("Extract the key points from this page") },
                )
            }
        }

        VoiceCard(
            voiceStatus = voiceStatus,
            isListening = isListening,
            isSpeaking = isSpeaking,
            isSpeechPaused = isSpeechPaused,
            speechProgress = speechProgress,
            speechSpeed = speechSpeed,
            ttsEnabled = ttsEnabled,
            canPlay = canControlSpeech,
            onVoiceClick = onVoiceClick,
            onToggleTts = onToggleTts,
            onSpeechPlayPause = onSpeechPlayPause,
            onStopSpeaking = onStopSpeaking,
            onSpeechSpeedChange = onSpeechSpeedChange,
            isAutoScrolling = isAutoScrolling,
            autoScrollSpeed = autoScrollSpeed,
            onScrollSpeedChange = onScrollSpeedChange,
        )

        AssistantConversation(
            entries = entries,
            isBusy = isBusy,
            listState = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        AssistantComposer(
            value = promptText,
            onValueChange = { promptText = it },
            isListening = isListening,
            focusRequester = composerFocus,
            onVoiceClick = onVoiceClick,
            onSend = {
                val trimmed = promptText.trim()
                if (trimmed.isNotEmpty()) {
                    promptText = ""
                    keyboard?.hide()
                    onPrompt(trimmed)
                }
            },
        )

        Spacer(Modifier.height(if (isSheet) 12.dp else 10.dp))
    }
}

@Composable
private fun AssistantHeader(
    aiConfig: AiConfig,
    showSettings: Boolean,
    onToggleSettings: () -> Unit,
    onClose: () -> Unit,
    isSheet: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AlyaAccent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.SmartToy, null, Modifier.size(18.dp), tint = AlyaInk)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Alya AI", color = AlyaTextPrime, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (aiConfig.isConfigured) AlyaSuccess else AlyaMuted.copy(alpha = 0.6f)),
                )
                Text(
                    text = if (aiConfig.isConfigured) {
                        "Online · ${aiConfig.model.substringAfterLast('/')}"
                    } else {
                        "Local preview"
                    },
                    color = AlyaMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconAction(
            description = "Assistant settings",
            size = 34.dp,
            selected = showSettings,
            tint = if (showSettings) AlyaAccent else AlyaMuted,
            onClick = onToggleSettings,
        ) {
            Icon(Icons.Rounded.Settings, null, Modifier.size(18.dp))
        }
        IconAction(
            description = if (isSheet) "Minimize assistant" else "Close assistant",
            size = 34.dp,
            onClick = onClose,
        ) {
            Icon(Icons.Rounded.Close, null, Modifier.size(18.dp), tint = AlyaMuted)
        }
    }
}

@Composable
private fun SettingsCard(
    apiKeyInput: String,
    modelInput: String,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AlyaElevated)
            .border(1.dp, AlyaBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("OpenRouter", color = AlyaTextPrime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Encrypted on this device with Android Keystore. Leave blank to use local preview mode.",
            color = AlyaMuted,
            fontSize = 11.sp,
        )
        AlyaTextField(
            value = apiKeyInput,
            onValueChange = onApiKeyChange,
            placeholder = "OpenRouter API key (sk-or-…)",
            obscure = true,
        )
        AlyaTextField(
            value = modelInput,
            onValueChange = onModelChange,
            placeholder = AiConfig.DEFAULT_MODEL,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Surface(
                onClick = onSave,
                color = AlyaAccent,
                contentColor = AlyaInk,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(36.dp),
            ) {
                Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text("Save settings", color = AlyaInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) AlyaAccentSoft else AlyaElevated,
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) AlyaAccent.copy(alpha = 0.5f) else AlyaBorder.copy(alpha = 0.6f),
        ),
        modifier = Modifier.height(36.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                icon,
                null,
                Modifier.size(15.dp),
                tint = if (selected) AlyaAccent else AlyaMuted,
            )
            Text(
                label,
                color = if (selected) AlyaAccent else AlyaTextPrime,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun VoiceCard(
    voiceStatus: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    isSpeechPaused: Boolean,
    speechProgress: Float,
    speechSpeed: SpeechSpeed,
    ttsEnabled: Boolean,
    canPlay: Boolean,
    onVoiceClick: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeechPlayPause: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeechSpeedChange: (SpeechSpeed) -> Unit,
    isAutoScrolling: Boolean,
    autoScrollSpeed: ScrollSpeed,
    onScrollSpeedChange: (ScrollSpeed) -> Unit,
) {
    val activeColor = when {
        isListening -> AlyaDanger
        isSpeaking -> AlyaTeal
        else -> AlyaMuted
    }
    Surface(
        color = AlyaElevated,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(activeColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isListening) {
                        Waveform(color = AlyaDanger)
                    } else {
                        Icon(
                            if (isSpeaking) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.GraphicEq,
                            null,
                            Modifier.size(16.dp),
                            tint = activeColor,
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = voiceStatus,
                        color = if (isListening || isSpeaking) activeColor else AlyaTextPrime,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when {
                            isListening -> "Recording · tap stop when done"
                            isSpeaking -> "Speaking the reply aloud"
                            isSpeechPaused -> "Playback paused"
                            else -> "Voice input and spoken replies"
                        },
                        color = AlyaMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconAction(
                    description = when {
                        isSpeaking -> "Pause speech"
                        isSpeechPaused -> "Resume speech"
                        else -> "Play last reply"
                    },
                    size = 32.dp,
                    enabled = canPlay,
                    tint = if (canPlay) AlyaTeal else AlyaMuted.copy(alpha = 0.4f),
                    onClick = onSpeechPlayPause,
                ) {
                    Icon(
                        if (isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        Modifier.size(17.dp),
                    )
                }
                IconAction(
                    description = "Stop speech",
                    size = 32.dp,
                    enabled = isSpeaking || isSpeechPaused,
                    tint = if (isSpeaking || isSpeechPaused) AlyaMuted else AlyaMuted.copy(alpha = 0.4f),
                    onClick = onStopSpeaking,
                ) {
                    Icon(Icons.Rounded.Stop, null, Modifier.size(16.dp))
                }
                IconAction(
                    description = if (isListening) "Stop listening" else "Start voice input",
                    size = 32.dp,
                    selected = isListening,
                    tint = if (isListening) AlyaDanger else AlyaMuted,
                    onClick = onVoiceClick,
                ) {
                    Icon(
                        if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        null,
                        Modifier.size(16.dp),
                    )
                }
                IconAction(
                    description = "Toggle spoken replies",
                    size = 32.dp,
                    selected = ttsEnabled,
                    tint = if (ttsEnabled) AlyaTeal else AlyaMuted,
                    onClick = onToggleTts,
                ) {
                    Icon(
                        if (ttsEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        null,
                        Modifier.size(16.dp),
                    )
                }
            }

            if (isSpeaking || isSpeechPaused) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(AlyaInk),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(speechProgress.coerceIn(0.02f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(AlyaTeal),
                        )
                    }
                    Text(
                        "${(speechProgress.coerceIn(0f, 1f) * 100).toInt()}%",
                        color = AlyaMuted,
                        fontSize = 10.sp,
                    )
                }
            }

            HorizontalDivider(color = AlyaBorder.copy(alpha = 0.55f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Voice", color = AlyaMuted, fontSize = 10.sp)
                Spacer(Modifier.width(2.dp))
                SpeechSpeed.entries.forEach { speed ->
                    SpeedPill(
                        label = speed.label,
                        selected = speechSpeed == speed,
                        onClick = { onSpeechSpeedChange(speed) },
                    )
                }
                Spacer(Modifier.weight(1f))
                if (!isAutoScrolling) {
                    Icon(Icons.Rounded.AutoMode, null, Modifier.size(13.dp), tint = AlyaMuted)
                    Text("Auto-scroll off", color = AlyaMuted, fontSize = 9.sp)
                }
            }

            if (isAutoScrolling) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(14.dp), tint = AlyaAccent)
                    Text("Auto-scroll", color = AlyaAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(2.dp))
                    ScrollSpeed.entries.forEach { speed ->
                        SpeedPill(
                            label = speed.label,
                            selected = autoScrollSpeed == speed,
                            onClick = { onScrollSpeedChange(speed) },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Active", color = AlyaAccent, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun SpeedPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) AlyaAccentSoft else AlyaInk,
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) AlyaAccent.copy(alpha = 0.6f) else AlyaBorder.copy(alpha = 0.6f),
        ),
        modifier = Modifier.height(26.dp),
    ) {
        Box(Modifier.padding(horizontal = 9.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) AlyaAccent else AlyaMuted,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun AssistantConversation(
    entries: List<AssistantEntry>,
    isBusy: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AlyaInk)
            .border(1.dp, AlyaBorder.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (entries.isEmpty() && !isBusy) {
            item { AssistantEmptyState() }
        }
        items(entries, key = { it.id }) { entry ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.96f),
            ) {
                ChatBubble(entry)
            }
        }
        if (isBusy) {
            item { ThinkingIndicator() }
        }
    }
}

@Composable
private fun AssistantEmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AlyaAccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp), tint = AlyaAccent)
        }
        Text("How can I help?", color = AlyaTextPrime, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Summarize, translate, extract key points, or ask about this page.",
            color = AlyaMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
    }
}

@Composable
private fun ChatBubble(entry: AssistantEntry) {
    val isUser = entry.fromUser
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isUser) {
                AssistantAvatar()
            }
            Surface(
                color = if (isUser) AlyaAccentSoft else AlyaElevated,
                shape = RoundedCornerShape(
                    topStart = if (isUser) 16.dp else 5.dp,
                    topEnd = if (isUser) 5.dp else 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp,
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isUser) AlyaAccent.copy(alpha = 0.28f) else AlyaBorder.copy(alpha = 0.6f),
                ),
                modifier = Modifier.widthIn(max = 300.dp).animateContentSize(),
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                    Text(
                        text = if (isUser) "You" else "Alya",
                        color = if (isUser) AlyaAccent else AlyaTeal,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = entry.text,
                        color = AlyaTextPrime,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantAvatar() {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AlyaAccent),
        contentAlignment = Alignment.Center,
    ) {
        Text("A", color = AlyaInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ThinkingIndicator() {
    val inf = rememberInfiniteTransition(label = "thinking")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AssistantAvatar()
        Surface(
            color = AlyaElevated,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.6f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text("Alya is thinking", color = AlyaMuted, fontSize = 11.5.sp)
                repeat(3) { index ->
                    val alpha by inf.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 1f,
                        label = "thinkingDot$index",
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 140, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                    )
                    Box(
                        Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(AlyaAccent.copy(alpha = alpha)),
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantComposer(
    value: String,
    onValueChange: (String) -> Unit,
    isListening: Boolean,
    focusRequester: FocusRequester,
    onVoiceClick: () -> Unit,
    onSend: () -> Unit,
) {
    Surface(
        color = AlyaElevated,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp, max = 108.dp)
                    .focusRequester(focusRequester)
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                maxLines = 4,
                textStyle = TextStyle(color = AlyaTextPrime, fontSize = 13.sp, lineHeight = 19.sp),
                cursorBrush = SolidColor(AlyaAccent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                "Ask Alya or run a command…",
                                color = AlyaMuted.copy(alpha = 0.7f),
                                fontSize = 12.5.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            IconAction(
                description = if (isListening) "Stop listening" else "Voice input",
                size = 40.dp,
                selected = isListening,
                tint = if (isListening) AlyaDanger else AlyaMuted,
                onClick = onVoiceClick,
            ) {
                Icon(
                    if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    null,
                    Modifier.size(18.dp),
                )
            }
            val enabled = value.isNotBlank()
            Surface(
                onClick = onSend,
                enabled = enabled,
                color = if (enabled) AlyaAccent else AlyaSurface2,
                contentColor = if (enabled) AlyaInk else AlyaMuted,
                shape = RoundedCornerShape(11.dp),
                modifier = Modifier
                    .size(40.dp)
                    .semantics { contentDescription = "Send message" },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        null,
                        Modifier.size(18.dp),
                        tint = if (enabled) AlyaInk else AlyaMuted,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Small shared components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun Waveform(color: Color) {
    val inf = rememberInfiniteTransition(label = "waveform")
    val time by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        label = "waveformTime",
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(0.5f, 0.9f, 1f, 0.7f).forEachIndexed { index, base ->
            val height = (base * (0.55f + 0.45f * sin(time + index * 0.9f))).coerceAtLeast(0.2f)
            Box(
                Modifier
                    .width(2.dp)
                    .height((13 * height).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(color.copy(alpha = 0.9f)),
            )
        }
    }
}

@Composable
private fun AlyaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    obscure: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AlyaInk)
            .border(1.dp, AlyaBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (obscure && value.isNotEmpty()) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            textStyle = TextStyle(color = AlyaTextPrime, fontSize = 12.sp),
            cursorBrush = SolidColor(AlyaAccent),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(placeholder, color = AlyaMuted.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                    inner()
                }
            },
        )
    }
}
