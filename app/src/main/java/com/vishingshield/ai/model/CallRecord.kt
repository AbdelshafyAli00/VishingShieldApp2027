
package com.vishingshield.ai.model

/*
 * Call status: the single source of truth for call classification.
 * All screens use this status to display a consistent call state.
 */
enum class CallStatus {
    Safe,
    Suspicious,
    Blocked
}

/*
 * Scam reasons displayed on the call details screen.
 */
enum class ScamReason {
    Impersonation,
    UrgentMoneyRequest,
    OtpRequest,
    FakePrize,
    ReportedScam
}

// Number reputation from the database.
// Blocking is handled separately through isBlocked.
enum class Reputation {
    Safe,
    Suspicious,
    Unknown
}

enum class CallType {
    Incoming,
    Outgoing,
    Missed
}

/*
 * Data for a single call.
 *
 * timestamp = call timestamp in milliseconds.
 * Relative time and day grouping are calculated from it.
 */
data class CallRecord(
    val number: String,
    val isSafe: Boolean,
    val timestamp: Long,
    val isBlocked: Boolean = false,
    val reason: String? = null,
    val reasons: List<ScamReason> = emptyList(),
    val confidence: Int? = null,

    // User marked this call as "This is not a scam".
    // Original analysis remains unchanged.
    val userMarkedSafe: Boolean = false,

    val reputation: Reputation = Reputation.Unknown,
    val type: CallType = CallType.Incoming,
    val reportCount: Int = 0
)

// Calculates the call status.
// Blocked takes priority, followed by Safe.
val CallRecord.status: CallStatus
    get() = when {
        isBlocked -> CallStatus.Blocked
        isSafe || userMarkedSafe -> CallStatus.Safe
        else -> CallStatus.Suspicious
    }

// Calculates the day group from the call timestamp.
fun CallRecord.group(
    now: Long = System.currentTimeMillis()
): DayGroup = dayGroupOf(timestamp, now)

// Returns relative time, for example:
// Just now / 5m ago / 2h ago / 3 days ago.
fun CallRecord.timeAgo(
    now: Long = System.currentTimeMillis()
): String {
    val diff = (now - timestamp).coerceAtLeast(0L)
    val days = diff / DAY_MS

    return when {
        diff < MINUTE_MS -> "Just now"
        diff < HOUR_MS -> "${diff / MINUTE_MS}m ago"
        diff < DAY_MS -> "${diff / HOUR_MS}h ago"
        days == 1L -> "1 day ago"
        days < 7 -> "$days days ago"
        days < 14 -> "1 week ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 60 -> "1 month ago"
        else -> "${days / 30} months ago"
    }
}

// Sample calls until the application is connected to the model or database.
val sampleCalls = listOf(
    CallRecord(
        number = "+20 155 592 5145",
        isSafe = true,
        timestamp = millisAgo(hours = 2),
        reputation = Reputation.Safe,
        type = CallType.Outgoing,
        reportCount = 0
    ),

    CallRecord(
        number = "+20 108 084 6306",
        isSafe = false,
        timestamp = millisAgo(hours = 5),
        reputation = Reputation.Suspicious,
        type = CallType.Incoming,
        reportCount = 12,
        reason = "Possible bank impersonation",
        reasons = listOf(
            ScamReason.Impersonation,
            ScamReason.UrgentMoneyRequest,
            ScamReason.OtpRequest
        ),
        confidence = 85
    ),

    CallRecord(
        number = "+20 115 565 9984",
        isSafe = true,
        timestamp = millisAgo(days = 1),
        reputation = Reputation.Safe,
        type = CallType.Incoming,
        reportCount = 0
    ),

    CallRecord(
        number = "+20 102 406 2506",
        isSafe = false,
        timestamp = millisAgo(days = 2),
        reputation = Reputation.Suspicious,
        type = CallType.Missed,
        reportCount = 3,
        reason = "Asked for verification code",
        reasons = listOf(ScamReason.OtpRequest),
        confidence = 78
    ),

    CallRecord(
        number = "+20 127 961 3224",
        isSafe = false,
        timestamp = millisAgo(days = 3),
        reputation = Reputation.Suspicious,
        type = CallType.Incoming,
        reportCount = 20,
        isBlocked = true,
        reason = "Reported as scam",
        reasons = listOf(ScamReason.ReportedScam),
        confidence = 91
    ),

    CallRecord(
        number = "+20 102 218 8728",
        isSafe = true,
        timestamp = millisAgo(days = 5),
        reputation = Reputation.Unknown,
        type = CallType.Outgoing,
        reportCount = 0
    ),

    CallRecord(
        number = "+20 106 446 5441",
        isSafe = false,
        timestamp = millisAgo(days = 7),
        reputation = Reputation.Suspicious,
        type = CallType.Incoming,
        reportCount = 5,
        reason = "Urgent payment request",
        reasons = listOf(ScamReason.UrgentMoneyRequest),
        confidence = 72
    ),

    CallRecord(
        number = "+20 102 931 2028",
        isSafe = true,
        timestamp = millisAgo(days = 9),
        reputation = Reputation.Safe,
        type = CallType.Missed,
        reportCount = 0
    ),

    CallRecord(
        number = "+20 101 901 0517",
        isSafe = true,
        timestamp = millisAgo(days = 14),
        reputation = Reputation.Safe,
        type = CallType.Incoming,
        reportCount = 0
    ),

    CallRecord(
        number = "+20 114 370 2202",
        isSafe = false,
        timestamp = millisAgo(days = 16),
        reputation = Reputation.Suspicious,
        type = CallType.Missed,
        reportCount = 2,
        reason = "Fake prize offer",
        reasons = listOf(ScamReason.FakePrize),
        confidence = 64
    )
)
