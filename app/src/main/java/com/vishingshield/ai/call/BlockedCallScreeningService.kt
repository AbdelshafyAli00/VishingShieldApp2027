package com.vishingshield.ai.call

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.vishingshield.ai.R
import com.vishingshield.ai.data.DataStoreCallsRepository
import com.vishingshield.ai.data.DataStoreDetectionRepository
import com.vishingshield.ai.data.DataStoreProtectionRepository
import com.vishingshield.ai.data.NumberInfo
import com.vishingshield.ai.data.NumberLookupProvider
import com.vishingshield.ai.model.Reputation
import com.vishingshield.ai.model.isBlockedNumber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/*
 أندرويد بينادي الخدمة دي مع كل مكالمة جاية (بعد ما المستخدم يختار التطبيق لفحص المكالمات).
 لو الرقم في قائمة الحظر بنرفض المكالمة. لازم نرد بسرعة، ولو القراءة اتأخرت المكالمة بتعدّي.
 */
class BlockedCallScreeningService : CallScreeningService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        val outgoing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                callDetails.callDirection != Call.Details.DIRECTION_INCOMING
        val number = callDetails.handle?.schemeSpecificPart
        if (outgoing || number == null) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }
        scope.launch {
            val blocked = withTimeoutOrNull(3_000) {
                isBlockedNumber(number, DataStoreCallsRepository(applicationContext).blockedNumbers.first())
            } ?: false
            val response = CallResponse.Builder()
            if (blocked) response.setDisallowCall(true).setRejectCall(true)
            respondToCall(callDetails, response.build())
            if (!blocked) alertIfRisky(number)
        }
    }

    // بعد ما المكالمة تعدّي: نبحث عن الرقم ولو خطر نعرض تنبيه
    private suspend fun alertIfRisky(number: String) {
        if (!DataStoreProtectionRepository(applicationContext).isProtected.first()) return
        val settings = DataStoreDetectionRepository(applicationContext).detection.first()
        if (!settings.checksNumbers || !settings.suspiciousAlerts) return

        val info = withTimeoutOrNull(4_000) {
            runCatching { NumberLookupProvider.instance.lookup(number) }.getOrNull()
        } ?: return

        if (info.reputation == Reputation.Suspicious) {
            showAlert(number, info)
        }
    }

    private fun showAlert(number: String, info: NumberInfo) {
        val manager = NotificationManagerCompat.from(this)
        if (!manager.areNotificationsEnabled()) return

        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("call_alerts", getString(R.string.alert_channel), NotificationManager.IMPORTANCE_HIGH)
        )
        val title = getString(R.string.alert_suspicious)
        val text = getString(R.string.alert_text, info.name ?: number, info.reportCount)

        val notification = NotificationCompat.Builder(this, "call_alerts")
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(number.hashCode(), notification)
        } catch (e: SecurityException) {
            // صلاحية الإشعارات اتسحبت
        }
    }

}