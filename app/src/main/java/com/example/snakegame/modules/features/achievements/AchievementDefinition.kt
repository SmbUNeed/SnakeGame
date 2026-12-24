package com.example.snakegame.modules.features.achievements

import com.example.snakegame.modules.enums.Currency

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val metric: AchievementMetric,
    val target: Int,
    val rewardAmount: Int = 0,
    val rewardCurrency: Currency = Currency.Medal,
    val isSecret: Boolean = false
)
