
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.utils.PasswordValidator

data class AccountInfoUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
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

        val nameError =
            if (uiState.name.isBlank()) {
                "Name is required"
            } else null

        val emailError = when {
            uiState.email.isBlank() ->
                "Email is required"

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(uiState.email.trim())
                .matches() ->
                "Enter a valid email address"

            else -> null
        }

        val passwordError = when {
            uiState.password.isBlank() ->
                "Password is required"

            !PasswordValidator.isValid(uiState.password) ->
                "\"Password must be at least 8 characters and contain a capital letter, a number, and one of @ # & _\""

            else -> null
        }

        val confirmPasswordError = when {
            uiState.confirmPassword.isBlank() ->
                "Please confirm your password"

            uiState.confirmPassword != uiState.password ->
                "Passwords do not match"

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
