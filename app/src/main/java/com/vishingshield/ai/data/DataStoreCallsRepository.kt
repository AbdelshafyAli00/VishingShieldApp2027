
package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.sampleCalls
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// DataStore dedicated to call-related user decisions.
internal val Context.callsDataStore: DataStore<Preferences> by
preferencesDataStore(name = "calls")

class DataStoreCallsRepository(
    context: Context,
    private val base: List<CallRecord> = sampleCalls
) : CallsRepository {

    private val dataStore = context.applicationContext.callsDataStore

    // Keep the existing preference keys.
    private object Keys {
        val BLOCKED = stringSetPreferencesKey("blocked_numbers")
        val UNBLOCKED = stringSetPreferencesKey("unblocked_numbers")
        val SAFE = stringSetPreferencesKey("safe_numbers")
    }

    private val safeData: Flow<Preferences> =
        dataStore.data.catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    override val calls: Flow<List<CallRecord>> =
        safeData.map { prefs ->
            val choices = prefs.toChoices()
            base.map(choices::applyTo)
        }

    override val blockedNumbers: Flow<Set<String>> =
        safeData.map { preferences ->
            preferences.toChoices().blockedNumbers(base)
        }

    override suspend fun setBlocked(
        number: String,
        blocked: Boolean
    ) {
        update { choices ->
            choices.withBlocked(number, blocked)
        }
    }

    override suspend fun markSafe(number: String) {
        update { choices ->
            choices.withMarkedSafe(number)
        }
    }

    override suspend fun undoMarkSafe(number: String) {
        update { choices ->
            choices.withUnmarkedSafe(number)
        }
    }

    private suspend fun update(
        change: (UserChoices) -> UserChoices
    ) {
        dataStore.edit { preferences ->
            val updated = change(preferences.toChoices())

            preferences[Keys.BLOCKED] = updated.blocked
            preferences[Keys.UNBLOCKED] = updated.unblocked
            preferences[Keys.SAFE] = updated.safe
        }
    }

    private fun Preferences.toChoices() = UserChoices(
        blocked = this[Keys.BLOCKED].orEmpty(),
        unblocked = this[Keys.UNBLOCKED].orEmpty(),
        safe = this[Keys.SAFE].orEmpty()
    )
}
