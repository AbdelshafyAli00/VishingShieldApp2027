
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.utils.PasswordValidator

data class ResetPasswordUiState(
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val errorMessage: String? = null
)

class ResetPasswordViewModel : ViewModel() {

    var uiState by mutableStateOf(ResetPasswordUiState())
        private set

    fun onNewPasswordChange(value: String) {
        uiState = uiState.copy(
            newPassword = value,
            errorMessage = null
        )
    }

    fun onConfirmNewPasswordChange(value: String) {
        uiState = uiState.copy(
            confirmNewPassword = value,
            errorMessage = null
        )
    }

    fun validateResetPassword(): Boolean {

        val newPassword = uiState.newPassword
        val confirmPassword = uiState.confirmNewPassword

        val error = when {
            newPassword.isBlank() ->
                "New password is required."

            !PasswordValidator.isValid(newPassword) ->
                "Password must contain a capital letter, a number, and one of @ # & _."

            confirmPassword.isBlank() ->
                "Please confirm your new password."

            newPassword != confirmPassword ->
                "Passwords do not match."

            else -> null
        }

        uiState = uiState.copy(errorMessage = error)

        return error == null
    }
}
