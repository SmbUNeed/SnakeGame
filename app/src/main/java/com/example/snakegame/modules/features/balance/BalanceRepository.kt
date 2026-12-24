package com.example.snakegame.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.snakegame.modules.features.balance.PlayerBalance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.balanceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "snake_balance"
)

class BalanceRepository(private val context: Context) {

    private object Keys {
        val APPLES = doublePreferencesKey("apples")
        val MEDALS = intPreferencesKey("medals")
        val COINS = intPreferencesKey("coins")
    }

    val balanceFlow: Flow<PlayerBalance> = context.balanceDataStore.data.map { prefs ->
        PlayerBalance(
            apples = prefs[Keys.APPLES] ?: 0.0,
            medals = prefs[Keys.MEDALS] ?: 0,
            coins = prefs[Keys.COINS] ?: 0
        ).normalized()
    }

    suspend fun addApples(count: Double) {
        if (count <= 0) return
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.APPLES] ?: 0.0
            prefs[Keys.APPLES] = (current + count).coerceAtLeast(0.0)
        }
    }

    suspend fun spendApples(amount: Int): Boolean {
        if (amount <= 0) return true
        var success = false
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.APPLES] ?: 0.0
            if (current >= amount) {
                prefs[Keys.APPLES] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun addMedals(count: Int) {
        if (count <= 0) return
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.MEDALS] ?: 0
            prefs[Keys.MEDALS] = (current + count).coerceAtLeast(0)
        }
    }

    suspend fun spendMedals(amount: Int): Boolean {
        if (amount <= 0) return true
        var success = false
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.MEDALS] ?: 0
            if (current >= amount) {
                prefs[Keys.MEDALS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun addCoins(count: Int) {
        if (count <= 0) return
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.MEDALS] ?: 0
            prefs[Keys.MEDALS] = (current + count).coerceAtLeast(0)
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        if (amount <= 0) return true
        var success = false
        context.balanceDataStore.edit { prefs ->
            val current = prefs[Keys.MEDALS] ?: 0
            if (current >= amount) {
                prefs[Keys.MEDALS] = current - amount
                success = true
            }
        }
        return success
    }
}