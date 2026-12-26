package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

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

// ملف تخزين مستقل لإعدادات الفحص
internal val Context.detectionDataStore: DataStore<Preferences> by preferencesDataStore(name = "detection")

/*
 نسخة بتحفظ إعدادات الفحص جوه الموبايل، فبتفضل بعد قفل التطبيق.
 أي إعداد ما اتحفظش قبل كده قيمته "شغال".
 */
class DataStoreDetectionRepository(context: Context) : DetectionRepository {

    // applicationContext عشان منحتفظش بـ Activity في الذاكرة
    private val dataStore = context.applicationContext.detectionDataStore

    private object Keys {
        val CALL_HISTORY = booleanPreferencesKey("call_history_checking")
        val REPUTATION = booleanPreferencesKey("reputation_checking")
        val SUSPICIOUS_ALERTS = booleanPreferencesKey("suspicious_alerts")
    }

    // لو حصل خطأ في قراءة الملف، نرجع للقيم الافتراضية بدل ما التطبيق يقفل
    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val detection: Flow<DetectionSettings> = safeData.map { it.toDetection() }

    // بتقرا القيمة الحالية، تطبّق التغيير، وتحفظ الكل مرة واحدة (edit ذرّية)
    override suspend fun update(transform: (DetectionSettings) -> DetectionSettings) {
        dataStore.edit { prefs ->
            val updated = transform(prefs.toDetection())
            prefs[Keys.CALL_HISTORY] = updated.callHistory
            prefs[Keys.REPUTATION] = updated.reputation
            prefs[Keys.SUSPICIOUS_ALERTS] = updated.suspiciousAlerts
        }
    }

    private fun Preferences.toDetection() = DetectionSettings(
        callHistory = this[Keys.CALL_HISTORY] ?: true,
        reputation = this[Keys.REPUTATION] ?: true,
        suspiciousAlerts = this[Keys.SUSPICIOUS_ALERTS] ?: true,
    )
}