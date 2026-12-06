package com.alya.browser.ui

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.BookmarkEntry
import com.alya.browser.browser.HistoryEntry
import com.alya.browser.browser.ReadingItem
import com.alya.browser.browser.SidebarSection
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime

/** Firefox-style browser sidebar: a compact section rail plus the selected panel. */
@Composable
internal fun FirefoxSidebar(
    width: Dp,
    section: SidebarSection,
    bookmarks: List<BookmarkEntry>,
    history: List<HistoryEntry>,
    readingList: List<ReadingItem>,
    currentPageUrl: String,
    onSectionChange: (SidebarSection) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearBookmarks: () -> Unit,
    onClearHistory: () -> Unit,
    onToggleReading: () -> Unit,
    onRemoveReading: (String) -> Unit,
    onOpenExtensions: () -> Unit,
    onWidthChange: (Dp) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val borderColor = AlyaBorder
    val latestWidth = rememberUpdatedState(width)
    var dragStart = 0f
    var dragTotal = 0f

    Row(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
            .background(AlyaPanel)
            .drawBehind {
                drawLine(
                    color = borderColor.copy(alpha = 0.55f),
                    start = Offset(size.width - 0.5f, 0f),
                    end = Offset(size.width - 0.5f, size.height),
                    strokeWidth = 1f,
                )
            },
    ) {
        Column(
            modifier = Modifier
                .width(46.dp)
                .fillMaxHeight()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            SidebarSection.entries.forEach { item ->
                val selected = item == section
                IconAction(
                    description = item.label,
                    size = 34.dp,
                    selected = selected,
                    onClick = { onSectionChange(item) },
                ) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (selected) AlyaAccent else AlyaMuted,
                    )
                }
            }
        }

        Box(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(AlyaBorder.copy(alpha = 0.55f)),
        )

        Column(Modifier.weight(1f).fillMaxHeight()) {
            SidebarHeader(
                title = section.label,
                action = when {
                    section == SidebarSection.HISTORY && history.isNotEmpty() ->
                        "Clear" to onClearHistory
                    section == SidebarSection.BOOKMARKS && bookmarks.isNotEmpty() ->
                        "Clear" to onClearBookmarks
                    else -> null
                },
                onClose = onClose,
            )

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (section) {
                    SidebarSection.BOOKMARKS -> {
                        if (bookmarks.isEmpty()) {
                            SidebarEmptyState(
                                icon = Icons.Rounded.Bookmark,
                                title = "No bookmarks yet",
                                subtitle = "Use the menu to bookmark the current page.",
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 6.dp),
                            ) {
                                items(bookmarks, key = { it.url }) { entry ->
                                    SidebarUrlRow(
                                        title = entry.title,
                                        subtitle = hostOf(entry.url),
                                        icon = Icons.Rounded.Bookmark,
                                        onClick = { onOpenUrl(entry.url) },
                                        onRemove = { onRemoveBookmark(entry.url) },
                                    )
                                }
                            }
                        }
                    }

                    SidebarSection.HISTORY -> {
                        if (history.isEmpty()) {
                            SidebarEmptyState(
                                icon = Icons.Rounded.History,
                                title = "No history yet",
                                subtitle = "Pages you visit will appear here.",
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 6.dp),
                            ) {
                                items(history, key = { it.url + it.visitedAt }) { entry ->
                                    SidebarUrlRow(
                                        title = entry.title,
                                        subtitle = hostOf(entry.url),
                                        icon = Icons.Rounded.History,
                                        onClick = { onOpenUrl(entry.url) },
                                    )
                                }
                            }
                        }
                    }

                    SidebarSection.SYNCED_TABS -> {
                        SidebarEmptyState(
                            icon = Icons.Rounded.Devices,
                            title = "No synced tabs",
                            subtitle = "Tab sync needs an account and is not available yet.",
                        )
                    }

                    SidebarSection.READING_LIST -> {
                        Column(Modifier.fillMaxSize()) {
                            if (currentPageUrl.startsWith("http")) {
                                val saved = readingList.any { it.url == currentPageUrl }
                                Surface(
                                    onClick = onToggleReading,
                                    color = if (saved) AlyaAccentSoft else AlyaElevated.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = AlyaAccent,
                                        )
                                        Text(
                                            if (saved) "Saved for later" else "Save this page",
                                            color = AlyaAccent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            if (readingList.isEmpty()) {
                                SidebarEmptyState(
                                    icon = Icons.Rounded.MenuBook,
                                    title = "Nothing saved yet",
                                    subtitle = "Save a page to read it later.",
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentPadding = PaddingValues(bottom = 6.dp),
                                ) {
                                    items(readingList, key = { it.url }) { entry ->
                                        SidebarUrlRow(
                                            title = entry.title,
                                            subtitle = hostOf(entry.url),
                                            icon = Icons.Rounded.MenuBook,
                                            onClick = { onOpenUrl(entry.url) },
                                            onRemove = { onRemoveReading(entry.url) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SidebarSection.EXTENSIONS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = AlyaAccent,
                            )
                            Text(
                                "Extensions",
                                color = AlyaTextPrime,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Add and manage extensions for this browser.",
                                color = AlyaMuted,
                                fontSize = 10.5.sp,
                            )
                            Surface(
                                onClick = onOpenExtensions,
                                color = AlyaAccentSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    "Manage extensions",
                                    color = AlyaAccent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 9.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .width(7.dp)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragStart = latestWidth.value.value
                            dragTotal = 0f
                        },
                        onHorizontalDrag = { change, delta ->
                            change.consume()
                            dragTotal += with(density) { delta.toDp().value }
                            onWidthChange((dragStart + dragTotal).dp)
                        },
                    )
                },
        )
    }
}

@Composable
private fun SidebarHeader(
    title: String,
    action: Pair<String, () -> Unit>?,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            color = AlyaTextPrime,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Surface(
                onClick = action.second,
                color = Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    action.first,
                    color = AlyaAccent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
        }
        IconAction(
            description = "Close sidebar",
            size = 30.dp,
            onClick = onClose,
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = AlyaMuted,
            )
        }
    }
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.55f))
}

@Composable
private fun SidebarUrlRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = if (onRemove != null) 2.dp else 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = AlyaMuted,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    color = AlyaMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onRemove != null) {
                IconAction(
                    description = "Remove $title",
                    size = 28.dp,
                    onClick = onRemove,
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = AlyaMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = AlyaMuted.copy(alpha = 0.7f),
        )
        Box(Modifier.height(8.dp))
        Text(
            title,
            color = AlyaMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
        Box(Modifier.height(3.dp))
        Text(
            subtitle,
            color = AlyaMuted.copy(alpha = 0.75f),
            fontSize = 10.5.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** Rounded-rectangle outline with a filled left panel, matching Firefox's sidebar toggle. */
@Composable
internal fun SidebarToggleIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(18.dp)) {
        val stroke = 1.5.dp.toPx()
        val height = size.height * 0.76f
        val top = (size.height - height) / 2f
        drawRoundRect(
            color = tint,
            topLeft = Offset(stroke / 2f, top + stroke / 2f),
            size = Size(size.width - stroke, height - stroke),
            cornerRadius = CornerRadius(3.5.dp.toPx()),
            style = Stroke(width = stroke),
        )
        val padding = stroke + 1.2.dp.toPx()
        val panelWidth = (size.width - padding * 2f) * 0.34f
        drawRoundRect(
            color = tint,
            topLeft = Offset(padding, top + padding),
            size = Size(panelWidth, height - padding * 2f),
            cornerRadius = CornerRadius(2.dp.toPx()),
        )
    }
}

private fun hostOf(url: String): String =
    runCatching { Uri.parse(url).host }.getOrNull()?.removePrefix("www.")?.ifBlank { url } ?: url

private val SidebarSection.icon: ImageVector
    get() = when (this) {
        SidebarSection.BOOKMARKS -> Icons.Rounded.Bookmark
        SidebarSection.HISTORY -> Icons.Rounded.History
        SidebarSection.SYNCED_TABS -> Icons.Rounded.Devices
        SidebarSection.READING_LIST -> Icons.Rounded.MenuBook
        SidebarSection.EXTENSIONS -> Icons.Rounded.Extension
    }
