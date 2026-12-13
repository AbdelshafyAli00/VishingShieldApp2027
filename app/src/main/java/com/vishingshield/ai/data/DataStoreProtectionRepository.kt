package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/*
 نسخة حقيقية من ProtectionRepository: بتحفظ الإعدادات جوه الموبايل (DataStore)،
 فالقيم بتفضل زي ما هي حتى بعد قفل التطبيق.
 لو لسه مفيش قيمة محفوظة (أول مرة تفتحي التطبيق)، الافتراضي "شغال" للاتنين.
 */

// ملف الإعدادات نفسه (واحد بس للتطبيق كله)، اسمه "settings"
internal val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreProtectionRepository(context: Context) : ProtectionRepository {

    // applicationContext عشان منحتفظش بـ Activity في الذاكرة
    private val dataStore = context.applicationContext.settingsDataStore

    private object Keys {
        val IS_PROTECTED = booleanPreferencesKey("is_protected")
        val IS_OFFLINE_MODE = booleanPreferencesKey("is_offline_mode")
    }

    // لو حصل خطأ في قراءة الملف، نرجع للقيم الافتراضية بدل ما التطبيق يقفل
    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val isProtected: Flow<Boolean> = safeData.map { it[Keys.IS_PROTECTED] ?: true }

    override suspend fun setProtected(value: Boolean) {
        dataStore.edit { it[Keys.IS_PROTECTED] = value }
    }

    override val isOfflineMode: Flow<Boolean> = safeData.map { it[Keys.IS_OFFLINE_MODE] ?: true }

    override suspend fun setOfflineMode(value: Boolean) {
        dataStore.edit { it[Keys.IS_OFFLINE_MODE] = value }
    }
}