package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

import org.junit.Assert.assertEquals
import org.junit.Test

class ProtectionStateTest {
    @Test
    fun enabledWithPermission_isOn() =
        assertEquals(ProtectionState.On, protectionState(enabled = true, hasCallLogPermission = true))

    @Test
    fun enabledWithoutPermission_needsPermission() =
        assertEquals(ProtectionState.NeedsPermission, protectionState(enabled = true, hasCallLogPermission = false))

    @Test
    fun disabled_isOff_whateverThePermission() {
        assertEquals(ProtectionState.Off, protectionState(enabled = false, hasCallLogPermission = true))
        assertEquals(ProtectionState.Off, protectionState(enabled = false, hasCallLogPermission = false))
    }
}