
package com.vishingshield.ai.model

/*
 * Number checking settings (Call Protection screen).
 * All settings are enabled by default.
 *
 * Until call history and reputation database integration,
 * these settings are only stored.
 */
data class DetectionSettings(
    val callHistory: Boolean = true,       // Check call history
    val reputation: Boolean = true,        // Check number reputation
    val suspiciousAlerts: Boolean = true   // Alert for suspicious numbers
) {

    // Number checking requires both checks to be enabled.
    val checksNumbers: Boolean
        get() = callHistory && reputation
}
