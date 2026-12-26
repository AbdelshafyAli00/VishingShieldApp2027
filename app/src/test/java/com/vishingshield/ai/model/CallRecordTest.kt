package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import org.junit.Assert.assertEquals
import org.junit.Test

/*
 اختبارات حالة المكالمة والوقت المكتوب (منذ كام).
 بنبعت now بإيدينا عشان النتيجة تبقى ثابتة مهما كان الوقت الحقيقي.
 */
class CallRecordTest {

    private val now = 1_800_000_000_000L

    private fun callAt(msAgo: Long) = CallRecord("+20 100 000 0000", true, now - msAgo)

    // ---------- الحالة (status) ----------

    @Test
    fun status_safeCall_isSafe() {
        assertEquals(CallStatus.Safe, CallRecord("1", isSafe = true, timestamp = 0L).status)
    }

    @Test
    fun status_unsafeCall_isSuspicious() {
        assertEquals(CallStatus.Suspicious, CallRecord("1", isSafe = false, timestamp = 0L).status)
    }

    @Test
    fun status_blockedWinsEvenIfMarkedSafe() {
        val call = CallRecord("1", isSafe = true, timestamp = 0L, isBlocked = true)
        assertEquals(CallStatus.Blocked, call.status)
    }

    // ---------- منذ كام (timeAgo) ----------

    @Test
    fun timeAgo_underMinute_isJustNow() {
        assertEquals("Just now", callAt(30_000L).timeAgo(now))
    }

    @Test
    fun timeAgo_minutes() {
        assertEquals("5m ago", callAt(5 * MINUTE_MS).timeAgo(now))
    }

    @Test
    fun timeAgo_hours() {
        assertEquals("2h ago", callAt(2 * HOUR_MS).timeAgo(now))
    }

    @Test
    fun timeAgo_days() {
        assertEquals("1 day ago", callAt(1 * DAY_MS).timeAgo(now))
        assertEquals("3 days ago", callAt(3 * DAY_MS).timeAgo(now))
        assertEquals("6 days ago", callAt(6 * DAY_MS).timeAgo(now))
    }

    @Test
    fun timeAgo_weeks() {
        assertEquals("1 week ago", callAt(7 * DAY_MS).timeAgo(now))
        assertEquals("2 weeks ago", callAt(14 * DAY_MS).timeAgo(now))
    }

    @Test
    fun timeAgo_months() {
        assertEquals("1 month ago", callAt(30 * DAY_MS).timeAgo(now))
        assertEquals("2 months ago", callAt(60 * DAY_MS).timeAgo(now))
    }

    @Test
    fun timeAgo_futureTimestamp_isJustNow() {
        // لو الوقت في المستقبل بالغلط ما يطلعش رقم سالب
        assertEquals("Just now", callAt(-5 * HOUR_MS).timeAgo(now))
    }
}