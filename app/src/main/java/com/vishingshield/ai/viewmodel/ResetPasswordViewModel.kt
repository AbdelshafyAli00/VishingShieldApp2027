
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.R
import com.vishingshield.ai.utils.PasswordValidator

data class ResetPasswordUiState(
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val errorMessage: Int? = null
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
                R.string.reset_new_password_required

            !PasswordValidator.isValid(newPassword) ->
                R.string.account_password_invalid

            confirmPassword.isBlank() ->
                R.string.reset_confirm_password_required

            newPassword != confirmPassword ->
                R.string.account_passwords_not_match

            else -> null
        }

        uiState = uiState.copy(errorMessage = error)

        return error == null
    }
}
