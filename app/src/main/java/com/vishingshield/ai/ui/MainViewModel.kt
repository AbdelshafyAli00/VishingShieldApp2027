
package com.vishingshield.ai.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vishingshield.ai.data.CallsRepository
import com.vishingshield.ai.data.DataResetRepository
import com.vishingshield.ai.data.DataStoreCallsRepository
import com.vishingshield.ai.data.DataStoreDataResetRepository
import com.vishingshield.ai.data.DataStoreDetectionRepository
import com.vishingshield.ai.data.DataStoreProfileRepository
import com.vishingshield.ai.data.DataStoreProtectionRepository
import com.vishingshield.ai.data.DetectionRepository
import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeDataResetRepository
import com.vishingshield.ai.data.FakeDetectionRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProfileRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.data.MessagesRepository
import com.vishingshield.ai.data.ProfileRepository
import com.vishingshield.ai.data.ProtectionRepository
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.DetectionSettings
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

/*
 * حالة التطبيق كلها في مكان واحد.
 * الشاشات بتاخد منها الداتا جاهزة وبس.
 * isLoading = true لحد ما الداتا توصل.
 */
data class MainUiState(
    val isLoading: Boolean = true,
    val calls: List<CallRecord> = emptyList(),
    val messages: List<MessageRecord> = emptyList(),
    val blockedNumbers: Set<String> = emptySet(),
    val isProtected: Boolean = true,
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

    // Combine بياخد 5 مصادر كحد أقصى، فبنجمّع البروفايل وإعدادات الفحص الأول.
    private val profileAndDetection = combine(
        profileRepository.profile,
        detectionRepository.detection
    ) { profile, detection ->
        profile to detection
    }

    private val callsAndBlocked = combine(
        callsRepository.calls,
        callsRepository.blockedNumbers
    ) { calls, blocked ->
        calls to blocked
    }

    val uiState: StateFlow<MainUiState> = combine(
        callsAndBlocked,
        messagesRepository.messages,
        protectionRepository.isProtected,
        profileAndDetection
    ) { (calls, blockedNumbers), messages, isProtected, (profile, detection) ->
        MainUiState(
            isLoading = false,
            calls = calls,
            messages = messages,
            blockedNumbers = blockedNumbers,
            isProtected = isProtected,
            profile = profile,
            detection = detection
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    // تشغيل الحماية لو مقفولة، وقفلها لو شغالة.
    fun toggleProtection() {
        viewModelScope.launch {
            protectionRepository.setProtected(!uiState.value.isProtected)
        }
    }

    // حظر الرقم أو فك الحظر.
    fun setCallBlocked(number: String, blocked: Boolean) {
        viewModelScope.launch {
            callsRepository.setBlocked(number, blocked)
        }
    }

    // This is not a scam: بتخلي المكالمة آمنة مع الاحتفاظ بالتحليل الأصلي.
    fun markCallSafe(number: String) {
        viewModelScope.launch {
            callsRepository.markSafe(number)
        }
    }

    // Undo not a scam: بترجع التصنيف الأصلي وحالة الحظر القديمة.
    fun undoCallSafe(number: String) {
        viewModelScope.launch {
            callsRepository.undoMarkSafe(number)
        }
    }

    // حفظ بيانات البروفايل.
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            profileRepository.update(profile)
        }
    }

    // حدث لمرة واحدة عند فشل قراءة الصورة المختارة.
    private val _photoFailed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val photoFailed: SharedFlow<Unit> = _photoFailed

    // صورة جديدة (URI) أو null لمسحها.
    fun setProfilePhoto(uri: String?) {
        viewModelScope.launch {
            if (!profileRepository.setPhoto(uri)) {
                _photoFailed.tryEmit(Unit)
            }
        }
    }

    // تشغيل أو قفل الحماية صراحةً.
    fun setProtection(value: Boolean) {
        viewModelScope.launch {
            protectionRepository.setProtected(value)
        }
    }

    // تعديل إعدادات الفحص.
    fun updateDetection(transform: (DetectionSettings) -> DetectionSettings) {
        viewModelScope.launch {
            detectionRepository.update(transform)
        }
    }

    // مسح بيانات المستخدم.
    fun deleteAllData() {
        viewModelScope.launch {
            dataResetRepository.deleteAll()
        }
    }
}

/*
 * الـ ViewModel محتاجة Context عشان الحفظ الدائم (DataStore).
 * بنستخدم Factory لإنشاء النسخ اللي بتحفظ على الموبايل.
 * المكالمات والرسائل لسه تجريبية حسب الإعداد الحالي.
 */
class MainViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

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
