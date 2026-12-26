package com.vishingshield.ai.call
import com.vishingshield.ai.ui.theme.AppColors

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

// دور "تطبيق فحص المكالمات": من غيره أندرويد مش بينادي الخدمة. متاح من أندرويد 10
fun Context.isCallBlockingEnabled(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)

// null = الجهاز مش بيدعم
fun Context.callBlockingRequestIntent(): Intent? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    val roles = getSystemService(RoleManager::class.java)
    if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) return null
    return roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
}