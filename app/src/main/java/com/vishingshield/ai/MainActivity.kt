
package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.vishingshield.ai.ui.screens.welcome.WelcomeScreen
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.VishingShieldTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VishingShieldTheme {
                Surface(
                    color = NavyBackground
                ) {
                    WelcomeScreen(
                        onWelcomeClick = {
                            // Next screen navigation will be added later
                        }
                    )
                }
            }
        }
    }
}
