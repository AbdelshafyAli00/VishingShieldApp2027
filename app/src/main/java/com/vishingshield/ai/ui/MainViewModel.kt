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
import com.vishingshield.ai.model.emptyProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.vishingshield.ai.data.DataStoreDetectionRepository
import com.vishingshield.ai.data.DataResetRepository
import com.vishingshield.ai.data.DataStoreDataResetRepository
import com.vishingshield.ai.data.DetectionRepository
import com.vishingshield.ai.data.FakeDataResetRepository
import com.vishingshield.ai.data.FakeDetectionRepository
import com.vishingshield.ai.model.DetectionSettings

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
    val profile: UserProfile = emptyProfile,
    val detection: DetectionSettings = DetectionSettings()
)

class MainViewModel(
    private val callsRepository: CallsRepository = FakeCallsRepository(),
    messagesRepository: MessagesRepository = FakeMessagesRepository(),
    private val protectionRepository: ProtectionRepository = FakeProtectionRepository(),
    private val profileRepository: ProfileRepository = FakeProfileRepository(),
    private val detectionRepository: DetectionRepository = FakeDetectionRepository(),
    private val dataResetRepository: DataResetRepository = FakeDataResetRepository()
) : ViewModel() {

    // combine بياخد 5 مصادر كحد أقصى، فبنجمّع البروفايل وإعدادات الفحص الأول
    private val profileAndDetection = combine(
        profileRepository.profile,
        detectionRepository.detection
    ) { profile, detection -> profile to detection }

    val uiState: StateFlow<MainUiState> = combine(
        callsRepository.calls,
        messagesRepository.messages,
        protectionRepository.isProtected,
        protectionRepository.isOfflineMode,
        profileAndDetection
    ) { calls, messages, isProtected, isOfflineMode, (profile, detection) ->
        MainUiState(
            isLoading = false,
            calls = calls,
            messages = messages,
            isProtected = isProtected,
            isOfflineMode = isOfflineMode,
            profile = profile,
            detection = detection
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

    // حدث لمرة واحدة: الصورة اللي اخترتيها ماتقراتش (الصفحة بتعرض رسالة)
    private val _photoFailed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val photoFailed: SharedFlow<Unit> = _photoFailed

    // صورة جديدة (uri من اختيار الصور) أو null لمسحها
    fun setProfilePhoto(uri: String?) {
        viewModelScope.launch {
            if (!profileRepository.setPhoto(uri)) _photoFailed.tryEmit(Unit)
        }
    }

    // بتحفظ حالة مفتاح Offline mode (صفحة Settings)
    // تشغيل / قفل الحماية صراحةً (صفحة Call protection). القفل بيتأكد منه المستخدم قبل ما نوصل هنا.
    fun setProtection(value: Boolean) {
        viewModelScope.launch {
            protectionRepository.setProtected(value)
        }
    }

    // بتعدّل إعدادات الفحص (الفئات الأربعة) بدالة على القيمة الحالية
    fun updateDetection(transform: (DetectionSettings) -> DetectionSettings) {
        viewModelScope.launch {
            detectionRepository.update(transform)
        }
    }

    // بتمسح بيانات المستخدم كلها من الموبايل (زرار Delete my data). الشاشات بتتحدث لوحدها بالقيم الأولى
    fun deleteAllData() {
        viewModelScope.launch {
            dataResetRepository.deleteAll()
        }
    }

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
            profileRepository = DataStoreProfileRepository(appContext),
            detectionRepository = DataStoreDetectionRepository(appContext),
            dataResetRepository = DataStoreDataResetRepository(appContext)
        ) as T
    }
}