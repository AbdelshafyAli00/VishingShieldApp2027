package com.vishingshield.ai.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectionSettingsTest {

    @Test
    fun defaults_haveEveryCheckOn() {
        val settings = DetectionSettings()
        assertTrue(settings.callHistory)
        assertTrue(settings.reputation)
        assertTrue(settings.suspiciousAlerts)
        assertTrue(settings.checksNumbers)
    }

    @Test
    fun checksNumbers_needsHistoryAndReputation() {
        assertFalse(DetectionSettings(callHistory = false).checksNumbers)
        assertFalse(DetectionSettings(reputation = false).checksNumbers)
        assertTrue(DetectionSettings(suspiciousAlerts = false).checksNumbers)
    }

    @Test
    fun changingOneCheck_doesNotTouchTheOthers() {
        val updated = DetectionSettings().copy(reputation = false)
        assertEquals(false, updated.reputation)
        assertTrue(updated.callHistory)
        assertTrue(updated.suspiciousAlerts)
    }
}