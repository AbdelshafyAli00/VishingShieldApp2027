package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CallStatsTest {

    private val safe = CallRecord("1", true, 1L, reputation = Reputation.Safe)
    private val suspicious = CallRecord("2", false, 2L, reputation = Reputation.Suspicious)
    private val blockedSuspicious = CallRecord("3", false, 3L, isBlocked = true, reputation = Reputation.Suspicious)

    @Test
    fun emptyList_givesZeros() {
        assertEquals(CallStats(0, 0, 0), emptyList<CallRecord>().stats())
    }

    @Test
    fun countsEachNumberOnce() {
        val stats = listOf(safe, suspicious, blockedSuspicious, blockedSuspicious).stats()
        assertEquals(CallStats(checked = 3, suspicious = 2, blocked = 1), stats)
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