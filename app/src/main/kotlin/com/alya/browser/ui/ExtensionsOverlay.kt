package com.alya.browser.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.BrowserSessionHost
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mozilla.geckoview.WebExtension

@Composable
fun ExtensionsOverlay(
    visible: Boolean,
    browser: BrowserSessionHost,
    onDismiss: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var extensions by remember { mutableStateOf<List<WebExtension>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        busy = true
        browser.listExtensions { result ->
            busy = false
            result.onSuccess { list ->
                extensions = list.orEmpty()
                error = null
            }.onFailure {
                error = it.message ?: "Could not list extensions"
            }
        }
    }

    fun installFromUri(uri: Uri) {
        busy = true
        error = null
        status = null
        scope.launch {
            val copy = withContext(Dispatchers.IO) {
                runCatching {
                    val name = queryDisplayName(context, uri) ?: "extension.xpi"
                    val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    val dir = File(context.cacheDir, "extensions").apply { mkdirs() }
                    val target = File(dir, "${System.currentTimeMillis()}-$safeName")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        target.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Could not open the selected file")
                    target
                }
            }
            copy.onSuccess { file ->
                browser.installExtension(Uri.fromFile(file).toString()) { result ->
                    busy = false
                    result.onSuccess {
                        status = "Installed ${it?.metaData?.name ?: "extension"}"
                        refresh()
                    }.onFailure {
                        error = it.message ?: "Extension install failed"
                    }
                }
            }.onFailure {
                busy = false
                error = it.message ?: "Could not read the selected file"
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) installFromUri(uri)
    }

    LaunchedEffect(visible) {
        if (visible) refresh()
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
                    .widthIn(max = 620.dp)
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
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Extensions",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Firefox-compatible add-ons running in GeckoView.",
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
                                    contentDescription = "Close extensions",
                                    modifier = Modifier.size(16.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { picker.launch(arrayOf("*/*")) },
                            color = AlyaAccentSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AlyaAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                    tint = AlyaAccent,
                                )
                                Text(
                                    "Install .xpi",
                                    color = AlyaAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                busy = true
                                error = null
                                browser.installBuiltInExtension(SAMPLE_EXTENSION_URI) { result ->
                                    busy = false
                                    result.onSuccess {
                                        status = "Installed ${it?.metaData?.name ?: "sample extension"}"
                                        refresh()
                                    }.onFailure {
                                        error = it.message ?: "Sample extension failed to install"
                                    }
                                }
                            },
                            color = AlyaElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AlyaBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                    tint = AlyaMuted,
                                )
                                Text(
                                    "Sample",
                                    color = AlyaTextPrime,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        Surface(
                            onClick = { refresh() },
                            color = AlyaElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AlyaBorder),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Refresh extensions",
                                    modifier = Modifier.size(17.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    if (busy) {
                        Text(
                            "Working…",
                            color = AlyaMuted,
                            fontSize = 10.5.sp,
                        )
                    }
                    status?.let {
                        Text(it, color = AlyaAccent, fontSize = 10.5.sp)
                    }
                    error?.let {
                        Text(it, color = Color(0xFFF08A8A), fontSize = 10.5.sp)
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    if (extensions.isEmpty()) {
                        Text(
                            "No extensions installed.",
                            color = AlyaMuted,
                            fontSize = 11.sp,
                        )
                        Text(
                            "Install a signed Firefox add-on (.xpi) or the bundled sample to verify WebExtension support.",
                            color = AlyaMuted.copy(alpha = 0.8f),
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                        )
                    } else {
                        extensions.forEach { extension ->
                            ExtensionRow(
                                extension = extension,
                                onToggle = { enabled ->
                                    busy = true
                                    browser.setExtensionEnabled(extension, enabled) { result ->
                                        busy = false
                                        result.onSuccess {
                                            status = if (enabled) {
                                                "Enabled ${extension.metaData?.name ?: extension.id}"
                                            } else {
                                                "Disabled ${extension.metaData?.name ?: extension.id}"
                                            }
                                            refresh()
                                        }.onFailure {
                                            error = it.message ?: "Could not update extension"
                                        }
                                    }
                                },
                                onRemove = {
                                    busy = true
                                    browser.uninstallExtension(extension) { result ->
                                        busy = false
                                        result.onSuccess {
                                            status = "Removed ${extension.metaData?.name ?: extension.id}"
                                            refresh()
                                        }.onFailure {
                                            error = it.message ?: "Could not remove extension"
                                        }
                                    }
                                },
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Only install add-ons you trust. Extensions can read and change page content.",
                        color = AlyaMuted.copy(alpha = 0.75f),
                        fontSize = 9.5.sp,
                        lineHeight = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtensionRow(
    extension: WebExtension,
    onToggle: (Boolean) -> Unit,
    onRemove: () -> Unit,
) {
    val meta = extension.metaData
    val name = meta?.name?.takeIf(String::isNotBlank) ?: extension.id
    val version = meta?.version?.takeIf(String::isNotBlank)
    val description = meta?.description?.takeIf(String::isNotBlank)
    val enabled = meta?.enabled == true
    val permissionCount = (meta?.requiredPermissions?.size ?: 0) + (meta?.requiredOrigins?.size ?: 0)

    Surface(
        color = AlyaElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(AlyaAccentSoft, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Extension,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = AlyaAccent,
                )
            }
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        name,
                        color = AlyaTextPrime,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (version != null) {
                        Text(
                            "v$version",
                            color = AlyaMuted,
                            fontSize = 9.5.sp,
                        )
                    }
                }
                if (description != null) {
                    Text(
                        description,
                        color = AlyaMuted,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    if (permissionCount == 0) "No extra permissions" else "$permissionCount permissions",
                    color = AlyaMuted.copy(alpha = 0.75f),
                    fontSize = 9.5.sp,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AlyaAccent,
                    checkedTrackColor = AlyaAccentSoft,
                    uncheckedThumbColor = AlyaMuted,
                    uncheckedTrackColor = AlyaPanel,
                    uncheckedBorderColor = AlyaBorder,
                ),
            )
            IconAction(
                description = "Remove $name",
                size = 32.dp,
                onClick = onRemove,
            ) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AlyaMuted,
                )
            }
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    val cursor = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    ) ?: return null
    return cursor.use {
        if (it.moveToFirst()) {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) it.getString(index) else null
        } else {
            null
        }
    }
}

private const val SAMPLE_EXTENSION_URI = "resource://android/assets/extensions/alya-sample/"
