package com.discipline.planner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.discipline.planner.data.entity.ThemeMode

private val Green = Color(0xFF53D769)
private val FinanceCyan = Color(0xFF00DDE8)
private val DeepGreen = Color(0xFF07100B)
private val Ink = Color(0xFF0B100D)
private val Panel = Color(0xFF121A15)
private val PanelHigh = Color(0xFF1A241D)
private val Mist = Color(0xFFEAF6ED)
private val Muted = Color(0xFF9AA69E)

private val DarkScheme = darkColorScheme(
    primary = Green,
    secondary = Color(0xFFA7E8B4),
    tertiary = Color(0xFF8FD6FF),
    background = DeepGreen,
    surface = Ink,
    surfaceVariant = Panel,
    primaryContainer = Color(0xFF173D22),
    secondaryContainer = PanelHigh,
    onPrimary = Color(0xFF06210D),
    onBackground = Mist,
    onSurface = Mist,
    onSurfaceVariant = Muted,
    outline = Color(0xFF2D3A32),
    outlineVariant = Color(0xFF202B24)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF1C7C38),
    secondary = Color(0xFF396B45),
    background = Color(0xFFF8FBF7),
    surface = Color.White,
    surfaceVariant = Color(0xFFE7F0E8)
)

@Composable
fun DisciplinePlannerTheme(themeMode: ThemeMode = ThemeMode.DARK, content: @Composable () -> Unit) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    CompactVisualScale {
        MaterialTheme(
            colorScheme = if (useDark) DarkScheme else LightScheme,
            typography = androidx.compose.material3.Typography(),
            content = content
        )
    }
}

@Composable
fun FinancePlannerTheme(content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme.copy(
        primary = FinanceCyan,
        secondary = Color(0xFF65F4FF),
        primaryContainer = Color(0xFF06363A),
        secondaryContainer = Color(0xFF092B2D),
        onPrimary = Color(0xFF001F23)
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = MaterialTheme.typography,
        content = content
    )
}

@Composable
private fun CompactVisualScale(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density = density.density, fontScale = 0.78f),
        content = content
    )
}

val ColorScheme.success: Color
    get() = Green
