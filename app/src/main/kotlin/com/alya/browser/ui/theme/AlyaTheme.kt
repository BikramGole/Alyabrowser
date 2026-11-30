package com.alya.browser.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AlyaColors = darkColorScheme(
    primary = Color(0xFFE7A37A),
    onPrimary = Color(0xFF24170F),
    secondary = Color(0xFF9AC5B6),
    background = Color(0xFF111416),
    surface = Color(0xFF1B2022),
    onSurface = Color(0xFFF2F0EA),
)

@Composable
fun AlyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlyaColors,
        content = content,
    )
}
