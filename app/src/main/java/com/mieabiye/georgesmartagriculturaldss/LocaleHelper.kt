package com.mieabiye.georgesmartagriculturaldss

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    private const val PREFS_NAME = "sadss_preferences"
    private const val LANGUAGE_KEY = "selected_language"

    const val DEFAULT_LANGUAGE = "en"

    val supportedLanguages = listOf(
        "en",
        "ru",
        "de",
        "fr",
        "es",
        "pt",
        "zh-CN"
    )

    fun getSavedLanguage(context: Context): String {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return preferences.getString(
            LANGUAGE_KEY,
            DEFAULT_LANGUAGE
        ) ?: DEFAULT_LANGUAGE
    }

    fun saveLanguage(
        context: Context,
        languageTag: String
    ) {
        require(languageTag in supportedLanguages) {
            "Unsupported application language"
        }

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
            .edit()
            .putString(LANGUAGE_KEY, languageTag)
            .apply()
    }

    fun applyLocale(
        context: Context,
        languageTag: String
    ): Context {

        val locale = Locale.forLanguageTag(languageTag)

        Locale.setDefault(locale)

        val configuration = Configuration(
            context.resources.configuration
        )

        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}