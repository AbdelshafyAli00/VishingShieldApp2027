
package com.vishingshield.ai.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay

import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.screens.welcome.Onboarding1Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding2Screen
import com.vishingshield.ai.ui.screens.welcome.Onboarding3Screen

import com.vishingshield.ai.ui.screens.login.LoginScreen
import com.vishingshield.ai.ui.screens.login.ForgetPasswordScreen
import com.vishingshield.ai.ui.screens.login.VerifyCodeScreen
import com.vishingshield.ai.ui.screens.login.ResetPasswordScreen
import com.vishingshield.ai.ui.screens.login.PasswordResetSuccessScreen

import com.vishingshield.ai.ui.screens.signup.PhoneSetup1Screen
import com.vishingshield.ai.ui.screens.signup.PhoneSetup2Screen
import com.vishingshield.ai.ui.screens.signup.PhoneVerificationScreen
import com.vishingshield.ai.ui.screens.signup.AccountInfoScreen

private object Routes {
    const val WELCOME = "welcome"
    const val ONBOARDING1 = "onboarding1"
    const val ONBOARDING2 = "onboarding2"
    const val ONBOARDING3 = "onboarding3"

    const val LOGIN = "login"

    const val FORGET_PASSWORD = "forget_password"
    const val EMAIL_VERIFY = "email_verify/{email}/{flow}"

    const val RESET_PASSWORD = "reset_password"
    const val PASSWORD_SUCCESS = "password_success"

    const val PHONE_SETUP1 = "phone_setup1"
    const val PHONE_VERIFY = "phone_verify/{phone}/{flow}"

    const val ACCOUNT_INFO = "account_info"
    const val PHONE_SETUP2 = "phone_setup2"

    const val HOME = "home"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {

        // Welcome - 3 seconds
        composable(Routes.WELCOME) {
            LaunchedEffect(Unit) {
                delay(3000)

                navController.navigate(Routes.ONBOARDING1) {
                    popUpTo(Routes.WELCOME) {
                        inclusive = true
                    }
                }
            }

            WelcomeScreen()
        }

        // Onboarding 1
        composable(Routes.ONBOARDING1) {
            Onboarding1Screen(
                onNextClick = {
                    navController.navigate(Routes.ONBOARDING2)
                }
            )
        }

        // Onboarding 2
        composable(Routes.ONBOARDING2) {
            Onboarding2Screen(
                onNextClick = {
                    navController.navigate(Routes.ONBOARDING3)
                }
            )
        }

        // Onboarding 3
        composable(Routes.ONBOARDING3) {
            Onboarding3Screen(
                onGetStartedClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING1) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Login
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClick = { email, password ->
                    navController.navigate(
                        "email_verify/${Uri.encode(email)}/login"
                    )
                },
                onForgotPasswordClick = {
                    navController.navigate(Routes.FORGET_PASSWORD)
                },
                onSignUpClick = {
                    navController.navigate(Routes.PHONE_SETUP1)
                }
            )
        }

        // Forget Password
        composable(Routes.FORGET_PASSWORD) {
            ForgetPasswordScreen(
                onSendResetCodeClick = { email ->
                    navController.navigate(
                        "email_verify/${Uri.encode(email)}/forgot"
                    )
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // Email Verification - shared screen
        composable(
            route = Routes.EMAIL_VERIFY,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                },
                navArgument("flow") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val email = entry.arguments?.getString("email").orEmpty()
            val flow = entry.arguments?.getString("flow").orEmpty()

            VerifyCodeScreen(
                email = email,
                onVerifyClick = { code ->

                    if (flow == "forgot") {
                        navController.navigate(Routes.RESET_PASSWORD)
                    } else {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        // Reset Password
        composable(Routes.RESET_PASSWORD) {
            ResetPasswordScreen(
                onResetPasswordClick = { newPassword, confirmNewPassword ->
                    navController.navigate(Routes.PASSWORD_SUCCESS) {
                        popUpTo(Routes.LOGIN)
                    }
                }
            )
        }

        // Password Reset Success
        composable(Routes.PASSWORD_SUCCESS) {
            PasswordResetSuccessScreen(
                onBackToLoginClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Phone Setup 1
        composable(Routes.PHONE_SETUP1) {
            PhoneSetup1Screen(
                onContinueClick = { phoneNumber, selectedType ->
                    navController.navigate(
                        "phone_verify/${Uri.encode("+20$phoneNumber")}/signup"
                    )
                },
                onLoginClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Phone Verification - shared screen
        composable(
            route = Routes.PHONE_VERIFY,
            arguments = listOf(
                navArgument("phone") {
                    type = NavType.StringType
                },
                navArgument("flow") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val phone = entry.arguments?.getString("phone").orEmpty()
            val flow = entry.arguments?.getString("flow").orEmpty()

            PhoneVerificationScreen(
                phoneNumber = phone,
                onVerifyClick = { code ->

                    if (flow == "signup") {
                        // Phone verified: continue to account information.
                        navController.navigate(Routes.ACCOUNT_INFO) {
                            popUpTo(Routes.PHONE_SETUP1) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        // Account Info
        composable(Routes.ACCOUNT_INFO) {
            AccountInfoScreen(
                onSignUpClick = { name, email, password, confirmPassword ->
                    // Account created: continue to the second phone setup.
                    navController.navigate(Routes.PHONE_SETUP2) {
                        popUpTo(Routes.ACCOUNT_INFO) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Phone Setup 2
        composable(Routes.PHONE_SETUP2) {
            PhoneSetup2Screen(
                onAddNumberClick = { phoneNumber, selectedType ->
                    navController.navigate(
                        "phone_verify/${Uri.encode("+20$phoneNumber")}/second"
                    )
                },
                onSkipClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Main application pages after login
        composable(Routes.HOME) {
            MainShell(
                onLogOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}
