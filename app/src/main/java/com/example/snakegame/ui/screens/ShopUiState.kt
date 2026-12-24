package com.example.snakegame.ui.screens

import com.example.snakegame.modules.features.visual.skins.SkinCatalog
import com.example.snakegame.modules.features.visual.themes.ThemeCatalog
import com.example.snakegame.modules.features.visual.InventoryState
import com.example.snakegame.modules.features.balance.PlayerBalance
import com.example.snakegame.modules.features.settings.SettingsConfig
import com.example.snakegame.modules.features.visual.themes.EnvironmentTheme
import com.example.snakegame.modules.features.visual.skins.SnakeSkin


enum class ShopTab(val title: String) {
    SKINS("Скины"),
    THEMES("Темы")
}

data class ShopUiState(
    val balance: PlayerBalance = PlayerBalance(),
    val settings: SettingsConfig = SettingsConfig(),
    val inventory: InventoryState = InventoryState(),
    val skins: List<SnakeSkin> = SkinCatalog.skins,
    val themes: List<EnvironmentTheme> = ThemeCatalog.themes,
    val selectedTab: ShopTab = ShopTab.SKINS,
    val statusMessage: String? = null
)