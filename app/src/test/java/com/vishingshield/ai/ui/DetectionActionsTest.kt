package com.vishingshield.ai.ui
import com.vishingshield.ai.ui.theme.AppColors

import com.vishingshield.ai.data.FakeDetectionRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.model.DetectionSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/*
 اختبارات صفحة Call protection: تشغيل/قفل الحماية صراحةً، وتعديل خيارات الفحص الأربعة.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetectionActionsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel() = MainViewModel(
        protectionRepository = FakeProtectionRepository(),
        detectionRepository = FakeDetectionRepository()
    )

    private fun TestScope.startCollecting(viewModel: MainViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    @Test
    fun detection_startsWithEveryCheckOn() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        assertEquals(DetectionSettings(), viewModel.uiState.value.detection)
    }

    @Test
    fun updateDetection_changesOnlyTheChosenCheck() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.updateDetection { it.copy(suspiciousAlerts = false) }
        advanceUntilIdle()

        val detection = viewModel.uiState.value.detection
        assertFalse(detection.suspiciousAlerts)
        assertTrue(detection.callHistory)
        assertTrue(detection.reputation)
    }

    @Test
    fun twoQuickUpdates_doNotOverwriteEachOther() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.updateDetection { it.copy(reputation = false) }
        viewModel.updateDetection { it.copy(suspiciousAlerts = false) }
        advanceUntilIdle()

        val detection = viewModel.uiState.value.detection
        assertFalse(detection.reputation)
        assertFalse(detection.suspiciousAlerts)
    }

    @Test
    fun setProtection_turnsProtectionOffAndOnExplicitly() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setProtection(false)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isProtected)

        // تشغيلها وهي شغالة أصلاً ما يقلبهاش
        viewModel.setProtection(true)
        viewModel.setProtection(true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isProtected)
    }
}