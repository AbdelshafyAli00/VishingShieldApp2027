
package com.vishingshield.ai.data

import com.vishingshield.ai.model.DetectionSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/*
 * Source of detection settings.
 * Updates are applied to the current value using a transform function.
 */
interface DetectionRepository {
    val detection: Flow<DetectionSettings>

    suspend fun update(
        transform: (DetectionSettings) -> DetectionSettings
    )
}

// In-memory implementation for previews and testing.
class FakeDetectionRepository(
    initial: DetectionSettings = DetectionSettings()
) : DetectionRepository {

    private val state = MutableStateFlow(initial)

    override val detection: Flow<DetectionSettings> = state

    override suspend fun update(
        transform: (DetectionSettings) -> DetectionSettings
    ) {
        state.update(transform)
    }
}
