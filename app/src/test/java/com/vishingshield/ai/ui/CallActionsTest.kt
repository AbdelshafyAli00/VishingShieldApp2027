package com.vishingshield.ai.ui
import com.vishingshield.ai.ui.theme.AppColors

import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallStatus
import com.vishingshield.ai.model.ScamReason
import com.vishingshield.ai.model.status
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
 اختبارات أزرار صفحة تفاصيل المكالمة: الحظر، وفك الحظر، و"This is not a scam".
 بنتأكد إن كل زرار بيغيّر المكالمة المقصودة بس، وإن التصنيف ما بيضيعش مع الحظر.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CallActionsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val suspiciousNumber = "+20 100 000 0001"
    private val safeNumber = "+20 100 000 0002"

    private val suspicious = CallRecord(
        suspiciousNumber, false, 1_000L,
        reason = "Possible bank impersonation",
        reasons = listOf(ScamReason.Impersonation, ScamReason.OtpRequest),
        confidence = 85
    )
    private val safe = CallRecord(safeNumber, true, 2_000L)

    private fun createViewModel() = MainViewModel(
        callsRepository = FakeCallsRepository(listOf(suspicious, safe)),
        messagesRepository = FakeMessagesRepository(emptyList()),
        protectionRepository = FakeProtectionRepository()
    )

    private fun TestScope.startCollecting(viewModel: MainViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    private fun MainViewModel.call(number: String): CallRecord =
        uiState.value.calls.first { it.number == number }

    @Test
    fun blockingSuspiciousCall_makesItBlocked_andKeepsItsAnalysis() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setCallBlocked(suspiciousNumber, true)
        advanceUntilIdle()

        val call = viewModel.call(suspiciousNumber)
        assertEquals(CallStatus.Blocked, call.status)
        // الحظر ما يمسحش التصنيف ولا الأسباب ولا نسبة الثقة
        assertFalse(call.isSafe)
        assertEquals(suspicious.reasons, call.reasons)
        assertEquals(85, call.confidence)
    }

    @Test
    fun manuallyAddedNumber_isBlockedAndCanBeRemoved() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.setCallBlocked("+201012345678", true)
        advanceUntilIdle()
        assertTrue("+201012345678" in viewModel.uiState.value.blockedNumbers)

        viewModel.setCallBlocked("+201012345678", false)
        advanceUntilIdle()
        assertFalse("+201012345678" in viewModel.uiState.value.blockedNumbers)
    }

    @Test
    fun unblockingCall_returnsItToSuspicious() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setCallBlocked(suspiciousNumber, true)
        advanceUntilIdle()
        viewModel.setCallBlocked(suspiciousNumber, false)
        advanceUntilIdle()

        assertEquals(CallStatus.Suspicious, viewModel.call(suspiciousNumber).status)
    }

    @Test
    fun markingCallSafe_makesItSafe_butKeepsOriginalAnalysis() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.markCallSafe(suspiciousNumber)
        advanceUntilIdle()

        val call = viewModel.call(suspiciousNumber)
        assertEquals(CallStatus.Safe, call.status)
        assertTrue(call.userMarkedSafe)
        // التحليل الأصلي بيفضل محفوظ
        assertFalse(call.isSafe)
        assertEquals(suspicious.reasons, call.reasons)
        assertEquals(85, call.confidence)
        assertEquals("Possible bank impersonation", call.reason)
    }

    @Test
    fun undoingNotScam_restoresOriginalClassification() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.markCallSafe(suspiciousNumber)
        advanceUntilIdle()
        viewModel.undoCallSafe(suspiciousNumber)
        advanceUntilIdle()

        val call = viewModel.call(suspiciousNumber)
        assertEquals(CallStatus.Suspicious, call.status)
        assertFalse(call.userMarkedSafe)
        assertEquals(suspicious.reasons, call.reasons)
    }

    @Test
    fun originallyBlockedCall_isUnblockedByNotScam_andReblockedByUndo() = runTest {
        val viewModel = MainViewModel(
            callsRepository = FakeCallsRepository(listOf(suspicious.copy(isBlocked = true))),
            messagesRepository = FakeMessagesRepository(emptyList()),
            protectionRepository = FakeProtectionRepository()
        )
        startCollecting(viewModel)
        advanceUntilIdle()
        assertEquals(CallStatus.Blocked, viewModel.call(suspiciousNumber).status)

        viewModel.markCallSafe(suspiciousNumber)
        advanceUntilIdle()
        assertEquals(CallStatus.Safe, viewModel.call(suspiciousNumber).status)

        viewModel.undoCallSafe(suspiciousNumber)
        advanceUntilIdle()
        assertEquals(CallStatus.Blocked, viewModel.call(suspiciousNumber).status)
    }

    @Test
    fun blockingAMarkedSafeCall_removesTheSafeMark() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.markCallSafe(suspiciousNumber)
        advanceUntilIdle()
        viewModel.setCallBlocked(suspiciousNumber, true)
        advanceUntilIdle()

        val call = viewModel.call(suspiciousNumber)
        assertEquals(CallStatus.Blocked, call.status)
        assertFalse(call.userMarkedSafe)
    }

    @Test
    fun markingBlockedCallSafe_alsoUnblocksIt() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setCallBlocked(suspiciousNumber, true)
        advanceUntilIdle()
        viewModel.markCallSafe(suspiciousNumber)
        advanceUntilIdle()

        val call = viewModel.call(suspiciousNumber)
        assertEquals(CallStatus.Safe, call.status)
        assertFalse(call.isBlocked)
    }

    @Test
    fun actions_onlyAffectTheChosenNumber() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setCallBlocked(suspiciousNumber, true)
        advanceUntilIdle()

        // المكالمة التانية زي ما هي
        assertEquals(CallStatus.Safe, viewModel.call(safeNumber).status)
        assertEquals(2, viewModel.uiState.value.calls.size)
    }
}