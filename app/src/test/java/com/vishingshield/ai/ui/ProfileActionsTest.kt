package com.vishingshield.ai.ui
import com.vishingshield.ai.ui.theme.AppColors

import com.vishingshield.ai.data.FakeCallsRepository
import com.vishingshield.ai.data.FakeMessagesRepository
import com.vishingshield.ai.data.FakeProfileRepository
import com.vishingshield.ai.data.FakeProtectionRepository
import com.vishingshield.ai.model.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/* اختبارات تعديل البروفايل: حفظ البيانات، وتاريخ الميلاد الفاضي، والصورة. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileActionsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val original = UserProfile(
        fullName = "Ahmed Mohamed",
        phone = "+20 100 000 0000",
        email = "a@b.com",
        dateOfBirth = null,
        location = "Cairo"
    )

    private fun createViewModel() = MainViewModel(
        callsRepository = FakeCallsRepository(emptyList()),
        messagesRepository = FakeMessagesRepository(emptyList()),
        protectionRepository = FakeProtectionRepository(),
        profileRepository = FakeProfileRepository(original)
    )

    private fun TestScope.startCollecting(viewModel: MainViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
    }

    @Test
    fun updateProfile_savesTheNewValues() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.updateProfile(
            original.copy(fullName = "Sara Ali", dateOfBirth = "2000-05-21", location = null)
        )
        advanceUntilIdle()

        val saved = viewModel.uiState.value.profile
        assertEquals("Sara Ali", saved.fullName)
        assertEquals("2000-05-21", saved.dateOfBirth)
        assertNull(saved.location)
    }

    @Test
    fun updateProfile_doesNotTouchThePhoto() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setProfilePhoto("photo-1")
        advanceUntilIdle()
        viewModel.updateProfile(original.copy(fullName = "Sara Ali"))
        advanceUntilIdle()

        assertEquals("photo-1", viewModel.uiState.value.profile.photoPath)
    }

    @Test
    fun removingPhoto_clearsIt() = runTest {
        val viewModel = createViewModel()
        startCollecting(viewModel)
        advanceUntilIdle()

        viewModel.setProfilePhoto("photo-1")
        advanceUntilIdle()
        viewModel.setProfilePhoto(null)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.profile.photoPath)
    }

    @Test
    fun failedPhoto_keepsOldPhoto_andNotifies() = runTest {
        val viewModel = MainViewModel(
            callsRepository = FakeCallsRepository(emptyList()),
            messagesRepository = FakeMessagesRepository(emptyList()),
            protectionRepository = FakeProtectionRepository(),
            profileRepository = FakeProfileRepository(original.copy(photoPath = "old"), photoWorks = false)
        )
        startCollecting(viewModel)
        val failures = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.photoFailed.collect { failures.add(it) }
        }
        advanceUntilIdle()

        viewModel.setProfilePhoto("new")
        advanceUntilIdle()

        assertTrue(failures.size == 1)
        assertEquals("old", viewModel.uiState.value.profile.photoPath)
    }
}