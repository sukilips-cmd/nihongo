package com.sukilips.nihongo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sukilips.nihongo.core.settings.ThemeMode

private val Vermilion = Color(0xFFB7282E)
private val VermilionSoft = Color(0xFFE85D62)
private val Indigo = Color(0xFF2B4C7E)
private val Gold = Color(0xFFC9A227)
private val Sakura = Color(0xFFFFE4E8)

private val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    primaryContainer = Sakura,
    onPrimaryContainer = Color(0xFF5A0A0E),
    secondary = Indigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6F5),
    tertiary = Gold,
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7),
    surfaceVariant = Color(0xFFF3ECE6),
)

private val DarkColors = darkColorScheme(
    primary = VermilionSoft,
    onPrimary = Color(0xFF3C0507),
    primaryContainer = Color(0xFF6E1C20),
    onPrimaryContainer = Sakura,
    secondary = Color(0xFF9DB8E6),
    onSecondary = Color(0xFF0F2444),
    secondaryContainer = Color(0xFF1F3559),
    tertiary = Color(0xFFE6C766),
    background = Color(0xFF121212),
    surface = Color(0xFF181818),
    surfaceVariant = Color(0xFF262626),
)

@Composable
fun NihongoTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
