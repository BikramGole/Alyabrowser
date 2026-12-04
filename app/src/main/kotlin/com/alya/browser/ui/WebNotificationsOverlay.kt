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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Notifications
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
import com.alya.browser.browser.PermissionDecision
import com.alya.browser.browser.PermissionKind
import com.alya.browser.browser.PermissionManager
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun WebNotificationsOverlay(
    visible: Boolean,
    permissionManager: PermissionManager,
    systemPermissionGranted: Boolean,
    onRequestSystemPermission: () -> Unit,
    onClearActive: () -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        val notificationSites = permissionManager.sitePermissions
            .filter { it.kind == PermissionKind.NOTIFICATIONS }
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
            val overlayMaxHeight = maxHeight
            Surface(
                color = AlyaPanel,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .heightIn(max = overlayMaxHeight - 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                Icons.Rounded.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Website notifications",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Control Android delivery and per-site notification access.",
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
                                    contentDescription = "Close website notifications",
                                    modifier = Modifier.size(16.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AlyaBorder.copy(alpha = 0.65f))

                    Column(
                        modifier = Modifier
                            .heightIn(max = overlayMaxHeight - 170.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingsLabel("SYSTEM DELIVERY")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (systemPermissionGranted) {
                                        "Notifications are allowed"
                                    } else {
                                        "Notifications are blocked by Android"
                                    },
                                    color = AlyaTextPrime,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    if (systemPermissionGranted) {
                                        "Allowed sites can post to the Android notification shade."
                                    } else {
                                        "Allow the Android permission before sites can notify you."
                                    },
                                    color = AlyaMuted,
                                    fontSize = 10.5.sp,
                                )
                            }
                            if (!systemPermissionGranted) {
                                Surface(
                                    onClick = onRequestSystemPermission,
                                    color = AlyaAccent,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        "Allow",
                                        color = AlyaInk,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        SettingsLabel("DEFAULT FOR WEBSITES")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PermissionDecision.entries.forEach { decision ->
                                val selected = permissionManager.defaultFor(PermissionKind.NOTIFICATIONS) == decision
                                Surface(
                                    onClick = {
                                        permissionManager.setDefault(PermissionKind.NOTIFICATIONS, decision)
                                    },
                                    color = if (selected) AlyaAccentSoft else AlyaElevated,
                                    shape = RoundedCornerShape(9.dp),
                                    border = if (selected) {
                                        androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            AlyaAccent.copy(alpha = 0.45f),
                                        )
                                    } else {
                                        null
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            decision.label,
                                            color = if (selected) AlyaAccent else AlyaMuted,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = AlyaBorder.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                SettingsLabel("ALLOWED SITES")
                                Text(
                                    "${notificationSites.size} site exceptions",
                                    color = AlyaMuted,
                                    fontSize = 10.sp,
                                )
                            }
                            if (notificationSites.isNotEmpty()) {
                                Surface(
                                    onClick = {
                                        permissionManager.clearSitePermissions(PermissionKind.NOTIFICATIONS)
                                    },
                                    color = AlyaElevated,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        "Clear all",
                                        color = AlyaDanger,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        if (notificationSites.isEmpty()) {
                            Text(
                                "No site exceptions yet. Sites follow the default above and ask before notifying.",
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                notificationSites.forEach { entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(AlyaElevated, RoundedCornerShape(10.dp))
                                            .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                entry.host,
                                                color = AlyaTextPrime,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                entry.decision.label,
                                                color = when (entry.decision) {
                                                    PermissionDecision.ALLOW -> AlyaAccent
                                                    PermissionDecision.BLOCK -> AlyaDanger
                                                    PermissionDecision.ASK -> AlyaMuted
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                permissionManager.removeSitePermission(
                                                    entry.host,
                                                    PermissionKind.NOTIFICATIONS,
                                                )
                                            },
                                            color = AlyaPanel,
                                            shape = CircleShape,
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove notification access for ${entry.host}",
                                                    modifier = Modifier.size(15.dp),
                                                    tint = AlyaMuted,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsAction(
                            icon = Icons.Rounded.Block,
                            label = "Block notifications from all websites",
                            onClick = {
                                permissionManager.setDefault(
                                    PermissionKind.NOTIFICATIONS,
                                    PermissionDecision.BLOCK,
                                )
                                permissionManager.clearSitePermissions(PermissionKind.NOTIFICATIONS)
                            },
                        )
                        SettingsAction(
                            icon = Icons.Rounded.Notifications,
                            label = "Clear active website notifications",
                            onClick = onClearActive,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsLabel(text: String) {
    Text(
        text,
        color = AlyaMuted,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
    )
}

@Composable
private fun SettingsAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = AlyaMuted)
            Text(
                label,
                color = AlyaTextPrime,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
