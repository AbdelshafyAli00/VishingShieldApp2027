
package com.vishingshield.ai.utils

object PasswordValidator {

    fun hasCapitalLetter(password: String): Boolean {
        return password.any { it in 'A'..'Z' }
    }

    fun hasNumber(password: String): Boolean {
        return password.any { it.isDigit() }
    }

    fun hasSpecialCharacter(password: String): Boolean {
        return password.any { it in "@#&_" }
    }

    fun isValid(password: String): Boolean {
        return password.length >= 8 &&
                hasCapitalLetter(password) &&
                hasNumber(password) &&
                hasSpecialCharacter(password)
    }
}
