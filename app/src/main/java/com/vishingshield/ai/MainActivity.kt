package com.vishingshield.ai

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vishingshield.ai.ui.screens.login.LoginScreen
import com.vishingshield.ai.ui.screens.login.VerifyCodeScreen
import com.vishingshield.ai.ui.screens.signup.PhoneSetup1Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding1Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding2Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding3Screen
import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    WELCOME,
    ONBOARDING_1,
    ONBOARDING_2,
    ONBOARDING_3,
    LOGIN,
    VERIFY_CODE,
    SIGN_UP
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        applyImmersiveSystemBars(window, window.decorView)

        setContent {
            VishingShieldTheme {
                VishingShieldApp()
            }
        }
    }
}

@Composable
private fun VishingShieldApp() {
    var currentStep by rememberSaveable {
        mutableStateOf(OnboardingStep.WELCOME)
    }

    var userEmail by rememberSaveable {
        mutableStateOf("")
    }

    val view = LocalView.current

    // Keep immersive full-screen system bars active across transitions
    // (Onboarding1Screen's DisposableEffect.onDispose re-shows bars when leaving ONBOARDING_1).
    if (!view.isInEditMode) {
        LaunchedEffect(currentStep, view) {
            val window = view.context.findActivity()?.window ?: return@LaunchedEffect
            applyImmersiveSystemBars(window, view)
        }
    }

    // Show Welcome screen for 3 seconds; cancels automatically if disposed or step changes.
    LaunchedEffect(currentStep) {
        if (currentStep == OnboardingStep.WELCOME) {
            delay(3.seconds)
            if (currentStep == OnboardingStep.WELCOME) {
                currentStep = OnboardingStep.ONBOARDING_1
            }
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
                        currentStep = OnboardingStep.LOGIN
                    }
                )
            }

            OnboardingStep.LOGIN -> {
                LoginScreen(
                    onLoginClick = { email, _ ->
                        userEmail = email
                        currentStep = OnboardingStep.VERIFY_CODE
                    },
                    onForgotPasswordClick = {},
                    onSignUpClick = {
                        currentStep = OnboardingStep.SIGN_UP
                    }
                )
            }

            OnboardingStep.VERIFY_CODE -> {
                VerifyCodeScreen(
                    email = userEmail,
                    onVerifyClick = { code ->
                        // Verification logic will be implemented later
                    },
                    onResendCodeClick = {}
                )
            }

            OnboardingStep.SIGN_UP -> {
                PhoneSetup1Screen(
                    onContinueClick = { phoneNumber, selectedType ->
                        // Sign up logic will be implemented later
                    },
                    onLoginClick = {
                        currentStep = OnboardingStep.LOGIN
                    }
                )
            }
        }
    }
}

private fun applyImmersiveSystemBars(window: Window, view: View) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    WindowInsetsControllerCompat(window, view).apply {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}