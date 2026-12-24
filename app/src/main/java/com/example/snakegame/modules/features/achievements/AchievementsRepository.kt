package com.example.snakegame.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.snakegame.modules.features.achievements.AchievementCatalog
import com.example.snakegame.modules.features.achievements.AchievementMetric
import com.example.snakegame.modules.features.achievements.AchievementProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.achievementsDataStore by preferencesDataStore(name = "player_achievements")

data class AchievementsState(
    val metrics: Map<AchievementMetric, Int> = emptyMap(),
    val progressById: Map<String, AchievementProgress> = emptyMap()
)

class AchievementsRepository(private val context: Context) {

    private fun metricKey(metric: AchievementMetric) = intPreferencesKey("metric_${metric.name}")
    private fun unlockedKey(id: String) = longPreferencesKey("unlocked_$id")

    val stateFlow: Flow<AchievementsState> = context.achievementsDataStore.data.map { prefs ->
        val metrics = AchievementMetric.entries.associateWith { metric ->
            prefs[metricKey(metric)] ?: 0
        }
        val progress = AchievementCatalog.achievements.associate { def ->
            val unlockedAt = prefs[unlockedKey(def.id)]
            val current = if (unlockedAt != null) {
                maxOf(metrics[def.metric] ?: 0, def.target)
            } else {
                (metrics[def.metric] ?: 0).coerceAtMost(def.target)
            }
            def.id to AchievementProgress(current = current, unlockedAtMs = unlockedAt)
        }
        AchievementsState(metrics = metrics, progressById = progress)
    }

    suspend fun incrementMetric(metric: AchievementMetric, delta: Int): List<String> {
        if (delta <= 0) return emptyList()
        val newlyUnlocked = mutableListOf<String>()
        val now = System.currentTimeMillis()

        context.achievementsDataStore.edit { prefs ->
            val key = metricKey(metric)
            val updatedValue = (prefs[key] ?: 0) + delta
            prefs[key] = updatedValue
            applyUnlocksLocked(prefs, metric, updatedValue, now, newlyUnlocked)
        }
        return newlyUnlocked
    }

    suspend fun setAtLeastMetric(metric: AchievementMetric, value: Int): List<String> {
        val newlyUnlocked = mutableListOf<String>()
        val now = System.currentTimeMillis()

        context.achievementsDataStore.edit { prefs ->
            val key = metricKey(metric)
            val updatedValue = maxOf(prefs[key] ?: 0, value)
            prefs[key] = updatedValue
            applyUnlocksLocked(prefs, metric, updatedValue, now, newlyUnlocked)
        }
        return newlyUnlocked
    }

    private fun applyUnlocksLocked(
        prefs: MutablePreferences,
        metric: AchievementMetric,
        value: Int,
        nowMs: Long,
        newlyUnlocked: MutableList<String>
    ) {
        AchievementCatalog.achievements
            .filter { it.metric == metric && value >= it.target }
            .forEach { def ->
                val unlockKey = unlockedKey(def.id)
                if (prefs[unlockKey] == null) {
                    prefs[unlockKey] = nowMs
                    newlyUnlocked += def.id
                }
            }
    }
}