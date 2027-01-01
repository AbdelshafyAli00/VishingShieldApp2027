
package com.vishingshield.ai

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

object AppLocale {

    private const val PREFS_NAME = "app_settings"
    private const val LANGUAGE_KEY = "app_language"

    const val ENGLISH = "English"
    const val ARABIC = "Arabic"
    const val DEVICE = "Device Language"

    fun getSelectedLanguage(context: Context): String {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return preferences.getString(
            LANGUAGE_KEY,
            ENGLISH
        ) ?: ENGLISH
    }

    fun saveLanguage(context: Context, language: String) {
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(LANGUAGE_KEY, language)
            .apply()
    }

    fun getEffectiveLocale(context: Context): Locale {
        return when (getSelectedLanguage(context)) {
            ARABIC -> Locale.forLanguageTag("ar")
            ENGLISH -> Locale.forLanguageTag("en")
            else -> context.resources.configuration.locales[0]
        }
    }

    fun wrapContext(context: Context): Context {
        val selectedLanguage = getSelectedLanguage(context)

        if (selectedLanguage == DEVICE) {
            // Reset dates and numbers to the phone language.
            Locale.setDefault(Resources.getSystem().configuration.locales[0])
            return context
        }

        val locale = getEffectiveLocale(context)
        Locale.setDefault(locale)

        val configuration = Configuration(
            context.resources.configuration
        )

        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}
