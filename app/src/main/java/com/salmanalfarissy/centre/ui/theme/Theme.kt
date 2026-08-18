package com.salmanalfarissy.centre.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Cream,
    primaryContainer = DeepGreenLight,
    onPrimaryContainer = Cream,
    secondary = Gold,
    onSecondary = InkText,
    secondaryContainer = GoldLight,
    onSecondaryContainer = InkText,
    tertiary = NavyBlue,
    onTertiary = Cream,
    background = Cream,
    onBackground = InkText,
    surface = Cream,
    onSurface = InkText,
    surfaceVariant = CreamDark,
    onSurfaceVariant = MutedText,
    error = ErrorRed,
    outline = MutedText
)

private val DarkColors = darkColorScheme(
    primary = DeepGreenLight,
    onPrimary = InkText,
    primaryContainer = DeepGreenDark,
    onPrimaryContainer = Cream,
    secondary = GoldLight,
    onSecondary = InkText,
    tertiary = NavyBlueLight,
    background = Color(0xFF10201B),
    onBackground = Cream,
    surface = Color(0xFF16261F),
    onSurface = Cream,
    error = ErrorRed
)

@Composable
fun SalmanAlFarissyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
