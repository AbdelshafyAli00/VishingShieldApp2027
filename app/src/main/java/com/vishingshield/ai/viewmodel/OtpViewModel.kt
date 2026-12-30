
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class OtpUiState(
    val otpSlots: String = "      ",
    val otpError: String? = null
)

class OtpViewModel : ViewModel() {

    var uiState by mutableStateOf(OtpUiState())
        private set

    fun onOtpSlotsChange(value: String) {
        // نحافظ على مكان كل رقم، حتى لو فيه خانة فاضية في المنتصف
        val slots = value
            .take(6)
            .map { if (it.isDigit()) it else ' ' }
            .joinToString("")
            .padEnd(6, ' ')

        uiState = uiState.copy(
            otpSlots = slots,
            otpError = null
        )
    }

    fun validateOtp(): Boolean {
        val otp = uiState.otpSlots.filter { it.isDigit() }

        val error = when {
            otp.isEmpty() ->
                "Please enter the verification code."

            otp.length != 6 ->
                "Verification code must contain 6 digits."

            else -> null
        }

        uiState = uiState.copy(otpError = error)

        return error == null
    }

    fun clearOtp() {
        uiState = OtpUiState()
    }
}
