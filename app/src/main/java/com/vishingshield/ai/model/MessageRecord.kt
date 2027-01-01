
package com.vishingshield.ai.model

/*
 * Message type determines the icon, color, and whether
 * the message counts as a Security Alert.
 *
 * If a new type is added, update MessageListItem as well.
 */
enum class MessageType {
    SuspiciousNumber,  // Suspicious number
    NumberUpdate,      // Reputation, report, or block update
    Analysis,          // Recording analysis results
    Protection,        // Number checking status
    Privacy            // Privacy reminders
}

/*
 * Data for a single application notification.
 *
 * id = stable message identifier.
 * timestamp = message time in milliseconds.
 */
data class MessageRecord(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: Long,
    val type: MessageType,
    val isRead: Boolean = false
)

// Calculates the day group from the message timestamp.
fun MessageRecord.group(
    now: Long = System.currentTimeMillis()
): DayGroup = dayGroupOf(timestamp, now)

// Returns the relative time label displayed in the design.
fun MessageRecord.timeLabel(
    now: Long = System.currentTimeMillis()
): String {
    val diff = (now - timestamp).coerceAtLeast(0L)
    val days = diff / DAY_MS

    return when {
        diff < MINUTE_MS -> "Just now"

        diff < HOUR_MS ->
            "${diff / MINUTE_MS} min ago"

        group(now) == DayGroup.Yesterday ->
            "Yesterday"

        diff < DAY_MS -> {
            val hours = diff / HOUR_MS
            if (hours == 1L) "1 hour ago" else "$hours hours ago"
        }

        days < 7 -> "$days days ago"
        days < 14 -> "1 week ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 60 -> "1 month ago"
        else -> "${days / 30} months ago"
    }
}

// Sample messages until the application is connected to the model or server.
val sampleMessages = listOf(
    MessageRecord(
        "m1",
        "Suspicious Number Identified",
        "A number in your history is marked suspicious.",
        millisAgo(minutes = 2),
        MessageType.SuspiciousNumber
    ),

    MessageRecord(
        "m3",
        "Analysis Completed",
        "Your recording analysis result is ready.",
        millisAgo(hours = 1),
        MessageType.Analysis
    ),

    MessageRecord(
        "m4",
        "Call History Checking Active",
        "Number checking is turned on.",
        millisAgo(hours = 3),
        MessageType.Protection
    ),

    MessageRecord(
        "m5",
        "Number Reputation Updated",
        "The reputation of a number has changed.",
        millisAgo(days = 1),
        MessageType.NumberUpdate,
        isRead = true
    ),

    MessageRecord(
        "m6",
        "Number Report Saved",
        "Your report was saved on this phone.",
        millisAgo(days = 2),
        MessageType.NumberUpdate,
        isRead = true
    ),

    MessageRecord(
        "m7",
        "Number Added to Blocked List",
        "The number is on your blocked list in the app.",
        millisAgo(days = 3),
        MessageType.NumberUpdate,
        isRead = true
    ),

    MessageRecord(
        "m8",
        "Privacy Reminder",
        "Review how Vishing Shield handles your data.",
        millisAgo(days = 4),
        MessageType.Privacy,
        isRead = true
    )
)
