
package com.vishingshield.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
fun VishingShieldApp2027Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}

// Keep the old theme name for the Welcome and Onboarding screens.
@Composable
fun VishingShieldTheme(
    content: @Composable () -> Unit
) {
    VishingShieldApp2027Theme(content = content)
}
