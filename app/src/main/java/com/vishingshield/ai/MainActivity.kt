
package com.vishingshield.ai

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.vishingshield.ai.navigation.AppNavigation
import com.vishingshield.ai.ui.theme.VishingShieldTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            AppLocale.wrapContext(newBase)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val preferences = getSharedPreferences(
                "app_settings",
                MODE_PRIVATE
            )

            val selectedTheme = preferences.getString(
                "app_theme",
                "Dark Mode"
            ) ?: "Dark Mode"

            val darkTheme = when (selectedTheme) {
                "Dark Mode" -> true
                "Light Mode" -> false
                "System Mode" -> isSystemInDarkTheme()
                else -> true
            }

            val locale = AppLocale.getEffectiveLocale(this)

            val layoutDirection = if (locale.language == "ar") {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection
            ) {
                VishingShieldTheme(darkTheme = darkTheme) {
                    AppNavigation()
                }
            }
        }
    }
}
