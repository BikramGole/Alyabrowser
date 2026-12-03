package com.alya.browser.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TextSnippet
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime
import com.alya.browser.ui.theme.LocalAlyaPalette

@Composable
fun ReaderOverlay(
    visible: Boolean,
    title: String,
    url: String,
    content: String?,
    loading: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val paletteIsLight = LocalAlyaPalette.current.isLight
    var light by rememberSaveable { mutableStateOf(paletteIsLight) }
    val background = if (light) Color(0xFFFBF7EE) else Color(0xFF14161A)
    val foreground = if (light) Color(0xFF1C1E22) else Color(0xFFE8E9EC)
    val secondary = if (light) Color(0xFF646A73) else AlyaMuted
    val surface = if (light) Color(0xFFFFFCF5) else Color(0xFF1B1E24)
    val border = if (light) Color(0xFFE2D8C7) else AlyaBorder

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
    ) {
        Box(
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
                color = surface,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, border),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .padding(14.dp)
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.94f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(background)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.TextSnippet,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = AlyaAccent,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Reader view",
                                color = foreground,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (title.isNotBlank()) {
                                Text(
                                    title,
                                    color = secondary,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            onClick = { light = !light },
                            color = surface,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, border),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (light) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = if (light) "Switch to dark reader" else "Switch to light reader",
                                    modifier = Modifier.size(17.dp),
                                    tint = secondary,
                                )
                            }
                        }
                        Surface(
                            onClick = onDismiss,
                            color = surface,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, border),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Close reader view",
                                    modifier = Modifier.size(17.dp),
                                    tint = secondary,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = border)

                    when {
                        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.5.dp,
                                color = AlyaAccent,
                            )
                        }

                        content.isNullOrBlank() -> Box(
                            Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    "No readable text found on this page.",
                                    color = foreground,
                                    fontSize = 13.sp,
                                )
                                if (url.isNotBlank()) {
                                    Text(
                                        url,
                                        color = secondary,
                                        fontSize = 10.5.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Surface(
                                    onClick = onRetry,
                                    color = AlyaElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = AlyaAccent,
                                        )
                                        Text(
                                            "Try again",
                                            color = foreground,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }

                        else -> SelectionContainer {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 28.dp, vertical = 24.dp),
                            ) {
                                if (title.isNotBlank()) {
                                    Text(
                                        title,
                                        color = foreground,
                                        fontSize = 22.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    if (url.isNotBlank()) {
                                        Text(
                                            url,
                                            color = AlyaAccent,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    HorizontalDivider(color = border.copy(alpha = 0.7f))
                                    Spacer(Modifier.height(18.dp))
                                }
                                Text(
                                    content,
                                    color = foreground,
                                    fontSize = 16.5.sp,
                                    lineHeight = 28.sp,
                                )
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
