package com.smartnutrition.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SnfColors.Seed,
    onPrimary = SnfColors.OnSeed,
    primaryContainer = SnfColors.SurfaceVariant,
    onPrimaryContainer = Color(0xFF003736),
    secondary = SnfColors.SeedLight,
    onSecondary = Color(0xFF00302F),
    background = SnfColors.Surface,
    surface = Color.White,
    onSurface = Color(0xFF1A1C1C),
    outline = SnfColors.Outline,
)

private val DarkColors = darkColorScheme(
    primary = SnfColors.SeedLight,
    onPrimary = Color(0xFF00302F),
    primaryContainer = Color(0xFF005452),
    onPrimaryContainer = SnfColors.SurfaceVariant,
    secondary = SnfColors.Seed,
    onSecondary = SnfColors.OnSeed,
    background = Color(0xFF0F1514),
    surface = Color(0xFF1B2322),
    onSurface = Color(0xFFE3EAE9),
    outline = SnfColors.Outline,
)

@Composable
fun SmartNutritionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors: ColorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = SnfTypography,
        content = content,
    )
}
