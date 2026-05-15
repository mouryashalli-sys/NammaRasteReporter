package com.nammaraste.reporter

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

/**
 * Application class for Namma-Raste Reporter.
 * Handles app-wide initialization including theme preferences.
 */
class NammaRasteApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Apply saved theme preference (dark/light mode)
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("dark_mode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
