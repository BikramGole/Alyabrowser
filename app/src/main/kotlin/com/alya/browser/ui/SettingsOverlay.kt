package com.alya.browser.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.SearchEngine
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPaletteId
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime
import com.alya.browser.ui.theme.palette

@Composable
fun SettingsOverlay(
    visible: Boolean,
    paletteId: AlyaPaletteId,
    onPaletteChange: (AlyaPaletteId) -> Unit,
    searchEngine: SearchEngine,
    onSearchEngineChange: (SearchEngine) -> Unit,
    tabLayout: TabLayout,
    onTabLayoutChange: (TabLayout) -> Unit,
    onDismiss: () -> Unit,
) {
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
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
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
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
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
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Settings",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Make Alya feel like yours.",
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

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    SectionLabel("APPEARANCE")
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

                    SectionLabel("BROWSER")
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
                    SearchEngineSelector(
                        current = searchEngine,
                        onSelect = onSearchEngineChange,
                    )
                    InfoRow(
                        icon = Icons.Rounded.Settings,
                        label = "Start page",
                        value = "Alya Home",
                    )
                    InfoRow(
                        icon = Icons.Rounded.Security,
                        label = "Tracking protection",
                        value = "Strict (built-in)",
                    )
                    Text(
                        "Alya uses GeckoView's strict Enhanced Tracking Protection and built-in disconnector lists to block ads and cross-site trackers. No separate blocklist download is required.",
                        color = AlyaMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    )

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    SectionLabel("ABOUT")
                    Text(
                        "AlyaBrowser",
                        color = AlyaTextPrime,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "A local-first browser shell with voice and an on-demand assistant. No account required.",
                        color = AlyaMuted,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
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
        border = androidx.compose.foundation.BorderStroke(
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
                border = androidx.compose.foundation.BorderStroke(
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
