package com.example.snakegame.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.features.settings.SettingsConfig
import kotlin.math.roundToInt

private val BgColor = Color(0xFF0E1117)
private val CardColor = Color(0xFF161B22)
private val BorderColor = Color(0xFF30363D)
private val AccentColor = Color(0xFF2EA043)
private val SubtextColor = Color(0xFF8B949E)

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    config: SettingsConfig,
    onConfigChange: (SettingsConfig) -> Unit,
    onVolumePreview: ((music: Float, sounds: Float) -> Unit)? = null,
    onBack: () -> Unit = {}
) {
    var isDraggingSliders by remember { mutableStateOf(false) }
    var musicVolume by remember { mutableFloatStateOf(config.musicVolume) }
    var soundsVolume by remember { mutableFloatStateOf(config.soundsVolume) }

    LaunchedEffect(config.musicVolume, config.soundsVolume, isDraggingSliders) {
        if (!isDraggingSliders) {
            musicVolume = config.musicVolume
            soundsVolume = config.soundsVolume
        }
    }

    fun pushConfig(updated: SettingsConfig) {
        onConfigChange(updated.normalized())
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgColor,
        topBar = {
            Surface(
                color = CardColor,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Назад",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Настройки",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color(0xFF21262D),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = config.controlMode.label(),
                            color = Color(0xFFC9D1D9),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(16.dp)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard(
                title = "Управление",
                icon = Icons.Rounded.SportsEsports
            ) {
                Text(
                    text = "Выберите способ поворота змейки",
                    color = SubtextColor,
                    style = MaterialTheme.typography.bodySmall
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControlMode.entries.forEach { mode ->
                        val selected = config.controlMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = {
                                pushConfig(config.copy(controlMode = mode))
                            },
                            label = {
                                Text(
                                    text = mode.label(),
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF21262D),
                                labelColor = Color(0xFFC9D1D9),
                                selectedContainerColor = AccentColor.copy(alpha = 0.22f),
                                selectedLabelColor = Color(0xFF7EE787)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BorderColor,
                                selectedBorderColor = AccentColor
                            )
                        )
                    }
                }
            }

            SettingsCard(
                title = "Аудио",
                icon = Icons.AutoMirrored.Rounded.VolumeUp
            ) {
                VolumeSliderRow(
                    title = "Музыка",
                    icon = Icons.Rounded.MusicNote,
                    value = musicVolume,
                    onValueChange = { next ->
                        isDraggingSliders = true
                        musicVolume = next
                        onVolumePreview?.invoke(next, soundsVolume)
                    },
                    onValueChangeFinished = {
                        isDraggingSliders = false
                        pushConfig(config.copy(musicVolume = musicVolume, soundsVolume = soundsVolume))
                    },
                    onToggleMute = {
                        val next = if (musicVolume > 0.01f) 0f else 0.7f
                        musicVolume = next
                        onVolumePreview?.invoke(next, soundsVolume)
                        pushConfig(config.copy(musicVolume = next))
                    }
                )

                HorizontalDivider(color = BorderColor.copy(alpha = 0.6f))

                VolumeSliderRow(
                    title = "Звуки",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    value = soundsVolume,
                    onValueChange = { next ->
                        isDraggingSliders = true
                        soundsVolume = next
                        onVolumePreview?.invoke(musicVolume, next)
                    },
                    onValueChangeFinished = {
                        isDraggingSliders = false
                        pushConfig(config.copy(musicVolume = musicVolume, soundsVolume = soundsVolume))
                    },
                    onToggleMute = {
                        val next = if (soundsVolume > 0.01f) 0f else 0.8f
                        soundsVolume = next
                        onVolumePreview?.invoke(musicVolume, next)
                        pushConfig(config.copy(soundsVolume = next))
                    }
                )
            }

            SettingsCard(
                title = "Поле и отклик",
                icon = Icons.Rounded.GridOn
            ) {
                SettingSwitchRow(
                    title = "Вибрация",
                    subtitle = "Тактильный отклик при поворотах и столкновениях",
                    icon = Icons.Rounded.Vibration,
                    checked = config.vibrationEnabled,
                    onCheckedChange = { enabled ->
                        pushConfig(config.copy(vibrationEnabled = enabled))
                    }
                )

                HorizontalDivider(color = BorderColor.copy(alpha = 0.6f))

                SettingSwitchRow(
                    title = "Показывать сетку",
                    subtitle = "Отображать разметку клеток на игровом поле",
                    icon = Icons.Rounded.GridOn,
                    checked = config.showGridLines,
                    onCheckedChange = { show ->
                        pushConfig(config.copy(showGridLines = show))
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CardColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            content()
        }
    }
}

@Composable
private fun VolumeSliderRow(
    title: String,
    icon: ImageVector,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onToggleMute: () -> Unit
) {
    val isMuted = value <= 0.01f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else icon,
                        contentDescription = if (isMuted) "Включить" else "Выключить",
                        tint = if (isMuted) SubtextColor else Color(0xFFC9D1D9),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Surface(
                color = Color(0xFF21262D),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${(value * 100).roundToInt()}%",
                    color = if (isMuted) SubtextColor else Color(0xFF7EE787),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            colors = SliderDefaults.colors(
                thumbColor = AccentColor,
                activeTrackColor = AccentColor,
                inactiveTrackColor = Color(0xFF21262D)
            )
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) AccentColor else SubtextColor,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    color = SubtextColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentColor,
                uncheckedThumbColor = SubtextColor,
                uncheckedTrackColor = Color(0xFF21262D),
                uncheckedBorderColor = BorderColor
            )
        )
    }
}

private fun ControlMode.label(): String = when (this) {
    ControlMode.SWIPE -> "Свайпы"
    ControlMode.JOYSTICK -> "Джойстик"
    ControlMode.BUTTONS -> "Кнопки"
    ControlMode.GYROSCOPE -> "Гироскоп"
}