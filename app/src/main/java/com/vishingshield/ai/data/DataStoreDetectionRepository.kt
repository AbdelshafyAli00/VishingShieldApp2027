
package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.vishingshield.ai.model.DetectionSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// DataStore dedicated to detection settings.
internal val Context.detectionDataStore: DataStore<Preferences> by
preferencesDataStore(name = "detection")

/*
 * Stores detection settings locally.
 * Settings remain saved after closing the application.
 * Any setting that has not been saved before defaults to enabled.
 */
class DataStoreDetectionRepository(
    context: Context
) : DetectionRepository {

    private val dataStore = context.applicationContext.detectionDataStore

    private object Keys {
        val CALL_HISTORY = booleanPreferencesKey("call_history_checking")
        val REPUTATION = booleanPreferencesKey("reputation_checking")
        val SUSPICIOUS_ALERTS = booleanPreferencesKey("suspicious_alerts")
    }

    // Return default settings if reading the DataStore fails.
    private val safeData: Flow<Preferences> =
        dataStore.data.catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    override val detection: Flow<DetectionSettings> =
        safeData.map { preferences ->
            preferences.toDetection()
        }

    // Read current settings, apply changes, and save them atomically.
    override suspend fun update(
        transform: (DetectionSettings) -> DetectionSettings
    ) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toDetection())

            preferences[Keys.CALL_HISTORY] = updated.callHistory
            preferences[Keys.REPUTATION] = updated.reputation
            preferences[Keys.SUSPICIOUS_ALERTS] = updated.suspiciousAlerts
        }
    }

    private fun Preferences.toDetection() = DetectionSettings(
        callHistory = this[Keys.CALL_HISTORY] ?: true,
        reputation = this[Keys.REPUTATION] ?: true,
        suspiciousAlerts = this[Keys.SUSPICIOUS_ALERTS] ?: true
    )
}
