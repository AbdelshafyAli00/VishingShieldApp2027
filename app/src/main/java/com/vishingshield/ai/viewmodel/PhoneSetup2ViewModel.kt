
package com.vishingshield.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vishingshield.ai.utils.EgyptianPhoneValidator

data class PhoneSetup2UiState(
    val phoneNumber: String = "",
    val selectedType: String = "",
    val phoneNumberError: String? = null,
    val selectedTypeError: String? = null
)

class PhoneSetup2ViewModel : ViewModel() {

    var uiState by mutableStateOf(PhoneSetup2UiState())
        private set

    fun onPhoneNumberChange(value: String) {
        val newPhone = value.filter { it.isDigit() }.take(10)

        uiState = uiState.copy(
            phoneNumber = newPhone,
            phoneNumberError = null,
            selectedTypeError = if (newPhone.isBlank()) null
            else uiState.selectedTypeError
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
                "Phone number is required"

            phone.length != 10 ->
                "Phone number must contain 10 digits"

            !EgyptianPhoneValidator.isValid(phone) ->
                "Enter a valid Egyptian mobile number"

            else -> null
        }

        val typeError = if (
            phone.isNotBlank() && uiState.selectedType.isBlank()
        ) {
            "Please select SIM type"
        } else {
            null
        }

        uiState = uiState.copy(
            phoneNumberError = phoneError,
            selectedTypeError = typeError
        )

        return phoneError == null && typeError == null
    }

    fun skipPhoneSetup() {
        uiState = PhoneSetup2UiState()
    }
}
