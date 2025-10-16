package com.macas.raffle.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF0D2233)
private val Cyan = Color(0xFF33D6FF)
private val Pink = Color(0xFFFF4D8D)
private val Orange = Color(0xFFFFA74D)
private val Purple = Color(0xFFAA66FF)

private val DarkColors = darkColorScheme(
    primary = Cyan,
    secondary = Pink,
    tertiary = Orange,
    background = Navy,
    surface = Navy,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFEFF6FB),
    onSurface = Color(0xFFEFF6FB)
)

@Composable
fun MacasTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
