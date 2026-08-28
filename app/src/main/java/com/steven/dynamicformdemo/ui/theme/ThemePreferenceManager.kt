package com.steven.dynamicformdemo.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppThemeMode {
    Light,
    Dark
}

object ThemePreferenceManager {
    private const val PreferencesName = "signy_ui_preferences"
    private const val ThemeModeKey = "theme_mode"

    private var isInitialized = false
    private var applicationContext: Context? = null

    var currentMode by mutableStateOf(AppThemeMode.Light)
        private set

    fun initialize(context: Context) {
        if (isInitialized) return

        applicationContext = context.applicationContext
        val preferences = context.applicationContext.getSharedPreferences(
            PreferencesName,
            Context.MODE_PRIVATE
        )

        currentMode = when (preferences.getString(ThemeModeKey, AppThemeMode.Light.name)) {
            AppThemeMode.Dark.name -> AppThemeMode.Dark
            else -> AppThemeMode.Light
        }

        isInitialized = true
    }

    fun setMode(mode: AppThemeMode) {
        currentMode = mode

        applicationContext
            ?.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(ThemeModeKey, mode.name)
            ?.apply()
    }

    fun toggle() {
        setMode(
            if (currentMode == AppThemeMode.Light) {
                AppThemeMode.Dark
            } else {
                AppThemeMode.Light
            }
        )
    }
}
