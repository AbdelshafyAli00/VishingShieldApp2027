
package com.vishingshield.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vishingshield.ai.navigation.AppNavigation
import com.vishingshield.ai.ui.theme.VishingShieldTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            VishingShieldTheme {
                AppNavigation()
            }
        }
    }
}

