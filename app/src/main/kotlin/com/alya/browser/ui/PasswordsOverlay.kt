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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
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
import com.alya.browser.browser.PasswordStore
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
fun PasswordsOverlay(
    visible: Boolean,
    passwordStore: PasswordStore,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        var origin by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var message by remember { mutableStateOf<String?>(null) }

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
                    .widthIn(max = 620.dp)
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
                                Icons.Rounded.Key,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = AlyaAccent,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Passwords & autofill",
                                color = AlyaTextPrime,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Encrypted with Android Keystore. HTTPS sites only.",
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
                                    contentDescription = "Close passwords",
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
                        Text(
                            "ADD LOGIN",
                            color = AlyaMuted,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                        )

                        OverlayField(
                            value = origin,
                            placeholder = "https://example.com",
                            onValueChange = {
                                origin = it
                                message = null
                            },
                            keyboardType = KeyboardType.Uri,
                        )
                        OverlayField(
                            value = username,
                            placeholder = "Username",
                            onValueChange = {
                                username = it
                                message = null
                            },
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
                            onSubmit = {
                                if (passwordStore.save(origin, username, password)) {
                                    origin = ""
                                    username = ""
                                    password = ""
                                    message = "Login saved."
                                } else {
                                    message = "Enter a valid HTTPS origin and a password."
                                }
                            },
                        )

                        Surface(
                            onClick = {
                                if (passwordStore.save(origin, username, password)) {
                                    origin = ""
                                    username = ""
                                    password = ""
                                    message = "Login saved."
                                } else {
                                    message = "Enter a valid HTTPS origin and a password."
                                }
                            },
                            color = AlyaAccent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "Save login",
                                    color = AlyaInk,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        message?.let { text ->
                            Text(
                                text,
                                color = if (text == "Login saved.") AlyaAccent else AlyaDanger,
                                fontSize = 10.5.sp,
                            )
                        }

                        HorizontalDivider(color = AlyaBorder.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "SAVED LOGINS",
                                    color = AlyaMuted,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp,
                                )
                                Text(
                                    "${passwordStore.entries.size} of ${PasswordStore.MAX_ENTRIES} entries",
                                    color = AlyaMuted,
                                    fontSize = 10.sp,
                                )
                            }
                            if (passwordStore.entries.isNotEmpty()) {
                                Surface(
                                    onClick = passwordStore::clear,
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

                        if (passwordStore.entries.isEmpty()) {
                            Text(
                                "No saved logins yet. GeckoView can also offer to save a login when you sign in.",
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                passwordStore.entries.forEach { entry ->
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
                                                if (entry.username.isBlank()) "No username" else entry.username,
                                                color = AlyaMuted,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            "••••••••",
                                            color = AlyaMuted,
                                            fontSize = 11.sp,
                                            letterSpacing = 1.sp,
                                        )
                                        Surface(
                                            onClick = { passwordStore.remove(entry.id) },
                                            color = AlyaPanel,
                                            shape = CircleShape,
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove login for ${entry.host}",
                                                    modifier = Modifier.size(15.dp),
                                                    tint = AlyaMuted,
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
        }
    }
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
