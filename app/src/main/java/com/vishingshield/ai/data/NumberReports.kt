package com.vishingshield.ai.data
import com.vishingshield.ai.ui.theme.AppColors

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal val Context.reportsDataStore by preferencesDataStore(name = "number_reports")

// بلاغات الأرقام: في الـ Prototype بتتحفظ على الموبايل بس ومفيش إرسال لأي Server
class NumberReportStore(context: Context) {
    private val dataStore = context.applicationContext.reportsDataStore
    private val key = stringSetPreferencesKey("reported_numbers")

    val reported = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[key].orEmpty() }

    suspend fun report(number: String) {
        dataStore.edit { it[key] = it[key].orEmpty() + number }
    }
}