package com.example.snakegame.modules.features.settings

import com.example.snakegame.modules.enums.ControlMode

data class SettingsConfig(
    val controlMode: ControlMode = ControlMode.JOYSTICK,
    val musicVolume: Float = 0.5f,
    val soundsVolume: Float = 0.5f,
    val vibrationEnabled: Boolean = true,
    val showGridLines: Boolean = true,
    val swipeThresholdPx: Float = 48f,
    val joystickDeadZoneRatio: Float = 0.25f,
    val selectedSkinId: String = "default",
    val selectedThemeId: String = "default"
) {
    fun normalized() : SettingsConfig = copy(
        musicVolume = musicVolume.coerceIn(0f, 1f),
        soundsVolume = soundsVolume.coerceIn(0f, 1f),
        swipeThresholdPx = swipeThresholdPx.coerceAtLeast(16f),
        joystickDeadZoneRatio = joystickDeadZoneRatio.coerceIn(0.05f, 0.7f)
    )
}
