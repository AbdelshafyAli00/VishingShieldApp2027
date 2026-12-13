package com.vishingshield.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/*
 ============================================================
 ثيم التطبيق: غامق دايماً (خلفية كحلي) ومبني من AppColors.
 قبل كده كان قالب Android الافتراضي (بنفسجي) وبيتغير مع Light/Dark في الموبايل،
 فأي مكون ماخدش لون صريح (نافذة، اختيار تاريخ، مؤشر الكتابة، ripple) كان بيطلع بلون مختلف.
 دلوقتي كل مكونات Material بتاخد ألوان التطبيق تلقائياً.
 ============================================================
 */
private val AppColorScheme = darkColorScheme(
    primary = AppColors.Teal,
    onPrimary = AppColors.Background,
    primaryContainer = AppColors.ProtectedCard,
    onPrimaryContainer = AppColors.TextPrimary,
    secondary = AppColors.Blue,
    onSecondary = AppColors.Background,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Card,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.Card,
    onSurfaceVariant = AppColors.TextSecondary,
    surfaceDim = AppColors.Background,
    surfaceBright = AppColors.Card,
    surfaceContainerLowest = AppColors.Background,
    surfaceContainerLow = AppColors.Background,
    surfaceContainer = AppColors.Card,
    surfaceContainerHigh = AppColors.Card,
    surfaceContainerHighest = AppColors.Card,
    error = AppColors.Danger,
    onError = Color.White,
    errorContainer = AppColors.DangerCard,
    onErrorContainer = AppColors.DangerText,
    outline = AppColors.TextSecondary,
    outlineVariant = AppColors.TextSecondary.copy(alpha = 0.3f)
)

@Composable
fun VishingShieldApp2027Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}