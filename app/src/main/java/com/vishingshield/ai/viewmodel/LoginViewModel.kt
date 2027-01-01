
package com.vishingshield.ai.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.R

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: Int? = null,
    val passwordError: Int? = null,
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
            email.isBlank() ->
                R.string.account_email_required

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                R.string.login_email_invalid

            else -> null
        }

        val passwordError = when {
            password.isBlank() ->
                R.string.account_password_required

            else -> null
        }

        uiState = uiState.copy(
            emailError = emailError,
            passwordError = passwordError
        )

        return emailError == null && passwordError == null
    }
}
