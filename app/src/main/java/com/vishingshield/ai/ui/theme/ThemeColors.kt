package com.vishingshield.ai.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

data class AppColors(

val DarkColors = AppColors(
    background = Color(0xFF18253F),
    surface = Color(0xFF18253F),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA9B9D0),
)

val LightColors = AppColors(
    background = Color(0xFFF7FAFF),
    surface = Color(0xFFF7FAFF),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFF18253F),
    textSecondary = Color(0xFF64748B),
)

val LocalAppColors = staticCompositionLocalOf {
    DarkColors
}