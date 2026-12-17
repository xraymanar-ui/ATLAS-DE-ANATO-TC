package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SheetThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "el_profe_tc_prefs")

class UserPrefsRepository(private val context: Context) {

    private object Keys {
        val AUTHOR_LINE = stringPreferencesKey("author_line")
        val PREFERRED_THEME = stringPreferencesKey("preferred_sheet_theme")
        val BOOKMARKED_PINS = stringSetPreferencesKey("bookmarked_pins")
        val BEST_QUIZ_STREAK = intPreferencesKey("best_quiz_streak")
    }

    val authorLine: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTHOR_LINE] ?: "Cátedra de Diagnóstico por Imágenes"
    }

    val preferredSheetTheme: Flow<SheetThemeStyle> = context.dataStore.data.map { prefs ->
        val saved = prefs[Keys.PREFERRED_THEME]
        SheetThemeStyle.entries.firstOrNull { it.name == saved } ?: SheetThemeStyle.DARK_SLIDE
    }

    val bookmarkedPins: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKED_PINS] ?: emptySet()
    }

    val bestQuizStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.BEST_QUIZ_STREAK] ?: 0
    }

    suspend fun setAuthorLine(value: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTHOR_LINE] = value
        }
    }

    suspend fun setPreferredSheetTheme(style: SheetThemeStyle) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PREFERRED_THEME] = style.name
        }
    }

    suspend fun toggleBookmarkPin(pinId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_PINS] ?: emptySet()
            prefs[Keys.BOOKMARKED_PINS] = if (pinId in current) current - pinId else current + pinId
        }
    }

    suspend fun updateBestStreak(streak: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BEST_QUIZ_STREAK] ?: 0
            if (streak > current) {
                prefs[Keys.BEST_QUIZ_STREAK] = streak
            }
        }
    }
}
