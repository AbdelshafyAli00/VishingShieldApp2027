
package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallStatus
import com.vishingshield.ai.model.stats
import com.vishingshield.ai.model.status
import com.vishingshield.ai.ui.MainViewModel
import com.vishingshield.ai.ui.MainViewModelFactory
import com.vishingshield.ai.ui.components.BottomNavBar
import com.vishingshield.ai.ui.screens.calls.CallsScreen
import com.vishingshield.ai.ui.screens.details.CallDetailsScreen
import com.vishingshield.ai.ui.screens.home.HomeScreen
import com.vishingshield.ai.ui.screens.messages.MessagesScreen
import com.vishingshield.ai.ui.screens.profile.EditProfileScreen
import com.vishingshield.ai.ui.screens.profile.ProfileScreen
import com.vishingshield.ai.ui.screens.settings.SettingsScreen
import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.screens.welcome.Onboarding1Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding2Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding3Screen
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.VishingShieldApp2027Theme
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    WELCOME,
    ONBOARDING_1,
    ONBOARDING_2,
    ONBOARDING_3
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val windowInsetsController =
            WindowInsetsControllerCompat(window, window.decorView)

        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            VishingShieldApp2027Theme {
                VishingShieldApp()
            }
        }
    }
}

@Composable
private fun VishingShieldApp() {

    var currentStep by remember {
        mutableStateOf(OnboardingStep.WELCOME)
    }

    var showMainApp by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        delay(3_000L)

        if (currentStep == OnboardingStep.WELCOME && !showMainApp) {
            currentStep = OnboardingStep.ONBOARDING_1
        }
    }

    if (showMainApp) {
        MainScreen()
    } else {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = NavyBackground
        ) {
            when (currentStep) {

                OnboardingStep.WELCOME -> {
                    WelcomeScreen()
                }

                OnboardingStep.ONBOARDING_1 -> {
                    Onboarding1Screen(
                        onNextClick = {
                            currentStep = OnboardingStep.ONBOARDING_2
                        }
                    )
                }

                OnboardingStep.ONBOARDING_2 -> {
                    Onboarding2Screen(
                        onNextClick = {
                            currentStep = OnboardingStep.ONBOARDING_3
                        }
                    )
                }

                OnboardingStep.ONBOARDING_3 -> {
                    Onboarding3Screen(
                        onGetStartedClick = {
                            showMainApp = true
                        }
                    )
                }
            }
        }
    }
}

private fun CallRecord.key(): String = "$number|$timestamp"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainScreen(
    viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(LocalContext.current.applicationContext)
    )
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    var selectedCallKey by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val selectedCall = uiState.calls.firstOrNull {
        it.key() == selectedCallKey
    }

    var showProfile by rememberSaveable {
        mutableStateOf(false)
    }

    var showEditProfile by rememberSaveable {
        mutableStateOf(false)
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setProfilePhoto(uri.toString())
        }
    }

    val pickPhoto = {
        photoPicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    BackHandler(enabled = selectedCall != null) {
        selectedCallKey = null
    }

    BackHandler(enabled = showProfile) {
        showProfile = false
    }

    BackHandler(enabled = showEditProfile) {
        showEditProfile = false
    }

    val stateHolder = rememberSaveableStateHolder()

    val isKeyboardVisible = WindowInsets.isImeVisible

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            AnimatedVisibility(
                visible = !isKeyboardVisible &&
                        selectedCall == null &&
                        !showProfile &&
                        !showEditProfile
            ) {
                BottomNavBar(
                    selectedIndex = selectedTab,
                    onTabSelected = {
                        selectedTab = it
                    }
                )
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier.padding(innerPadding)
        ) {

            if (showEditProfile) {

                EditProfileScreen(
                    profile = uiState.profile,
                    onBack = {
                        showEditProfile = false
                    },
                    onSave = {
                        viewModel.updateProfile(it)
                        showEditProfile = false
                    },
                    onChangePhoto = pickPhoto,
                    onRemovePhoto = {
                        viewModel.setProfilePhoto(null)
                    }
                )

            } else if (showProfile) {

                ProfileScreen(
                    profile = uiState.profile,
                    stats = uiState.calls.stats(),
                    isProtected = uiState.isProtected,
                    onBack = {
                        showProfile = false
                    },
                    onEdit = {
                        showEditProfile = true
                    },
                    onChangePhoto = pickPhoto
                )

            } else if (selectedCall != null) {

                CallDetailsScreen(
                    call = selectedCall,
                    onBack = {
                        selectedCallKey = null
                    },
                    onBlockToggle = {
                        viewModel.setCallBlocked(
                            number = selectedCall.number,
                            blocked = selectedCall.status != CallStatus.Blocked
                        )
                    },
                    onMarkSafe = {
                        viewModel.markCallSafe(selectedCall.number)
                    },
                    onUndoSafe = {
                        viewModel.undoCallSafe(selectedCall.number)
                    }
                )

            } else {

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val enter = fadeIn(
                            animationSpec = tween(
                                220,
                                easing = LinearOutSlowInEasing
                            )
                        ) + scaleIn(
                            initialScale = 0.98f,
                            animationSpec = tween(
                                220,
                                easing = LinearOutSlowInEasing
                            )
                        )

                        val exit = fadeOut(
                            animationSpec = tween(
                                120,
                                easing = FastOutLinearInEasing
                            )
                        )

                        enter togetherWith exit
                    },
                    label = "tabContent"
                ) { tab ->

                    stateHolder.SaveableStateProvider(tab) {

                        if (uiState.isLoading) {

                            LoadingScreen()

                        } else {

                            when (tab) {

                                0 -> HomeScreen(
                                    calls = uiState.calls,
                                    isProtected = uiState.isProtected,
                                    isOfflineMode = uiState.isOfflineMode,
                                    onViewAll = {
                                        selectedTab = 1
                                    },
                                    onProfileClick = {
                                        showProfile = true
                                    },
                                    onProtectionClick = viewModel::toggleProtection,
                                    onCallClick = {
                                        selectedCallKey = it.key()
                                    }
                                )

                                1 -> CallsScreen(
                                    calls = uiState.calls,
                                    onProfileClick = {
                                        showProfile = true
                                    },
                                    onCallClick = {
                                        selectedCallKey = it.key()
                                    }
                                )

                                2 -> MessagesScreen(
                                    messages = uiState.messages,
                                    onProfileClick = {
                                        showProfile = true
                                    }
                                )

                                3 -> SettingsScreen(
                                    isCallProtectionOn = uiState.isProtected,
                                    isOfflineMode = uiState.isOfflineMode,
                                    onOfflineModeChange = viewModel::setOfflineMode,
                                    profile = uiState.profile,
                                    onProfileClick = {
                                        showProfile = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = AppColors.Teal
        )
    }
}
