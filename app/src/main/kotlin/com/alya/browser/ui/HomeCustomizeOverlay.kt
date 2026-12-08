package com.alya.browser.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.HomeLink
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun HomeCustomizeOverlay(
    visible: Boolean,
    links: List<HomeLink>,
    onAdd: (String, String) -> Boolean,
    onUpdate: (String, String, String) -> Boolean,
    onMove: (String, Int) -> Unit,
    onRemove: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var editingUrl by remember { mutableStateOf<String?>(null) }
    var showError by remember { mutableStateOf(false) }

    fun resetForm() {
        label = ""
        url = ""
        editingUrl = null
        showError = false
    }

    fun submit() {
        if (url.isBlank()) {
            showError = true
            return
        }
        val editing = editingUrl
        val success = if (editing != null) {
            onUpdate(editing, label, url)
        } else {
            onAdd(label, url)
        }
        if (success) {
            resetForm()
        } else {
            showError = true
        }
    }

    fun startEdit(link: HomeLink) {
        editingUrl = link.url
        label = link.label
        url = link.url
        showError = false
    }

    LaunchedEffect(visible) {
        if (!visible) resetForm()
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
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .heightIn(max = maxHeight - 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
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
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Home shortcuts",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Pick the sites waiting on your start page.",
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
                                    contentDescription = "Close home shortcuts",
                                    modifier = Modifier.size(16.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ShortcutField(
                            value = label,
                            placeholder = "Label",
                            onValueChange = {
                                label = it
                                showError = false
                            },
                            modifier = Modifier.weight(0.4f),
                            imeAction = ImeAction.Next,
                        )
                        ShortcutField(
                            value = url,
                            placeholder = "example.com",
                            onValueChange = {
                                url = it
                                showError = false
                            },
                            modifier = Modifier.weight(0.6f),
                            imeAction = ImeAction.Done,
                            onSubmit = { submit() },
                        )
                        Surface(
                            onClick = { submit() },
                            color = AlyaAccent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (editingUrl != null) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = if (editingUrl != null) {
                                        "Save shortcut"
                                    } else {
                                        "Add shortcut"
                                    },
                                    modifier = Modifier.size(19.dp),
                                    tint = Color(0xFF1B120A),
                                )
                            }
                        }
                        if (editingUrl != null) {
                            IconAction(
                                description = "Cancel editing",
                                size = 40.dp,
                                onClick = { resetForm() },
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    if (editingUrl != null) {
                        Text(
                            "Editing ${label.ifBlank { "shortcut" }}",
                            color = AlyaAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    if (showError) {
                        Text(
                            "Enter a valid web address. Up to ${com.alya.browser.browser.HomeLinks.MAX_LINKS} shortcuts.",
                            color = AlyaDanger,
                            fontSize = 10.sp,
                        )
                    }

                    if (links.isEmpty()) {
                        Text(
                            "No shortcuts yet. Add one above.",
                            color = AlyaMuted,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(vertical = 18.dp),
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.heightIn(max = 300.dp),
                        ) {
                            itemsIndexed(links, key = { _, link -> link.url }) { index, link ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            AlyaElevated.copy(alpha = 0.55f),
                                            RoundedCornerShape(12.dp),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            link.label,
                                            color = AlyaTextPrime,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            link.url,
                                            color = AlyaMuted,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconAction(
                                        description = "Move ${link.label} up",
                                        size = 28.dp,
                                        enabled = index > 0,
                                        onClick = { onMove(link.url, -1) },
                                    ) {
                                        Icon(
                                            Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = AlyaMuted,
                                        )
                                    }
                                    IconAction(
                                        description = "Move ${link.label} down",
                                        size = 28.dp,
                                        enabled = index < links.lastIndex,
                                        onClick = { onMove(link.url, 1) },
                                    ) {
                                        Icon(
                                            Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = AlyaMuted,
                                        )
                                    }
                                    IconAction(
                                        description = "Edit ${link.label}",
                                        size = 28.dp,
                                        selected = editingUrl == link.url,
                                        onClick = { startEdit(link) },
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = if (editingUrl == link.url) AlyaAccent else AlyaMuted,
                                        )
                                    }
                                    IconAction(
                                        description = "Remove ${link.label}",
                                        size = 28.dp,
                                        onClick = { onRemove(link.url) },
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = AlyaMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    Surface(
                        onClick = onReset,
                        color = AlyaElevated,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = AlyaMuted,
                            )
                            Text(
                                "Restore defaults",
                                color = AlyaTextPrime,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction,
    onSubmit: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .background(AlyaElevated, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(
                color = AlyaTextPrime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            cursorBrush = SolidColor(AlyaAccent),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            color = AlyaMuted.copy(alpha = 0.75f),
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
            },
        )
    }
}
