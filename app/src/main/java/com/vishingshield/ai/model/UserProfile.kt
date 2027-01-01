
package com.vishingshield.ai.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/*
 * Profile data.
 *
 * Optional fields can be null and are displayed as prompts
 * to add information, such as "Add date of birth".
 *
 * dateOfBirth is stored in ISO format: "2000-05-21"
 * and displayed as "May 21, 2000".
 *
 * photoPath = image location inside the app's files.
 * If null, the user's initials are displayed instead.
 */
data class UserProfile(
    val fullName: String,
    val phone: String,
    val email: String,
    val dateOfBirth: String? = null,
    val location: String? = null,
    val photoPath: String? = null
)

// First two initials from the user's name.
// Example: "Ahmed Mohamed" -> "AM".
val UserProfile.initials: String
    get() = fullName.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") {
            it.first().uppercaseChar().toString()
        }

// Converts "2000-05-21" to "May 21, 2000".
// Returns the original value if the format is invalid.
fun formatBirthDate(iso: String?): String? {
    if (iso.isNullOrBlank()) return null

    return runCatching {
        LocalDate.parse(iso)
            .format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            )
    }.getOrDefault(iso)
}

// Empty profile shown on first launch and after "Delete my data".
val emptyProfile = UserProfile(
    fullName = "",
    phone = "",
    email = ""
)

// Sample profile used for Preview only.
val sampleProfile = UserProfile(
    fullName = "Ahmed Mohamed",
    phone = "+20 128 875 3506",
    email = "ahmed.mo34@gmail.com",
    dateOfBirth = null,
    location = "Cairo, Egypt"
)
