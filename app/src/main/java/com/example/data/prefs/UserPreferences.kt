package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ReadingFont
import com.example.ui.theme.ReadingSpacing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "palavra_prefs")

data class ReaderSettings(
  val activeVersionId: String = "ACF",
  val compareVersionIds: List<String> = listOf("ACF", "NVI", "AA"),
  val themeMode: AppThemeMode = AppThemeMode.NIGHT,
  val readingFont: ReadingFont = ReadingFont.LORA,
  val fontSizeSp: Float = 19f,
  val readingSpacing: ReadingSpacing = ReadingSpacing.NORMAL,
  val paragraphMode: Boolean = false,
  val keepScreenOn: Boolean = true,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val lastBookId: Int = 19,
  val lastChapter: Int = 23,
)

class UserPreferences(private val context: Context) {

  private object Keys {
    val ACTIVE_VERSION = stringPreferencesKey("active_version")
    val COMPARE_VERSIONS = stringPreferencesKey("compare_versions")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val READING_FONT = stringPreferencesKey("reading_font")
    val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
    val READING_SPACING = stringPreferencesKey("reading_spacing")
    val PARAGRAPH_MODE = booleanPreferencesKey("paragraph_mode")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val LAST_BOOK_ID = intPreferencesKey("last_book_id")
    val LAST_CHAPTER = intPreferencesKey("last_chapter")
    val DARK_DEFAULT_MIGRATED = booleanPreferencesKey("dark_default_migrated_v2")
  }

  val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
    val compareRaw = prefs[Keys.COMPARE_VERSIONS] ?: "ACF,NVI,AA"
    val compareList = compareRaw.split(",").filter { it.isNotBlank() }.ifEmpty { listOf("ACF", "NVI") }
    val migrated = prefs[Keys.DARK_DEFAULT_MIGRATED] ?: false
    val themeId = if (!migrated) AppThemeMode.NIGHT.id else (prefs[Keys.THEME_MODE] ?: AppThemeMode.NIGHT.id)

    ReaderSettings(
      activeVersionId = prefs[Keys.ACTIVE_VERSION] ?: "ACF",
      compareVersionIds = compareList,
      themeMode = AppThemeMode.fromId(themeId),
      readingFont = ReadingFont.fromId(prefs[Keys.READING_FONT]),
      fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 19f).coerceIn(14f, 28f),
      readingSpacing = ReadingSpacing.fromId(prefs[Keys.READING_SPACING]),
      paragraphMode = prefs[Keys.PARAGRAPH_MODE] ?: false,
      keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
      lastBookId = prefs[Keys.LAST_BOOK_ID] ?: 19,
      lastChapter = prefs[Keys.LAST_CHAPTER] ?: 23,
    )
  }

  suspend fun ensureDarkDefaultMigration() {
    context.dataStore.edit { prefs ->
      if (prefs[Keys.DARK_DEFAULT_MIGRATED] != true) {
        prefs[Keys.THEME_MODE] = AppThemeMode.NIGHT.id
        prefs[Keys.DARK_DEFAULT_MIGRATED] = true
      }
    }
  }

  suspend fun setActiveVersion(versionId: String) {
    context.dataStore.edit { it[Keys.ACTIVE_VERSION] = versionId }
  }

  suspend fun setCompareVersions(ids: List<String>) {
    context.dataStore.edit { it[Keys.COMPARE_VERSIONS] = ids.distinct().joinToString(",") }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit {
      it[Keys.THEME_MODE] = mode.id
      it[Keys.DARK_DEFAULT_MIGRATED] = true
    }
  }

  suspend fun setReadingFont(font: ReadingFont) {
    context.dataStore.edit { it[Keys.READING_FONT] = font.id }
  }

  suspend fun setFontSize(sizeSp: Float) {
    context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 28f) }
  }

  suspend fun setReadingSpacing(spacing: ReadingSpacing) {
    context.dataStore.edit { it[Keys.READING_SPACING] = spacing.id }
  }

  suspend fun setParagraphMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.PARAGRAPH_MODE] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setLastRead(bookId: Int, chapter: Int) {
    context.dataStore.edit {
      it[Keys.LAST_BOOK_ID] = bookId
      it[Keys.LAST_CHAPTER] = chapter
    }
  }
}
