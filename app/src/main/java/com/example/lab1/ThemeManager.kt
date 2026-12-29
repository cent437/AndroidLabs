package com.example.lab1

import android.content.Context

class ThemeManager(context: Context) {
    private val prefs = context.getSharedPreferences("app_theme", Context.MODE_PRIVATE)

    fun saveTheme(isDark: Boolean) {
        prefs.edit().putBoolean("is_dark_theme", isDark).apply()
    }

    fun getTheme(): Boolean {
        return prefs.getBoolean("is_dark_theme", false)
    }
}