package com.nikitaenfys.nyugdij.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GraphiteBlack = Color(0xFF10100F)
val GraphiteSurface = Color(0xFF1B1A18)
val GraphitePanel = Color(0xFF24211D)
val Bronze = Color(0xFFD49A45)
val BronzeBright = Color(0xFFF0B65A)
val BronzeMuted = Color(0xFFB77C32)
val WarmIvory = Color(0xFFF3E8D3)
val WarmGrey = Color(0xFFC9BCA7)

private val AppColors = darkColorScheme(
    primary = Bronze,
    onPrimary = Color(0xFF22160A),
    primaryContainer = Color(0xFF4B321A),
    onPrimaryContainer = Color(0xFFFFDCAC),
    secondary = BronzeMuted,
    onSecondary = Color(0xFF24170B),
    secondaryContainer = Color(0xFF3B2A18),
    onSecondaryContainer = Color(0xFFF3D2A0),
    tertiary = BronzeBright,
    onTertiary = Color(0xFF251708),
    tertiaryContainer = Color(0xFF49331B),
    onTertiaryContainer = Color(0xFFFFDDA8),
    background = GraphiteBlack,
    onBackground = WarmIvory,
    surface = GraphiteSurface,
    onSurface = WarmIvory,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = WarmGrey,
    outline = Color(0xFF8F7757),
    outlineVariant = Color(0xFF514537),
    error = Color(0xFFFFB4AB),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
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
        letterSpacing = 0.4.sp,
    ),
)

@Composable
fun NyugdijTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
