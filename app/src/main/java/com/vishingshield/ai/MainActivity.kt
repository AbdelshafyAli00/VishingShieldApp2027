package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.screens.welcome.Onboarding1Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding2Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding3Screen
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.VishingShieldTheme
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

        // Enable full-screen immersive mode
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val windowInsetsController =
            WindowInsetsControllerCompat(window, window.decorView)

        windowInsetsController.hide(
            WindowInsetsCompat.Type.systemBars()
        )

        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            VishingShieldTheme {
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

    // Show Welcome Screen for 3 seconds
    LaunchedEffect(Unit) {
        delay(3_000L)

        if (currentStep == OnboardingStep.WELCOME) {
            currentStep = OnboardingStep.ONBOARDING_1
        }
    }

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
                        // Main app screen will be added later
                    }
                )
            }
        }
    }
}