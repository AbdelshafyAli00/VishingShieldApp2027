package com.vishingshield.ai.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CallStatsTest {

    private val safe = CallRecord("1", true, 1L)
    private val suspicious = CallRecord("2", false, 2L)
    private val blocked = CallRecord("3", false, 3L, isBlocked = true)
    private val markedSafe = CallRecord("4", false, 4L, userMarkedSafe = true)

    @Test
    fun emptyList_givesZeros() {
        assertEquals(CallStats(0, 0, 0), emptyList<CallRecord>().stats())
    }

    @Test
    fun countsAnalyzedScamsAndBlocked() {
        val stats = listOf(safe, suspicious, blocked, markedSafe).stats()
        assertEquals(4, stats.analyzed)
        // النصب = مشبوهة + محظورة (اللي المستخدم صححها مش محسوبة)
        assertEquals(2, stats.scams)
        assertEquals(1, stats.blocked)
    }

    @Test
    fun initials_useFirstTwoWords() {
        assertEquals("AM", UserProfile("ahmed mohamed ali", "", "").initials)
        assertEquals("A", UserProfile("ahmed", "", "").initials)
    }

    @Test
    fun formatBirthDate_handlesEmptyAndInvalid() {
        assertNull(formatBirthDate(null))
        assertNull(formatBirthDate(""))
        assertEquals("not-a-date", formatBirthDate("not-a-date"))
        assertNotNull(formatBirthDate("2000-05-21"))
    }
}