package com.alya.browser.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.East
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.alya.browser.ai.AiConfig
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.browser.ScrollDirection
import com.alya.browser.browser.ScrollSpeed
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentGlow
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTeal
import com.alya.browser.ui.theme.AlyaTealDim
import com.alya.browser.ui.theme.AlyaTextPrime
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
//  Root BrowserScreen
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun BrowserScreen(
    browser: BrowserSessionHost,
    voiceStatus: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    ttsEnabled: Boolean,
    assistantEntries: List<AssistantEntry>,
    isAiBusy: Boolean,
    aiConfig: AiConfig,
    onVoiceClick: () -> Unit,
    onToggleTts: () -> Unit,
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
                        isEditingAddress = true; focusRequester.requestFocus(); true
                    }
                    event.isCtrlPressed && event.key == Key.T -> { browser.openTab(); true }
                    event.isCtrlPressed && event.key == Key.W -> { browser.closeTab(activeId); true }
                    event.isCtrlPressed && event.key == Key.R -> { browser.reload(activeId); true }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.A -> {
                        browser.toggleAutoScroll(); true
                    }
                    event.isCtrlPressed && event.isShiftPressed && event.key == Key.S -> {
                        showAssistant = !showAssistant; true
                    }
                    event.isAltPressed && event.key == Key.DirectionLeft -> { browser.goBack(activeId); true }
                    event.isAltPressed && event.key == Key.DirectionRight -> { browser.goForward(activeId); true }
                    else -> false
                }
            },
    ) {
        val expanded = maxWidth >= 700.dp
        val wideSidePane = maxWidth >= 860.dp

        Column(Modifier.fillMaxSize()) {
            // ── Toolbar ──────────────────────────────────────────────────────
            Toolbar(
                browser = browser,
                activeId = activeId,
                expanded = expanded,
                address = address,
                isListening = isListening,
                isSpeaking = isSpeaking,
                ttsEnabled = ttsEnabled,
                isAssistantOpen = showAssistant,
                voiceStatus = voiceStatus,
                focusRequester = focusRequester,
                onAddressChange = { address = it; isEditingAddress = true },
                onSubmitAddress = submitAddress,
                onVoiceClick = onVoiceClick,
                onToggleAssistant = { showAssistant = !showAssistant },
            )

            // ── Web content + optional assistant pane ────────────────────────
            if (wideSidePane) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    WebContent(browser, activeId, Modifier.weight(1f).fillMaxHeight())
                    AnimatedVisibility(
                        visible = showAssistant,
                        enter = slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(360, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(280)),
                        exit = slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(280, easing = FastOutLinearInEasing),
                        ) + fadeOut(tween(220)),
                    ) {
                        AssistantPane(
                            modifier = Modifier.width(360.dp).fillMaxHeight(),
                            entries = assistantEntries,
                            isBusy = isAiBusy,
                            ttsEnabled = ttsEnabled,
                            isAutoScrolling = browser.isAutoScrolling,
                            autoScrollSpeed = browser.autoScrollSpeed,
                            aiConfig = aiConfig,
                            onToggleTts = onToggleTts,
                            onScrollSpeedChange = { browser.startAutoScroll(it) },
                            onToggleAutoScroll = { browser.toggleAutoScroll() },
                            onPrompt = onAssistantPrompt,
                            onSaveConfig = onSaveAiConfig,
                            onClose = { showAssistant = false },
                        )
                    }
                }
            } else {
                CompactContentArea(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    browser = browser,
                    activeId = activeId,
                    showAssistant = showAssistant,
                    assistantEntries = assistantEntries,
                    isAiBusy = isAiBusy,
                    ttsEnabled = ttsEnabled,
                    aiConfig = aiConfig,
                    onToggleTts = onToggleTts,
                    onAssistantPrompt = onAssistantPrompt,
                    onSaveAiConfig = onSaveAiConfig,
                    onClose = { showAssistant = false },
                )
            }
        }
    }
}

// Compact layout (< 860 dp wide): WebView + bottom-sheet assistant.
// Extracted to its own composable so AnimatedVisibility resolves to the
// top-level overload rather than the ColumnScope extension.
@Composable
private fun CompactContentArea(
    modifier: Modifier = Modifier,
    browser: BrowserSessionHost,
    activeId: Long,
    showAssistant: Boolean,
    assistantEntries: List<AssistantEntry>,
    isAiBusy: Boolean,
    ttsEnabled: Boolean,
    aiConfig: AiConfig,
    onToggleTts: () -> Unit,
    onAssistantPrompt: (String) -> Unit,
    onSaveAiConfig: (AiConfig) -> Unit,
    onClose: () -> Unit,
) {
    Box(modifier = modifier) {
        WebContent(browser, activeId, Modifier.fillMaxSize())
        AnimatedVisibility(
            visible = showAssistant,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            enter = expandVertically(
                animationSpec = tween(360, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Bottom,
            ) + fadeIn(tween(280)),
            exit = shrinkVertically(
                animationSpec = tween(280, easing = FastOutLinearInEasing),
                shrinkTowards = Alignment.Bottom,
            ) + fadeOut(tween(220)),
        ) {
            AssistantPane(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.72f),
                entries = assistantEntries,
                isBusy = isAiBusy,
                ttsEnabled = ttsEnabled,
                isAutoScrolling = browser.isAutoScrolling,
                autoScrollSpeed = browser.autoScrollSpeed,
                aiConfig = aiConfig,
                onToggleTts = onToggleTts,
                onScrollSpeedChange = { browser.startAutoScroll(it) },
                onToggleAutoScroll = { browser.toggleAutoScroll() },
                onPrompt = onAssistantPrompt,
                onSaveConfig = onSaveAiConfig,
                onClose = onClose,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Toolbar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun Toolbar(
    browser: BrowserSessionHost,
    activeId: Long,
    expanded: Boolean,
    address: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    ttsEnabled: Boolean,
    isAssistantOpen: Boolean,
    voiceStatus: String,
    focusRequester: FocusRequester,
    onAddressChange: (String) -> Unit,
    onSubmitAddress: () -> Unit,
    onVoiceClick: () -> Unit,
    onToggleAssistant: () -> Unit,
) {
    val activeTab = browser.activeTab
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AlyaPanel)
            .drawBehind {
                // subtle bottom glow line
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, AlyaAccent.copy(alpha = 0.35f), Color.Transparent),
                    ),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.5f,
                )
            }
            .padding(horizontal = if (expanded) 20.dp else 10.dp)
            .padding(top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // ── Brand row (expanded only) ────────────────────────────────────────
        if (expanded) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Pulsing dot + wordmark
                val pulseAnim = rememberInfiniteTransition(label = "pulse")
                val pulseAlpha by pulseAnim.animateFloat(
                    initialValue = 0.5f, targetValue = 1f, label = "pulseAlpha",
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                )
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AlyaAccent.copy(alpha = pulseAlpha)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "ALYABROWSER",
                    color = AlyaAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.5.sp,
                )
                Spacer(Modifier.width(10.dp))
                Text("A browser that listens.", color = AlyaMuted, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    "Ctrl+L  •  Ctrl+Shift+A  •  Ctrl+Shift+S",
                    color = AlyaMuted.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                )
            }
        }

        // ── Tab strip ────────────────────────────────────────────────────────
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            state = rememberLazyListState(),
        ) {
            items(browser.tabs, key = { it.id }) { tab ->
                TabChip(
                    title = tab.title,
                    isLoading = tab.loading,
                    selected = tab.id == activeId,
                    onSelect = { browser.selectTab(tab.id) },
                    onClose = { browser.closeTab(tab.id) },
                )
            }
            item {
                GlassButton(
                    icon = { Icon(Icons.Rounded.Add, null, Modifier.size(16.dp), tint = AlyaMuted) },
                    description = "New tab",
                    onClick = { browser.openTab() },
                )
            }
        }

        // ── Nav row ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Back
            GlassButton(
                icon = {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(18.dp),
                        tint = if (activeTab?.canGoBack == true) AlyaTextPrime else AlyaMuted.copy(0.4f))
                },
                description = "Back",
                enabled = activeTab?.canGoBack == true,
                onClick = { browser.goBack(activeId) },
            )
            // Forward (expanded only)
            if (expanded) {
                GlassButton(
                    icon = {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp),
                            tint = if (activeTab?.canGoForward == true) AlyaTextPrime else AlyaMuted.copy(0.4f))
                    },
                    description = "Forward",
                    enabled = activeTab?.canGoForward == true,
                    onClick = { browser.goForward(activeId) },
                )
            }
            // Reload / Stop
            GlassButton(
                icon = {
                    Crossfade(activeTab?.loading == true, label = "reloadStop") { loading ->
                        if (loading)
                            Icon(Icons.Rounded.Close, null, Modifier.size(18.dp), tint = AlyaTextPrime)
                        else
                            Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp), tint = AlyaTextPrime)
                    }
                },
                description = if (activeTab?.loading == true) "Stop loading" else "Reload",
                onClick = {
                    if (activeTab?.loading == true) browser.stopLoading(activeId)
                    else browser.reload(activeId)
                },
            )

            // ── Address bar ────────────────────────────────────────────────
            AddressBar(
                modifier = Modifier.weight(1f),
                address = address,
                isLoading = activeTab?.loading == true,
                progress = activeTab?.progress ?: 0,
                focusRequester = focusRequester,
                onValueChange = onAddressChange,
                onSubmit = onSubmitAddress,
            )

            // ── Scroll down ────────────────────────────────────────────────
            if (expanded) {
                GlassButton(
                    icon = {
                        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(20.dp), tint = AlyaMuted)
                    },
                    description = "Scroll down",
                    onClick = { browser.scroll(activeId, ScrollDirection.DOWN) },
                )
                // Auto-scroll with animated glow when active
                val autoGlow by animateColorAsState(
                    if (browser.isAutoScrolling) AlyaAccentGlow else Color.Transparent,
                    tween(400), label = "autoGlow",
                )
                GlassButton(
                    icon = {
                        Icon(
                            if (browser.isAutoScrolling) Icons.Rounded.StopCircle else Icons.Rounded.AutoMode,
                            null,
                            Modifier.size(18.dp),
                            tint = if (browser.isAutoScrolling) AlyaAccent else AlyaMuted,
                        )
                    },
                    description = if (browser.isAutoScrolling) "Stop auto-scroll" else "Start auto-scroll",
                    glowColor = autoGlow,
                    selected = browser.isAutoScrolling,
                    onClick = { browser.toggleAutoScroll() },
                )
            }

            // ── Mic button ─────────────────────────────────────────────────
            MicButton(isListening = isListening, isSpeaking = isSpeaking, onClick = onVoiceClick)

            // ── AI Assistant toggle ─────────────────────────────────────────
            val aiGlow by animateColorAsState(
                if (isAssistantOpen) AlyaTealDim.copy(alpha = 0.5f) else Color.Transparent,
                tween(400), label = "aiGlow",
            )
            GlassButton(
                icon = {
                    Icon(
                        Icons.Rounded.SmartToy, null, Modifier.size(18.dp),
                        tint = if (isAssistantOpen) AlyaTeal else AlyaMuted,
                    )
                },
                description = if (isAssistantOpen) "Hide AI assistant" else "Show AI assistant",
                selected = isAssistantOpen,
                glowColor = aiGlow,
                onClick = onToggleAssistant,
            )

            // ── Go ─────────────────────────────────────────────────────────
            if (expanded) {
                Surface(
                    onClick = onSubmitAddress,
                    color = AlyaAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .semantics { contentDescription = "Go to address" },
                ) {
                    Box(
                        Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.East, null, Modifier.size(14.dp), tint = AlyaInk)
                            Text("Go", color = AlyaInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── Status bar ────────────────────────────────────────────────────────
        val showStatus = !expanded ||
            voiceStatus != "Ready when you are" ||
            browser.isAutoScrolling ||
            isListening ||
            isSpeaking
        AnimatedVisibility(visible = showStatus) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val statusColor by animateColorAsState(
                    when {
                        isListening -> AlyaAccent
                        isSpeaking -> AlyaTeal
                        else -> AlyaMuted.copy(0.7f)
                    },
                    tween(300), label = "statusColor",
                )
                // Mic wave icon if listening
                if (isListening) {
                    WaveformBadge()
                } else if (isSpeaking) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, Modifier.size(13.dp), tint = AlyaTeal)
                }
                Text(voiceStatus, color = statusColor, fontSize = 11.sp)
                if (browser.isAutoScrolling) {
                    Spacer(Modifier.width(0.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(13.dp), tint = AlyaAccent)
                        Text(
                            "Auto-scroll · ${browser.autoScrollSpeed.label}",
                            color = AlyaAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Address bar with animated progress fill
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AddressBar(
    modifier: Modifier,
    address: String,
    isLoading: Boolean,
    progress: Int,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        if (focused) AlyaAccent.copy(alpha = 0.7f) else AlyaBorder.copy(alpha = 0.6f),
        tween(250), label = "addrBorder",
    )
    val progressFraction by animateFloatAsState(
        if (isLoading) progress / 100f else 0f,
        tween(300), label = "progress",
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AlyaElevated)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .drawBehind {
                // loading progress fill
                if (progressFraction > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(AlyaAccent.copy(alpha = 0.18f), AlyaAccent.copy(alpha = 0.08f)),
                        ),
                        size = size.copy(width = size.width * progressFraction),
                    )
                    drawLine(
                        color = AlyaAccent.copy(alpha = 0.6f),
                        start = Offset(size.width * progressFraction, 0f),
                        end = Offset(size.width * progressFraction, size.height),
                        strokeWidth = 2f,
                    )
                }
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Search, null, Modifier.size(16.dp), tint = AlyaAccent.copy(0.8f))
            BasicTextField(
                value = address,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused },
                singleLine = true,
                textStyle = TextStyle(color = AlyaTextPrime, fontSize = 13.5.sp),
                cursorBrush = SolidColor(AlyaAccent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                decorationBox = { inner ->
                    Box {
                        if (address.isEmpty()) {
                            Text("Search or enter an address", color = AlyaMuted.copy(0.6f), fontSize = 13.sp)
                        }
                        inner()
                    }
                },
            )
            if (address.isNotEmpty()) {
                GlassButton(
                    icon = { Icon(Icons.Rounded.Close, null, Modifier.size(13.dp), tint = AlyaMuted) },
                    description = "Clear address",
                    size = 28.dp,
                    cornerRadius = 8.dp,
                    onClick = { onValueChange("") },
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Mic button with pulse ring animation
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MicButton(isListening: Boolean, isSpeaking: Boolean, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "micPulse")
    val pulse by inf.animateFloat(
        initialValue = 1f, targetValue = 1.35f, label = "micScale",
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val ringAlpha by inf.animateFloat(
        initialValue = 0.6f, targetValue = 0f, label = "micAlpha",
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
        // pulsing ring
        if (isListening) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(AlyaAccent.copy(alpha = ringAlpha * 0.4f))
                    .drawBehind {
                        drawCircle(
                            color = AlyaAccent.copy(alpha = ringAlpha * 0.7f),
                            style = Stroke(width = 2f),
                        )
                    },
            )
        }
        Surface(
            onClick = onClick,
            color = when {
                isListening -> AlyaAccent.copy(alpha = 0.18f)
                isSpeaking  -> AlyaTeal.copy(alpha = 0.18f)
                else        -> AlyaElevated
            },
            shape = CircleShape,
            modifier = Modifier
                .size(38.dp)
                .border(1.dp, if (isListening) AlyaAccent.copy(0.7f) else AlyaBorder, CircleShape)
                .semantics { contentDescription = if (isListening) "Stop voice input" else "Speak" },
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                when {
                    isListening -> Icon(Icons.Rounded.Stop, null, Modifier.size(18.dp), tint = AlyaAccent)
                    isSpeaking  -> Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, Modifier.size(18.dp), tint = AlyaTeal)
                    else        -> Icon(Icons.Rounded.Mic, null, Modifier.size(18.dp), tint = AlyaMuted)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Web content
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WebContent(browser: BrowserSessionHost, activeId: Long, modifier: Modifier) {
    Box(modifier.background(Color.White)) {
        key(activeId) {
            AndroidView(
                factory = { browser.webViewFor(activeId) },
                modifier = Modifier.fillMaxSize(),
                onRelease = { browser.detachWebView(activeId) },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  AI Assistant Pane
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AssistantPane(
    modifier: Modifier,
    entries: List<AssistantEntry>,
    isBusy: Boolean,
    ttsEnabled: Boolean,
    isAutoScrolling: Boolean,
    autoScrollSpeed: ScrollSpeed,
    aiConfig: AiConfig,
    onToggleTts: () -> Unit,
    onScrollSpeedChange: (ScrollSpeed) -> Unit,
    onToggleAutoScroll: () -> Unit,
    onPrompt: (String) -> Unit,
    onSaveConfig: (AiConfig) -> Unit,
    onClose: () -> Unit,
) {
    var promptText by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var apiKeyInput by remember(aiConfig.apiKey) { mutableStateOf(aiConfig.apiKey) }
    var modelInput by remember(aiConfig.model) { mutableStateOf(aiConfig.model) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(entries.size) {
        if (entries.isNotEmpty()) {
            scope.launch { listState.animateScrollToItem(entries.lastIndex) }
        }
    }

    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(AlyaPanel, AlyaInk.copy(alpha = 0.97f))),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(AlyaBorder.copy(0.8f), AlyaBorder.copy(0.3f)),
                ),
                shape = RoundedCornerShape(0.dp),
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // ── Header ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.SmartToy, null, Modifier.size(16.dp), tint = AlyaTeal)
            Spacer(Modifier.width(7.dp))
            Text(
                "ALYA ASSISTANT",
                color = AlyaTeal,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.weight(1f))
            GlassButton(
                icon = {
                    Icon(
                        if (ttsEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        null, Modifier.size(15.dp),
                        tint = if (ttsEnabled) AlyaTeal else AlyaMuted,
                    )
                },
                description = "Toggle spoken responses",
                selected = ttsEnabled,
                size = 32.dp,
                cornerRadius = 10.dp,
                onClick = onToggleTts,
            )
            Spacer(Modifier.width(4.dp))
            GlassButton(
                icon = {
                    Icon(Icons.Rounded.Settings, null, Modifier.size(15.dp),
                        tint = if (showSettings) AlyaAccent else AlyaMuted)
                },
                description = "AI settings",
                selected = showSettings,
                size = 32.dp,
                cornerRadius = 10.dp,
                onClick = { showSettings = !showSettings },
            )
            Spacer(Modifier.width(4.dp))
            GlassButton(
                icon = { Icon(Icons.Rounded.Close, null, Modifier.size(15.dp), tint = AlyaMuted) },
                description = "Close assistant",
                size = 32.dp,
                cornerRadius = 10.dp,
                onClick = onClose,
            )
        }

        // ── Settings panel ───────────────────────────────────────────────────
        AnimatedVisibility(
            visible = showSettings,
            enter = expandVertically(tween(280, easing = FastOutSlowInEasing)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(220, easing = FastOutLinearInEasing)) + fadeOut(tween(180)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AlyaElevated)
                    .border(1.dp, AlyaBorder.copy(0.5f), RoundedCornerShape(14.dp))
                    .padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text("OpenRouter", color = AlyaTextPrime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Stored locally only. Leave blank for local preview mode.",
                    color = AlyaMuted, fontSize = 11.sp,
                )
                AlyaTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    placeholder = "OpenRouter API Key (sk-or-…)",
                    obscure = true,
                )
                AlyaTextField(
                    value = modelInput,
                    onValueChange = { modelInput = it },
                    placeholder = AiConfig.DEFAULT_MODEL,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Surface(
                        onClick = {
                            onSaveConfig(AiConfig(apiKey = apiKeyInput.trim(), model = modelInput.trim()))
                            showSettings = false
                        },
                        color = AlyaAccent,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            "Save",
                            Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            color = AlyaInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // ── Quick action chips ───────────────────────────────────────────────
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                QuickChip("Summarize") { onPrompt("Summarize this webpage") }
            }
            item {
                QuickChip("Translate→Nepali") { onPrompt("Translate this page into Nepali") }
            }
            item {
                QuickChip(
                    label = if (isAutoScrolling) "Stop scroll" else "Auto-scroll",
                    accent = isAutoScrolling,
                    onClick = onToggleAutoScroll,
                )
            }
        }

        // ── Speed row ────────────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(13.dp), tint = AlyaMuted)
            Text("Speed:", color = AlyaMuted, fontSize = 11.sp)
            ScrollSpeed.entries.forEach { speed ->
                val active = autoScrollSpeed == speed && isAutoScrolling
                QuickChip(label = speed.label, accent = active, onClick = { onScrollSpeedChange(speed) })
            }
        }

        // ── Chat list ────────────────────────────────────────────────────────
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AlyaInk)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (entries.isEmpty()) {
                item {
                    Text(
                        "Try: \"Summarize this webpage\", \"Translate to Nepali\", \"Turn on auto-scroll\", or \"Open GitHub\".",
                        color = AlyaMuted.copy(0.7f), fontSize = 12.sp,
                    )
                }
            }
            items(entries, key = { it.id }) { entry ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.94f),
                ) {
                    ChatBubble(entry)
                }
            }
            if (isBusy) {
                item {
                    ThinkingIndicator()
                }
            }
        }

        // ── Prompt input ─────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(AlyaElevated)
                .border(1.dp, AlyaBorder.copy(0.6f), RoundedCornerShape(13.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = promptText,
                onValueChange = { promptText = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = AlyaTextPrime, fontSize = 13.sp),
                cursorBrush = SolidColor(AlyaTeal),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val t = promptText.trim()
                    if (t.isNotEmpty()) { promptText = ""; onPrompt(t) }
                }),
                decorationBox = { inner ->
                    Box {
                        if (promptText.isEmpty()) Text("Ask Alya or run a command…", color = AlyaMuted.copy(0.5f), fontSize = 12.sp)
                        inner()
                    }
                },
            )
            Spacer(Modifier.width(6.dp))
            Surface(
                onClick = {
                    val t = promptText.trim()
                    if (t.isNotEmpty()) { promptText = ""; onPrompt(t) }
                },
                color = if (promptText.isNotBlank()) AlyaTeal else AlyaSurface2,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send, null, Modifier.size(15.dp),
                        tint = if (promptText.isNotBlank()) AlyaInk else AlyaMuted,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Chat bubble
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ChatBubble(entry: AssistantEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = if (entry.fromUser) 14.dp else 4.dp,
                    topEnd = if (entry.fromUser) 4.dp else 14.dp,
                    bottomStart = 14.dp,
                    bottomEnd = 14.dp,
                ),
            )
            .background(
                when {
                    entry.fromUser -> AlyaElevated
                    else -> AlyaPanel
                },
            )
            .border(
                1.dp,
                if (entry.fromUser) AlyaBorder.copy(0.4f) else AlyaTealDim.copy(0.3f),
                RoundedCornerShape(
                    topStart = if (entry.fromUser) 14.dp else 4.dp,
                    topEnd = if (entry.fromUser) 4.dp else 14.dp,
                    bottomStart = 14.dp,
                    bottomEnd = 14.dp,
                ),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .animateContentSize(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (!entry.fromUser) {
                Icon(Icons.Rounded.SmartToy, null, Modifier.size(11.dp), tint = AlyaTeal.copy(0.9f))
            }
            Text(
                if (entry.fromUser) "You" else "Alya",
                color = if (entry.fromUser) AlyaAccent.copy(0.9f) else AlyaTeal.copy(0.9f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(entry.text, color = AlyaTextPrime, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Thinking / busy indicator
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ThinkingIndicator() {
    val inf = rememberInfiniteTransition(label = "thinking")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.padding(4.dp),
    ) {
        Icon(Icons.Rounded.MoreHoriz, null, Modifier.size(14.dp), tint = AlyaAccent)
        Text("Alya is thinking…", color = AlyaAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        // animated dots
        repeat(3) { i ->
            val alpha by inf.animateFloat(
                initialValue = 0.2f, targetValue = 1f, label = "dot$i",
                animationSpec = infiniteRepeatable(
                    tween(600, delayMillis = i * 150, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                ),
            )
            Box(
                Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(AlyaAccent.copy(alpha = alpha)),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Tab chip
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TabChip(
    title: String,
    isLoading: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val bg by animateColorAsState(
        if (selected) AlyaElevated else Color.Transparent,
        tween(200), label = "tabBg",
    )
    val borderAlpha by animateFloatAsState(
        if (selected) 0.5f else 0f, tween(200), label = "tabBorder",
    )

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, AlyaBorder.copy(alpha = borderAlpha), RoundedCornerShape(10.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onSelect)
                .padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // loading spinner vs dot
            if (isLoading && selected) {
                val inf = rememberInfiniteTransition(label = "tabSpin")
                val angle by inf.animateFloat(
                    0f, 360f, label = "spinAngle",
                    animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
                )
                Box(
                    Modifier.size(7.dp).drawBehind {
                        drawArc(
                            color = AlyaAccent,
                            startAngle = angle,
                            sweepAngle = 240f,
                            useCenter = false,
                            style = Stroke(width = 2f),
                        )
                    },
                )
            } else {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (selected) AlyaAccent else AlyaMuted.copy(0.4f)),
                )
            }
            Text(
                title.take(22),
                color = if (selected) AlyaTextPrime else AlyaMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onClose)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, null, Modifier.size(12.dp), tint = AlyaMuted.copy(0.6f))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Reusable glass button
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun GlassButton(
    icon: @Composable () -> Unit,
    description: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    glowColor: Color = Color.Transparent,
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.90f else 1f,
        spring(stiffness = Spring.StiffnessMediumLow), label = "btnScale",
    )
    val bgColor by animateColorAsState(
        when {
            !enabled -> Color.Transparent
            pressed  -> AlyaSurface2
            hovered  -> AlyaElevated.copy(alpha = 0.8f)
            selected -> AlyaSurface2
            else     -> AlyaElevated
        },
        tween(150), label = "btnBg",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        color = Color.Transparent,
        shape = RoundedCornerShape(cornerRadius),
        modifier = Modifier
            .scale(scale)
            .size(size)
            .background(bgColor, RoundedCornerShape(cornerRadius))
            .then(
                if (glowColor != Color.Transparent)
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = glowColor,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx()),
                        )
                    } else Modifier,
            )
            .border(
                1.dp,
                if (selected) AlyaAccent.copy(0.35f) else AlyaBorder.copy(0.4f),
                RoundedCornerShape(cornerRadius),
            )
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            icon()
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Quick chip (assistant pane)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun QuickChip(label: String, accent: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (accent) AlyaAccent.copy(0.15f) else AlyaElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .height(30.dp)
            .border(
                1.dp,
                if (accent) AlyaAccent.copy(0.5f) else AlyaBorder.copy(0.5f),
                RoundedCornerShape(10.dp),
            ),
    ) {
        Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                label, color = if (accent) AlyaAccent else AlyaMuted,
                fontSize = 11.sp, fontWeight = if (accent) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Alya text field (settings)
// ─────────────────────────────────────────────────────────────────────────────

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
            .border(1.dp, AlyaBorder.copy(0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (obscure && value.isNotEmpty()) PasswordVisualTransformation() else
                androidx.compose.ui.text.input.VisualTransformation.None,
            textStyle = TextStyle(color = AlyaTextPrime, fontSize = 12.sp),
            cursorBrush = SolidColor(AlyaAccent),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Text(placeholder, color = AlyaMuted.copy(0.5f), fontSize = 12.sp)
                    inner()
                }
            },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Animated waveform badge (listening indicator)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WaveformBadge() {
    val inf = rememberInfiniteTransition(label = "wave")
    val time by inf.animateFloat(
        0f, (2 * PI).toFloat(), label = "waveTime",
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val heights = listOf(0.4f, 0.8f, 1f, 0.6f, 0.9f)
        heights.forEachIndexed { i, base ->
            val h = (base * (0.6f + 0.4f * sin(time + i * 0.8f))).coerceAtLeast(0.15f)
            Box(
                Modifier
                    .width(2.dp)
                    .height((14 * h).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(AlyaAccent.copy(alpha = 0.85f)),
            )
        }
    }
}
