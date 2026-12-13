package com.vishingshield.ai.data

import com.vishingshield.ai.model.DetectionSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/*
 مصدر إعدادات الفحص. التعديل بيتعمل بدالة (transform) على القيمة الحالية،
 فمفيش خطر إن تعديلين متتاليين يمسحوا بعض.
 */
interface DetectionRepository {
    val detection: Flow<DetectionSettings>
    suspend fun update(transform: (DetectionSettings) -> DetectionSettings)
}

// نسخة تجريبية في الذاكرة (للمعاينة والاختبارات)
class FakeDetectionRepository(initial: DetectionSettings = DetectionSettings()) : DetectionRepository {
    private val state = MutableStateFlow(initial)
    override val detection: Flow<DetectionSettings> = state

    override suspend fun update(transform: (DetectionSettings) -> DetectionSettings) {
        state.update(transform)
    }
}