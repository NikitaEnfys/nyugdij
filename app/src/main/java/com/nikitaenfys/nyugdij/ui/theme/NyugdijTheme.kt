package com.nikitaenfys.nyugdij.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6A4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EEDD),
    onPrimaryContainer = Color(0xFF153626),
    secondary = Color(0xFF826A3F),
    secondaryContainer = Color(0xFFF2E5C5),
    tertiary = Color(0xFF3F6B7E),
    tertiaryContainer = Color(0xFFD8EBF3),
    background = Color(0xFFF7F8F3),
    surface = Color(0xFFFDFDF9),
    surfaceVariant = Color(0xFFE7EAE3),
    outlineVariant = Color(0xFFD4D9D0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8D8B7),
    primaryContainer = Color(0xFF244D37),
    secondary = Color(0xFFE0C892),
    tertiary = Color(0xFFA9D1E2),
    background = Color(0xFF111510),
    surface = Color(0xFF171C16),
    surfaceVariant = Color(0xFF252B24),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

private val AppTypography = Typography(
    headlineLarge = Typography().headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = Typography().headlineMedium.copy(
        fontWeight = FontWeight.Bold,
    ),
    headlineSmall = Typography().headlineSmall.copy(
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = Typography().titleLarge.copy(
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
    ),
    labelLarge = Typography().labelLarge.copy(
        fontWeight = FontWeight.SemiBold,
    ),
)

@Composable
fun NyugdijTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
