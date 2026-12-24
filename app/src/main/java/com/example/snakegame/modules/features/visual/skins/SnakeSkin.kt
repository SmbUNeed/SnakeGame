package com.example.snakegame.modules.features.visual.skins

import androidx.compose.ui.graphics.Color
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.visual.ItemRarity

data class SnakeSkin(
    val id: String = "default",
    val title: String = "Классика",
    val price: Int = 0,
    val currency: Currency = Currency.Apple,
    val head: Color = Color(0xFF66BB6A),
    val bodyStartColor: Color = Color(0xFF43A047),
    val bodyEndColor: Color = Color(0xFF1B5E20),
    val accentColor: Color = Color(0xFFFF8A80),
    val tongueColor: Color = Color(0xFFFF5252),
    val bodyPattern: BodyPattern = BodyPattern.SOLID,
    val headStyle: HeadStyle = HeadStyle.CLASSIC,
    val bodyAlpha: Float = 1f,
    val rarity: ItemRarity = ItemRarity.COMMON,
    val unlockHint: String? = null
)