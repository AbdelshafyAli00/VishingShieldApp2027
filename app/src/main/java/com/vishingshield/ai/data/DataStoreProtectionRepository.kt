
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
 * Stores protection settings locally using DataStore.
 * Protection is enabled by default when no saved value exists.
 */

// DataStore dedicated to protection settings.
internal val Context.settingsDataStore: DataStore<Preferences> by
preferencesDataStore(name = "settings")

class DataStoreProtectionRepository(
    context: Context
) : ProtectionRepository {

    private val dataStore = context.applicationContext.settingsDataStore

    private object Keys {
        val IS_PROTECTED = booleanPreferencesKey("is_protected")
    }

    private val safeData: Flow<Preferences> =
        dataStore.data.catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    override val isProtected: Flow<Boolean> =
        safeData.map { preferences ->
            preferences[Keys.IS_PROTECTED] ?: true
        }

    override suspend fun setProtected(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.IS_PROTECTED] = value
        }
    }
}
