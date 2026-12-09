package com.alya.browser.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.SearchEngine
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPaletteId
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTextPrime
import com.alya.browser.ui.theme.palette

private enum class SettingsPage {
    HUB,
    GENERAL,
    APPEARANCE,
    SEARCH_ENGINE,
    TABS,
    ACCESSIBILITY,
    HISTORY_DATA,
    ABOUT,
    ;

    val title: String
        get() = when (this) {
            HUB -> "Settings"
            GENERAL -> "General"
            APPEARANCE -> "Appearance"
            SEARCH_ENGINE -> "Search Engine"
            TABS -> "Tabs"
            ACCESSIBILITY -> "Accessibility"
            HISTORY_DATA -> "History & Data"
            ABOUT -> "About Alya"
        }

    val subtitle: String
        get() = when (this) {
            HUB -> "Make Alya feel like yours."
            GENERAL -> "Homepage, startup, page display"
            APPEARANCE -> "Themes, horizontal/vertical tabs, toolbar"
            SEARCH_ENGINE -> "Default search engine and suggestions"
            TABS -> "Tab behavior, groups, sessions"
            ACCESSIBILITY -> "Font size, reader mode, page zoom"
            HISTORY_DATA -> "History, cache, cookies, clear data"
            ABOUT -> "Version, updates, licenses"
        }
}

@Composable
fun SettingsOverlay(
    visible: Boolean,
    paletteId: AlyaPaletteId,
    onPaletteChange: (AlyaPaletteId) -> Unit,
    searchEngine: SearchEngine,
    onSearchEngineChange: (SearchEngine) -> Unit,
    tabLayout: TabLayout,
    onTabLayoutChange: (TabLayout) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPasswords: () -> Unit,
    onOpenBlockedSites: () -> Unit,
    onOpenHistory: () -> Unit,
    desktopMode: Boolean,
    onDesktopModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var page by remember { mutableStateOf(SettingsPage.HUB) }
    val scrollState = rememberScrollState()

    LaunchedEffect(visible) {
        if (!visible) page = SettingsPage.HUB
    }
    LaunchedEffect(page) {
        scrollState.scrollTo(0)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = AlyaPanel,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AlyaBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(max = maxHeight - 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(scrollState)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SettingsHeader(
                        page = page,
                        onBack = { page = SettingsPage.HUB },
                        onDismiss = onDismiss,
                    )

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    when (page) {
                        SettingsPage.HUB -> SettingsHub(
                            onOpenGeneral = { page = SettingsPage.GENERAL },
                            onOpenAppearance = { page = SettingsPage.APPEARANCE },
                            onOpenSearchEngine = { page = SettingsPage.SEARCH_ENGINE },
                            onOpenPrivacy = onOpenPrivacy,
                            onOpenExtensions = onOpenExtensions,
                            onOpenAssistant = onOpenAssistant,
                            onOpenTabs = { page = SettingsPage.TABS },
                            onOpenDownloads = onOpenDownloads,
                            onOpenPasswords = onOpenPasswords,
                            onOpenBlockedSites = onOpenBlockedSites,
                            onOpenHistoryData = { page = SettingsPage.HISTORY_DATA },
                            onOpenAccessibility = { page = SettingsPage.ACCESSIBILITY },
                            onOpenAbout = { page = SettingsPage.ABOUT },
                        )
                        SettingsPage.GENERAL -> GeneralSettings(
                            desktopMode = desktopMode,
                            onDesktopModeChange = onDesktopModeChange,
                        )
                        SettingsPage.APPEARANCE -> AppearanceSettings(
                            paletteId = paletteId,
                            onPaletteChange = onPaletteChange,
                            tabLayout = tabLayout,
                            onTabLayoutChange = onTabLayoutChange,
                        )
                        SettingsPage.SEARCH_ENGINE -> SearchEngineSettings(
                            searchEngine = searchEngine,
                            onSearchEngineChange = onSearchEngineChange,
                        )
                        SettingsPage.TABS -> TabsSettings()
                        SettingsPage.ACCESSIBILITY -> AccessibilitySettings()
                        SettingsPage.HISTORY_DATA -> HistoryDataSettings(
                            onOpenHistory = onOpenHistory,
                            onOpenPrivacy = onOpenPrivacy,
                        )
                        SettingsPage.ABOUT -> AboutSettings()
                    }

                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(
    page: SettingsPage,
    onBack: () -> Unit,
    onDismiss: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (page == SettingsPage.HUB) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(AlyaAccentSoft, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AlyaAccent,
                )
            }
        } else {
            Surface(
                onClick = onBack,
                color = AlyaElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to settings",
                        modifier = Modifier.size(18.dp),
                        tint = AlyaMuted,
                    )
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                page.title,
                color = AlyaTextPrime,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                page.subtitle,
                color = AlyaMuted,
                fontSize = 10.5.sp,
            )
        }
        Surface(
            onClick = onDismiss,
            color = AlyaElevated,
            shape = CircleShape,
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close settings",
                    modifier = Modifier.size(16.dp),
                    tint = AlyaMuted,
                )
            }
        }
    }
}

@Composable
private fun SettingsHub(
    onOpenGeneral: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSearchEngine: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPasswords: () -> Unit,
    onOpenBlockedSites: () -> Unit,
    onOpenHistoryData: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsHubRow(
            icon = Icons.Rounded.Tune,
            title = "General",
            subtitle = "Homepage, startup, page display",
            onClick = onOpenGeneral,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Palette,
            title = "Appearance",
            subtitle = "Themes, horizontal/vertical tabs, toolbar",
            onClick = onOpenAppearance,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Search,
            title = "Search Engine",
            subtitle = "Default search engine and suggestions",
            onClick = onOpenSearchEngine,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Shield,
            title = "Privacy & Security",
            subtitle = "Tracking protection, cookies, permissions",
            onClick = onOpenPrivacy,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Extension,
            title = "Extensions",
            subtitle = "Install and manage extensions",
            onClick = onOpenExtensions,
        )
        SettingsHubRow(
            icon = Icons.Rounded.SmartToy,
            title = "AI Assistant",
            subtitle = "API configuration, model, AI preferences",
            onClick = onOpenAssistant,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Tab,
            title = "Tabs",
            subtitle = "Tab behavior, groups, sessions",
            onClick = onOpenTabs,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Download,
            title = "Downloads",
            subtitle = "Download location and preferences",
            onClick = onOpenDownloads,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Key,
            title = "Passwords & Autofill",
            subtitle = "Saved passwords and form filling",
            onClick = onOpenPasswords,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Block,
            title = "Blocked sites",
            subtitle = "Password-protected site blocklist",
            onClick = onOpenBlockedSites,
        )
        SettingsHubRow(
            icon = Icons.Rounded.History,
            title = "History & Data",
            subtitle = "History, cache, cookies, clear data",
            onClick = onOpenHistoryData,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Accessibility,
            title = "Accessibility",
            subtitle = "Font size, reader mode, page zoom",
            onClick = onOpenAccessibility,
        )
        SettingsHubRow(
            icon = Icons.Rounded.Info,
            title = "About Alya",
            subtitle = "Version, updates, licenses",
            onClick = onOpenAbout,
        )
    }
}

@Composable
private fun SettingsHubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(AlyaAccentSoft, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AlyaAccent,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = AlyaTextPrime,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    subtitle,
                    color = AlyaMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = AlyaMuted,
            )
        }
    }
}

@Composable
private fun GeneralSettings(
    desktopMode: Boolean,
    onDesktopModeChange: (Boolean) -> Unit,
) {
    SectionLabel("HOME & STARTUP")
    InfoRow(Icons.Rounded.Tab, "Homepage", "Alya Home")
    InfoRow(Icons.Rounded.Tab, "Startup", "New tab on launch")
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("PAGE DISPLAY")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Desktop mode",
                color = AlyaTextPrime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                "Load desktop versions of websites by default.",
                color = AlyaMuted,
                fontSize = 10.5.sp,
            )
        }
        Switch(
            checked = desktopMode,
            onCheckedChange = onDesktopModeChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AlyaInk,
                checkedTrackColor = AlyaAccent,
                uncheckedThumbColor = AlyaMuted,
                uncheckedTrackColor = AlyaSurface2,
            ),
        )
    }
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("DEFAULT BROWSER")
    Text(
        "Alya does not register as the system default browser yet. Open links by pasting them here or from Home shortcuts.",
        color = AlyaMuted,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

@Composable
private fun AppearanceSettings(
    paletteId: AlyaPaletteId,
    onPaletteChange: (AlyaPaletteId) -> Unit,
    tabLayout: TabLayout,
    onTabLayoutChange: (TabLayout) -> Unit,
) {
    SectionLabel("THEME")
    Text(
        "Theme",
        color = AlyaTextPrime,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
    )
    AlyaPaletteId.entries.forEach { id ->
        ThemeOption(
            id = id,
            selected = id == paletteId,
            onClick = { onPaletteChange(id) },
        )
    }
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("TABS")
    Text(
        "Tab bar",
        color = AlyaTextPrime,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
    )
    TabLayoutSelector(
        current = tabLayout,
        onSelect = onTabLayoutChange,
    )
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("TOOLBAR")
    InfoRow(Icons.Rounded.Settings, "Toolbar", "Address bar with menu")
    Text(
        "Toolbar customization is planned for a future update.",
        color = AlyaMuted,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

@Composable
private fun SearchEngineSettings(
    searchEngine: SearchEngine,
    onSearchEngineChange: (SearchEngine) -> Unit,
) {
    SectionLabel("DEFAULT ENGINE")
    SearchEngineSelector(
        current = searchEngine,
        onSelect = onSearchEngineChange,
    )
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("SUGGESTIONS")
    InfoRow(Icons.Rounded.Search, "Search suggestions", "Coming soon")
    Text(
        "Suggestion fetching is not enabled yet; typed queries go straight to the selected engine.",
        color = AlyaMuted,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

@Composable
private fun TabsSettings() {
    SectionLabel("BEHAVIOR")
    InfoRow(Icons.Rounded.Tab, "Close behavior", "Most recent tab activates")
    InfoRow(Icons.Rounded.Tab, "Restore on launch", "Not persisted yet")
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("GROUPS & SESSIONS")
    InfoRow(Icons.Rounded.Tab, "Tab groups", "In vertical tab rail")
    InfoRow(Icons.Rounded.Tab, "Saved sessions", "Not persisted yet")
    Text(
        "Switch to vertical tabs in Appearance, then long-press a tab to create, move, or rename a group.",
        color = AlyaMuted,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

@Composable
private fun AccessibilitySettings() {
    SectionLabel("READING")
    InfoRow(Icons.Rounded.Accessibility, "Font size", "System default")
    InfoRow(Icons.Rounded.Accessibility, "Page zoom", "Pinch to zoom")
    InfoRow(Icons.Rounded.Accessibility, "Reader mode", "Available from the menu")
    Text(
        "Dedicated font-size and page-zoom controls are planned for a future update.",
        color = AlyaMuted,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

@Composable
private fun HistoryDataSettings(
    onOpenHistory: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    SectionLabel("HISTORY & DATA")
    SettingsHubRow(
        icon = Icons.Rounded.History,
        title = "Browsing history",
        subtitle = "View and clear recorded history",
        onClick = onOpenHistory,
    )
    SettingsHubRow(
        icon = Icons.Rounded.Shield,
        title = "Cookies, cache & site data",
        subtitle = "Clear data and manage permissions",
        onClick = onOpenPrivacy,
    )
}

@Composable
private fun AboutSettings() {
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "Unknown"
    }
    SectionLabel("ALYA BROWSER")
    InfoRow(Icons.Rounded.Info, "Version", versionName)
    InfoRow(Icons.Rounded.Info, "Updates", "Debug build")
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))
    SectionLabel("LEGAL")
    InfoRow(Icons.Rounded.Info, "Licenses", "Open-source components")
    Text(
        "A local-first browser shell with voice and an on-demand assistant. No account required.",
        color = AlyaMuted,
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = AlyaMuted,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
    )
}

@Composable
private fun ThemeOption(
    id: AlyaPaletteId,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = id.palette
    Surface(
        onClick = onClick,
        color = if (selected) AlyaAccentSoft else AlyaElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (selected) AlyaAccent.copy(alpha = 0.65f) else AlyaBorder.copy(alpha = 0.7f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(palette.accent, palette.teal, palette.panel, palette.ink).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(color, CircleShape)
                            .border(1.dp, AlyaBorder.copy(alpha = 0.8f), CircleShape),
                    )
                }
            }
            Spacer(Modifier.width(2.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    id.label,
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    id.blurb,
                    color = AlyaMuted,
                    fontSize = 9.5.sp,
                )
            }
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Selected",
                    modifier = Modifier.size(17.dp),
                    tint = AlyaAccent,
                )
            }
        }
    }
}

@Composable
private fun TabLayoutSelector(
    current: TabLayout,
    onSelect: (TabLayout) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TabLayout.entries.forEach { option ->
            val selected = option == current
            Surface(
                onClick = { onSelect(option) },
                color = if (selected) AlyaAccentSoft else AlyaElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (selected) AlyaAccent.copy(alpha = 0.65f) else AlyaBorder.copy(alpha = 0.7f),
                ),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        option.label,
                        color = if (selected) AlyaAccent else AlyaTextPrime,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Selected",
                            modifier = Modifier.size(14.dp),
                            tint = AlyaAccent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchEngineSelector(
    current: SearchEngine,
    onSelect: (SearchEngine) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { expanded = true },
            color = AlyaElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(current.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    contentScale = ContentScale.Fit,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        "Search engine",
                        color = AlyaTextPrime,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        current.label,
                        color = AlyaMuted,
                        fontSize = 9.5.sp,
                    )
                }
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Change search engine",
                    modifier = Modifier.size(17.dp),
                    tint = AlyaMuted,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = 230.dp)
                .background(AlyaElevated),
        ) {
            SearchEngine.entries.forEach { engine ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(engine.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                contentScale = ContentScale.Fit,
                            )
                            Text(
                                engine.label,
                                color = AlyaTextPrime,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (engine == current) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    modifier = Modifier.size(15.dp),
                                    tint = AlyaAccent,
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelect(engine)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = AlyaMuted,
        )
        Text(
            label,
            color = AlyaTextPrime,
            fontSize = 11.5.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            color = AlyaMuted,
            fontSize = 11.sp,
        )
    }
}
