package com.vatra.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorPalette = darkColorScheme(
    primary = VatraColors.Purple200,
    secondary = VatraColors.Teal200,
    background = VatraColors.Black,
    surface = VatraColors.Black,
    onPrimary = VatraColors.Black,
    onSecondary = VatraColors.White,
    onBackground = VatraColors.White,
    onSurface = VatraColors.White,
)

private val LightColorPalette = lightColorScheme(
    primary = VatraColors.Purple500,
    secondary = VatraColors.Teal200,
    background = VatraColors.White,
    surface = VatraColors.White,
    onPrimary = VatraColors.White,
    onSecondary = VatraColors.Black,
    onBackground = VatraColors.Black,
    onSurface = VatraColors.Black,
)

@Composable
fun VatraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
