package com.vishingshield.ai.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vishingshield.ai.data.CallsRepository
import com.vishingshield.ai.data.DataStoreCallsRepository
import com.vishingshield.ai.data.DataStoreProfileRepository
import com.vishingshield.ai.data.DataStoreProtectionRepository
import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProfileRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.data.MessagesRepository
import com.vishingshield.ai.data.ProfileRepository
import com.vishingshield.ai.data.ProtectionRepository
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.sampleProfile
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
    val isOfflineMode: Boolean = true,
    val profile: UserProfile = sampleProfile
)

class MainViewModel(
    private val callsRepository: CallsRepository = FakeCallsRepository(),
    messagesRepository: MessagesRepository = FakeMessagesRepository(),
    private val protectionRepository: ProtectionRepository = FakeProtectionRepository(),
    private val profileRepository: ProfileRepository = FakeProfileRepository()
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        callsRepository.calls,
        messagesRepository.messages,
        protectionRepository.isProtected,
        protectionRepository.isOfflineMode,
        profileRepository.profile
    ) { calls, messages, isProtected, isOfflineMode, profile ->
        MainUiState(
            isLoading = false,
            calls = calls,
            messages = messages,
            isProtected = isProtected,
            isOfflineMode = isOfflineMode,
            profile = profile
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

    // بتحظر الرقم أو تفك الحظر (زرار Block Number في تفاصيل المكالمة)
    fun setCallBlocked(number: String, blocked: Boolean) {
        viewModelScope.launch {
            callsRepository.setBlocked(number, blocked)
        }
    }

    // "This is not a scam": بتخلي المكالمة آمنة (التحليل الأصلي بيفضل محفوظ)
    fun markCallSafe(number: String) {
        viewModelScope.launch {
            callsRepository.markSafe(number)
        }
    }

    // Undo "not a scam": بترجّع التصنيف الأصلي وحالة الحظر القديمة
    fun undoCallSafe(number: String) {
        viewModelScope.launch {
            callsRepository.undoMarkSafe(number)
        }
    }

    // بتحفظ بيانات البروفايل (صفحة Edit profile)
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            profileRepository.update(profile)
        }
    }

    // صورة جديدة (uri من اختيار الصور) أو null لمسحها
    fun setProfilePhoto(uri: String?) {
        viewModelScope.launch {
            profileRepository.setPhoto(uri)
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
 فبنستخدم Factory بتعملها وتدّيها النسخ اللي بتحفظ على الموبايل:
 الحماية وOffline mode، وقرارات المستخدم على المكالمات (حظر / "مش نصب").
 المكالمات نفسها والرسايل لسه تجريبية.
 */
class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        return MainViewModel(
            callsRepository = DataStoreCallsRepository(appContext),
            protectionRepository = DataStoreProtectionRepository(appContext),
            profileRepository = DataStoreProfileRepository(appContext)
        ) as T
    }
}