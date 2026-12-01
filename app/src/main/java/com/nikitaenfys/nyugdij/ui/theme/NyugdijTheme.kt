package com.nikitaenfys.nyugdij.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF315E48),
    onPrimary = Color.White,
    secondary = Color(0xFF6A5D3B),
    tertiary = Color(0xFF486275),
    background = Color(0xFFF8F7F1),
    surface = Color(0xFFF8F7F1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ED3B4),
    secondary = Color(0xFFD8C58F),
    tertiary = Color(0xFFAECBE0),
)

@Composable
fun NyugdijTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
