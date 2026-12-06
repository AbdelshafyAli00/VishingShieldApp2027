package com.vishingshield.ai.ui.theme

import androidx.compose.ui.graphics.Color

/*
 مكان واحد لكل ألوان التطبيق.
 لو عايزة تغيري لون في التطبيق كله، غيريه هنا بس.
 */
object AppColors {
    val Background = Color(0xFF16213E)      // خلفية الشاشة
    val Card = Color(0xFF2D4263)            // لون الكروت
    val Teal = Color(0xFF4EE2C1)            // الأخضر المميز (Safe / Active)
    val ProtectedCard = Color(0xFF2A5560)   // كارت "Protected"

    val Danger = Color(0xFFD93025)          // أحمر غامق (للدواير والخلفيات)
    val DangerText = Color(0xFFFF8F8F)      // أحمر فاتح للنصوص (تباين 4.6:1 على الكارت، كان 3.65)
    val DangerCard = Color(0xFF5A2D3C)      // خلفية كارت الحماية لما تكون مقفولة

    val Warning = Color(0xFFF59E0B)         // برتقالي (للمكالمات المحظورة)

    val Blue = Color(0xFF4C9BFF)            // لون "View All"
    val TextPrimary = Color.White
    val TextSecondary = Color(0xFFB8C2D6)   // رمادي فاتح للنصوص الصغيرة
}