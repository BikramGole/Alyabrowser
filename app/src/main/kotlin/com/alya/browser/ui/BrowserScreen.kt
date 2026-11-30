package com.alya.browser.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.alya.browser.ai.AiConfig
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.browser.BrowserTab
import com.alya.browser.browser.ScrollSpeed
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
) {
    val activeTab = browser.activeTab
    val activeId = browser.activeTabId
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var address by rememberSaveable(activeId) { mutableStateOf(activeTab?.url.orEmpty()) }
    var isEditingAddress by remember(activeId) { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    var showTabs by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val isHome = activeTab?.url.isNullOrBlank()

    LaunchedEffect(activeTab?.url, isEditingAddress) {
        if (!isEditingAddress) address = activeTab?.url.orEmpty()
    }

    val submitAddress = {
        isEditingAddress = false
        keyboard?.hide()
        onSubmit(address)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AlyaInk)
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
                        showTabs = false
                        showAssistant = !showAssistant
                        true
                    }
                    event.isCtrlPressed && event.key == Key.Comma -> {
                        showSettings = !showSettings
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
        val persistentTabs = maxWidth >= 1200.dp
        val sideAssistant = maxWidth >= 840.dp
        val showForward = maxWidth >= 520.dp
        val showTagline = maxWidth >= 640.dp
        val tagline = "A browser that listens."

        BackHandler(enabled = showSettings) { showSettings = false }
        BackHandler(enabled = showTabs) { showTabs = false }
        BackHandler(enabled = showAssistant) { showAssistant = false }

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

        Column(Modifier.fillMaxSize()) {
            TopBar(
                showTagline = showTagline,
                tagline = tagline,
                tabsCount = browser.tabs.size,
                showTabsButton = !persistentTabs,
                isSettingsOpen = showSettings,
                isListening = isListening,
                isSpeaking = isSpeaking,
                onTabsClick = {
                    showTabs = true
                    if (!sideAssistant) showAssistant = false
                },
                onSettingsClick = {
                    showTabs = false
                    showAssistant = false
                    showSettings = true
                },
            )

            AddressToolbar(
                activeTab = activeTab,
                address = address,
                isEditing = isEditingAddress,
                showForward = showForward,
                isListening = isListening,
                isAssistantOpen = showAssistant,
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
                    showTabs = false
                    showAssistant = !showAssistant
                },
            )

            Row(Modifier.weight(1f).fillMaxWidth()) {
                if (persistentTabs) {
                    VerticalTabRail(
                        tabs = browser.tabs,
                        activeId = activeId,
                        onSelect = browser::selectTab,
                        onClose = browser::closeTab,
                        onNewTab = { browser.openTab() },
                    )
                }

                Box(Modifier.weight(1f).fillMaxHeight()) {
                    if (isHome) {
                        AlyaHomeScreen(
                            modifier = Modifier.fillMaxSize(),
                            onSearch = { query ->
                                if (query.isNotBlank()) {
                                    isEditingAddress = false
                                    keyboard?.hide()
                                    onSubmit(query)
                                }
                            },
                            onOpenUrl = { url -> browser.navigate(activeId, url) },
                            onOpenAssistant = {
                                showTabs = false
                                showAssistant = true
                            },
                        )
                    } else {
                        WebContent(browser, activeId, Modifier.fillMaxSize())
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
        }

        if (!persistentTabs) {
            TabsOverlay(
                visible = showTabs,
                width = minOf(maxWidth * 0.88f, 340.dp),
                tabs = browser.tabs,
                activeId = activeId,
                onSelect = browser::selectTab,
                onClose = browser::closeTab,
                onNewTab = { browser.openTab() },
                onDismiss = { showTabs = false },
            )
        }

        SettingsOverlay(
            visible = showSettings,
            paletteId = paletteId,
            onPaletteChange = onPaletteChange,
            onDismiss = { showSettings = false },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Top application bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TopBar(
    showTagline: Boolean,
    tagline: String,
    tabsCount: Int,
    showTabsButton: Boolean,
    isSettingsOpen: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    onTabsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val border = AlyaBorder
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(AlyaPanel)
            .drawBehind {
                drawLine(
                    color = border,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LogoMark()
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "AlyaBrowser",
                color = AlyaTextPrime,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.1.sp,
                maxLines = 1,
            )
            if (showTagline) {
                Text(
                    text = tagline,
                    color = AlyaMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isListening) {
            StatusPill(text = "Listening", color = AlyaDanger)
            Spacer(Modifier.width(6.dp))
        } else if (isSpeaking) {
            StatusPill(text = "Speaking", color = AlyaTeal)
            Spacer(Modifier.width(6.dp))
        }

        if (showTabsButton) {
            TabsButton(count = tabsCount, onClick = onTabsClick)
            Spacer(Modifier.width(4.dp))
        }

        IconAction(
            description = "Settings",
            size = 40.dp,
            selected = isSettingsOpen,
            tint = if (isSettingsOpen) AlyaAccent else AlyaMuted,
            onClick = onSettingsClick,
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun LogoMark() {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(AlyaAccent),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "A",
            color = AlyaInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.14f), shape = CircleShape) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PulsingDot(color = color)
            Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TabsButton(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(36.dp)
            .semantics { contentDescription = "Open tabs, $count open" },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.Tab, null, Modifier.size(17.dp), tint = AlyaMuted)
            Text("$count", color = AlyaTextPrime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Address toolbar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AddressToolbar(
    activeTab: BrowserTab?,
    address: String,
    isEditing: Boolean,
    showForward: Boolean,
    isListening: Boolean,
    isAssistantOpen: Boolean,
    focusRequester: FocusRequester,
    onAddressChange: (String) -> Unit,
    onEditingChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onVoiceClick: () -> Unit,
    onAssistantClick: () -> Unit,
) {
    val border = AlyaBorder
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AlyaPanel)
            .drawBehind {
                drawLine(
                    color = border,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        IconAction(
            description = "Back",
            size = 40.dp,
            enabled = activeTab?.canGoBack == true,
            tint = if (activeTab?.canGoBack == true) AlyaTextPrime else AlyaMuted.copy(alpha = 0.35f),
            onClick = onBack,
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(20.dp))
        }

        if (showForward) {
            IconAction(
                description = "Forward",
                size = 40.dp,
                enabled = activeTab?.canGoForward == true,
                tint = if (activeTab?.canGoForward == true) AlyaTextPrime else AlyaMuted.copy(alpha = 0.35f),
                onClick = onForward,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(20.dp))
            }
        }

        AddressField(
            modifier = Modifier.weight(1f),
            address = address,
            title = activeTab?.title.orEmpty(),
            url = activeTab?.url.orEmpty(),
            isLoading = activeTab?.loading == true,
            progress = activeTab?.progress ?: 0,
            hasError = activeTab?.lastError != null,
            isEditing = isEditing,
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
            size = 40.dp,
            onClick = onReloadOrStop,
        ) {
            Crossfade(targetState = activeTab?.loading == true, label = "reloadStop") { loading ->
                Icon(
                    if (loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                    null,
                    Modifier.size(19.dp),
                    tint = AlyaTextPrime,
                )
            }
        }

        Surface(
            onClick = onSubmit,
            color = AlyaAccent,
            contentColor = AlyaInk,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .size(42.dp)
                .semantics { contentDescription = "Go to address" },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    null,
                    Modifier.size(20.dp),
                    tint = AlyaInk,
                )
            }
        }
    }
}

@Composable
private fun AddressField(
    modifier: Modifier,
    address: String,
    title: String,
    url: String,
    isLoading: Boolean,
    progress: Int,
    hasError: Boolean,
    isEditing: Boolean,
    isListening: Boolean,
    isAssistantOpen: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onEditingChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onVoiceClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onReload: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    var showPageInfo by remember { mutableStateOf(false) }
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
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AlyaElevated)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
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
            modifier = Modifier.fillMaxSize().padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box {
                IconAction(
                    description = "Page information",
                    size = 32.dp,
                    onClick = { showPageInfo = true },
                ) {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = AlyaAccent,
                        )
                        hasError -> Icon(Icons.Rounded.WarningAmber, null, Modifier.size(16.dp), tint = AlyaDanger)
                        url.isBlank() -> Icon(Icons.Rounded.Search, null, Modifier.size(16.dp), tint = AlyaMuted)
                        secure -> Icon(Icons.Rounded.Lock, null, Modifier.size(15.dp), tint = AlyaSuccess)
                        else -> Icon(Icons.Rounded.Public, null, Modifier.size(15.dp), tint = AlyaMuted)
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
                                secure -> "Secure HTTPS connection"
                                url.isBlank() -> "Start page"
                                else -> "Unencrypted HTTP connection"
                            },
                            color = when {
                                hasError -> AlyaDanger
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
                        focused = it.isFocused
                        onEditingChange(it.isFocused)
                    },
                singleLine = true,
                textStyle = TextStyle(
                    color = AlyaTextPrime,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(AlyaAccent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                decorationBox = { inner ->
                    Box {
                        if (address.isEmpty()) {
                            Text(
                                "Search with DuckDuckGo or enter an address",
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

            if (active && address.isNotEmpty()) {
                IconAction(
                    description = "Clear address",
                    size = 30.dp,
                    onClick = { onValueChange("") },
                ) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(15.dp), tint = AlyaMuted)
                }
            } else {
                IconAction(
                    description = if (isListening) "Stop listening" else "Voice search",
                    size = 30.dp,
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
                    description = if (isAssistantOpen) "Close Alya assistant" else "Ask Alya",
                    size = 30.dp,
                    selected = isAssistantOpen,
                    tint = if (isAssistantOpen) AlyaTeal else AlyaMuted,
                    onClick = onAssistantClick,
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(15.dp))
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
    Box(modifier.background(AlyaInk)) {
        key(activeId) {
            AndroidView(
                factory = { browser.webViewFor(activeId) },
                modifier = Modifier.fillMaxSize(),
                onRelease = { browser.detachWebView(activeId) },
            )
        }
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
//  Vertical tabs
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TabsOverlay(
    visible: Boolean,
    width: Dp,
    tabs: List<BrowserTab>,
    activeId: Long,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    onNewTab: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(300, easing = FastOutSlowInEasing),
            ) + fadeIn(tween(200)),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(220, easing = FastOutLinearInEasing),
            ) + fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            TabsPanel(
                tabs = tabs,
                activeId = activeId,
                onSelect = onSelect,
                onClose = onClose,
                onNewTab = onNewTab,
                onDismiss = onDismiss,
                modifier = Modifier
                    .width(width)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun TabsPanel(
    tabs: List<BrowserTab>,
    activeId: Long,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    onNewTab: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp))
            .background(AlyaPanel)
            .border(
                width = 1.dp,
                color = AlyaBorder,
                shape = RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp),
            )
            .padding(top = 12.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Tabs", color = AlyaTextPrime, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            CountBadge(tabs.size)
            Spacer(Modifier.weight(1f))
            IconAction(
                description = "New tab",
                size = 34.dp,
                tint = AlyaAccent,
                onClick = onNewTab,
            ) {
                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
            }
            Spacer(Modifier.width(2.dp))
            IconAction(
                description = "Close tabs panel",
                size = 34.dp,
                onClick = onDismiss,
            ) {
                Icon(Icons.Rounded.Close, null, Modifier.size(18.dp), tint = AlyaMuted)
            }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = AlyaBorder.copy(alpha = 0.6f))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(tabs, key = { it.id }) { tab ->
                TabRowItem(
                    tab = tab,
                    selected = tab.id == activeId,
                    onSelect = { onSelect(tab.id) },
                    onClose = { onClose(tab.id) },
                )
            }
        }

        NewTabButton(
            onClick = onNewTab,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        )
    }
}

@Composable
private fun VerticalTabRail(
    tabs: List<BrowserTab>,
    activeId: Long,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    onNewTab: () -> Unit,
) {
    val border = AlyaBorder
    Column(
        modifier = Modifier
            .width(64.dp)
            .fillMaxHeight()
            .background(AlyaPanel)
            .drawBehind {
                drawLine(
                    color = border,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CountBadge(tabs.size)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(tabs, key = { it.id }) { tab ->
                RailTabButton(
                    tab = tab,
                    selected = tab.id == activeId,
                    onSelect = { onSelect(tab.id) },
                    onClose = { onClose(tab.id) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        IconAction(
            description = "New tab",
            size = 44.dp,
            tint = AlyaAccent,
            onClick = onNewTab,
        ) {
            Icon(Icons.Rounded.Add, null, Modifier.size(20.dp))
        }
    }
}

@Composable
private fun RailTabButton(
    tab: BrowserTab,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) AlyaAccentSoft else Color.Transparent,
        animationSpec = tween(160),
        label = "railTabBackground",
    )
    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(background)
                .clickable(onClick = onSelect)
                .semantics {
                    contentDescription = if (selected) {
                        "Current tab: ${tab.title}"
                    } else {
                        "Switch to ${tab.title}"
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .width(3.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(AlyaAccent),
                )
            }
            TabFavicon(tab = tab, selected = selected, size = 26.dp)
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AlyaPanel)
                    .border(1.dp, AlyaBorder, CircleShape)
                    .clickable(onClick = onClose)
                    .semantics { contentDescription = "Close ${tab.title}" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Close, null, Modifier.size(12.dp), tint = AlyaMuted)
            }
        }
    }
}

@Composable
private fun TabFavicon(tab: BrowserTab, selected: Boolean, size: Dp) {
    val bitmap = remember(tab.favicon) { tab.favicon?.asImageBitmap() }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) Color.Transparent else AlyaElevated),
        contentAlignment = Alignment.Center,
    ) {
        when {
            tab.loading -> CircularProgressIndicator(
                modifier = Modifier.size(size * 0.55f),
                strokeWidth = 2.dp,
                color = if (selected) AlyaAccent else AlyaMuted,
            )

            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(2.dp),
                contentScale = ContentScale.Fit,
            )

            else -> Text(
                text = initialFor(tab),
                color = if (selected) AlyaAccent else AlyaMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TabRowItem(
    tab: BrowserTab,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) AlyaAccentSoft else Color.Transparent,
        animationSpec = tween(180),
        label = "tabBackground",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(onClick = onSelect)
            .padding(start = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(if (selected) AlyaAccent else Color.Transparent),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) AlyaAccentSoft else AlyaElevated),
            contentAlignment = Alignment.Center,
        ) {
            TabFavicon(tab = tab, selected = selected, size = 28.dp)
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tab.title.ifBlank { "New tab" },
                color = if (selected) AlyaTextPrime else AlyaMuted,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = hostOf(tab.url).ifBlank { "Start page" },
                color = AlyaMuted.copy(alpha = 0.75f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconAction(
            description = "Close ${tab.title}",
            size = 30.dp,
            onClick = onClose,
        ) {
            Icon(Icons.Rounded.Close, null, Modifier.size(14.dp), tint = AlyaMuted)
        }
    }
}

@Composable
private fun NewTabButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(11.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
        modifier = modifier.height(40.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Rounded.Add, null, Modifier.size(16.dp), tint = AlyaAccent)
            Spacer(Modifier.width(7.dp))
            Text("New tab", color = AlyaTextPrime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CountBadge(count: Int) {
    Surface(color = AlyaAccentSoft, shape = CircleShape) {
        Text(
            text = "$count",
            color = AlyaAccent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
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
            "Stored locally on this device. Leave blank to use local preview mode.",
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
private fun IconAction(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    enabled: Boolean = true,
    selected: Boolean = false,
    tint: Color = if (selected) AlyaAccent else AlyaMuted,
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iconActionScale",
    )
    val background by animateColorAsState(
        targetValue = when {
            !enabled -> Color.Transparent
            pressed -> AlyaSurface2
            hovered -> AlyaElevated.copy(alpha = 0.85f)
            selected -> AlyaAccentSoft
            else -> Color.Transparent
        },
        animationSpec = tween(140),
        label = "iconActionBackground",
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        color = background,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .size(size)
            .scale(scale)
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides tint,
            ) {
                icon()
            }
        }
    }
}

@Composable
private fun PulsingDot(color: Color) {
    val inf = rememberInfiniteTransition(label = "pulseDot")
    val alpha by inf.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        label = "pulseDotAlpha",
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    Box(
        Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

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

private fun hostOf(url: String): String = runCatching {
    Uri.parse(url).host
}.getOrNull()?.takeIf { it.isNotBlank() }.orEmpty()

private fun initialFor(tab: BrowserTab): String {
    if (tab.url.isBlank()) return "A"
    val source = hostOf(tab.url).ifBlank { tab.title }.ifBlank { "•" }
    return source.firstOrNull()?.uppercaseChar()?.toString() ?: "•"
}
