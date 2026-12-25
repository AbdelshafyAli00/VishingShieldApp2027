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

// تحليل واحد محفوظ في السجل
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

// ملف منفصل تماماً عن المكالمات، اسمه "analysis_history"
internal val Context.analysisDataStore: DataStore<Preferences> by preferencesDataStore(name = "analysis_history")

class AnalysisHistoryStore(context: Context) {

    private val dataStore = context.applicationContext.analysisDataStore
    private val key = stringPreferencesKey("records")

    // الأحدث أولاً
    val records: Flow<List<AnalysisRecord>> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs -> decode(prefs[key]) }

    suspend fun add(record: AnalysisRecord) {
        dataStore.edit { prefs -> prefs[key] = encode(listOf(record) + decode(prefs[key])) }
    }

    suspend fun delete(id: String) {
        dataStore.edit { prefs -> prefs[key] = encode(decode(prefs[key]).filter { it.id != id }) }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private fun encode(records: List<AnalysisRecord>): String {
        val array = JSONArray()
        records.forEach {
            array.put(
                JSONObject()
                    .put("id", it.id)
                    .put("uri", it.uri)
                    .put("name", it.name)
                    .put("durationMs", it.durationMs)
                    .put("sizeBytes", it.sizeBytes)
                    .put("score", it.score)
                    .put("patterns", it.patterns)
                    .put("response", it.response.toJson())
                    .put("timestamp", it.timestamp)
            )
        }
        return array.toString()
    }

    private fun decode(json: String?): List<AnalysisRecord> {
        if (json.isNullOrEmpty()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                AnalysisRecord(
                    id = o.getString("id"),
                    uri = o.getString("uri"),
                    name = o.getString("name"),
                    durationMs = o.getLong("durationMs"),
                    sizeBytes = o.getLong("sizeBytes"),
                    score = o.getInt("score"),
                    patterns = o.getInt("patterns"),
                    response = o.optJSONObject("response")?.let(AnalysisResponse::fromJson)
                        ?: AnalysisResponse(o.getInt("score"), isDemo = true),
                    timestamp = o.getLong("timestamp")
                )
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(emptyList())
    }
}