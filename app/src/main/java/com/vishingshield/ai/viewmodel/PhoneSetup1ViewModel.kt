
package com.vishingshield.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vishingshield.ai.R
import com.vishingshield.ai.utils.EgyptianPhoneValidator

data class PhoneSetup1UiState(
    val phoneNumber: String = "",
    val selectedType: String = "",
    val phoneNumberError: Int? = null,
    val selectedTypeError: Int? = null
)

class PhoneSetup1ViewModel : ViewModel() {

    var uiState by mutableStateOf(PhoneSetup1UiState())
        private set

    fun onPhoneNumberChange(value: String) {
        uiState = uiState.copy(
            phoneNumber = value.filter { it.isDigit() }.take(10),
            phoneNumberError = null
        )
    }

    fun onSimTypeChange(value: String) {
        uiState = uiState.copy(
            selectedType = value,
            selectedTypeError = null
        )
    }

    fun validatePhoneSetup(): Boolean {
        val phone = uiState.phoneNumber

        val phoneError = when {
            phone.isBlank() ->
                R.string.phone_setup_phone_required

            phone.length != 10 ->
                R.string.phone_setup_phone_length

            !EgyptianPhoneValidator.isValid("+20$phone") ->
                R.string.phone_setup_phone_invalid

            else -> null
        }

        val typeError = if (uiState.selectedType.isBlank()) {
            R.string.phone_setup_sim_required
        } else {
            null
        }

        uiState = uiState.copy(
            phoneNumberError = phoneError,
            selectedTypeError = typeError
        )

        return phoneError == null && typeError == null
    }
}
