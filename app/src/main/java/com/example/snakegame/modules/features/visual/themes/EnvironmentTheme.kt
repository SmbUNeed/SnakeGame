package com.example.snakegame.modules.features.visual.themes

import androidx.compose.ui.graphics.Color
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.visual.ItemRarity

data class EnvironmentTheme(
    val id: String,
    val title: String = id,
    val price: Int,
    val currency: Currency,
    val backgroundColor: Color = Color(0xFF0D1117),
    val gridLineColor: Color,
    val wallColor: Color,
    val foodColor: Color = Color(0xFFE53935),
    val gridStyle: GridStyle = GridStyle.LINES,
    val ambientOverlay: AmbientOverlay = AmbientOverlay.NONE,
    val backgroundMusic: String,
    val rarity: ItemRarity = ItemRarity.COMMON
)