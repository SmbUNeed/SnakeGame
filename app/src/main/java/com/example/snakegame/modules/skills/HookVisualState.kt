package com.example.snakegame.modules.skills

import com.example.snakegame.modules.game.Cell

data class HookVisualState(
    val from: Cell,
    val target: Cell,
    val elapsedMs: Long = 0L,
    val flyDurationMs: Long = 700L,
    val pullDurationMs: Long = 300L,
    val consumed: Boolean = false
) {
    val totalDurationMs: Long get() = flyDurationMs + pullDurationMs
    val isFinished: Boolean get() = elapsedMs >= totalDurationMs
    val phase: HookPhase get() = if (elapsedMs < flyDurationMs) HookPhase.FLYING_OUT else HookPhase.PULLING_IN

    val flyProgress: Float
        get() = (elapsedMs.toFloat() / flyDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

    val pullProgress: Float
        get() = ((elapsedMs - flyDurationMs).toFloat() / pullDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
}