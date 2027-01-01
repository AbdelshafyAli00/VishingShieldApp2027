
package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// DataStore dedicated to number reports.
internal val Context.reportsDataStore by
preferencesDataStore(name = "number_reports")

// Number reports are stored locally in the prototype.
// No data is sent to a server.
class NumberReportStore(context: Context) {

    private val dataStore = context.applicationContext.reportsDataStore

    private val key = stringSetPreferencesKey("reported_numbers")

    val reported = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            preferences[key].orEmpty()
        }

    suspend fun report(number: String) {
        dataStore.edit { preferences ->
            preferences[key] = preferences[key].orEmpty() + number
        }
    }
}
