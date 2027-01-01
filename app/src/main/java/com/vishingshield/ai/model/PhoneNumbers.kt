
package com.vishingshield.ai.model

/*
 * Normalizes phone numbers so that:
 * "+20 101 234 5678" and "01012345678"
 * are treated as the same number.
 *
 * Numbers starting with zero are treated as Egyptian numbers.
 */
fun normalizePhone(raw: String): String {
    val digits = raw.filter { it in '0'..'9' }

    return when {
        digits.startsWith("00") -> digits.drop(2)
        digits.startsWith("0") -> "20" + digits.drop(1)
        else -> digits
    }
}

fun isBlockedNumber(
    incoming: String,
    blocked: Set<String>
): Boolean {
    val number = normalizePhone(incoming)

    return number.isNotEmpty() &&
            blocked.any { blockedNumber ->
                normalizePhone(blockedNumber) == number
            }
}
