
package com.vishingshield.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = Turquoise,
    onPrimary = NavyBackground,
    background = NavyBackground,
    onBackground = White,
    surface = NavyBackground,
    onSurface = White
)

@Composable
fun VishingShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
