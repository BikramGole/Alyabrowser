package com.alya.browser.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Alya Brand Palette ───────────────────────────────────────────────────────
val AlyaInk        = Color(0xFF0D1117)   // deep page bg
val AlyaPanel      = Color(0xFF161B22)   // toolbar / panel
val AlyaElevated   = Color(0xFF21262D)   // cards / chips
val AlyaSurface2   = Color(0xFF30363D)   // hover / pressed
val AlyaAccent     = Color(0xFFE7A37A)   // brand amber
val AlyaAccentGlow = Color(0x40E7A37A)   // accent glow
val AlyaTeal       = Color(0xFF58A6A6)   // secondary / AI
val AlyaTealDim    = Color(0xFF39717B)
val AlyaMuted      = Color(0xFF8B949E)   // secondary text
val AlyaTextPrime  = Color(0xFFE6EDF3)   // primary text
val AlyaBorder     = Color(0xFF30363D)   // subtle border

private val AlyaColors = darkColorScheme(
    primary           = AlyaAccent,
    onPrimary         = Color(0xFF24170F),
    secondary         = AlyaTeal,
    onSecondary       = Color(0xFF0D2026),
    background        = AlyaInk,
    onBackground      = AlyaTextPrime,
    surface           = AlyaPanel,
    onSurface         = AlyaTextPrime,
    surfaceVariant    = AlyaElevated,
    onSurfaceVariant  = AlyaMuted,
    outline           = AlyaBorder,
)

@Composable
fun AlyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlyaColors,
        content = content,
    )
}
