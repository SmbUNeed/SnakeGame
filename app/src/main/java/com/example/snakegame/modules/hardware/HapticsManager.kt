package com.example.snakegame.modules.hardware

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticsManager(private val context: Context) {
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun vibrateGameOver(enabled: Boolean) {
        if (!enabled) return
        val vib = vibrator?.takeIf { it.hasVibrator() } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0L, 80L, 60L, 140L)
            val amplitudes = intArrayOf(0, 180, 0, 255)
            vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(longArrayOf(0L, 80L, 60L, 140L), -1)
        }
    }

    private fun vibrate(enabled: Boolean, durationMs: Long, amplitude: Int) {
        if (!enabled) return
        val vib = vibrator?.takeIf { it.hasVibrator() } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(
                durationMs,
                amplitude.coerceIn(1, 255)
            )
            vib.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(durationMs)
        }
    }
}