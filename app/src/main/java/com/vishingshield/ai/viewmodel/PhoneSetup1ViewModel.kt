package com.vishingshield.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vishingshield.ai.utils.EgyptianPhoneValidator

data class PhoneSetup1UiState(
    val phoneNumber: String = "",
    val selectedType: String = "",
    val phoneNumberError: String? = null,
    val selectedTypeError: String? = null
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
                "Phone number is required"

            phone.length != 10 ->
                "Phone number must contain 10 digits"

            !EgyptianPhoneValidator.isValid(phone) ->
                "Enter a valid Egyptian mobile number"

            else -> null
        }

        val typeError = if (uiState.selectedType.isBlank()) {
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
}