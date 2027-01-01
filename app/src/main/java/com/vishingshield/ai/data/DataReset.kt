
package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface DataResetRepository {
    suspend fun deleteAll()
}

class FakeDataResetRepository : DataResetRepository {
    override suspend fun deleteAll() = Unit
}

class DataStoreDataResetRepository(
    context: Context
) : DataResetRepository {

    private val appContext = context.applicationContext

    override suspend fun deleteAll() {

        // Clear profile information.
        appContext.profileDataStore.edit { preferences ->
            preferences.clear()
        }

        // Remove only user call decisions.
        appContext.callsDataStore.edit { preferences ->
            preferences.remove(stringSetPreferencesKey("blocked_numbers"))
            preferences.remove(stringSetPreferencesKey("unblocked_numbers"))
            preferences.remove(stringSetPreferencesKey("safe_numbers"))
        }

        // Clear protection settings.
        appContext.settingsDataStore.edit { preferences ->
            preferences.clear()
        }

        // Clear detection settings.
        appContext.detectionDataStore.edit { preferences ->
            preferences.clear()
        }

        // Clear user reports.
        appContext.reportsDataStore.edit { preferences ->
            preferences.clear()
        }

        // Delete copied profile photos.
        withContext(Dispatchers.IO) {
            appContext.filesDir
                .listFiles { file ->
                    file.isFile &&
                            file.name.startsWith("profile_photo_")
                }
                ?.forEach { file ->
                    file.delete()
                }
        }
    }
}
