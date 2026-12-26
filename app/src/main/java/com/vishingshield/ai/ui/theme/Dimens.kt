package com.vishingshield.ai.ui.theme
import com.vishingshield.ai.ui.theme.AppColors

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 ============================================================
 المقاسات المشتركة بين كل الصفحات (زي AppColors بالظبط، بس للأحجام).
 لو عايزة تكبري الكروت أو تغيري المسافات في التطبيق كله، غيريها هنا بس.
 ============================================================
 */
object Dimens {
    val ScreenHorizontal = 20.dp        // المسافة على جنب الشاشة (يمين وشمال)
    val ListSpacing = 8.dp              // المسافة بين الكروت في أي قائمة

    val CardRadius = 16.dp              // تدوير زوايا كروت القوائم
    val CardPaddingHorizontal = 16.dp
    val CardPaddingVertical = 12.dp

    val LeadingIconSize = 48.dp         // الدايرة أو المربع الملون اللي فيه الأيقونة (مكالمة / رسالة)
    val LeadingGlyphSize = 28.dp        // الأيقونة اللي جواه
    val TileRadius = 12.dp              // تدوير المربع الملون (في الرسايل)

    val ChipHeight = 44.dp              // ارتفاع الفلتر (44dp عشان الضغط بالصباع)
    val SectionGap = 32.dp              // المسافة قبل عنوان قسم جديد (زي Recent Activity)
    val CardInnerGap = 16.dp            // المسافة بين الأيقونة والنص جوه الكروت الكبيرة
}

object TextSizes {
    val ScreenTitle = 24.sp             // عنوان الصفحة (Home / Calls / Messages / Settings / Call Analysis)
    val HeroTitle = 24.sp               // الاسم أو الرقم البارز جوه الصفحة (اسم التطبيق في About، اسم المستخدم في Profile، رقم المكالمة)
    val Title = 17.sp                   // العنوان في كارت القائمة (الرقم / عنوان الرسالة)
    val Body = 13.sp                    // السطر التاني (الحالة / نص الرسالة)
    val Caption = 12.sp                 // أصغر سطر (السبب / الوقت)
    val SectionHeader = 13.sp           // عنوان المجموعة (TODAY / YESTERDAY)
    val Chip = 14.sp                    // كلمة الفلتر
    val Empty = 15.sp                   // رسالة "مفيش حاجة"
    val CardTitle = 18.sp               // عنوان الكارت الكبير (Protected)
    val SectionTitle = 16.sp            // عنوان القسم / اسم الميزة (Recent Activity, Call Analysis)
    val Link = 14.sp                    // الرابط (View All)
}