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

val GraphiteBlack = Color(0xFF0A1114)
val GraphiteSurface = Color(0xFF111C20)
val GraphitePanel = Color(0xFF17272B)
val Bronze = Color(0xFFE0A04B)
val BronzeBright = Color(0xFFFFC45C)
val BronzeMuted = Color(0xFFB77C32)
val WarmIvory = Color(0xFFFFF0D8)
val WarmGrey = Color(0xFFD7D8D2)
val HighContrastWhite = Color(0xFFFFFBF2)

private val AppColors = darkColorScheme(
    primary = BronzeBright,
    onPrimary = Color(0xFF1A1106),
    primaryContainer = Color(0xFF3A2812),
    onPrimaryContainer = HighContrastWhite,
    secondary = Color(0xFF3BC7B1),
    onSecondary = Color(0xFF041816),
    secondaryContainer = Color(0xFF123A37),
    onSecondaryContainer = HighContrastWhite,
    tertiary = Color(0xFFF07B57),
    onTertiary = Color(0xFF220A05),
    tertiaryContainer = Color(0xFF4A2118),
    onTertiaryContainer = HighContrastWhite,
    background = GraphiteBlack,
    onBackground = HighContrastWhite,
    surface = GraphiteSurface,
    onSurface = HighContrastWhite,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = WarmGrey,
    outline = Color(0xFF9B7B4E),
    outlineVariant = Color(0xFF365157),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private val BaseTypography = Typography()

private val AppTypography = Typography(
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
    ),
    titleSmall = BaseTypography.titleSmall.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
    ),
    bodyLarge = BaseTypography.bodyLarge.copy(
        fontSize = 17.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = BaseTypography.bodyMedium.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        letterSpacing = 0.3.sp,
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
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
