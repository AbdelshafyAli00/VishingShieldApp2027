
package com.vishingshield.ai.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vishingshield.ai.R

data class ForgetPasswordUiState(
    val email: String = "",
    val emailError: Int? = null
)

class ForgetPasswordViewModel : ViewModel() {

    var uiState by mutableStateOf(ForgetPasswordUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(
            email = value,
            emailError = null
        )
    }

    fun validateEmail(): Boolean {

        val emailError = when {
            uiState.email.isBlank() ->
                R.string.account_email_required

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(uiState.email.trim())
                .matches() ->
                R.string.account_email_invalid

            else -> null
        }

        uiState = uiState.copy(
            emailError = emailError
        )

        return emailError == null
    }
}
