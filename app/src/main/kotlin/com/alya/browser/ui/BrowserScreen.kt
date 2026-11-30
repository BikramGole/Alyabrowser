package com.alya.browser.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.alya.browser.ai.AiConfig
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.browser.ScrollDirection
import com.alya.browser.browser.ScrollSpeed

data class AssistantEntry(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
)

private val Ink = Color(0xFF111416)
private val Panel = Color(0xFF1B2022)
private val Elevated = Color(0xFF252B2D)
private val Accent = Color(0xFFE7A37A)
private val Secondary = Color(0xFF9AC5B6)
private val Muted = Color(0xFF9BA4A4)
private val TextPrimary = Color(0xFFF2F0EA)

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
    var address by remember(activeId) { mutableStateOf(activeTab?.url.orEmpty()) }
    var isEditingAddress by remember(activeId) { mutableStateOf(false) }
    var showAssistant by remember { mutableStateOf(false) }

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
            .background(Ink)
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
        val expanded = maxWidth >= 700.dp
        val wideSidePane = maxWidth >= 840.dp

        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Panel)
                    .padding(horizontal = if (expanded) 20.dp else 10.dp)
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                if (expanded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "ALYA",
                            color = Accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("A browser that listens.", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Ctrl+L Address  •  Ctrl+Shift+A Auto-scroll  •  Ctrl+Shift+S AI",
                            color = Muted,
                            fontSize = 11.sp,
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(browser.tabs, key = { it.id }) { tab ->
                        TabChip(
                            title = tab.title,
                            selected = tab.id == activeId,
                            onSelect = { browser.selectTab(tab.id) },
                            onClose = { browser.closeTab(tab.id) },
                        )
                    }
                    item {
                        SmallButton(label = "+", description = "New tab", onClick = { browser.openTab() })
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallButton("‹", "Back", enabled = activeTab?.canGoBack == true) {
                        browser.goBack(activeId)
                    }
                    if (expanded) {
                        SmallButton("›", "Forward", enabled = activeTab?.canGoForward == true) {
                            browser.goForward(activeId)
                        }
                    }
                    SmallButton(
                        if (activeTab?.loading == true) "×" else "↻",
                        if (activeTab?.loading == true) "Stop loading" else "Reload",
                    ) {
                        if (activeTab?.loading == true) browser.stopLoading(activeId)
                        else browser.reload(activeId)
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Elevated)
                            .padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("⌕", color = Accent, fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(
                            value = address,
                            onValueChange = {
                                address = it
                                isEditingAddress = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                            singleLine = true,
                            textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Go,
                            ),
                            keyboardActions = KeyboardActions(onGo = { submitAddress() }),
                            decorationBox = { inner ->
                                Box {
                                    if (address.isEmpty()) {
                                        Text("Search or enter an address", color = Muted, fontSize = 13.sp)
                                    }
                                    inner()
                                }
                            },
                        )
                        if (address.isNotEmpty()) {
                            SmallButton("×", "Clear address") {
                                address = ""
                                isEditingAddress = true
                                focusRequester.requestFocus()
                            }
                        }
                    }

                    if (expanded) {
                        SmallButton(
                            label = "↓",
                            description = "Scroll down",
                            onClick = { browser.scroll(activeId, ScrollDirection.DOWN) },
                        )
                        SmallButton(
                            label = if (browser.isAutoScrolling) "Auto ■" else "Auto",
                            description = if (browser.isAutoScrolling) "Stop auto-scroll" else "Start auto-scroll",
                            selected = browser.isAutoScrolling,
                            onClick = { browser.toggleAutoScroll() },
                        )
                    }

                    SmallButton(
                        label = if (isListening) "■" else "🎙",
                        description = if (isListening) "Stop voice input" else "Speak",
                        selected = isListening,
                        onClick = onVoiceClick,
                    )
                    SmallButton(
                        label = "AI",
                        description = if (showAssistant) "Hide AI assistant" else "Show AI assistant",
                        selected = showAssistant,
                        onClick = { showAssistant = !showAssistant },
                    )
                    if (expanded) {
                        SmallButton("Go", "Go to address", accent = true, onClick = submitAddress)
                    }
                }

                if (!expanded || voiceStatus != "Ready when you are" || browser.isAutoScrolling) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            voiceStatus,
                            color = if (isListening || isSpeaking) Accent else Muted,
                            fontSize = 11.sp,
                        )
                        if (browser.isAutoScrolling) {
                            Text(
                                "Auto-scroll: ${browser.autoScrollSpeed.label}",
                                color = Secondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                if (activeTab?.loading == true) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Elevated),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((activeTab.progress.coerceIn(5, 100)) / 100f)
                                .height(2.dp)
                                .background(Accent),
                        )
                    }
                }
            }

            if (wideSidePane) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Box(Modifier.weight(1f).fillMaxHeight().background(Color.White)) {
                        key(activeId) {
                            AndroidView(
                                factory = { browser.webViewFor(activeId) },
                                modifier = Modifier.fillMaxSize(),
                                onRelease = { browser.detachWebView(activeId) },
                            )
                        }
                    }
                    if (showAssistant) {
                        AssistantPane(
                            modifier = Modifier.width(340.dp).fillMaxHeight(),
                            entries = assistantEntries,
                            isBusy = isAiBusy,
                            ttsEnabled = ttsEnabled,
                            isAutoScrolling = browser.isAutoScrolling,
                            autoScrollSpeed = browser.autoScrollSpeed,
                            aiConfig = aiConfig,
                            onToggleTts = onToggleTts,
                            onScrollSpeedChange = { speed -> browser.startAutoScroll(speed) },
                            onToggleAutoScroll = { browser.toggleAutoScroll() },
                            onPrompt = onAssistantPrompt,
                            onSaveConfig = onSaveAiConfig,
                            onClose = { showAssistant = false },
                        )
                    }
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        key(activeId) {
                            AndroidView(
                                factory = { browser.webViewFor(activeId) },
                                modifier = Modifier.fillMaxSize(),
                                onRelease = { browser.detachWebView(activeId) },
                            )
                        }
                    }
                    if (showAssistant) {
                        AssistantPane(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.68f),
                            entries = assistantEntries,
                            isBusy = isAiBusy,
                            ttsEnabled = ttsEnabled,
                            isAutoScrolling = browser.isAutoScrolling,
                            autoScrollSpeed = browser.autoScrollSpeed,
                            aiConfig = aiConfig,
                            onToggleTts = onToggleTts,
                            onScrollSpeedChange = { speed -> browser.startAutoScroll(speed) },
                            onToggleAutoScroll = { browser.toggleAutoScroll() },
                            onPrompt = onAssistantPrompt,
                            onSaveConfig = onSaveAiConfig,
                            onClose = { showAssistant = false },
                        )
                    }
                }
            }
        }
    }
}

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

    Column(
        modifier = modifier
            .background(Panel)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "ALYA ASSISTANT",
                color = Accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.weight(1f))
            SmallButton(
                label = if (ttsEnabled) "TTS On" else "TTS Off",
                description = "Toggle spoken responses",
                selected = ttsEnabled,
                onClick = onToggleTts,
            )
            SmallButton(
                label = "⚙",
                description = "AI settings",
                selected = showSettings,
                onClick = { showSettings = !showSettings },
            )
            SmallButton(label = "×", description = "Close assistant", onClick = onClose)
        }

        if (showSettings) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Elevated)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("OpenRouter Configuration", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Stored locally on this device only. Leave blank to use local command & preview mode.",
                    color = Muted,
                    fontSize = 11.sp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Ink)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                ) {
                    BasicTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                        decorationBox = { inner ->
                            if (apiKeyInput.isEmpty()) {
                                Text("OpenRouter API Key (sk-or-...)", color = Muted, fontSize = 12.sp)
                            }
                            inner()
                        },
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Ink)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                ) {
                    BasicTextField(
                        value = modelInput,
                        onValueChange = { modelInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                        decorationBox = { inner ->
                            if (modelInput.isEmpty()) {
                                Text(AiConfig.DEFAULT_MODEL, color = Muted, fontSize = 12.sp)
                            }
                            inner()
                        },
                    )
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    SmallButton("Save", "Save AI settings", accent = true) {
                        onSaveConfig(AiConfig(apiKey = apiKeyInput.trim(), model = modelInput.trim()))
                        showSettings = false
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SmallButton("Summarize", "Summarize this webpage") {
                onPrompt("Summarize this webpage")
            }
            SmallButton("Nepali", "Translate this page into Nepali") {
                onPrompt("Translate this page into Nepali")
            }
            SmallButton(
                label = if (isAutoScrolling) "Stop" else "Auto",
                description = "Toggle auto-scroll",
                selected = isAutoScrolling,
                onClick = onToggleAutoScroll,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Speed:", color = Muted, fontSize = 11.sp)
            ScrollSpeed.entries.forEach { speed ->
                SmallButton(
                    label = speed.label,
                    description = "Auto-scroll ${speed.label}",
                    selected = autoScrollSpeed == speed && isAutoScrolling,
                    onClick = { onScrollSpeedChange(speed) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Ink)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (entries.isEmpty()) {
                item {
                    Text(
                        "Try: \"Summarize this webpage\", \"Translate this page into Nepali\", \"Turn on auto-scroll\", or \"Open GitHub\".",
                        color = Muted,
                        fontSize = 12.sp,
                    )
                }
            }
            items(entries, key = { it.id }) { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (entry.fromUser) Elevated else Color(0xFF202A29))
                        .padding(10.dp),
                ) {
                    Text(
                        if (entry.fromUser) "You" else "Alya",
                        color = if (entry.fromUser) Accent else Secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(entry.text, color = TextPrimary, fontSize = 13.sp)
                }
            }
            if (isBusy) {
                item {
                    Text("Alya is thinking…", color = Accent, fontSize = 12.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Elevated)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = promptText,
                onValueChange = { promptText = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val trimmed = promptText.trim()
                    if (trimmed.isNotEmpty()) {
                        promptText = ""
                        onPrompt(trimmed)
                    }
                }),
                decorationBox = { inner ->
                    Box {
                        if (promptText.isEmpty()) {
                            Text("Ask Alya or run a command…", color = Muted, fontSize = 12.sp)
                        }
                        inner()
                    }
                },
            )
            SmallButton("Send", "Send to Alya", accent = true) {
                val trimmed = promptText.trim()
                if (trimmed.isNotEmpty()) {
                    promptText = ""
                    onPrompt(trimmed)
                }
            }
        }
    }
}

@Composable
private fun TabChip(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val background = if (selected) Elevated else Color.Transparent
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onSelect)
                .padding(start = 11.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (selected) Accent else Muted))
            Text(
                title.take(24),
                color = if (selected) TextPrimary else Muted,
                fontSize = 12.sp,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onClose)
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
        ) { Text("×", color = Muted, fontSize = 16.sp) }
    }
}

@Composable
private fun SmallButton(
    label: String,
    description: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    accent: Boolean = false,
    onClick: () -> Unit,
) {
    val tint = when {
        accent -> Accent
        selected -> Accent
        enabled -> TextPrimary
        else -> Color(0xFF60696A)
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = if (selected) Color(0xFF3A2D27) else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .height(40.dp)
            .semantics { contentDescription = description },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, color = tint, fontSize = if (label.length > 1) 12.sp else 21.sp, fontWeight = FontWeight.Medium)
        }
    }
}
