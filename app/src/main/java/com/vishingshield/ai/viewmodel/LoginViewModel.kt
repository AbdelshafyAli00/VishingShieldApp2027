
package com.vishingshield.ai.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
)

class LoginViewModel : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    // استقبال الإيميل
    fun onEmailChange(value: String) {
        uiState = uiState.copy(
            email = value,
            emailError = null
        )
    }

    // استقبال الباسورد
    fun onPasswordChange(value: String) {
        uiState = uiState.copy(
            password = value,
            passwordError = null
        )
    }

    // التحقق من البيانات
    fun validateLogin(): Boolean {

        val email = uiState.email.trim()
        val password = uiState.password

        val emailError = when {
            email.isBlank() -> "Email is required"

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                "Please enter a valid email"

            else -> null
        }

        val passwordError = when {
            password.isBlank() -> "Password is required"
            else -> null
        }

        uiState = uiState.copy(
            emailError = emailError,
            passwordError = passwordError
        )

        return emailError == null && passwordError == null
    }
}
