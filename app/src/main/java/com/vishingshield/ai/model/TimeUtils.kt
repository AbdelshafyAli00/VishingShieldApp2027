package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/*
 ============================================================
 أدوات الوقت المشتركة: المكالمات والرسائل (وأي حاجة جاية) بتستخدمها،
 فالتاريخ بيتقسم لمجموعات بنفس الطريقة في كل التطبيق.
 ============================================================
 */

internal const val MINUTE_MS = 60_000L
internal const val HOUR_MS = 60 * MINUTE_MS
internal const val DAY_MS = 24 * HOUR_MS

// مجموعة اليوم اللي بتتعرض كعنوان (Today / Yesterday / ...).
// الترتيب هنا هو ترتيب ظهورهم في الشاشة.
enum class DayGroup {
    Today,
    Yesterday,
    ThisWeek,
    Earlier
}

// بتحدد المجموعة بالتاريخ على التقويم (مش بعدد الساعات):
// رسالة الساعة 11 بالليل إمبارح بتبقى Yesterday حتى لو فات عليها ساعتين بس.
fun dayGroupOf(timestamp: Long, now: Long = System.currentTimeMillis()): DayGroup {
    val zone = ZoneId.systemDefault()
    val day = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return when (ChronoUnit.DAYS.between(day, today)) {
        in Long.MIN_VALUE..0L -> DayGroup.Today   // النهارده (أو وقت في المستقبل بالغلط)
        1L -> DayGroup.Yesterday
        in 2L..6L -> DayGroup.ThisWeek
        else -> DayGroup.Earlier
    }
}

// بترجع وقت من "بقاله كام" لحد دلوقتي، عشان نبني بيانات تجريبية
fun millisAgo(minutes: Long = 0, hours: Long = 0, days: Long = 0): Long =
    System.currentTimeMillis() - minutes * MINUTE_MS - hours * HOUR_MS - days * DAY_MS
