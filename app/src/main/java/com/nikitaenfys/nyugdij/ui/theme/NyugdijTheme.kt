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

val GraphiteBlack = Color(0xFF0D0F10)
val GraphiteSurface = Color(0xFF15191A)
val GraphitePanel = Color(0xFF1D2324)
val Bronze = Color(0xFFC9924A)
val BronzeBright = Color(0xFFE7B96A)
val BronzeMuted = Color(0xFFA8783D)
val WarmIvory = Color(0xFFF4E8D5)
val WarmGrey = Color(0xFFD5CEC2)
val HighContrastWhite = Color(0xFFF8F5EF)

private val AppColors = darkColorScheme(
    primary = BronzeBright,
    onPrimary = Color(0xFF1A1106),
    primaryContainer = Color(0xFF3A2C1C),
    onPrimaryContainer = HighContrastWhite,
    secondary = Color(0xFF6FA6A1),
    onSecondary = Color(0xFF071413),
    secondaryContainer = Color(0xFF173130),
    onSecondaryContainer = HighContrastWhite,
    tertiary = Color(0xFFC97B5B),
    onTertiary = Color(0xFF1B0D09),
    tertiaryContainer = Color(0xFF3B2119),
    onTertiaryContainer = HighContrastWhite,
    background = GraphiteBlack,
    onBackground = HighContrastWhite,
    surface = GraphiteSurface,
    onSurface = HighContrastWhite,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = WarmGrey,
    outline = Color(0xFF89755A),
    outlineVariant = Color(0xFF3B4342),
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
