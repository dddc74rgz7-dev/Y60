package com.patrolos.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferences
import androidx.datastore.preferences.core.createDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val DATASTORE_NAME = "patrolos_theme_prefs"

// ---- Keys ----
val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
val KEY_ACCENT_COLOR = stringPreferencesKey("accent_color")
val KEY_AUTO_NIGHT = booleanPreferencesKey("auto_night")
val KEY_AUTO_NIGHT_START_HOUR = intPreferencesKey("auto_night_start_hour")
val KEY_AUTO_NIGHT_END_HOUR = intPreferencesKey("auto_night_end_hour")
val KEY_CARPLAY_PACKAGE = stringPreferencesKey("carplay_package")
val KEY_CARPLAY_FLOATING_BTN = booleanPreferencesKey("carplay_floating_btn")
val KEY_HIDE_SYSTEM_UI = booleanPreferencesKey("hide_system_ui")
val KEY_STANDBY_ENABLED = booleanPreferencesKey("standby_enabled")

// ---- Theme mode ----
enum class ThemeMode { DARK, LIGHT, AUTO }
val ThemeMode.key: String get() = when (this) {
    ThemeMode.DARK -> "dark"
    ThemeMode.LIGHT -> "light"
    ThemeMode.AUTO -> "auto"
}
fun ThemeMode.fromKey(key: String?): ThemeMode = when (key) {
    "light" -> ThemeMode.LIGHT
    "auto" -> ThemeMode.AUTO
    else -> ThemeMode.DARK
}

// ---- Accent colors ----
enum class AccentColor { AMBER, SAGE, ICE, RED, TITANIUM }
val AccentColor.key: String get() = name.lowercase()
fun AccentColor.fromKey(key: String?): AccentColor = when (key?.uppercase()) {
    "SAGE" -> AccentColor.SAGE
    "ICE" -> AccentColor.ICE
    "RED" -> AccentColor.RED
    "TITANIUM" -> AccentColor.TITANIUM
    else -> AccentColor.AMBER
}

data class AppTheme(
    val mode: ThemeMode = ThemeMode.DARK,
    val accent: AccentColor = AccentColor.AMBER,
    val autoNight: Boolean = false,
    val autoNightStartHour: Int = 20,
    val autoNightEndHour: Int = 7,
    val carPlayPackage: String? = null,
    val carPlayFloatingBtn: Boolean = false,
    val hideSystemUi: Boolean = true,
    val standbyEnabled: Boolean = false
)

class AppThemeDataStore(private val context: Context) {

    private val dataStore by lazy {
        context.createDataStore(name = DATASTORE_NAME)
    }

    suspend fun saveTheme(theme: AppTheme) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = theme.mode.key
            preferences[KEY_ACCENT_COLOR] = theme.accent.key
            preferences[KEY_AUTO_NIGHT] = theme.autoNight
            preferences[KEY_AUTO_NIGHT_START_HOUR] = theme.autoNightStartHour
            preferences[KEY_AUTO_NIGHT_END_HOUR] = theme.autoNightEndHour
            preferences[KEY_CARPLAY_PACKAGE] = theme.carPlayPackage
            preferences[KEY_CARPLAY_FLOATING_BTN] = theme.carPlayFloatingBtn
            preferences[KEY_HIDE_SYSTEM_UI] = theme.hideSystemUi
            preferences[KEY_STANDBY_ENABLED] = theme.standbyEnabled
        }
    }

    suspend fun loadTheme(): AppTheme {
        val prefs = dataStore.data.first()
        return AppTheme(
            mode = ThemeMode.fromKey(prefs[KEY_THEME_MODE]),
            accent = AccentColor.fromKey(prefs[KEY_ACCENT_COLOR]),
            autoNight = prefs[KEY_AUTO_NIGHT] ?: false,
            autoNightStartHour = prefs[KEY_AUTO_NIGHT_START_HOUR] ?: 20,
            autoNightEndHour = prefs[KEY_AUTO_NIGHT_END_HOUR] ?: 7,
            carPlayPackage = prefs[KEY_CARPLAY_PACKAGE],
            carPlayFloatingBtn = prefs[KEY_CARPLAY_FLOATING_BTN] ?: false,
            hideSystemUi = prefs[KEY_HIDE_SYSTEM_UI] ?: true,
            standbyEnabled = prefs[KEY_STANDBY_ENABLED] ?: false
        )
    }

    suspend fun saveCarPlayPackage(packageName: String?) {
        dataStore.edit { preferences ->
            preferences[KEY_CARPLAY_PACKAGE] = packageName
        }
    }

    suspend fun saveAutoNight(autoNight: Boolean, startHour: Int, endHour: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_AUTO_NIGHT] = autoNight
            preferences[KEY_AUTO_NIGHT_START_HOUR] = startHour
            preferences[KEY_AUTO_NIGHT_END_HOUR] = endHour
        }
    }

    suspend fun saveHideSystemUi(hide: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_HIDE_SYSTEM_UI] = hide
        }
    }

    suspend fun saveStandbyEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_STANDBY_ENABLED] = enabled
        }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.key
        }
    }

    suspend fun saveAccentColor(accent: AccentColor) {
        dataStore.edit { preferences ->
            preferences[KEY_ACCENT_COLOR] = accent.key
        }
    }

    val themeFlow: Flow<AppTheme> = dataStore.data.map { prefs ->
        AppTheme(
            mode = ThemeMode.fromKey(prefs[KEY_THEME_MODE]),
            accent = AccentColor.fromKey(prefs[KEY_ACCENT_COLOR]),
            autoNight = prefs[KEY_AUTO_NIGHT] ?: false,
            autoNightStartHour = prefs[KEY_AUTO_NIGHT_START_HOUR] ?: 20,
            autoNightEndHour = prefs[KEY_AUTO_NIGHT_END_HOUR] ?: 7,
            carPlayPackage = prefs[KEY_CARPLAY_PACKAGE],
            carPlayFloatingBtn = prefs[KEY_CARPLAY_FLOATING_BTN] ?: false,
            hideSystemUi = prefs[KEY_HIDE_SYSTEM_UI] ?: true,
            standbyEnabled = prefs[KEY_STANDBY_ENABLED] ?: false
        )
    }
}
