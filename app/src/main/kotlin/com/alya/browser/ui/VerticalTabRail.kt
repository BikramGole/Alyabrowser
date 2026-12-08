package com.alya.browser.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewSidebar
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.alya.browser.R
import com.alya.browser.browser.BrowserTab
import com.alya.browser.browser.TabGroup
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTextPrime

private val CollapsedWidth = 52.dp
private val CollapsedWideWidth = 58.dp
private val ExpandedWidth = 232.dp
private val ExpandedOverlayWidth = 264.dp

private sealed interface RailRow {
    val key: String

    data class Group(
        val group: TabGroup,
        val count: Int,
        val collapsed: Boolean,
    ) : RailRow {
        override val key: String = "group-${group.id}"
    }

    data class Tab(
        val tab: BrowserTab,
        val grouped: Boolean,
    ) : RailRow {
        override val key: String = "tab-${tab.id}"
    }
}

private sealed interface TabAction {
    data class Close(val tabId: Long) : TabAction
    data class NewGroup(val tabId: Long) : TabAction
    data class MoveToGroup(val tabId: Long) : TabAction
    data class NewTabInGroup(val groupId: Long) : TabAction
    data class RenameGroup(val groupId: Long) : TabAction
    data class Ungroup(val groupId: Long) : TabAction
}

@Composable
fun VerticalTabRail(
    tabs: List<BrowserTab>,
    activeId: Long,
    expanded: Boolean,
    compact: Boolean,
    overlay: Boolean,
    groups: List<TabGroup>,
    collapsedGroups: Set<Long>,
    onSelect: (Long) -> Unit,
    onClose: (Long) -> Unit,
    onNewTab: () -> Unit,
    onNewTabInGroup: (Long) -> Unit,
    onToggleExpanded: () -> Unit,
    onOpenSidebar: () -> Unit,
    onMoveTab: (Long, Long) -> Unit,
    onCreateGroup: (String, Long) -> Long?,
    onRenameGroup: (Long, String) -> Unit,
    onUngroup: (Long) -> Unit,
    onSetTabGroup: (Long, Long?) -> Unit,
    onToggleGroup: (Long) -> Unit,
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
    val rowHeight = if (compact) 38.dp else 40.dp
    val dragThreshold = with(LocalDensity.current) { 14.dp.toPx() }

    var draggingId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var renameGroupId by remember { mutableStateOf<Long?>(null) }
    var newGroupTabId by remember { mutableStateOf<Long?>(null) }
    var moveTabId by remember { mutableStateOf<Long?>(null) }
    var groupDraft by remember { mutableStateOf("") }

    val rows = remember(tabs, groups, collapsedGroups) {
        val known = groups.associateBy { it.id }
        val ungrouped = tabs.filter { it.groupId == null || it.groupId !in known }
        buildList {
            ungrouped.forEach { add(RailRow.Tab(it, grouped = false)) }
            groups.forEach { group ->
                val members = tabs.filter { it.groupId == group.id }
                if (members.isEmpty()) return@forEach
                add(RailRow.Group(group, members.size, group.id in collapsedGroups))
                if (group.id !in collapsedGroups) {
                    members.forEach { add(RailRow.Tab(it, grouped = true)) }
                }
            }
        }
    }

    LaunchedEffect(activeId, rows.size) {
        if (activeIndex >= 0) {
            val itemIndex = rows.indexOfFirst { it is RailRow.Tab && it.tab.id == activeId }
            if (itemIndex >= 0) listState.animateScrollToItem(itemIndex)
        }
    }

    fun finishDrag() {
        val dragged = draggingId
        if (dragged != null && kotlin.math.abs(dragOffset) >= dragThreshold) {
            val layout = listState.layoutInfo
            val current = layout.visibleItemsInfo.firstOrNull { it.key == "tab-$dragged" }
            if (current != null) {
                val center = current.offset + current.size / 2f + dragOffset
                val target = layout.visibleItemsInfo
                    .filter { item ->
                        val key = item.key as? String
                        key != null && key.startsWith("tab-") && key != "tab-$dragged"
                    }
                    .minByOrNull { kotlin.math.abs(it.offset + it.size / 2f - center) }
                val targetId = (target?.key as? String)
                    ?.removePrefix("tab-")
                    ?.toLongOrNull()
                if (targetId != null) onMoveTab(dragged, targetId)
            }
        }
        draggingId = null
        dragOffset = 0f
    }

    val handleAction: (TabAction) -> Unit = { action ->
        when (action) {
            is TabAction.Close -> onClose(action.tabId)
            is TabAction.NewGroup -> {
                groupDraft = ""
                newGroupTabId = action.tabId
            }
            is TabAction.MoveToGroup -> moveTabId = action.tabId
            is TabAction.NewTabInGroup -> onNewTabInGroup(action.groupId)
            is TabAction.RenameGroup -> {
                groupDraft = groups.firstOrNull { it.id == action.groupId }?.name.orEmpty()
                renameGroupId = action.groupId
            }
            is TabAction.Ungroup -> onUngroup(action.groupId)
        }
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
                onOpenSidebar = onOpenSidebar,
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (expanded) 1.dp else 5.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                start = if (expanded) 6.dp else 0.dp,
                end = if (expanded) 6.dp else 0.dp,
                top = 4.dp,
                bottom = 6.dp,
            ),
        ) {
            items(rows, key = { it.key }) { row ->
                when (row) {
                    is RailRow.Group -> GroupHeaderRow(
                        group = row.group,
                        count = row.count,
                        collapsed = row.collapsed,
                        onToggle = { onToggleGroup(row.group.id) },
                        onAction = handleAction,
                        modifier = Modifier.animateItem(),
                    )

                    is RailRow.Tab -> SidebarTabRow(
                        tab = row.tab,
                        selected = row.tab.id == activeId,
                        expanded = expanded,
                        compact = compact,
                        rowHeight = rowHeight,
                        grouped = row.grouped,
                        groups = groups,
                        dragging = draggingId == row.tab.id,
                        dragOffset = if (draggingId == row.tab.id) dragOffset else 0f,
                        onSelect = { onSelect(row.tab.id) },
                        onClose = { onClose(row.tab.id) },
                        onAction = handleAction,
                        onDragStart = {
                            draggingId = row.tab.id
                            dragOffset = 0f
                        },
                        onDrag = { dragOffset += it },
                        onDragEnd = { finishDrag() },
                        onDragCancel = {
                            draggingId = null
                            dragOffset = 0f
                        },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }

        HorizontalDivider(color = border.copy(alpha = 0.55f))

        RailFooter(
            expanded = expanded,
            compact = compact,
            onNewTab = onNewTab,
        )
    }

    val editingGroup = renameGroupId?.let { id -> groups.firstOrNull { it.id == id } }
    if (editingGroup != null) {
        GroupNameDialog(
            title = "Rename group",
            initialValue = groupDraft,
            confirmLabel = "Save",
            confirmEnabled = groupDraft.isNotBlank(),
            onValueChange = { groupDraft = it },
            onConfirm = {
                onRenameGroup(editingGroup.id, groupDraft)
                renameGroupId = null
            },
            onDismiss = { renameGroupId = null },
        )
    }

    val newGroupTab = newGroupTabId
    if (newGroupTab != null) {
        GroupNameDialog(
            title = "New tab group",
            initialValue = groupDraft,
            confirmLabel = "Create",
            confirmEnabled = true,
            onValueChange = { groupDraft = it },
            onConfirm = {
                onCreateGroup(groupDraft, newGroupTab)
                newGroupTabId = null
            },
            onDismiss = { newGroupTabId = null },
        )
    }

    val movingTab = moveTabId?.let { id -> tabs.firstOrNull { it.id == id } }
    if (movingTab != null) {
        MoveToGroupDialog(
            tab = movingTab,
            groups = groups,
            onPick = { groupId ->
                onSetTabGroup(movingTab.id, groupId)
                moveTabId = null
            },
            onDismiss = { moveTabId = null },
        )
    }
}

@Composable
private fun ExpandedRailHeader(
    tabCount: Int,
    onToggleExpanded: () -> Unit,
    onOpenSidebar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(size = 24.dp, cornerRadius = 7.dp)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Tabs",
                color = AlyaTextPrime,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (tabCount == 1) "1 open" else "$tabCount open",
                color = AlyaMuted,
                fontSize = 9.5.sp,
            )
        }
        IconAction(
            description = "Open browser sidebar",
            size = 30.dp,
            onClick = onOpenSidebar,
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.ViewSidebar,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = AlyaMuted,
            )
        }
        IconAction(
            description = "Collapse sidebar",
            size = 30.dp,
            onClick = onToggleExpanded,
        ) {
            Icon(
                Icons.Rounded.KeyboardDoubleArrowLeft,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = AlyaMuted,
            )
        }
    }
    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.55f))
}

@Composable
private fun GroupHeaderRow(
    group: TabGroup,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
    onAction: (TabAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (hovered) AlyaSurface2.copy(alpha = 0.45f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onToggle,
            )
            .semantics {
                contentDescription = if (collapsed) "Expand ${group.name}" else "Collapse ${group.name}"
            }
            .padding(start = 8.dp, end = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            if (collapsed) Icons.Rounded.KeyboardArrowRight else Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = AlyaMuted,
        )
        Icon(
            Icons.Rounded.Folder,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = AlyaAccent.copy(alpha = 0.85f),
        )
        Text(
            group.name,
            color = AlyaTextPrime.copy(alpha = 0.9f),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            count.toString(),
            color = AlyaMuted,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
        )
        Box {
            IconAction(
                description = "Group actions",
                size = 24.dp,
                onClick = { menuOpen = true },
            ) {
                Icon(Icons.Rounded.MoreVert, null, Modifier.size(14.dp), tint = AlyaMuted)
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                modifier = Modifier.background(AlyaElevated),
            ) {
                TabMenuItem(
                    icon = Icons.Rounded.Add,
                    label = "New tab in group",
                    onClick = {
                        menuOpen = false
                        onAction(TabAction.NewTabInGroup(group.id))
                    },
                )
                TabMenuItem(
                    icon = Icons.Rounded.Edit,
                    label = "Rename group",
                    onClick = {
                        menuOpen = false
                        onAction(TabAction.RenameGroup(group.id))
                    },
                )
                TabMenuItem(
                    icon = Icons.Rounded.Folder,
                    label = "Ungroup",
                    onClick = {
                        menuOpen = false
                        onAction(TabAction.Ungroup(group.id))
                    },
                )
            }
        }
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
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .semantics { contentDescription = "New tab" },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = AlyaAccent,
                )
                Text(
                    "New tab",
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                onClick = onNewTab,
                color = AlyaElevated,
                shape = RoundedCornerShape(11.dp),
                modifier = Modifier
                    .size(if (compact) 38.dp else 40.dp)
                    .semantics { contentDescription = "New tab" },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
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
    rowHeight: Dp,
    grouped: Boolean,
    groups: List<TabGroup>,
    dragging: Boolean,
    dragOffset: Float,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onAction: (TabAction) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            selected -> AlyaElevated
            hovered -> AlyaSurface2.copy(alpha = 0.55f)
            pressed -> AlyaSurface2.copy(alpha = 0.35f)
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "sidebarTabBackground",
    )
    val title by animateColorAsState(
        targetValue = if (selected) AlyaTextPrime else AlyaTextPrime.copy(alpha = 0.82f),
        animationSpec = tween(150),
        label = "sidebarTabTitle",
    )
    val titleText = tab.title.ifBlank { "New tab" }
    val host = tabHost(tab.url)
    val group = tab.groupId?.let { id -> groups.firstOrNull { it.id == id } }

    Box(
        modifier = modifier
            .then(if (expanded) Modifier.fillMaxWidth() else Modifier.size(rowHeight))
            .padding(start = if (expanded && grouped) 8.dp else 0.dp)
            .height(rowHeight)
            .zIndex(if (dragging) 4f else 0f)
            .graphicsLayer {
                translationY = if (dragging) dragOffset else 0f
                val scale = if (dragging) 1.02f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(9.dp))
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect,
            )
            .then(
                if (expanded) {
                    Modifier.pointerInput(tab.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { onDragStart() },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragCancel() },
                            onDrag = { change, amount ->
                                change.consume()
                                onDrag(amount.y)
                            },
                        )
                    }
                } else {
                    Modifier
                },
            )
            .semantics {
                contentDescription = if (selected) {
                    "Current tab: $titleText"
                } else {
                    "Switch to $titleText"
                }
            },
        contentAlignment = if (expanded) Alignment.CenterStart else Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(3.dp)
                    .height(if (expanded) 18.dp else 16.dp)
                    .clip(CircleShape)
                    .background(AlyaAccent),
            )
        }

        if (expanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 11.dp, end = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TabFavicon(
                    tab = tab,
                    selected = selected,
                    size = 18.dp,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        titleText,
                        color = title,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!compact && host.isNotBlank()) {
                        Text(
                            host,
                            color = AlyaMuted.copy(alpha = 0.75f),
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (tab.incognito) {
                    Icon(
                        Icons.Rounded.VisibilityOff,
                        contentDescription = "Incognito tab",
                        modifier = Modifier.size(12.dp),
                        tint = AlyaAccent,
                    )
                }
                Box {
                    IconAction(
                        description = "Tab actions",
                        size = 24.dp,
                        onClick = { menuOpen = true },
                    ) {
                        Icon(Icons.Rounded.MoreVert, null, Modifier.size(14.dp), tint = AlyaMuted)
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        modifier = Modifier.background(AlyaElevated),
                    ) {
                        if (group != null) {
                            TabMenuItem(
                                icon = Icons.Rounded.Add,
                                label = "New tab in group",
                                onClick = {
                                    menuOpen = false
                                    onAction(TabAction.NewTabInGroup(group.id))
                                },
                            )
                            TabMenuItem(
                                icon = Icons.Rounded.Edit,
                                label = "Rename group",
                                onClick = {
                                    menuOpen = false
                                    onAction(TabAction.RenameGroup(group.id))
                                },
                            )
                            TabMenuItem(
                                icon = Icons.Rounded.Folder,
                                label = "Remove from group",
                                onClick = {
                                    menuOpen = false
                                    onAction(TabAction.Ungroup(group.id))
                                },
                            )
                        } else {
                            TabMenuItem(
                                icon = Icons.Rounded.CreateNewFolder,
                                label = "New group…",
                                onClick = {
                                    menuOpen = false
                                    onAction(TabAction.NewGroup(tab.id))
                                },
                            )
                        }
                        if (groups.isNotEmpty()) {
                            TabMenuItem(
                                icon = Icons.Rounded.DriveFileMove,
                                label = "Move to group…",
                                onClick = {
                                    menuOpen = false
                                    onAction(TabAction.MoveToGroup(tab.id))
                                },
                            )
                        }
                        TabMenuItem(
                            icon = Icons.Rounded.Close,
                            label = "Close tab",
                            onClick = {
                                menuOpen = false
                                onAction(TabAction.Close(tab.id))
                            },
                        )
                    }
                }
                if (selected || hovered) {
                    IconAction(
                        description = "Close $titleText",
                        size = 24.dp,
                        onClick = onClose,
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = AlyaMuted,
                        )
                    }
                }
            }
        } else {
            TabFavicon(
                tab = tab,
                selected = selected,
                size = if (compact) 20.dp else 24.dp,
            )
            if (selected || hovered) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(AlyaPanel)
                        .border(1.dp, AlyaBorder, CircleShape)
                        .clickable(onClick = onClose)
                        .semantics { contentDescription = "Close $titleText" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(11.dp), tint = AlyaMuted)
                }
            }
        }
    }
}

@Composable
private fun TabMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                label,
                color = AlyaTextPrime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        },
        leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = AlyaMuted)
        },
        onClick = onClick,
    )
}

@Composable
private fun GroupNameDialog(
    title: String,
    initialValue: String,
    confirmLabel: String,
    confirmEnabled: Boolean,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = AlyaPanel,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, AlyaBorder),
            shadowElevation = 18.dp,
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    title,
                    color = AlyaTextPrime,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(AlyaElevated, RoundedCornerShape(10.dp))
                        .padding(horizontal = 11.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = initialValue,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AlyaTextPrime,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(AlyaAccent),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { if (confirmEnabled) onConfirm() }),
                        decorationBox = { inner ->
                            Box {
                                if (initialValue.isEmpty()) {
                                    Text(
                                        "Group name",
                                        color = AlyaMuted.copy(alpha = 0.75f),
                                        fontSize = 12.sp,
                                    )
                                }
                                inner()
                            }
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    DialogButton(label = "Cancel", onClick = onDismiss)
                    DialogButton(
                        label = confirmLabel,
                        primary = true,
                        enabled = confirmEnabled,
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoveToGroupDialog(
    tab: BrowserTab,
    groups: List<TabGroup>,
    onPick: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = AlyaPanel,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, AlyaBorder),
            shadowElevation = 18.dp,
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Move tab",
                    color = AlyaTextPrime,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    tab.title.ifBlank { "New tab" },
                    color = AlyaMuted,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(groups, key = { it.id }) { group ->
                        GroupPickRow(
                            label = group.name,
                            count = tab.groupId == group.id,
                            onClick = { onPick(group.id) },
                        )
                    }
                    item {
                        GroupPickRow(
                            label = "No group",
                            count = tab.groupId == null,
                            onClick = { onPick(null) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    DialogButton(label = "Cancel", onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun GroupPickRow(
    label: String,
    count: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (count) AlyaAccentSoft else AlyaElevated.copy(alpha = 0.55f),
        shape = RoundedCornerShape(9.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Rounded.Folder,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (count) AlyaAccent else AlyaMuted,
            )
            Text(
                label,
                color = AlyaTextPrime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count) {
                Text("Current", color = AlyaAccent, fontSize = 9.5.sp)
            }
        }
    }
}

@Composable
private fun DialogButton(
    label: String,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = if (primary) AlyaAccent else AlyaElevated,
        shape = RoundedCornerShape(9.dp),
        modifier = Modifier.height(34.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                color = if (primary) AlyaInk else AlyaTextPrime,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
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
