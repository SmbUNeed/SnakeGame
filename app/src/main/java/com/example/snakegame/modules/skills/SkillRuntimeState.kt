package com.example.snakegame.modules.skills

data class SkillRuntimeState(
    val remainingCooldownMs: Long = 0L,
    val remainingActiveMs: Long = 0L
) {
    val isActive: Boolean get() = remainingActiveMs > 0L
    val isReady: Boolean get() = remainingCooldownMs <= 0L && !isActive
}