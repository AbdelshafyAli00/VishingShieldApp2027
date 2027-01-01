
package com.vishingshield.ai.call

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

// Checks whether the app has the Call Screening role.
// Available starting from Android 10 (API 29).
fun Context.isCallBlockingEnabled(): Boolean {

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        return false
    }

    val roleManager = getSystemService(RoleManager::class.java)
        ?: return false

    return runCatching {
        roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }.getOrDefault(false)
}

// Returns the system intent to request the Call Screening role.
// Returns null if the device does not support this feature.
fun Context.callBlockingRequestIntent(): Intent? {

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        return null
    }

    val roleManager = getSystemService(RoleManager::class.java)
        ?: return null

    return runCatching {
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            null
        } else {
            roleManager.createRequestRoleIntent(
                RoleManager.ROLE_CALL_SCREENING
            )
        }
    }.getOrNull()
}
