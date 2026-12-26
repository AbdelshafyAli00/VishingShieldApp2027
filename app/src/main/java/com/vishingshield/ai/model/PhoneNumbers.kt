package com.vishingshield.ai.model
import com.vishingshield.ai.ui.theme.AppColors

/*
 توحيد شكل الرقم عشان "+20 101 234 5678" و"01012345678" يتعاملوا كرقم واحد.
 الرقم اللي بيبدأ بصفر واحد بنعتبره مصري.
 */
fun normalizePhone(raw: String): String {
    val digits = raw.filter { it in '0'..'9' }
    return when {
        digits.startsWith("00") -> digits.drop(2)
        digits.startsWith("0") -> "20" + digits.drop(1)
        else -> digits
    }
}

fun isBlockedNumber(incoming: String, blocked: Set<String>): Boolean {
    val number = normalizePhone(incoming)
    return number.isNotEmpty() && blocked.any { normalizePhone(it) == number }
}