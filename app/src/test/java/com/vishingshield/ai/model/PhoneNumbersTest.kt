package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumbersTest {
    @Test
    fun differentFormats_normalizeToTheSameNumber() {
        listOf("+20 101 234 5678", "01012345678", "0020 101 234 5678", "010-1234-5678").forEach {
            assertEquals("201012345678", normalizePhone(it))
        }
    }

    @Test
    fun blockedNumber_matchesAnyFormat_andOthersDoNot() {
        val blocked = setOf("+20 101 234 5678")
        assertTrue(isBlockedNumber("01012345678", blocked))
        assertFalse(isBlockedNumber("01012345679", blocked))
        assertFalse(isBlockedNumber("", blocked))
    }
}