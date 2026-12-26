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

/*
 نسخة بتحفظ قرارات المستخدم على المكالمات (حظر / فك حظر / "مش نصب") جوه الموبايل،
 فبتفضل زي ما هي حتى بعد قفل التطبيق.

 المكالمات نفسها لسه تجريبية (sampleCalls)، فمش بنحفظ المكالمات، بنحفظ بس قرارات المستخدم
 (أرقام) وبنطبقها فوق المكالمات الأصلية. المنطق كله في UserChoices (نفس اللي النسخة التجريبية
 بتستخدمه)، والكلاس ده مسؤول بس عن القراءة والكتابة من DataStore.
 لما نربط Server أو Database حقيقية للمكالمات، هنكتب Repository جديد من غير ما نلمس أي شاشة.
 */

// ملف منفصل عن ملف الإعدادات (واحد بس للتطبيق كله)، اسمه "calls"
internal val Context.callsDataStore: DataStore<Preferences> by preferencesDataStore(name = "calls")

class DataStoreCallsRepository(
    context: Context,
    private val base: List<CallRecord> = sampleCalls
) : CallsRepository {

    // applicationContext عشان منحتفظش بـ Activity في الذاكرة
    private val dataStore = context.applicationContext.callsDataStore

    // نفس المفاتيح اللي كانت متخزنة قبل كده، فاللي اتحفظ قبل كده يفضل شغال
    private object Keys {
        val BLOCKED = stringSetPreferencesKey("blocked_numbers")
        val UNBLOCKED = stringSetPreferencesKey("unblocked_numbers")
        val SAFE = stringSetPreferencesKey("safe_numbers")
    }

    // لو حصل خطأ في قراءة الملف، نرجع للمكالمات الأصلية بدل ما التطبيق يقفل
    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val calls: Flow<List<CallRecord>> = safeData.map { prefs ->
        val choices = prefs.toChoices()
        base.map(choices::applyTo)
    }

    override val blockedNumbers: Flow<Set<String>> = safeData.map { it.toChoices().blockedNumbers(base) }

    override suspend fun setBlocked(number: String, blocked: Boolean) {
        update { it.withBlocked(number, blocked) }
    }

    override suspend fun markSafe(number: String) {
        update { it.withMarkedSafe(number) }
    }

    override suspend fun undoMarkSafe(number: String) {
        update { it.withUnmarkedSafe(number) }
    }

    // بيقرأ القرارات، يطبق عليها التعديل، ويكتبها تاني (في عملية واحدة)
    private suspend fun update(change: (UserChoices) -> UserChoices) {
        dataStore.edit { prefs ->
            val updated = change(prefs.toChoices())
            prefs[Keys.BLOCKED] = updated.blocked
            prefs[Keys.UNBLOCKED] = updated.unblocked
            prefs[Keys.SAFE] = updated.safe
        }
    }

    private fun Preferences.toChoices() = UserChoices(
        blocked = this[Keys.BLOCKED].orEmpty(),
        unblocked = this[Keys.UNBLOCKED].orEmpty(),
        safe = this[Keys.SAFE].orEmpty()
    )
}