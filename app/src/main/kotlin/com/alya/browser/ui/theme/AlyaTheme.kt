package com.alya.browser.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Alya design tokens ───────────────────────────────────────────────────────
// Surface ramps and accents are selected at runtime from the appearance setting.

data class AlyaPalette(
    val ink: Color,
    val panel: Color,
    val elevated: Color,
    val surface2: Color,
    val border: Color,
    val textPrime: Color,
    val muted: Color,
    val accent: Color,
    val teal: Color,
    val success: Color,
    val danger: Color,
    val isLight: Boolean = false,
)

enum class AlyaPaletteId(val label: String, val blurb: String) {
    MIDNIGHT("Midnight", "Warm coral on deep charcoal"),
    MOCHA("Catppuccin Mocha", "Soft pastels on dark espresso"),
    MACCHIATO("Catppuccin Macchiato", "Muted violet with peach accents"),
    FRAPPE("Catppuccin Frappé", "Cool slate with warm tones"),
    LIGHT("Daylight", "Warm paper with terracotta accents"),
}

val AlyaPaletteId.palette: AlyaPalette
    get() = when (this) {
        AlyaPaletteId.MIDNIGHT -> AlyaPalette(
            ink = Color(0xFF101216),
            panel = Color(0xFF171B21),
            elevated = Color(0xFF202630),
            surface2 = Color(0xFF2A303A),
            border = Color(0xFF2A303A),
            textPrime = Color(0xFFF4F5F7),
            muted = Color(0xFF929BA8),
            accent = Color(0xFFF0895E),
            teal = Color(0xFF7CC7C7),
            success = Color(0xFF4ADE80),
            danger = Color(0xFFF87171),
        )

        AlyaPaletteId.MOCHA -> AlyaPalette(
            ink = Color(0xFF1E1E2E),
            panel = Color(0xFF181825),
            elevated = Color(0xFF313244),
            surface2 = Color(0xFF45475A),
            border = Color(0xFF45475A),
            textPrime = Color(0xFFCDD6F4),
            muted = Color(0xFFA6ADC8),
            accent = Color(0xFFFAB387),
            teal = Color(0xFF94E2D5),
            success = Color(0xFFA6E3A1),
            danger = Color(0xFFF38BA8),
        )

        AlyaPaletteId.MACCHIATO -> AlyaPalette(
            ink = Color(0xFF24273A),
            panel = Color(0xFF1E2030),
            elevated = Color(0xFF363A4F),
            surface2 = Color(0xFF494D64),
            border = Color(0xFF5B6078),
            textPrime = Color(0xFFCAD3F5),
            muted = Color(0xFFA5ADCB),
            accent = Color(0xFFF5A97F),
            teal = Color(0xFF8BD5CA),
            success = Color(0xFFA6DA95),
            danger = Color(0xFFED8796),
        )

        AlyaPaletteId.FRAPPE -> AlyaPalette(
            ink = Color(0xFF303446),
            panel = Color(0xFF292C3C),
            elevated = Color(0xFF414559),
            surface2 = Color(0xFF51576D),
            border = Color(0xFF626880),
            textPrime = Color(0xFFC6D0F5),
            muted = Color(0xFFA5ADCE),
            accent = Color(0xFFEF9F76),
            teal = Color(0xFF81C8BE),
            success = Color(0xFFA6D189),
            danger = Color(0xFFE78284),
        )

        AlyaPaletteId.LIGHT -> AlyaPalette(
            ink = Color(0xFFF6F3EC),
            panel = Color(0xFFFFFFFF),
            elevated = Color(0xFFEFEAE0),
            surface2 = Color(0xFFE3DCCE),
            border = Color(0xFFD5CCBB),
            textPrime = Color(0xFF17191D),
            muted = Color(0xFF5E6673),
            accent = Color(0xFFC2571F),
            teal = Color(0xFF2C7A78),
            success = Color(0xFF1D7A4B),
            danger = Color(0xFFB33535),
            isLight = true,
        )
    }

val LocalAlyaPalette = staticCompositionLocalOf { AlyaPaletteId.MIDNIGHT.palette }

val AlyaInk: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.ink

val AlyaPanel: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.panel

val AlyaElevated: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.elevated

val AlyaSurface2: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.surface2

val AlyaBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.border

val AlyaTextPrime: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.textPrime

val AlyaMuted: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.muted

val AlyaAccent: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.accent

val AlyaAccentSoft: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.accent.copy(alpha = 0.16f)

val AlyaTeal: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.teal

val AlyaSuccess: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.success

val AlyaDanger: Color
    @Composable @ReadOnlyComposable get() = LocalAlyaPalette.current.danger

private val AlyaTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 10.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
    ),
)

private val AlyaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AlyaTheme(
    paletteId: AlyaPaletteId = AlyaPaletteId.MIDNIGHT,
    content: @Composable () -> Unit,
) {
    val palette = paletteId.palette
    val scheme = remember(palette) {
        if (palette.isLight) {
            lightColorScheme(
                primary = palette.accent,
                onPrimary = Color(0xFFFFFFFF),
                secondary = palette.teal,
                onSecondary = Color(0xFFFFFFFF),
                background = palette.ink,
                onBackground = palette.textPrime,
                surface = palette.panel,
                onSurface = palette.textPrime,
                surfaceVariant = palette.elevated,
                onSurfaceVariant = palette.muted,
                outline = palette.border,
                outlineVariant = palette.surface2,
                error = palette.danger,
                onError = Color(0xFFFFFFFF),
            )
        } else {
            darkColorScheme(
                primary = palette.accent,
                onPrimary = Color(0xFF2A140A),
                secondary = palette.teal,
                onSecondary = Color(0xFF0C1A1A),
                background = palette.ink,
                onBackground = palette.textPrime,
                surface = palette.panel,
                onSurface = palette.textPrime,
                surfaceVariant = palette.elevated,
                onSurfaceVariant = palette.muted,
                outline = palette.border,
                outlineVariant = palette.surface2,
                error = palette.danger,
                onError = Color(0xFF2A0A0A),
            )
        }
    }
    CompositionLocalProvider(LocalAlyaPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AlyaTypography,
            shapes = AlyaShapes,
            content = content,
        )
    }
}
