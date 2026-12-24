package com.example.snakegame.modules.features.balance

data class PlayerBalance(
    val apples: Double = 0.0,
    val medals: Int = 0,
    val coins: Int = 0,
) {
    fun normalized(): PlayerBalance = copy(
        apples = apples.coerceAtLeast(0.0),
        medals = medals.coerceAtLeast(0),
        coins = coins.coerceAtLeast(0),
    )
}