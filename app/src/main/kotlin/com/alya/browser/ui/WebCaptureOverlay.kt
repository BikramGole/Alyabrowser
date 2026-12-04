package com.alya.browser.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun WebCaptureOverlay(
    bitmap: Bitmap?,
    pageTitle: String,
    onSave: (Bitmap) -> String?,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = bitmap != null,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        val capture = bitmap ?: return@AnimatedVisibility
        var savedPath by remember(capture) { mutableStateOf<String?>(null) }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.66f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val overlayMaxHeight = maxHeight
            Surface(
                color = AlyaPanel,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .heightIn(max = overlayMaxHeight - 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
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
                                Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Page capture",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                pageTitle.take(70).ifBlank { "Current page" },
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
                                    contentDescription = "Close capture",
                                    modifier = Modifier.size(16.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.65f))

                    Image(
                        bitmap = capture.asImageBitmap(),
                        contentDescription = "Captured page preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = overlayMaxHeight - 210.dp)
                            .background(Color.Black, RoundedCornerShape(12.dp)),
                    )

                    savedPath?.let { path ->
                        Text(
                            "Saved to $path",
                            color = AlyaAccent,
                            fontSize = 10.5.sp,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = onDismiss,
                            color = AlyaElevated,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (savedPath == null) "Discard" else "Close",
                                    color = AlyaMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                onSave(capture)?.let { path ->
                                    savedPath = path
                                }
                            },
                            color = if (savedPath == null) AlyaAccent else AlyaElevated,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (savedPath == null) AlyaInk else AlyaMuted,
                                )
                                Text(
                                    if (savedPath == null) "Save to Pictures" else "Saved",
                                    color = if (savedPath == null) AlyaInk else AlyaMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                        }
                    }

                    if (savedPath == null) {
                        Text(
                            "Captures the visible page area as a PNG. On Android 10+ it is saved to Pictures/Alya.",
                            color = AlyaMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                        )
                    } else {
                        Text(
                            "Share or open the image from your gallery or file manager.",
                            color = AlyaMuted,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}
