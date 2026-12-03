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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.DownloadEntry
import com.alya.browser.browser.DownloadStatus
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSuccess
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun DownloadsOverlay(
    visible: Boolean,
    entries: List<DownloadEntry>,
    onClearFinished: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hasFinished = entries.any { it.status != DownloadStatus.RUNNING }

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
                                Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Downloads",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (entries.isEmpty()) {
                                    "Files you download appear here."
                                } else {
                                    "${entries.size} ${if (entries.size == 1) "file" else "files"}"
                                },
                                color = AlyaMuted,
                                fontSize = 10.5.sp,
                            )
                        }
                        if (hasFinished) {
                            Surface(
                                onClick = onClearFinished,
                                color = AlyaElevated,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    "Clear",
                                    color = AlyaDanger,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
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
                                    contentDescription = "Close downloads",
                                    modifier = Modifier.size(16.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.7f))

                    if (entries.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = AlyaMuted.copy(alpha = 0.7f),
                            )
                            Text(
                                "No downloads yet.",
                                color = AlyaMuted,
                                fontSize = 12.sp,
                            )
                            Text(
                                "Downloaded files are saved in app storage.",
                                color = AlyaMuted.copy(alpha = 0.7f),
                                fontSize = 10.5.sp,
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.heightIn(max = 460.dp),
                        ) {
                            items(entries, key = { it.id }) { entry ->
                                DownloadRow(entry)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(entry: DownloadEntry) {
    val fraction = if (entry.totalBytes > 0) {
        (entry.bytesReceived.toFloat() / entry.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val statusText = when (entry.status) {
        DownloadStatus.RUNNING -> if (entry.totalBytes > 0) {
            "${formatBytes(entry.bytesReceived)} of ${formatBytes(entry.totalBytes)}"
        } else {
            "${formatBytes(entry.bytesReceived)} downloaded"
        }
        DownloadStatus.COMPLETE -> "Saved · ${formatBytes(entry.bytesReceived)}"
        DownloadStatus.FAILED -> entry.error ?: "Download failed"
    }
    val statusColor = when (entry.status) {
        DownloadStatus.RUNNING -> AlyaAccent
        DownloadStatus.COMPLETE -> AlyaSuccess
        DownloadStatus.FAILED -> AlyaDanger
    }

    Surface(
        color = AlyaElevated.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(AlyaAccentSoft, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    when (entry.status) {
                        DownloadStatus.RUNNING -> Icons.Rounded.Download
                        DownloadStatus.COMPLETE -> Icons.Rounded.CheckCircle
                        DownloadStatus.FAILED -> Icons.Rounded.ErrorOutline
                    },
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = statusColor,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    entry.fileName,
                    color = AlyaTextPrime,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                if (entry.status == DownloadStatus.RUNNING) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(AlyaBorder.copy(alpha = 0.55f), CircleShape),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(3.dp)
                                .background(AlyaAccent, CircleShape),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    statusText,
                    color = if (entry.status == DownloadStatus.FAILED) AlyaDanger else AlyaMuted,
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (entry.status == DownloadStatus.RUNNING) {
                Icon(
                    Icons.Rounded.InsertDriveFile,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AlyaMuted,
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble() / 1024.0
    var index = 0
    while (value >= 1024.0 && index < units.lastIndex) {
        value /= 1024.0
        index++
    }
    return if (value >= 100) {
        "${value.toInt()} ${units[index]}"
    } else {
        String.format(java.util.Locale.US, "%.1f %s", value, units[index])
    }
}
