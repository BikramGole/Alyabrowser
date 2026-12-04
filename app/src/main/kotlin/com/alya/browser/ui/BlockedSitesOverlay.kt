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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.browser.BlockedNavigation
import com.alya.browser.browser.SiteBlocklist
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
fun BlockedSitesOverlay(
    visible: Boolean,
    blocklist: SiteBlocklist,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        var unlocked by remember { mutableStateOf(false) }
        var password by remember { mutableStateOf("") }
        var confirm by remember { mutableStateOf("") }
        var newHost by remember { mutableStateOf("") }
        var message by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(visible) {
            if (!visible) {
                unlocked = false
                password = ""
                confirm = ""
                newHost = ""
                message = null
            }
        }

        fun submitPassword() {
            if (!blocklist.hasPassword) {
                when {
                    password.length < SiteBlocklist.MIN_PASSWORD_LENGTH -> {
                        message = "Use at least ${SiteBlocklist.MIN_PASSWORD_LENGTH} characters."
                    }
                    password != confirm -> {
                        message = "Passwords do not match."
                    }
                    blocklist.setPassword(password) -> {
                        unlocked = true
                        password = ""
                        confirm = ""
                        message = null
                    }
                    else -> {
                        message = "Could not set the password."
                    }
                }
            } else if (blocklist.verifyPassword(password)) {
                unlocked = true
                password = ""
                message = null
            } else {
                message = "Incorrect password."
            }
        }

        fun blockCurrentInput() {
            if (blocklist.add(newHost)) {
                newHost = ""
                message = "Site blocked."
            } else {
                message = "Enter a valid site that is not already blocked."
            }
        }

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
                    .widthIn(max = 600.dp)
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
                                Icons.Rounded.Block,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Blocked sites",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Blocked sites always stay blocked. The password protects this list.",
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
                                    contentDescription = "Close blocked sites",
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
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!blocklist.hasPassword) {
                            Text(
                                "CREATE A PASSWORD",
                                color = AlyaMuted,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                "Set a password before adding blocked sites. You will need it to change this list later.",
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                            OverlayField(
                                value = password,
                                placeholder = "New password",
                                onValueChange = {
                                    password = it
                                    message = null
                                },
                                isSecret = true,
                            )
                            OverlayField(
                                value = confirm,
                                placeholder = "Confirm password",
                                onValueChange = {
                                    confirm = it
                                    message = null
                                },
                                isSecret = true,
                                imeAction = ImeAction.Done,
                                onSubmit = ::submitPassword,
                            )
                            PrimaryAction(label = "Set password", onClick = ::submitPassword)
                            Message(message)
                        } else if (!unlocked) {
                            Text(
                                "LOCKED",
                                color = AlyaMuted,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                "Enter your password to manage the blocked sites list.",
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                            OverlayField(
                                value = password,
                                placeholder = "Password",
                                onValueChange = {
                                    password = it
                                    message = null
                                },
                                isSecret = true,
                                imeAction = ImeAction.Done,
                                onSubmit = ::submitPassword,
                            )
                            PrimaryAction(label = "Unlock", onClick = ::submitPassword)
                            Message(message)
                        } else {
                            Text(
                                "BLOCK A SITE",
                                color = AlyaMuted,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            )
                            OverlayField(
                                value = newHost,
                                placeholder = "example.com",
                                onValueChange = {
                                    newHost = it
                                    message = null
                                },
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done,
                                onSubmit = ::blockCurrentInput,
                            )
                            PrimaryAction(label = "Block site", onClick = ::blockCurrentInput)

                            Message(message)

                            HorizontalDivider(color = AlyaBorder.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "BLOCKED",
                                        color = AlyaMuted,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp,
                                    )
                                    Text(
                                        "${blocklist.hosts.size} of ${SiteBlocklist.MAX_BLOCKED_HOSTS} sites",
                                        color = AlyaMuted,
                                        fontSize = 10.sp,
                                    )
                                }
                                if (blocklist.hosts.isNotEmpty()) {
                                    Surface(
                                        onClick = {
                                            blocklist.clear()
                                            message = null
                                        },
                                        color = AlyaElevated,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            "Remove all",
                                            color = AlyaDanger,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(
                                                horizontal = 11.dp,
                                                vertical = 6.dp,
                                            ),
                                        )
                                    }
                                }
                            }

                            if (blocklist.hosts.isEmpty()) {
                                Text(
                                    "No sites blocked yet. Add a domain such as youtube.com to block it and its subdomains.",
                                    color = AlyaMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                )
                            } else {
                                BlockedHostList(hosts = blocklist.hosts, onRemove = blocklist::remove)
                            }

                            Surface(
                                onClick = {
                                    unlocked = false
                                    password = ""
                                    message = null
                                },
                                color = AlyaElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = AlyaMuted,
                                    )
                                    Text(
                                        "  Lock blocklist",
                                        color = AlyaMuted,
                                        fontSize = 11.sp,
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
}

@Composable
fun BlockedNavigationOverlay(
    blocked: BlockedNavigation?,
    onDismiss: () -> Unit,
) {
    if (blocked == null) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = AlyaPanel,
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(AlyaDanger.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = AlyaDanger,
                    )
                }
                Text(
                    "Site blocked",
                    color = AlyaTextPrime,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    blocked.host.ifBlank { blocked.url },
                    color = AlyaAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "This site is on your blocked list. Remove it in Settings → Blocked sites to allow it again.",
                    color = AlyaMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                )
                Surface(
                    onClick = onDismiss,
                    color = AlyaElevated,
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Go back",
                            color = AlyaTextPrime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedHostList(
    hosts: List<String>,
    onRemove: (String) -> Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        hosts.forEach { host ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AlyaElevated, RoundedCornerShape(10.dp))
                    .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Rounded.Block,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = AlyaMuted,
                )
                Text(
                    host,
                    color = AlyaTextPrime,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = { onRemove(host) },
                    color = AlyaPanel,
                    shape = CircleShape,
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Unblock $host",
                            modifier = Modifier.size(15.dp),
                            tint = AlyaMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = AlyaAccent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = AlyaInk,
            )
            Text(
                "  $label",
                color = AlyaInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun Message(text: String?) {
    text ?: return
    Text(
        text,
        color = if (text == "Site blocked.") AlyaAccent else AlyaDanger,
        fontSize = 10.5.sp,
    )
}

@Composable
private fun OverlayField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isSecret: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onSubmit: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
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
            visualTransformation = if (isSecret) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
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
