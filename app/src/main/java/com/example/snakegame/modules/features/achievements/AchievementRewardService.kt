package com.example.snakegame.modules.features.achievements

import com.example.snakegame.data.BalanceRepository
import com.example.snakegame.modules.enums.Currency

class AchievementRewardService(
    private val balanceRepository: BalanceRepository
) {
    suspend fun grantRewards(unlockedIds: List<String>): List<AchievementDefinition> {
        if (unlockedIds.isEmpty()) return emptyList()
        val defsById = AchievementCatalog.achievements.associateBy { it.id }
        val granted = mutableListOf<AchievementDefinition>()

        for (id in unlockedIds) {
            val def = defsById[id] ?: continue
            if (def.rewardAmount > 0) {
                when (def.rewardCurrency) {
                    Currency.Apple -> balanceRepository.addApples(def.rewardAmount.toDouble())
                    Currency.Medal -> balanceRepository.addMedals(def.rewardAmount)
                    Currency.Coin -> balanceRepository.addCoins(def.rewardAmount)
                }
            }
            granted += def
        }
        return granted
    }
}