package com.vishingshield.ai.model

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageRecordTest {

    private val zone = ZoneId.systemDefault()

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime.of(year, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun message(timestamp: Long) =
        MessageRecord("id", "title", "body", timestamp, MessageType.Protection)

    private val now = millis(2026, 11, 28, 12)

    @Test
    fun timeLabel_underMinute_isJustNow() {
        assertEquals("Just now", message(now - 20_000L).timeLabel(now))
    }

    @Test
    fun timeLabel_minutes() {
        assertEquals("5 min ago", message(now - 5 * MINUTE_MS).timeLabel(now))
    }

    @Test
    fun timeLabel_hours_singularAndPlural() {
        assertEquals("1 hour ago", message(now - 1 * HOUR_MS).timeLabel(now))
        assertEquals("3 hours ago", message(now - 3 * HOUR_MS).timeLabel(now))
    }

    @Test
    fun timeLabel_yesterdayGroup_saysYesterday() {
        // الساعة 1 بعد نص الليل، والرسالة إمبارح 11 بالليل (فات ساعتين بس)
        val earlyNow = millis(2026, 11, 28, 1)
        val lateYesterday = millis(2026, 11, 27, 23)
        assertEquals("Yesterday", message(lateYesterday).timeLabel(earlyNow))
    }

    @Test
    fun timeLabel_days() {
        assertEquals("3 days ago", message(now - 3 * DAY_MS).timeLabel(now))
    }

    @Test
    fun securityAlert_onlyForSuspiciousCall() {
        assertTrue(MessageType.SuspiciousCall.isSecurityAlert)
        assertEquals(false, MessageType.Protection.isSecurityAlert)
        assertEquals(false, MessageType.Privacy.isSecurityAlert)
    }

    @Test
    fun sampleMessages_haveUniqueIds() {
        // الـ id بيتستخدم كـ key في القائمة، ولو اتكرر التطبيق بيقفل
        val ids = sampleMessages.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}