
package com.vishingshield.ai.model

/*
 * Actual protection state:
 * User preference (stored in DataStore) + Call Log permission.
 *
 * Protection cannot appear as On without permission.
 * The user's enabled preference remains saved, so protection
 * becomes active automatically once permission is granted.
 */
enum class ProtectionState {
    On,
    Off,
    NeedsPermission
}

fun protectionState(
    enabled: Boolean,
    hasCallLogPermission: Boolean
): ProtectionState = when {
    !enabled -> ProtectionState.Off
    !hasCallLogPermission -> ProtectionState.NeedsPermission
    else -> ProtectionState.On
}
