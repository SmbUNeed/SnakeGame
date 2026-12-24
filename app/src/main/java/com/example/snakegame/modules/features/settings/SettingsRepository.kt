package com.example.snakegame.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.features.settings.SettingsConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "snake_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CONTROL_MODE = stringPreferencesKey("control_mode")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SOUNDS_VOLUME = floatPreferencesKey("sounds_volume")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SHOW_GRID_LINES = booleanPreferencesKey("show_grid_lines")
        val SWIPE_THRESHOLD_PX = floatPreferencesKey("swipe_threshold_px")
        val JOYSTICK_DEAD_ZONE_RATIO = floatPreferencesKey("joystick_dead_zone_ratio")
        val SELECTED_SKIN_ID = stringPreferencesKey("selected_skin_id")
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
    }

    val settingsFlow: Flow<SettingsConfig> = context.settingsDataStore.data.map { prefs ->
        val default = SettingsConfig()
        val modeName = prefs[Keys.CONTROL_MODE]
        val parsedMode = modeName?.let { name ->
            ControlMode.entries.firstOrNull { it.name == name }
        } ?: default.controlMode

        SettingsConfig(
            controlMode = parsedMode,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: default.musicVolume,
            soundsVolume = prefs[Keys.SOUNDS_VOLUME] ?: default.soundsVolume,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: default.vibrationEnabled,
            showGridLines = prefs[Keys.SHOW_GRID_LINES] ?: default.showGridLines,
            swipeThresholdPx = prefs[Keys.SWIPE_THRESHOLD_PX] ?: default.swipeThresholdPx,
            joystickDeadZoneRatio = prefs[Keys.JOYSTICK_DEAD_ZONE_RATIO] ?: default.joystickDeadZoneRatio,
            selectedSkinId = prefs[Keys.SELECTED_SKIN_ID] ?: default.selectedSkinId,
            selectedThemeId = prefs[Keys.SELECTED_THEME_ID] ?: default.selectedThemeId
        ).normalized()
    }

    suspend fun saveSettings(config: SettingsConfig) {
        val safe = config.normalized()
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CONTROL_MODE] = safe.controlMode.name
            prefs[Keys.MUSIC_VOLUME] = safe.musicVolume
            prefs[Keys.SOUNDS_VOLUME] = safe.soundsVolume
            prefs[Keys.VIBRATION_ENABLED] = safe.vibrationEnabled
            prefs[Keys.SHOW_GRID_LINES] = safe.showGridLines
            prefs[Keys.SWIPE_THRESHOLD_PX] = safe.swipeThresholdPx
            prefs[Keys.JOYSTICK_DEAD_ZONE_RATIO] = safe.joystickDeadZoneRatio
            prefs[Keys.SELECTED_SKIN_ID] = safe.selectedSkinId
            prefs[Keys.SELECTED_THEME_ID] = safe.selectedThemeId
        }
    }

    suspend fun updateSelectedSkin(skinId: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_SKIN_ID] = skinId.ifBlank { "default" }
        }
    }

    suspend fun updateSelectedTheme(themeId: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME_ID] = themeId.ifBlank { "default" }
        }
    }
}