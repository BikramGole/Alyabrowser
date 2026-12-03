package com.alya.browser.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.alya.browser.R
import com.alya.browser.browser.BrowserTab
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTextPrime

private val CollapsedWidth = 56.dp
private val CollapsedWideWidth = 64.dp
private val ExpandedWidth = 236.dp
private val ExpandedOverlayWidth = 268.dp

@Composable
fun VerticalTabRail(
    tabs: List<BrowserTab>,
    activeId: Long,
    expanded: Boolean,
    compact: Boolean,
    overlay: Boolean,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    onNewTab: () -> Unit,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetWidth = when {
        expanded && overlay -> ExpandedOverlayWidth
        expanded -> ExpandedWidth
        compact -> CollapsedWidth
        else -> CollapsedWideWidth
    }
    val width by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = tween(220),
        label = "sidebarWidth",
    )
    val listState = rememberLazyListState()
    val activeIndex = tabs.indexOfFirst { it.id == activeId }
    val border = AlyaBorder

    LaunchedEffect(activeId, tabs.size) {
        if (activeIndex >= 0) listState.animateScrollToItem(activeIndex)
    }

    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .zIndex(if (overlay) 3f else 1f)
            .then(if (overlay) Modifier.shadow(20.dp) else Modifier)
            .background(AlyaPanel)
            .clipToBounds(),
    ) {
        if (expanded) {
            ExpandedRailHeader(
                tabCount = tabs.size,
                onToggleExpanded = onToggleExpanded,
            )
        } else {
            CollapsedRailHeader(
                tabCount = tabs.size,
                onToggleExpanded = onToggleExpanded,
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (expanded) 2.dp else 6.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = if (expanded) 6.dp else 0.dp,
                end = if (expanded) 6.dp else 0.dp,
                top = 6.dp,
                bottom = 6.dp,
            ),
        ) {
            items(tabs, key = { it.id }) { tab ->
                SidebarTabRow(
                    tab = tab,
                    selected = tab.id == activeId,
                    expanded = expanded,
                    compact = compact,
                    onSelect = { onSelect(tab.id) },
                    onClose = { onClose(tab.id) },
                )
            }
        }

        HorizontalDivider(color = border.copy(alpha = 0.55f))

        RailFooter(
            expanded = expanded,
            compact = compact,
            onNewTab = onNewTab,
        )
    }
}

@Composable
private fun ExpandedRailHeader(
    tabCount: Int,
    onToggleExpanded: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(size = 26.dp, cornerRadius = 8.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Tabs",
                color = AlyaTextPrime,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (tabCount == 1) "1 open" else "$tabCount open",
                color = AlyaMuted,
                fontSize = 10.sp,
            )
        }
        IconAction(
            description = "Collapse sidebar",
            size = 32.dp,
            onClick = onToggleExpanded,
        ) {
            Icon(
                Icons.Rounded.KeyboardDoubleArrowLeft,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = AlyaMuted,
            )
        }
    }
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.55f))
}

@Composable
private fun CollapsedRailHeader(
    tabCount: Int,
    onToggleExpanded: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconAction(
            description = "Expand sidebar",
            size = 40.dp,
            onClick = onToggleExpanded,
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ViewSidebar,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = AlyaAccent,
            )
        }
        Text(
            tabCount.toString(),
            color = AlyaMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RailFooter(
    expanded: Boolean,
    compact: Boolean,
    onNewTab: () -> Unit,
) {
    if (expanded) {
        Surface(
            onClick = onNewTab,
            color = AlyaElevated,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .semantics { contentDescription = "New tab" },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AlyaAccent,
                )
                Text(
                    "New tab",
                    color = AlyaTextPrime,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                onClick = onNewTab,
                color = AlyaElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .size(40.dp)
                    .semantics { contentDescription = "New tab" },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = AlyaAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarTabRow(
    tab: BrowserTab,
    selected: Boolean,
    expanded: Boolean,
    compact: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            selected -> AlyaElevated
            hovered -> AlyaSurface2.copy(alpha = 0.6f)
            pressed -> AlyaSurface2.copy(alpha = 0.4f)
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "sidebarTabBackground",
    )
    val title = tab.title.ifBlank { "New tab" }
    val host = tabHost(tab.url)
    val rowHeight = if (compact) 40.dp else 44.dp

    Box(
        modifier = Modifier
            .then(if (expanded) Modifier.fillMaxWidth() else Modifier.size(rowHeight))
            .height(rowHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect,
            )
            .semantics {
                contentDescription = if (selected) {
                    "Current tab: $title"
                } else {
                    "Switch to $title"
                }
            },
        contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(3.dp)
                    .height(if (expanded) 20.dp else 18.dp)
                    .clip(CircleShape)
                    .background(AlyaAccent),
            )
        }

        if (expanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TabFavicon(
                    tab = tab,
                    selected = selected,
                    size = 20.dp,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        color = if (selected) AlyaTextPrime else AlyaTextPrime.copy(alpha = 0.82f),
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (host.isNotBlank()) {
                        Text(
                            host,
                            color = AlyaMuted.copy(alpha = 0.8f),
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (tab.incognito) {
                    Icon(
                        Icons.Rounded.VisibilityOff,
                        contentDescription = "Incognito tab",
                        modifier = Modifier.size(13.dp),
                        tint = AlyaAccent,
                    )
                }
                if (selected || hovered) {
                    IconAction(
                        description = "Close $title",
                        size = 28.dp,
                        onClick = onClose,
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = AlyaMuted,
                        )
                    }
                }
            }
        } else {
            TabFavicon(
                tab = tab,
                selected = selected,
                size = if (compact) 22.dp else 26.dp,
            )
            if (selected || hovered) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(AlyaPanel)
                        .border(1.dp, AlyaBorder, CircleShape)
                        .clickable(onClick = onClose)
                        .semantics { contentDescription = "Close $title" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(12.dp), tint = AlyaMuted)
                }
            }
        }
    }
}

@Composable
internal fun TabFavicon(tab: BrowserTab, selected: Boolean, size: Dp) {
    if (tab.url.isBlank()) {
        if (tab.incognito) {
            Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.9f),
                    tint = AlyaAccent,
                )
            }
        } else {
            AppLogo(
                size = size,
                cornerRadius = size * 0.22f,
                imageRes = R.drawable.newtab,
            )
        }
        return
    }

    val bitmap = remember(tab.favicon) { tab.favicon?.asImageBitmap() }
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        when {
            tab.loading -> CircularProgressIndicator(
                modifier = Modifier.size(size * 0.78f),
                strokeWidth = 1.5.dp,
                color = if (selected) AlyaAccent else AlyaMuted,
            )

            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(1.dp),
                contentScale = ContentScale.Fit,
            )

            else -> Icon(
                if (tab.incognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Public,
                contentDescription = null,
                modifier = Modifier.size(size * 0.9f),
                tint = if (tab.incognito) {
                    AlyaAccent
                } else if (selected) {
                    AlyaMuted
                } else {
                    AlyaMuted.copy(alpha = 0.7f)
                },
            )
        }

        if (tab.incognito && !tab.loading) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.32f).coerceAtLeast(5.dp))
                    .clip(CircleShape)
                    .background(AlyaAccent),
            )
        }
    }
}

private fun tabHost(url: String): String {
    if (url.isBlank()) return ""
    return url
        .removePrefix("https://")
        .removePrefix("http://")
        .substringBefore('/')
        .takeIf { it.isNotBlank() }
        .orEmpty()
}
