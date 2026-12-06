package ru.university.calendar

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

// Режимы сортировки списка задач
enum class SortMode { BY_DATE, BY_TITLE, UNDONE_FIRST }

object SettingsManager {

    private const val PREFS_NAME = "settings"
    private const val KEY_DARK_THEME = "dark_theme"
    private const val KEY_SORT_MODE = "sort_mode"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Применяет сохранённую тему. Пока пользователь ничего не выбирал, следуем теме системы
    fun applyTheme(context: Context) {
        val prefs = prefs(context)
        val mode = when {
            !prefs.contains(KEY_DARK_THEME) -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            prefs.getBoolean(KEY_DARK_THEME, false) -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun setDarkTheme(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARK_THEME, enabled).apply()
        applyTheme(context)
    }

    fun getSortMode(context: Context): SortMode {
        val saved = prefs(context).getString(KEY_SORT_MODE, SortMode.BY_DATE.name)
        return try {
            SortMode.valueOf(saved ?: SortMode.BY_DATE.name)
        } catch (e: IllegalArgumentException) {
            SortMode.BY_DATE
        }
    }

    fun setSortMode(context: Context, mode: SortMode) {
        prefs(context).edit().putString(KEY_SORT_MODE, mode.name).apply()
    }
}