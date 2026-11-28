package com.vishingshield.ai.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vishingshield.ai.data.CallsRepository
import com.vishingshield.ai.data.DataStoreProtectionRepository
import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.data.MessagesRepository
import com.vishingshield.ai.data.ProtectionRepository
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/*
 حالة التطبيق كلها في مكان واحد. الشاشات بتاخد منها الداتا جاهزة وبس.
 isLoading = true لحد ما الداتا توصل (مهم لما تتربط بـ Server أو Database حقيقية).
 */
data class MainUiState(
    val isLoading: Boolean = true,
    val calls: List<CallRecord> = emptyList(),
    val messages: List<MessageRecord> = emptyList(),
    val isProtected: Boolean = true,
    val isOfflineMode: Boolean = true
)

class MainViewModel(
    callsRepository: CallsRepository = FakeCallsRepository(),
    messagesRepository: MessagesRepository = FakeMessagesRepository(),
    private val protectionRepository: ProtectionRepository = FakeProtectionRepository()
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        callsRepository.calls,
        messagesRepository.messages,
        protectionRepository.isProtected,
        protectionRepository.isOfflineMode
    ) { calls, messages, isProtected, isOfflineMode ->
        MainUiState(
            isLoading = false,
            calls = calls,
            messages = messages,
            isProtected = isProtected,
            isOfflineMode = isOfflineMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    // بتشغّل الحماية لو مقفولة، وتقفلها لو شغالة (كارت Protected في Home)
    fun toggleProtection() {
        viewModelScope.launch {
            protectionRepository.setProtected(!uiState.value.isProtected)
        }
    }

    // بتحفظ حالة مفتاح Offline mode (صفحة Settings)
    fun setOfflineMode(value: Boolean) {
        viewModelScope.launch {
            protectionRepository.setOfflineMode(value)
        }
    }
}

/*
 الـ ViewModel محتاجة Context عشان الحفظ الدائم (DataStore)،
 فبنستخدم Factory بتعملها وتدّيها النسخة الحقيقية من ProtectionRepository.
 المكالمات والرسايل لسه تجريبية.
 */
class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(
            protectionRepository = DataStoreProtectionRepository(context.applicationContext)
        ) as T
    }
}