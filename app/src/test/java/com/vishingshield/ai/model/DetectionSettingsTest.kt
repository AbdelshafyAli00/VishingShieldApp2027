package com.vishingshield.ai.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectionSettingsTest {

    @Test
    fun defaults_haveEveryCheckOn() {
        val settings = DetectionSettings()
        assertTrue(settings.suspiciousPatterns)
        assertTrue(settings.urgentMoney)
        assertTrue(settings.otpRequests)
        assertTrue(settings.impersonation)
        assertTrue(settings.anyEnabled)
    }

    @Test
    fun anyEnabled_isFalseOnlyWhenEveryCheckIsOff() {
        val allOff = DetectionSettings(
            suspiciousPatterns = false,
            urgentMoney = false,
            otpRequests = false,
            impersonation = false
        )
        assertFalse(allOff.anyEnabled)
        assertTrue(allOff.copy(otpRequests = true).anyEnabled)
        assertTrue(allOff.copy(impersonation = true).anyEnabled)
    }

    @Test
    fun changingOneCheck_doesNotTouchTheOthers() {
        val updated = DetectionSettings().copy(urgentMoney = false)
        assertEquals(false, updated.urgentMoney)
        assertTrue(updated.suspiciousPatterns)
        assertTrue(updated.otpRequests)
        assertTrue(updated.impersonation)
    }
}