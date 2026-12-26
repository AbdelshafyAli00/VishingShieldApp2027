package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

/*
 اختبارات تقسيم الأيام (Today / Yesterday / ...).
 التقسيم بالتاريخ على التقويم مش بعدد الساعات، فبنبني الأوقات بتواريخ حقيقية.
 */
class TimeUtilsTest {

    private val zone = ZoneId.systemDefault()

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime.of(year, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    // "دلوقتي" ثابتة: 28 نوفمبر 2026 الساعة 12 الضهر
    private val now = millis(2026, 11, 28, 12)

    @Test
    fun sameDay_isToday() {
        assertEquals(DayGroup.Today, dayGroupOf(millis(2026, 11, 28, 0, 5), now))
    }

    @Test
    fun lateYesterday_isYesterday_evenIfOnlyHoursAgo() {
        val lateYesterday = millis(2026, 11, 27, 23)
        assertEquals(DayGroup.Yesterday, dayGroupOf(lateYesterday, now))
    }

    @Test
    fun twoToSixDaysAgo_isThisWeek() {
        assertEquals(DayGroup.ThisWeek, dayGroupOf(millis(2026, 11, 26, 12), now))
        assertEquals(DayGroup.ThisWeek, dayGroupOf(millis(2026, 11, 22, 12), now))
    }

    @Test
    fun sevenDaysOrMore_isEarlier() {
        assertEquals(DayGroup.Earlier, dayGroupOf(millis(2026, 11, 21, 12), now))
        assertEquals(DayGroup.Earlier, dayGroupOf(millis(2026, 1, 1, 12), now))
    }

    @Test
    fun futureTimestamp_isToday() {
        assertEquals(DayGroup.Today, dayGroupOf(millis(2026, 11, 29, 12), now))
    }

    @Test
    fun groupsAreDeclaredInDisplayOrder() {
        assertEquals(
            listOf(DayGroup.Today, DayGroup.Yesterday, DayGroup.ThisWeek, DayGroup.Earlier),
            DayGroup.entries.toList()
        )
    }
}