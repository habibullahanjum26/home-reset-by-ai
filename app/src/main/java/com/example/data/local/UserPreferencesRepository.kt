package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ReadingTextSize
import com.example.model.RoomType
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.homeResetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "home_reset_preferences"
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val readingTextSize: ReadingTextSize = ReadingTextSize.STANDARD,
    val lastChapterId: Int = 1,
    val reducedMotion: Boolean = false,
    val preferredRoom: RoomType = RoomType.LIVING_ROOM,
    val hasStartedReading: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READING_TEXT_SIZE = stringPreferencesKey("reading_text_size")
        val LAST_CHAPTER_ID = intPreferencesKey("last_chapter_id")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val PREFERRED_ROOM = stringPreferencesKey("preferred_room")
        val HAS_STARTED_READING = booleanPreferencesKey("has_started_reading")
    }

    val preferences: Flow<UserPreferences> = context.homeResetDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
            readingTextSize = ReadingTextSize.fromName(prefs[Keys.READING_TEXT_SIZE]),
            lastChapterId = (prefs[Keys.LAST_CHAPTER_ID] ?: 1).coerceIn(1, 8),
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            preferredRoom = RoomType.fromName(prefs[Keys.PREFERRED_ROOM]),
            hasStartedReading = prefs[Keys.HAS_STARTED_READING] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.homeResetDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setReadingTextSize(size: ReadingTextSize) {
        context.homeResetDataStore.edit { it[Keys.READING_TEXT_SIZE] = size.name }
    }

    suspend fun setLastChapterId(chapterId: Int) {
        context.homeResetDataStore.edit {
            it[Keys.LAST_CHAPTER_ID] = chapterId.coerceIn(1, 8)
            it[Keys.HAS_STARTED_READING] = true
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.homeResetDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setPreferredRoom(room: RoomType) {
        context.homeResetDataStore.edit { it[Keys.PREFERRED_ROOM] = room.name }
    }

    suspend fun clearReadingPosition() {
        context.homeResetDataStore.edit {
            it[Keys.LAST_CHAPTER_ID] = 1
            it[Keys.HAS_STARTED_READING] = false
        }
    }
}
