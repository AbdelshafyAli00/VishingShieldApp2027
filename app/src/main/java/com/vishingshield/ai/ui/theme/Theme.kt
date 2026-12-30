package com.vishingshield.ai.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/*
 ============================================================
 ثيم التطبيق: Dark (الافتراضي) أو Light، حسب darkTheme اللي جاي من MainActivity.
 كل مكونات Material (نوافذ، اختيار تاريخ، ripple ...) بتاخد ألوان التطبيق تلقائياً.
 ============================================================
 */
private fun schemeFor(colors: AppColors, darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = colors.primary,
        onPrimary = colors.background,
        primaryContainer = colors.protectedCard,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.blue,
        onSecondary = colors.background,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.card,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.card,
        onSurfaceVariant = colors.textSecondary,
        surfaceDim = colors.background,
        surfaceBright = colors.card,
        surfaceContainerLowest = colors.background,
        surfaceContainerLow = colors.background,
        surfaceContainer = colors.card,
        surfaceContainerHigh = colors.card,
        surfaceContainerHighest = colors.card,
        error = colors.danger,
        onError = Color.White,
        errorContainer = colors.dangerCard,
        onErrorContainer = colors.dangerText,
        outline = colors.textSecondary,
        outlineVariant = colors.textSecondary.copy(alpha = 0.3f)
    )
}

@Composable
fun VishingShieldTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = schemeFor(appColors, darkTheme),
            typography = AppTypography,
            content = content
        )
    }
}