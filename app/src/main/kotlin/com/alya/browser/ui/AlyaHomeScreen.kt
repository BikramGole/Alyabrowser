package com.alya.browser.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.R
import com.alya.browser.browser.HomeLink
import com.alya.browser.browser.SearchEngine
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.LocalAlyaPalette
import com.alya.browser.ui.theme.AlyaTextPrime

private data class HomeShortcut(
    val label: String,
    val purpose: String,
    val url: String,
    val iconRes: Int?,
    val lightIconRes: Int? = iconRes,
)

private fun homeShortcutFor(link: HomeLink): HomeShortcut {
    val key = link.url.lowercase()
    return when {
        "chatgpt.com" in key -> HomeShortcut(
            link.label,
            "AI assistant",
            link.url,
            R.drawable.ic_brand_chatgpt,
            R.drawable.ic_brand_chatgpt_dark,
        )
        "youtube.com" in key || "youtu.be" in key -> HomeShortcut(
            link.label,
            "Video & learning",
            link.url,
            R.drawable.ic_brand_youtube,
        )
        "github.com" in key -> HomeShortcut(
            link.label,
            "Development",
            link.url,
            R.drawable.ic_brand_github,
            R.drawable.ic_brand_github_dark,
        )
        "reddit.com" in key -> HomeShortcut(
            link.label,
            "Communities",
            link.url,
            R.drawable.ic_brand_reddit,
        )
        "yandex.com" in key || "yandex.ru" in key -> HomeShortcut(
            link.label,
            "Search engine",
            link.url,
            R.drawable.ic_brand_yandex,
        )
        "abyssal-oath.vercel.app" in key -> HomeShortcut(
            link.label,
            "Personal site",
            link.url,
            R.drawable.ic_brand_abyssal,
        )
        else -> HomeShortcut(
            link.label,
            runCatching { java.net.URI(link.url).host.removePrefix("www.") }
                .getOrNull()
                .orEmpty()
                .ifBlank { "Shortcut" },
            link.url,
            null,
        )
    }
}

@Composable
fun AlyaHomeScreen(
    modifier: Modifier = Modifier,
    searchEngine: SearchEngine,
    incognito: Boolean = false,
    links: List<HomeLink>,
    onEditHome: () -> Unit,
    onOpenChess: () -> Unit,
    onSearch: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val isLight = LocalAlyaPalette.current.isLight

    val submit = {
        if (query.isNotBlank()) {
            onSearch(query)
            query = ""
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .background(AlyaInk)
            .background(
                Brush.verticalGradient(
                    0f to if (isLight) {
                        Color(0xFFEBD8C5).copy(alpha = 0.6f)
                    } else {
                        Color(0xFF3A2A4D).copy(alpha = 0.45f)
                    },
                    0.38f to AlyaInk,
                    1f to AlyaInk,
                ),
            ),
    ) {
        val compact = maxHeight < 620.dp
        val horizontalPadding = when {
            maxWidth >= 900.dp -> 48.dp
            maxWidth >= 600.dp -> 32.dp
            else -> 18.dp
        }
        val topSpace = if (compact) 8.dp else 24.dp
        val columns = when {
            maxWidth >= 1000.dp -> 6
            maxWidth >= 760.dp -> 5
            maxWidth >= 560.dp -> 4
            maxWidth >= 380.dp -> 3
            else -> 2
        }
        val contentWidth = if (maxWidth >= 760.dp) 980.dp else maxWidth

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topSpace))

            AppLogo(size = if (compact) 52.dp else 64.dp, cornerRadius = 16.dp)

            if (incognito) {
                Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
                Surface(
                    color = AlyaAccent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(999.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        AlyaAccent.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = AlyaAccent,
                        )
                        Text(
                            "Incognito",
                            color = AlyaAccent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "history won't be saved",
                            color = AlyaMuted,
                            fontSize = 10.5.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 12.dp else 16.dp))

            Surface(
                color = AlyaElevated,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (focused) AlyaAccent.copy(alpha = 0.8f) else AlyaBorder.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(searchEngine.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        contentScale = ContentScale.Fit,
                    )
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .onFocusChanged { focused = it.isFocused },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AlyaTextPrime,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(AlyaAccent),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Go,
                        ),
                        keyboardActions = KeyboardActions(onGo = { submit() }),
                        decorationBox = { inner ->
                            Box {
                                if (query.isEmpty()) {
                                    Text(
                                        "Search ${searchEngine.label} or enter address",
                                        color = AlyaMuted.copy(alpha = 0.8f),
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            }
                        },
                    )
                    if (query.isNotEmpty()) {
                        Surface(
                            onClick = { query = "" },
                            color = AlyaInk,
                            shape = CircleShape,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(14.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = submit,
                        color = if (query.isBlank()) AlyaAccent.copy(alpha = 0.35f) else AlyaAccent,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Search",
                                modifier = Modifier.size(18.dp),
                                tint = AlyaInk,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 10.dp else 12.dp))

            Surface(
                onClick = onOpenChess,
                color = AlyaElevated,
                shape = RoundedCornerShape(999.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    AlyaBorder.copy(alpha = 0.6f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        "\u265E",
                        color = AlyaAccent,
                        fontSize = 16.sp,
                    )
                    Text(
                        "Offline Chess",
                        color = AlyaTextPrime,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Play vs computer",
                        color = AlyaMuted,
                        fontSize = 10.5.sp,
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 12.dp else 16.dp))

            Column(
                modifier = Modifier.widthIn(max = contentWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "SHORTCUTS",
                        color = AlyaMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.weight(1f).padding(start = 2.dp),
                    )
                    Surface(
                        onClick = onEditHome,
                        color = AlyaElevated,
                        shape = RoundedCornerShape(9.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            AlyaBorder.copy(alpha = 0.6f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = AlyaMuted,
                            )
                            Text(
                                "Edit",
                                color = AlyaTextPrime,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                if (links.isEmpty()) {
                    Surface(
                        onClick = onEditHome,
                        color = AlyaElevated.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Public,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = AlyaMuted,
                            )
                            Text(
                                "Add your favorite sites",
                                color = AlyaMuted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                links.map(::homeShortcutFor).chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { shortcut ->
                            QuickLinkTile(
                                shortcut = shortcut,
                                compact = compact,
                                onClick = { onOpenUrl(shortcut.url) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(searchEngine.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    contentScale = ContentScale.Fit,
                )
                Text(
                    "${searchEngine.label} · Private by default",
                    color = AlyaMuted.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                )
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun QuickLinkTile(
    shortcut: HomeShortcut,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isLight = LocalAlyaPalette.current.isLight
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(90),
        label = "shortcutPress",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = AlyaElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(if (compact) 90.dp else 96.dp)
            .scale(scale),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center,
            ) {
                val iconRes = if (isLight) {
                    shortcut.lightIconRes ?: shortcut.iconRes
                } else {
                    shortcut.iconRes
                }
                if (iconRes != null) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Icon(
                        Icons.Rounded.Public,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = AlyaAccent,
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                shortcut.label,
                color = AlyaTextPrime,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                shortcut.purpose,
                color = AlyaMuted,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
