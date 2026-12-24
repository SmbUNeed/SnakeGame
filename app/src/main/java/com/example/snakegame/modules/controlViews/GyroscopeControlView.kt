package com.example.snakegame.modules.controlViews

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.enums.Direction
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.interfaces.GameControlView
import kotlin.math.abs

class GyroscopeControlView(
    override val inputHandler: DirectionInputHandler,
    private val tiltThresholdRad: Float = 0.1f,
    private val resetThresholdRad: Float = 0.10f,
    private val decayPerSecond: Float = 1.6f
): GameControlView {
    override val mode: ControlMode = ControlMode.GYROSCOPE

    @Composable
    override fun Render(modifier: Modifier) {
        val context = LocalContext.current
        var sensorAvailable by remember { mutableStateOf(true) }
        var activeDirection by remember { mutableStateOf<Direction?>(null) }

        DisposableEffect(context, inputHandler) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

            if (sensorManager == null || gyroscope == null) {
                sensorAvailable = false
                return@DisposableEffect onDispose { }
            }

            sensorAvailable = true

            var lastTimestampNs: Long? = null
            var pitchAngle = 0f
            var yawAngle = 0f
            var lastEmittedDir: Direction? = null

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type != Sensor.TYPE_GYROSCOPE) return

                    val ts = event.timestamp
                    val prevTs = lastTimestampNs
                    lastTimestampNs = ts
                    if (prevTs == null || ts <= prevTs) return

                    val dt = (ts - prevTs) / 1_000_000_000f
                    if (dt <= 0f || dt > 0.2f) return

                    pitchAngle += event.values[0] * dt
                    yawAngle += event.values[2] * dt

                    val decay = (1f - decayPerSecond * dt).coerceAtLeast(0f)
                    pitchAngle *= decay
                    yawAngle *= decay

                    val maxAbsX = abs(yawAngle)
                    val maxAbsY = abs(pitchAngle)

                    if (maxAbsX < resetThresholdRad && maxAbsY < resetThresholdRad) {
                        lastEmittedDir = null
                        activeDirection = null
                        return
                    }

                    val candidateDir = if (maxAbsX >= maxAbsY) {
                        if (maxAbsX >= tiltThresholdRad) {
                            // Наклон вправо даёт отрицательное вращение вокруг Y в стандартной системе Android
                            if (yawAngle < 0f) Direction.RIGHT else Direction.LEFT
                        } else {
                            null
                        }
                    } else {
                        if (maxAbsY >= tiltThresholdRad) {
                            if (pitchAngle > 0f) Direction.DOWN else Direction.UP
                        } else {
                            null
                        }
                    }

                    if (candidateDir != null && candidateDir != lastEmittedDir) {
                        lastEmittedDir = candidateDir
                        activeDirection = candidateDir
                        inputHandler.onDirection(candidateDir)
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            sensorManager.registerListener(
                listener,
                gyroscope,
                SensorManager.SENSOR_DELAY_GAME
            )

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }

        Column(
            modifier = modifier
                .background(Color(0xFF161B22), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF30363D), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!sensorAvailable) {
                Text(
                    text = "Гироскоп недоступен на устройстве",
                    color = Color(0xFFEF5350),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(
                    text = "Управление гироскопом",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Наклони устройство для поворота",
                    color = Color(0xFF9EA7B3),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}