package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.ScamReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/* اختبارات قرارات المستخدم (حظر / "مش نصب" / Undo). JVM عادي من غير Android. */
class UserChoicesTest {

    private val number = "+20 100 000 0001"
    private val suspicious = CallRecord(
        number, false, 1_000L, reasons = listOf(ScamReason.OtpRequest), confidence = 80
    )
    private val blockedOriginally = suspicious.copy(isBlocked = true)

    @Test
    fun noChoices_leavesCallUntouched() {
        assertEquals(suspicious, UserChoices().applyTo(suspicious))
    }

    @Test
    fun markSafe_keepsAnalysis_andSetsFlag() {
        val call = UserChoices().withMarkedSafe(number).applyTo(suspicious)
        assertTrue(call.userMarkedSafe)
        assertEquals(suspicious.reasons, call.reasons)
        assertEquals(80, call.confidence)
    }

    @Test
    fun undo_restoresOriginalExactly() {
        val choices = UserChoices().withMarkedSafe(number).withUnmarkedSafe(number)
        assertEquals(suspicious, choices.applyTo(suspicious))
        assertEquals(blockedOriginally, choices.applyTo(blockedOriginally))
    }

    @Test
    fun markSafe_unblocksOriginallyBlockedCall_andUndoReblocks() {
        val safeChoices = UserChoices().withMarkedSafe(number)
        assertFalse(safeChoices.applyTo(blockedOriginally).isBlocked)
        assertTrue(safeChoices.withUnmarkedSafe(number).applyTo(blockedOriginally).isBlocked)
    }

    @Test
    fun undo_restoresUserBlockToo() {
        val choices = UserChoices().withBlocked(number, true).withMarkedSafe(number)
        assertFalse(choices.applyTo(suspicious).isBlocked)
        assertTrue(choices.withUnmarkedSafe(number).applyTo(suspicious).isBlocked)
    }

    @Test
    fun blockingMarkedSafeCall_clearsSafeMark() {
        val call = UserChoices().withMarkedSafe(number).withBlocked(number, true).applyTo(suspicious)
        assertTrue(call.isBlocked)
        assertFalse(call.userMarkedSafe)
    }

    @Test
    fun unblock_overridesOriginalBlock() {
        val call = UserChoices().withBlocked(number, false).applyTo(blockedOriginally)
        assertFalse(call.isBlocked)
    }
}