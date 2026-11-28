package com.vishingshield.ai.data

import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.sampleCalls
import com.vishingshield.ai.model.sampleMessages
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/*
 مصدر الداتا للتطبيق. الشاشات والـ ViewModel بيتعاملوا مع الـ interfaces دي بس،
 فلما نربط الموديل أو الـ Server نكتب implementation جديد من غير ما نلمس أي شاشة.
 الـ Fake* هي النسخ التجريبية (بتجيب الـ sample data).
 */

interface CallsRepository {
    val calls: Flow<List<CallRecord>>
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

class FakeCallsRepository(private val data: List<CallRecord> = sampleCalls) : CallsRepository {
    override val calls: Flow<List<CallRecord>> = flowOf(data)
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