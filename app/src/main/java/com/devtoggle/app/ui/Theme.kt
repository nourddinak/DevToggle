package com.devtoggle.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Colors outside Material's scheme: the status colors. */
@Immutable
data class Tones(val good: Color, val warn: Color, val bad: Color, val card: Color, val line: Color)

private val LightTones = Tones(
    good = Color(0xFF16A34A),
    warn = Color(0xFFD97706),
    bad = Color(0xFFDC2626),
    card = Color(0xFFF3F5F9),
    line = Color(0xFFE3E7EE),
)

private val DarkTones = Tones(
    good = Color(0xFF22C55E),
    warn = Color(0xFFF59E0B),
    bad = Color(0xFFF87171),
    card = Color(0xFF111113),
    line = Color(0xFF222226),
)

val LocalTones = staticCompositionLocalOf { LightTones }

private val Light = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FF),
    onPrimaryContainer = Color(0xFF0B2A6B),
    secondaryContainer = Color(0xFFE8EDF6),
    background = Color.White,
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF3F5F9),
    onSurfaceVariant = Color(0xFF5B6576),
    surfaceContainer = Color(0xFFF3F5F9),
    surfaceContainerLow = Color(0xFFF7F8FB),
    surfaceContainerHigh = Color(0xFFEDF0F5),
    surfaceContainerHighest = Color(0xFFE6EAF1),
    outline = Color(0xFFCBD2DD),
    outlineVariant = Color(0xFFE3E7EE),
    error = Color(0xFFDC2626),
)

/** Pure black. */
private val Dark = darkColorScheme(
    primary = Color(0xFF5B9BFF),
    onPrimary = Color(0xFF001A44),
    primaryContainer = Color(0xFF13274D),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondaryContainer = Color(0xFF1A1A1E),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF111113),
    onSurfaceVariant = Color(0xFF9AA3B2),
    surfaceContainer = Color(0xFF111113),
    surfaceContainerLow = Color(0xFF0A0A0B),
    surfaceContainerHigh = Color(0xFF17171A),
    surfaceContainerHighest = Color(0xFF1E1E22),
    outline = Color(0xFF34343A),
    outlineVariant = Color(0xFF222226),
    error = Color(0xFFF87171),
)

private val Type = Typography().let {
    it.copy(
        displaySmall = it.displaySmall.copy(fontWeight = FontWeight.Bold),
        headlineMedium = it.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = it.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = it.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun DevToggleTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalTones provides if (dark) DarkTones else LightTones) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, content = content)
    }
}

val tones: Tones @Composable get() = LocalTones.current
