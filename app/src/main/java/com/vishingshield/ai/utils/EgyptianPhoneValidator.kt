
package com.vishingshield.ai.utils

object EgyptianPhoneValidator {

    fun isValid(phoneNumber: String): Boolean {
        return phoneNumber.matches(
            Regex("^(10|11|12|15)\\d{8}$")
        )
    }
}
