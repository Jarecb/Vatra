package com.vatra.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFF002B7F), // Romanian Blue
    secondary = Color(0xFFFCD116), // Romanian Yellow
    tertiary = Color(0xFFCE1126) // Romanian Red
)

private val LightColorPalette = lightColorScheme(
    primary = Color(0xFF002B7F),
    secondary = Color(0xFFFCD116),
    tertiary = Color(0xFFCE1126)
)

@Composable
fun VatraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> DarkColorPalette
        else -> LightColorPalette
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VatraTypography,
        shapes = Shapes,
        content = content
    )
}
