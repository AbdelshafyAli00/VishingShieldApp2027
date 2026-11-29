package com.vishingshield.ai.data

import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.model.sampleMessages
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/*
 مصدر الداتا للتطبيق. الشاشات والـ ViewModel بيتعاملوا مع الـ interfaces دي بس،
 فلما نربط الموديل أو الـ Server نكتب implementation جديد من غير ما نلمس أي شاشة.
 الـ Fake* هي النسخ التجريبية (بتجيب الـ sample data).
 */

interface CallsRepository {
    val calls: Flow<List<CallRecord>>
    // بتحظر الرقم أو تفك الحظر عنه (زرار Block Number في صفحة تفاصيل المكالمة)
    suspend fun setBlocked(number: String, blocked: Boolean)
    // "This is not a scam": المكالمة بتتعامل كآمنة، والتحليل الأصلي بيفضل محفوظ
    suspend fun markSafe(number: String)
    // Undo "not a scam": بيرجّع التصنيف الأصلي وحالة الحظر اللي كانت قبلها
    suspend fun undoMarkSafe(number: String)
}

interface MessagesRepository {
    val messages: Flow<List<MessageRecord>>
}

interface ProtectionRepository {
    val isProtected: Flow<Boolean>
    suspend fun setProtected(value: Boolean)
    val isOfflineMode: Flow<Boolean>
    suspend fun setOfflineMode(value: Boolean)
}

// النسخة التجريبية: بتحفظ قرارات المستخدم في الذاكرة بس، وبنفس منطق نسخة الموبايل (UserChoices)
class FakeCallsRepository(private val base: List<CallRecord> = sampleCalls) : CallsRepository {
    private val choices = MutableStateFlow(UserChoices())

    override val calls: Flow<List<CallRecord>> = choices.map { c -> base.map(c::applyTo) }

    override suspend fun setBlocked(number: String, blocked: Boolean) {
        choices.update { it.withBlocked(number, blocked) }
    }

    override suspend fun markSafe(number: String) {
        choices.update { it.withMarkedSafe(number) }
    }

    override suspend fun undoMarkSafe(number: String) {
        choices.update { it.withUnmarkedSafe(number) }
    }
}

class FakeMessagesRepository(private val data: List<MessageRecord> = sampleMessages) : MessagesRepository {
    override val messages: Flow<List<MessageRecord>> = flowOf(data)
}

class FakeProtectionRepository(initial: Boolean = true) : ProtectionRepository {
    private val state = MutableStateFlow(initial)
    override val isProtected: Flow<Boolean> = state
    override suspend fun setProtected(value: Boolean) {
        state.value = value
    }

    private val offlineState = MutableStateFlow(true)
    override val isOfflineMode: Flow<Boolean> = offlineState
    override suspend fun setOfflineMode(value: Boolean) {
        offlineState.value = value
    }
}