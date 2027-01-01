
package com.vishingshield.ai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

// One saved analysis record.
data class AnalysisRecord(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val name: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val score: Int,
    val patterns: Int,
    val response: AnalysisResponse = AnalysisResponse(score),
    val timestamp: Long = System.currentTimeMillis()
)

// Separate DataStore for analysis history.
// It does not share storage with call history.
internal val Context.analysisDataStore: DataStore<Preferences> by
preferencesDataStore(name = "analysis_history")

class AnalysisHistoryStore(context: Context) {

    private val dataStore = context.applicationContext.analysisDataStore

    private val key = stringPreferencesKey("records")

    // Returns records sorted from newest to oldest.
    val records: Flow<List<AnalysisRecord>> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            decode(preferences[key])
        }

    // Add a new record at the beginning of the history.
    suspend fun add(record: AnalysisRecord) {
        dataStore.edit { preferences ->
            val currentRecords = decode(preferences[key])

            preferences[key] = encode(
                listOf(record) + currentRecords
            )
        }
    }

    // Delete one record by its ID.
    suspend fun delete(id: String) {
        dataStore.edit { preferences ->
            val updatedRecords = decode(preferences[key])
                .filterNot { it.id == id }

            preferences[key] = encode(updatedRecords)
        }
    }

    // Clear analysis history only.
    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    // Convert records into JSON.
    private fun encode(records: List<AnalysisRecord>): String {

        val array = JSONArray()

        records.forEach { record ->

            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("uri", record.uri)
                    .put("name", record.name)
                    .put("durationMs", record.durationMs)
                    .put("sizeBytes", record.sizeBytes)
                    .put("score", record.score)
                    .put("patterns", record.patterns)
                    .put("response", record.response.toJson())
                    .put("timestamp", record.timestamp)
            )
        }

        return array.toString()
    }

    // Restore records from JSON.
    private fun decode(json: String?): List<AnalysisRecord> {

        if (json.isNullOrEmpty()) {
            return emptyList()
        }

        return runCatching {

            val array = JSONArray(json)

            List(array.length()) { index ->

                val obj = array.getJSONObject(index)

                AnalysisRecord(
                    id = obj.getString("id"),
                    uri = obj.getString("uri"),
                    name = obj.getString("name"),
                    durationMs = obj.getLong("durationMs"),
                    sizeBytes = obj.getLong("sizeBytes"),
                    score = obj.getInt("score"),
                    patterns = obj.getInt("patterns"),
                    response = obj.optJSONObject("response")
                        ?.let(AnalysisResponse::fromJson)
                        ?: AnalysisResponse(
                            obj.getInt("score"),
                            isDemo = true
                        ),
                    timestamp = obj.getLong("timestamp")
                )
            }.sortedByDescending { it.timestamp }

        }.getOrDefault(emptyList())
    }
}
