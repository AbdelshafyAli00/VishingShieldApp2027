package com.vishingshield.ai.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.staticCompositionLocalOf

data class AppColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val inputBackground: Color,
    val warning: Color,
    val overlay: Color,
    val dangerText: Color,
    val protectedCard: Color,
    val dangerCard: Color,
    val blue: Color,
    val inset: Color
)

// Dark Mode
val DarkColors = AppColors(
    background = Color(0xFF18253F),
    surface = Color(0xFF24365F),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA9B9D0),
    inputBackground = Color(0xFF2F466B),
    warning = Color(0xFFFFB66D),
    overlay = Color(0xFFFFFFFF),
    dangerText = Color(0xFFFF929B),
    protectedCard = Color(0xFF2A5560),
    dangerCard = Color(0xFF5A2D3C),
    blue = Color(0xFF4C9BFF),
    inset = Color(0xFF18253F)
)

// Light Mode
val LightColors = AppColors(
    background = Color(0xFFF7FAFF),
    surface = Color(0xFFFFFFFF),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFF18253F),
    textSecondary = Color(0xFF64748B),
    inputBackground = Color(0xFFE8EEF7),
    warning = Color(0xFFB45309),
    overlay = Color(0xFF18253F),
    dangerText = Color(0xFFC62828),
    protectedCard = Color(0xFFDDF5EF),
    dangerCard = Color(0xFFFDE8E8),
    blue = Color(0xFF1D6FD8),
    inset = Color(0xFFE8EEF7)
)

val LocalAppColors = staticCompositionLocalOf {
    DarkColors
}
