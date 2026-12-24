package com.example.snakegame.modules.features.achievements

data class AchievementProgress(
    val current: Int = 0,
    val unlockedAtMs: Long? = null
) {
    val isUnlocked: Boolean get() = unlockedAtMs != null
}