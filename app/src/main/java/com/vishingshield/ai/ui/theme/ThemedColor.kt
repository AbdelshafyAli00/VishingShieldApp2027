package com.vishingshield.ai.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Keeps the screen's original color in Dark Mode,
// and takes the matching color from LightColors in Light Mode.
@Composable
fun themed(dark: Color, light: AppColors.() -> Color): Color =
    if (LocalAppColors.current == DarkColors) dark else LightColors.light()
