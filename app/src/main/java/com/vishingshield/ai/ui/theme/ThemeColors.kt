package com.vishingshield.ai.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 مكان واحد لكل ألوان التطبيق (Dark و Light).
 الصفحات بتكتب AppColors.Teal / AppColors.Card ... واللون بيتحدد لوحده حسب الـ Mode.
 */
data class AppColors(
    val background: Color,        // خلفية الشاشة
    val surface: Color,           // سطح
    val primary: Color,           // اللون المميز
    val textPrimary: Color,       // النص الأساسي
    val textSecondary: Color,     // النص الصغير
    val inputBackground: Color,   // خانات الكتابة

    // ألوان إضافية الصفحات محتاجاها
    val card: Color,              // الكروت
    val protectedCard: Color,     // كارت Protected
    val danger: Color,            // أحمر للدواير والخلفيات
    val dangerText: Color,        // أحمر للنصوص
    val dangerCard: Color,        // خلفية كارت الخطر
    val warning: Color,           // برتقالي
    val blue: Color,              // أزرق (View All)
    val overlay: Color,           // طبقة شفافة فوق الكروت والفلتر المختار
    val inset: Color,             // الفواصل والمساحات الغاطسة جوه الكروت
) {
    companion object {
        val Background: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
        val Teal: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.primary
        val TextPrimary: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary
        val TextSecondary: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary
        val InputBackground: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.inputBackground
        val Card: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.card
        val ProtectedCard: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.protectedCard
        val Danger: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.danger
        val DangerText: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.dangerText
        val DangerCard: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.dangerCard
        val Warning: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.warning
        val Blue: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.blue
        val Overlay: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.overlay
        val Inset: Color
            @Composable @ReadOnlyComposable get() = LocalAppColors.current.inset
    }
}

// Dark Mode (الافتراضي)
val DarkColors = AppColors(
    background = Color(0xFF18253F),
    surface = Color(0xFF18253F),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA9B9D0),
    inputBackground = Color(0xFF2F466B),
    card = Color(0xFF2D4263),
    protectedCard = Color(0xFF2A5560),
    danger = Color(0xFFD93025),
    dangerText = Color(0xFFFF8F8F),
    dangerCard = Color(0xFF5A2D3C),
    warning = Color(0xFFF59E0B),
    blue = Color(0xFF4C9BFF),
    overlay = Color(0xFFFFFFFF),
    inset = Color(0xFF18253F)
)

// Light Mode
val LightColors = AppColors(
    background = Color(0xFFF7FAFF),
    surface = Color(0xFFF7FAFF),
    primary = Color(0xFF4EE1C2),
    textPrimary = Color(0xFF18253F),
    textSecondary = Color(0xFF64748B),
    inputBackground = Color(0xFFE8EEF7),
    card = Color(0xFFFFFFFF),
    protectedCard = Color(0xFFDDF5EF),
    danger = Color(0xFFD93025),
    dangerText = Color(0xFFC62828),
    dangerCard = Color(0xFFFDE8E8),
    warning = Color(0xFFB45309),
    blue = Color(0xFF1D6FD8),
    overlay = Color(0xFF18253F),
    inset = Color(0xFFE8EEF7)
)

val LocalAppColors = staticCompositionLocalOf {
    DarkColors
}