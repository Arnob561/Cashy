package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CashyExtendedColors(
    val innerSurface: Color,
    val border: Color,
    val elevatedSurface: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val LocalCashyColors = staticCompositionLocalOf {
    CashyExtendedColors(
        innerSurface = CashySurfaceInnerDark,
        border = CashyBorderDark,
        elevatedSurface = CashySurfaceElevatedDark,
        textMuted = CashyTextSecondaryDark,
        isDark = true
    )
}

private val CashyDarkColorScheme = darkColorScheme(
    primary = CashyGradYellow,
    onPrimary = Color(0xFF141414),
    secondary = CashyGradLavender,
    onSecondary = Color(0xFF141414),
    tertiary = CategoryMint,
    onTertiary = Color(0xFF141414),
    background = CashyBgDark,
    onBackground = CashyTextPrimaryDark,
    surface = CashySurfaceDark,
    onSurface = CashyTextPrimaryDark,
    surfaceVariant = CashySurfaceElevatedDark,
    onSurfaceVariant = CashyTextSecondaryDark,
    outline = CashyBorderDark,
    error = CashyErrorRed,
    onError = Color(0xFF141414)
)

private val CashyLightColorScheme = lightColorScheme(
    primary = Color(0xFF2B2D14),
    onPrimary = Color.White,
    secondary = Color(0xFF4B4E75),
    onSecondary = Color.White,
    tertiary = Color(0xFF2E5E3E),
    onTertiary = Color.White,
    background = CashyBgLight,
    onBackground = CashyTextPrimaryLight,
    surface = CashySurfaceLight,
    onSurface = CashyTextPrimaryLight,
    surfaceVariant = CashySurfaceElevatedLight,
    onSurfaceVariant = CashyTextSecondaryLight,
    outline = CashyBorderLight,
    error = Color(0xFFB3261E),
    onError = Color.White
)

val CashyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CashyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CashyDarkColorScheme else CashyLightColorScheme
    val extendedColors = if (darkTheme) {
        CashyExtendedColors(
            innerSurface = CashySurfaceInnerDark,
            border = CashyBorderDark,
            elevatedSurface = CashySurfaceElevatedDark,
            textMuted = CashyTextSecondaryDark,
            isDark = true
        )
    } else {
        CashyExtendedColors(
            innerSurface = CashySurfaceInnerLight,
            border = CashyBorderLight,
            elevatedSurface = CashySurfaceElevatedLight,
            textMuted = CashyTextSecondaryLight,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalCashyColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CashyTypography,
            shapes = CashyShapes,
            content = content
        )
    }
}
