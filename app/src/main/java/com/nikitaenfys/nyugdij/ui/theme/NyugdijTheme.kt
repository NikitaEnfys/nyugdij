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

val GraphiteBlack = Color(0xFF090A0A)
val GraphiteSurface = Color(0xFF121313)
val GraphitePanel = Color(0xFF191817)
val Bronze = Color(0xFFE0A64E)
val BronzeBright = Color(0xFFF5C36B)
val BronzeMuted = Color(0xFFC28B3D)
val WarmIvory = Color(0xFFFFF4E2)
val WarmGrey = Color(0xFFE1D4C0)
val HighContrastWhite = Color(0xFFFFFBF4)

private val AppColors = darkColorScheme(
    primary = BronzeBright,
    onPrimary = Color(0xFF1A1106),
    primaryContainer = Color(0xFF352413),
    onPrimaryContainer = HighContrastWhite,
    secondary = Bronze,
    onSecondary = Color(0xFF171006),
    secondaryContainer = Color(0xFF2A2015),
    onSecondaryContainer = HighContrastWhite,
    tertiary = Color(0xFFFFD58E),
    onTertiary = Color(0xFF181006),
    tertiaryContainer = Color(0xFF332713),
    onTertiaryContainer = HighContrastWhite,
    background = GraphiteBlack,
    onBackground = HighContrastWhite,
    surface = GraphiteSurface,
    onSurface = HighContrastWhite,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = WarmGrey,
    outline = Color(0xFFB99564),
    outlineVariant = Color(0xFF6D5A41),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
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
