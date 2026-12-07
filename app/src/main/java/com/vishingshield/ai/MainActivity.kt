package com.vishingshield.ai

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import com.vishingshield.ai.ui.screens.signup.AccountInfoScreen
import com.vishingshield.ai.ui.screens.signup.PhoneSetup1Screen
import com.vishingshield.ai.ui.screens.signup.PhoneSetup2Screen
import com.vishingshield.ai.ui.screens.signup.PhoneVerificationScreen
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
    PHONE_SETUP_1,
    ACCOUNT_INFO,
    PHONE_VERIFICATION,
    PHONE_SETUP_2
}

private enum class PhoneVerificationPurpose {
    PRIMARY,
    ADDITIONAL
}

private val EGYPT_MOBILE_REGEX = Regex("^\\+201[0125]\\d{8}$")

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

    var primaryPhoneNumber by rememberSaveable {
        mutableStateOf("")
    }

    var additionalPhoneNumber by rememberSaveable {
        mutableStateOf("")
    }

    var verificationPhoneNumber by rememberSaveable {
        mutableStateOf("")
    }

    var verificationPurpose by rememberSaveable {
        mutableStateOf(PhoneVerificationPurpose.PRIMARY)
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

    BackHandler(
        enabled = currentStep != OnboardingStep.WELCOME &&
                currentStep != OnboardingStep.ONBOARDING_1 &&
                currentStep != OnboardingStep.LOGIN
    ) {
        currentStep = when (currentStep) {
            OnboardingStep.ONBOARDING_2 -> OnboardingStep.ONBOARDING_1
            OnboardingStep.ONBOARDING_3 -> OnboardingStep.ONBOARDING_2
            OnboardingStep.VERIFY_CODE -> OnboardingStep.LOGIN
            OnboardingStep.PHONE_SETUP_1 -> OnboardingStep.LOGIN
            OnboardingStep.ACCOUNT_INFO -> OnboardingStep.PHONE_SETUP_1
            OnboardingStep.PHONE_VERIFICATION -> when (verificationPurpose) {
                PhoneVerificationPurpose.PRIMARY -> OnboardingStep.ACCOUNT_INFO
                PhoneVerificationPurpose.ADDITIONAL -> OnboardingStep.PHONE_SETUP_2
            }
            OnboardingStep.PHONE_SETUP_2 -> OnboardingStep.ACCOUNT_INFO
            OnboardingStep.WELCOME,
            OnboardingStep.ONBOARDING_1,
            OnboardingStep.LOGIN -> currentStep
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
                        if (currentStep == OnboardingStep.ONBOARDING_1) {
                            currentStep = OnboardingStep.ONBOARDING_2
                        }
                    }
                )
            }

            OnboardingStep.ONBOARDING_2 -> {
                Onboarding2Screen(
                    onNextClick = {
                        if (currentStep == OnboardingStep.ONBOARDING_2) {
                            currentStep = OnboardingStep.ONBOARDING_3
                        }
                    }
                )
            }

            OnboardingStep.ONBOARDING_3 -> {
                Onboarding3Screen(
                    onGetStartedClick = {
                        if (currentStep == OnboardingStep.ONBOARDING_3) {
                            currentStep = OnboardingStep.LOGIN
                        }
                    }
                )
            }

            OnboardingStep.LOGIN -> {
                LoginScreen(
                    onLoginClick = { email, _ ->
                        if (currentStep == OnboardingStep.LOGIN) {
                            userEmail = email
                            currentStep = OnboardingStep.VERIFY_CODE
                        }
                    },
                    onForgotPasswordClick = {},
                    onSignUpClick = {
                        if (currentStep == OnboardingStep.LOGIN) {
                            currentStep = OnboardingStep.PHONE_SETUP_1
                        }
                    }
                )
            }

            OnboardingStep.VERIFY_CODE -> {
                VerifyCodeScreen(
                    email = userEmail,
                    onVerifyClick = { /* Verification logic will be implemented later. */ },
                    onResendCodeClick = {}
                )
            }

            OnboardingStep.PHONE_SETUP_1 -> {
                PhoneSetup1Screen(
                    onContinueClick = { phoneNumber, _ ->
                        if (currentStep == OnboardingStep.PHONE_SETUP_1) {
                            val normalizedPhone = toEgyptPhoneNumber(phoneNumber)
                            if (isValidEgyptPhoneNumber(normalizedPhone)) {
                                primaryPhoneNumber = normalizedPhone
                                currentStep = OnboardingStep.ACCOUNT_INFO
                            }
                        }
                    },
                    onLoginClick = {
                        if (currentStep == OnboardingStep.PHONE_SETUP_1) {
                            currentStep = OnboardingStep.LOGIN
                        }
                    }
                )
            }

            OnboardingStep.ACCOUNT_INFO -> {
                AccountInfoScreen(
                    onSignUpClick = { _, _, email, _, _ ->
                        if (currentStep == OnboardingStep.ACCOUNT_INFO &&
                            isValidEgyptPhoneNumber(primaryPhoneNumber)
                        ) {
                            if (email.isNotBlank()) {
                                userEmail = email.trim()
                            }
                            verificationPurpose = PhoneVerificationPurpose.PRIMARY
                            verificationPhoneNumber = toEgyptPhoneNumber(primaryPhoneNumber)
                            currentStep = OnboardingStep.PHONE_VERIFICATION
                        }
                    }
                )
            }

            OnboardingStep.PHONE_VERIFICATION -> {
                key(verificationPurpose, verificationPhoneNumber) {
                    PhoneVerificationScreen(
                        phoneNumber = verificationPhoneNumber,
                        onVerifyClick = { _ ->
                            if (currentStep == OnboardingStep.PHONE_VERIFICATION) {
                                when (verificationPurpose) {
                                    PhoneVerificationPurpose.PRIMARY -> {
                                        currentStep = OnboardingStep.PHONE_SETUP_2
                                    }

                                    PhoneVerificationPurpose.ADDITIONAL -> {
                                        // No registration completion destination exists in the current project.
                                    }
                                }
                            }
                        },
                        onResendCodeClick = {}
                    )
                }
            }

            OnboardingStep.PHONE_SETUP_2 -> {
                PhoneSetup2Screen(
                    onAddNumberClick = { phoneNumber, _ ->
                        if (currentStep == OnboardingStep.PHONE_SETUP_2) {
                            val normalizedPhone = toEgyptPhoneNumber(phoneNumber)
                            if (isValidEgyptPhoneNumber(normalizedPhone)) {
                                additionalPhoneNumber = normalizedPhone
                                verificationPurpose = PhoneVerificationPurpose.ADDITIONAL
                                verificationPhoneNumber = normalizedPhone
                                currentStep = OnboardingStep.PHONE_VERIFICATION
                            }
                        }
                    },
                    onSkipClick = {
                        // The optional second number can be skipped.
                    }
                )
            }
        }
    }
}

private fun normalizeEgyptNationalDigits(phoneNumber: String): String {
    var digits = phoneNumber.filter { it.isDigit() }
    if (digits.startsWith("0020")) {
        digits = digits.drop(4)
    } else if (digits.startsWith("20") && digits.length > 10) {
        digits = digits.drop(2)
    }
    if (digits.startsWith("0")) {
        digits = digits.drop(1)
    }
    return digits
}

private fun toEgyptPhoneNumber(phoneNumber: String): String {
    val nationalDigits = normalizeEgyptNationalDigits(phoneNumber)
    return if (nationalDigits.isEmpty()) "" else "+20$nationalDigits"
}

private fun isValidEgyptPhoneNumber(phoneNumber: String): Boolean {
    return EGYPT_MOBILE_REGEX.matches(toEgyptPhoneNumber(phoneNumber))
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