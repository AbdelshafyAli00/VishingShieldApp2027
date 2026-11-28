
package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.screens.welcome.Onboarding1Screen
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxSize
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

                var showWelcome by remember {
                    mutableStateOf(true)
                }

                LaunchedEffect(Unit) {
                    delay(3000)
                    showWelcome = false
                }

                Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = NavyBackground
                ) {
                    if (showWelcome) {
                        WelcomeScreen()
                    } else {
                        Onboarding1Screen(
                            onNextClick = {
                                // Next screen navigation will be added later
                            }
                        )
                    }
                }
            }
        }
    }
}
