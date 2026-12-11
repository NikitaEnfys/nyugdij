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

val GraphiteBlack = Color(0xFF071117)
val GraphiteSurface = Color(0xFF0D1C24)
val GraphitePanel = Color(0xFF132933)

val Brass = Color(0xFFE6B96A)
val Copper = Color(0xFFD8734F)
val Verdigris = Color(0xFF4DC6B6)
val VerdigrisMuted = Color(0xFF2D7E78)

val WarmIvory = Color(0xFFF4EBDD)
val WarmGrey = Color(0xFFC9D2D1)
val HighContrastWhite = Color(0xFFFFFCF7)

private val AppColors = darkColorScheme(
    primary = Brass,
    onPrimary = Color(0xFF1E1407),
    primaryContainer = Color(0xFF3B2C17),
    onPrimaryContainer = HighContrastWhite,

    secondary = Verdigris,
    onSecondary = Color(0xFF031A18),
    secondaryContainer = Color(0xFF123834),
    onSecondaryContainer = HighContrastWhite,

    tertiary = Copper,
    onTertiary = Color(0xFF210B05),
    tertiaryContainer = Color(0xFF452118),
    onTertiaryContainer = HighContrastWhite,

    background = GraphiteBlack,
    onBackground = HighContrastWhite,

    surface = GraphiteSurface,
    onSurface = HighContrastWhite,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = WarmGrey,

    outline = Color(0xFF816B4B),
    outlineVariant = Color(0xFF29434B),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(7.dp),
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(17.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val BaseTypography = Typography()

private val AppTypography = Typography(
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 35.sp,
        letterSpacing = (-0.7).sp,
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 25.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = (-0.25).sp,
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
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 0.45.sp,
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.25.sp,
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
