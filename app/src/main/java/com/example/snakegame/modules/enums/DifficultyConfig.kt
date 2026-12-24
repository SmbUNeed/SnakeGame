package com.example.snakegame.modules.enums

enum class DifficultyConfig(
    val tickDuration: Int,
    val endAcceleration: Double,
    val foodRate: Double,
    val coinReward: Int,
    val wallsRatio: Int) {
    Easy(250, 1.5, 1.0, 1, 0),
    Medium(200, 2.0, 1.25, 2, 5),
    Hard(150, 2.5, 1.5, 3, 5),
    Insane(150, 3.0, 2.0, 5, 8);

    fun displayTitle(): String = when (this) {
        DifficultyConfig.Easy -> "Лёгкая"
        DifficultyConfig.Medium -> "Средняя"
        DifficultyConfig.Hard -> "Сложная"
        DifficultyConfig.Insane -> "Безумная"
    }
}