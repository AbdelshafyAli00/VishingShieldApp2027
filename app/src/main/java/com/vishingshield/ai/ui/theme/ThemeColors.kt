
package com.vishingshield.ai.ui.theme

import androidx.compose.ui.graphics.Color

import androidx.compose.runtime.staticCompositionLocalOf

data class AppColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val inputBackground: Color
)

// Dark Mode - نفس ألوان التصميم الحالي
val DarkColors = AppColors(
    background = Color(0xFF18253F),
    surface = Color(0xFF18253F),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA9B9D0),
    inputBackground = Color(0xFF2F466B)
)

// Light Mode - الألوان المقترحة
val LightColors = AppColors(
    background = Color(0xFFF7FAFF),
    surface = Color(0xFFF7FAFF),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFF18253F),
    textSecondary = Color(0xFF64748B),
    inputBackground = Color(0xFFE8EEF7)
)


val LocalAppColors = staticCompositionLocalOf {
    DarkColors
}