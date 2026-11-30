package com.alya.browser.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaTextPrime

private data class HomeShortcut(
    val label: String,
    val host: String,
    val url: String,
    val mark: String,
)

private val homeShortcuts = listOf(
    HomeShortcut("GitHub", "github.com", "https://github.com", "GH"),
    HomeShortcut("YouTube", "youtube.com", "https://youtube.com", "YT"),
    HomeShortcut("Wikipedia", "wikipedia.org", "https://wikipedia.org", "W"),
    HomeShortcut("Reddit", "reddit.com", "https://reddit.com", "R"),
    HomeShortcut("Hacker News", "news.ycombinator.com", "https://news.ycombinator.com", "HN"),
    HomeShortcut("DuckDuckGo", "duckduckgo.com", "https://duckduckgo.com", "DDG"),
)

@Composable
fun AlyaHomeScreen(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenAssistant: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }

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
                    colors = listOf(
                        AlyaAccent.copy(alpha = 0.07f),
                        AlyaInk,
                        AlyaInk,
                    ),
                ),
            ),
    ) {
        val wide = maxWidth >= 760.dp
        val horizontalPadding = if (wide) 40.dp else 20.dp
        val topSpace = if (maxHeight >= 620.dp) 48.dp else 8.dp
        val columns = if (maxWidth >= 620.dp) 3 else 2
        val contentWidth = if (wide) 680.dp else maxWidth

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topSpace))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(AlyaAccent, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "A",
                        color = AlyaInk,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    "Alya",
                    color = AlyaTextPrime,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "The web, with a voice.",
                color = AlyaMuted,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(18.dp))

            Surface(
                color = AlyaElevated,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (focused) AlyaAccent.copy(alpha = 0.8f) else AlyaBorder.copy(alpha = 0.8f),
                ),
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (focused) AlyaAccent else AlyaMuted,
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
                                        "Search the web or enter an address",
                                        color = AlyaMuted.copy(alpha = 0.8f),
                                        fontSize = 13.sp,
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
                            modifier = Modifier.size(30.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(15.dp),
                                    tint = AlyaMuted,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = submit,
                        color = if (query.isBlank()) AlyaAccent.copy(alpha = 0.35f) else AlyaAccent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Search",
                                modifier = Modifier.size(19.dp),
                                tint = AlyaInk,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.widthIn(max = contentWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "START HERE",
                    color = AlyaMuted,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
                homeShortcuts.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { shortcut ->
                            QuickLinkTile(
                                shortcut = shortcut,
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

            Spacer(Modifier.height(20.dp))

            Surface(
                color = AlyaElevated,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.7f)),
                modifier = Modifier.widthIn(max = contentWidth).fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(AlyaAccentSoft, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                            tint = AlyaAccent,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Alya assistant",
                            color = AlyaTextPrime,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Summaries, key points, and answers for the page in front of you.",
                            color = AlyaMuted,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        onClick = onOpenAssistant,
                        color = AlyaAccentSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Open",
                                color = AlyaAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "Private by default · DuckDuckGo search",
                color = AlyaMuted.copy(alpha = 0.7f),
                fontSize = 10.sp,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickLinkTile(
    shortcut: HomeShortcut,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = AlyaElevated,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.65f)),
        modifier = modifier.height(54.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(AlyaAccentSoft, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    shortcut.mark,
                    color = AlyaAccent,
                    fontSize = if (shortcut.mark.length > 1) 9.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    shortcut.label,
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    shortcut.host,
                    color = AlyaMuted,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
