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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.ClearBrowsingDataOptions
import com.alya.browser.browser.CookiePolicy
import com.alya.browser.browser.HttpsOnlySetting
import com.alya.browser.browser.PrivacySettings
import com.alya.browser.browser.SecureDnsSetting
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSurface2
import com.alya.browser.ui.theme.AlyaTextPrime

@Composable
fun PrivacyOverlay(
    visible: Boolean,
    settings: PrivacySettings,
    onDismiss: () -> Unit,
    onClearBrowsingData: (ClearBrowsingDataOptions) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenPasswords: () -> Unit,
    onOpenNotifications: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        var clearOptions by remember { mutableStateOf(ClearBrowsingDataOptions()) }
        var cleared by remember { mutableStateOf(false) }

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
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Privacy & security",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Tracking protection, HTTPS, DNS, and site controls.",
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
                                    contentDescription = "Close privacy settings",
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
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SettingsLabel("TRACKING PROTECTION")

                        ChoiceGroup(
                            options = CookiePolicy.entries,
                            selected = settings.cookiePolicy,
                            label = { it.label },
                            description = { it.description },
                            onSelect = settings::updateCookiePolicy,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Send Do Not Track",
                                    color = AlyaTextPrime,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    "Ask sites not to track browsing activity.",
                                    color = AlyaMuted,
                                    fontSize = 10.5.sp,
                                )
                            }
                            Switch(
                                checked = settings.doNotTrack,
                                onCheckedChange = settings::updateDoNotTrack,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AlyaInk,
                                    checkedTrackColor = AlyaAccent,
                                    uncheckedThumbColor = AlyaMuted,
                                    uncheckedTrackColor = AlyaSurface2,
                                ),
                            )
                        }

                        SettingsLabel("HTTPS-ONLY MODE")

                        ChoiceGroup(
                            options = HttpsOnlySetting.entries,
                            selected = settings.httpsOnly,
                            label = { it.label },
                            description = { it.description },
                            onSelect = settings::updateHttpsOnly,
                        )

                        SettingsLabel("SECURE DNS")

                        ChoiceGroup(
                            options = SecureDnsSetting.entries,
                            selected = settings.secureDns,
                            label = { it.label },
                            description = { it.description },
                            onSelect = settings::updateSecureDns,
                        )
                        Text(
                            "Provider: ${PrivacySettings.SECURE_DNS_PROVIDER}",
                            color = AlyaMuted,
                            fontSize = 10.5.sp,
                        )

                        SettingsLabel("SITE CONTROLS")

                        NavigationRow(
                            icon = Icons.Rounded.Security,
                            title = "Site permissions",
                            subtitle = "Camera, microphone, location, notifications, clipboard",
                            onClick = onOpenPermissions,
                        )
                        NavigationRow(
                            icon = Icons.Rounded.Notifications,
                            title = "Website notifications",
                            subtitle = "System permission, site defaults, and active notifications",
                            onClick = onOpenNotifications,
                        )
                        NavigationRow(
                            icon = Icons.Rounded.Key,
                            title = "Passwords & autofill",
                            subtitle = "Encrypted login storage for HTTPS sites",
                            onClick = onOpenPasswords,
                        )

                        SettingsLabel("CLEAR BROWSING DATA")

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            ClearOption(
                                label = "Cookies and site data",
                                checked = clearOptions.cookies,
                                onCheckedChange = {
                                    clearOptions = clearOptions.copy(cookies = it)
                                    cleared = false
                                },
                            )
                            ClearOption(
                                label = "Cached files",
                                checked = clearOptions.cache,
                                onCheckedChange = {
                                    clearOptions = clearOptions.copy(cache = it)
                                    cleared = false
                                },
                            )
                            ClearOption(
                                label = "History",
                                checked = clearOptions.history,
                                onCheckedChange = {
                                    clearOptions = clearOptions.copy(history = it)
                                    cleared = false
                                },
                            )
                            ClearOption(
                                label = "Downloaded files",
                                checked = clearOptions.downloads,
                                onCheckedChange = {
                                    clearOptions = clearOptions.copy(downloads = it)
                                    cleared = false
                                },
                            )
                        }

                        Surface(
                            onClick = {
                                if (clearOptions.hasSelection) {
                                    onClearBrowsingData(clearOptions)
                                    cleared = true
                                }
                            },
                            color = if (clearOptions.hasSelection) {
                                AlyaAccentSoft
                            } else {
                                AlyaElevated
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    if (cleared) Icons.Rounded.Check else Icons.Rounded.DeleteSweep,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (cleared) AlyaAccent else AlyaDanger,
                                )
                                Text(
                                    if (cleared) "Browsing data cleared" else "Clear selected data",
                                    color = if (cleared) AlyaAccent else AlyaTextPrime,
                                    fontSize = 11.5.sp,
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

@Composable
private fun <T> ChoiceGroup(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    description: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEach { option ->
            val isSelected = option == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = AlyaAccent,
                        unselectedColor = AlyaMuted,
                    ),
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        label(option),
                        color = if (isSelected) AlyaAccent else AlyaTextPrime,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                    Text(
                        description(option),
                        color = AlyaMuted,
                        fontSize = 10.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClearOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = AlyaAccent,
                uncheckedColor = AlyaMuted,
                checkmarkColor = AlyaInk,
            ),
        )
        Text(label, color = AlyaTextPrime, fontSize = 11.5.sp)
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
private fun NavigationRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(11.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(AlyaAccentSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = AlyaAccent,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    subtitle,
                    color = AlyaMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = AlyaMuted,
            )
        }
    }
}
