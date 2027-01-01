
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.R

data class OtpUiState(
    val otpSlots: String = "      ",
    val otpError: Int? = null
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
                R.string.otp_required

            otp.length != 6 ->
                R.string.otp_invalid_length

            else -> null
        }

        uiState = uiState.copy(otpError = error)

        return error == null
    }

    fun clearOtp() {
        uiState = OtpUiState()
    }
}
