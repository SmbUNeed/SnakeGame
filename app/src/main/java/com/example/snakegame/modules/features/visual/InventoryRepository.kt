package com.example.snakegame.modules.features.visual

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.inventoryDataStore by preferencesDataStore(name = "player_inventory")

data class InventoryState(
    val unlockedSkinIds: Set<String> = setOf("default"),
    val unlockedThemeIds: Set<String> = setOf("default")
)

class InventoryRepository(private val context: Context) {
    private object Keys {
        val UNLOCKED_SKINS = stringSetPreferencesKey("unlocked_skin_ids")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_theme_ids")
    }

    val inventoryFlow: Flow<InventoryState> = context.inventoryDataStore.data.map { prefs ->
        InventoryState(
            unlockedSkinIds = prefs[Keys.UNLOCKED_SKINS].orEmpty() + "default",
            unlockedThemeIds = prefs[Keys.UNLOCKED_THEMES].orEmpty() + "default"
        )
    }

    suspend fun unlockSkin(skinId: String) {
        context.inventoryDataStore.edit { prefs ->
            prefs[Keys.UNLOCKED_SKINS] = prefs[Keys.UNLOCKED_SKINS].orEmpty() + "default" + skinId
        }
    }

    suspend fun unlockTheme(themeId: String) {
        context.inventoryDataStore.edit { prefs ->
            prefs[Keys.UNLOCKED_THEMES] = prefs[Keys.UNLOCKED_THEMES].orEmpty() + "default" + themeId
        }
    }
}