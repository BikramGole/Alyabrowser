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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.PermissionPrompt
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun PermissionPromptOverlay(
    prompt: PermissionPrompt?,
    onAllow: (remember: Boolean) -> Unit,
    onBlock: () -> Unit,
) {
    AnimatedVisibility(
        visible = prompt != null,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        val request = prompt ?: return@AnimatedVisibility
        var remember by remember(request.id) { mutableStateOf(true) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBlock,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = AlyaPanel,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .padding(20.dp)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(AlyaAccentSoft, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Security,
                                contentDescription = null,
                                modifier = Modifier.size(21.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Allow ${request.title.lowercase()}?",
                                color = AlyaTextPrime,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                request.host,
                                color = AlyaMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }

                    Text(
                        request.kinds.joinToString(" ") { "${it.description}." } +
                            " Android may also ask for system permission.",
                        color = AlyaMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { remember = !remember },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = remember,
                            onCheckedChange = { remember = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AlyaAccent,
                                uncheckedColor = AlyaMuted,
                                checkmarkColor = AlyaInk,
                            ),
                        )
                        Text(
                            "Remember for this site",
                            color = AlyaTextPrime,
                            fontSize = 11.5.sp,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = onBlock,
                            color = AlyaElevated,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "Block",
                                    color = AlyaMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Surface(
                            onClick = { onAllow(remember) },
                            color = AlyaAccent,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "Allow",
                                    color = AlyaInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
