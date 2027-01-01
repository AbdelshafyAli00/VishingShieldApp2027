
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.R
import com.vishingshield.ai.utils.PasswordValidator

data class AccountInfoUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    val nameError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val confirmPasswordError: Int? = null
)

class AccountInfoViewModel : ViewModel() {

    var uiState by mutableStateOf(AccountInfoUiState())
        private set

    fun onNameChange(value: String) {
        uiState = uiState.copy(
            name = value,
            nameError = null
        )
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(
            email = value,
            emailError = null
        )
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(
            password = value,
            passwordError = null,
            confirmPasswordError = null
        )
    }

    fun onConfirmPasswordChange(value: String) {
        uiState = uiState.copy(
            confirmPassword = value,
            confirmPasswordError = null
        )
    }

    fun validateAccountInfo(): Boolean {

        val nameError = if (uiState.name.isBlank()) {
            R.string.account_name_required
        } else {
            null
        }

        val emailError = when {
            uiState.email.isBlank() ->
                R.string.account_email_required

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(uiState.email.trim())
                .matches() ->
                R.string.account_email_invalid

            else -> null
        }

        val passwordError = when {
            uiState.password.isBlank() ->
                R.string.account_password_required

            !PasswordValidator.isValid(uiState.password) ->
                R.string.account_password_invalid

            else -> null
        }

        val confirmPasswordError = when {
            uiState.confirmPassword.isBlank() ->
                R.string.account_confirm_password_required

            uiState.confirmPassword != uiState.password ->
                R.string.account_passwords_not_match

            else -> null
        }

        uiState = uiState.copy(
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError
        )

        return nameError == null &&
                emailError == null &&
                passwordError == null &&
                confirmPasswordError == null
    }
}
