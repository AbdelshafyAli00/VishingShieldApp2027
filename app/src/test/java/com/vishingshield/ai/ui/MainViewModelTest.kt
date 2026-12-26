package com.vishingshield.ai.ui
import com.vishingshield.ai.ui.theme.AppColors

import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.MessageRecord
import com.vishingshield.ai.model.MessageType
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
 اختبارات الـ ViewModel: التحميل الأول، تشغيل/قفل الحماية.
 بنستخدم داتا ثابتة بدل الـ sample data عشان النتيجة تبقى معروفة.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testCalls = listOf(
        CallRecord("+20 100 000 0001", true, 1_000L),
        CallRecord("+20 100 000 0002", false, 2_000L)
    )

    private val testMessages = listOf(
        MessageRecord("m1", "Title", "Body", 1_000L, MessageType.Protection)
    )

    private fun createViewModel() = MainViewModel(
        callsRepository = FakeCallsRepository(testCalls),
        messagesRepository = FakeMessagesRepository(testMessages),
        protectionRepository = FakeProtectionRepository()
    )

    // الـ uiState بيشتغل بس لما حد يسمعه (WhileSubscribed)، فبنفتح مستمع في الخلفية
    private fun TestScope.startCollecting(viewModel: MainViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    @Test
    fun initialState_isLoading() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun afterCollecting_dataIsLoaded() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(testCalls, state.calls)
        assertEquals(testMessages, state.messages)
        assertTrue(state.isProtected)
    }

    @Test
    fun toggleProtection_flipsStateBackAndForth() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.toggleProtection()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isProtected)

        viewModel.toggleProtection()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isProtected)
    }


}