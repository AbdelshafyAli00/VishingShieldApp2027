
package com.vishingshield.ai.call

import com.vishingshield.ai.AppLocale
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
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/*
 * Android calls this service for incoming calls after the user
 * selects the app as the call screening application.
 *
 * If the number is blocked, the call is rejected.
 * The service must respond quickly, so if checking takes too long,
 * the call is allowed.
 */

class BlockedCallScreeningService : CallScreeningService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {

        val outgoing =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    callDetails.callDirection != Call.Details.DIRECTION_INCOMING

        val number = callDetails.handle?.schemeSpecificPart

        // Ignore outgoing calls and calls without a valid number.
        if (outgoing || number.isNullOrBlank()) {
            respondToCall(
                callDetails,
                CallResponse.Builder().build()
            )
            return
        }

        scope.launch {

            // Check whether the number is blocked.
            // If checking fails or takes too long, allow the call.
            val blocked = withTimeoutOrNull(3_000L) {
                runCatching {
                    val blockedNumbers =
                        DataStoreCallsRepository(applicationContext)
                            .blockedNumbers
                            .first()

                    isBlockedNumber(number, blockedNumbers)
                }.getOrDefault(false)
            } ?: false

            // Always respond to the call after the check.
            val response = CallResponse.Builder()

            if (blocked) {
                response
                    .setDisallowCall(true)
                    .setRejectCall(true)
            }

            respondToCall(callDetails, response.build())

            // Check suspicious reputation only after allowing the call.
            if (!blocked) {
                alertIfRisky(number)
            }
        }
    }

    // Check the number reputation after allowing the call.
    private suspend fun alertIfRisky(number: String) {

        val isProtected = runCatching {
            DataStoreProtectionRepository(applicationContext)
                .isProtected
                .first()
        }.getOrDefault(false)

        if (!isProtected) return

        val settings = runCatching {
            DataStoreDetectionRepository(applicationContext)
                .detection
                .first()
        }.getOrNull() ?: return

        if (!settings.checksNumbers || !settings.suspiciousAlerts) {
            return
        }

        // Avoid waiting too long for the number lookup.
        val info = withTimeoutOrNull(4_000L) {
            runCatching {
                NumberLookupProvider.instance.lookup(number)
            }.getOrNull()
        } ?: return

        if (info.reputation == Reputation.Suspicious) {
            showAlert(number, info)
        }
    }

    // Display a notification for suspicious numbers.
    private fun showAlert(number: String, info: NumberInfo) {

        val manager = NotificationManagerCompat.from(this)

        // Use the language selected inside the app.
        val localized = AppLocale.wrapContext(this)

        if (!manager.areNotificationsEnabled()) {
            return
        }

        // Create notification channel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "call_alerts",
                localized.getString(R.string.alert_channel),
                NotificationManager.IMPORTANCE_HIGH
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val title = localized.getString(R.string.alert_suspicious)

        val text = localized.getString(
            R.string.alert_text,
            info.name ?: number,
            info.reportCount
        )

        val notification = NotificationCompat.Builder(
            this,
            "call_alerts"
        )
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
            // Notification permission may have been revoked.
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
