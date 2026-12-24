package com.example.snakegame.modules.features.visual.skins

import androidx.compose.ui.graphics.Color
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.visual.ItemRarity

object SkinCatalog {
    val defaultSkin = SnakeSkin(
        id = "default",
        title = "Классика",
        price = 0,
        currency = Currency.Apple,
        head = Color(0xFF66BB6A),
        bodyStartColor = Color(0xFF43A047),
        bodyEndColor = Color(0xFF1B5E20),
        headStyle = HeadStyle.BLUSH,
        rarity = ItemRarity.COMMON
    )

    val skins: List<SnakeSkin> = listOf(
        defaultSkin,
        SnakeSkin(
            id = "neon",
            title = "Неон",
            price = 50,
            currency = Currency.Apple,
            head = Color(0xFF00E5FF),
            bodyStartColor = Color(0xFF00B8D4),
            bodyEndColor = Color(0xFF6200EA),
            accentColor = Color(0xFF80D8FF),
            tongueColor = Color(0xFFFF4081),
            bodyPattern = BodyPattern.PULSE,
            headStyle = HeadStyle.VISOR,
            rarity = ItemRarity.RARE
        ),
        SnakeSkin(
            id = "magma",
            title = "Магма",
            price = 120,
            currency = Currency.Apple,
            head = Color(0xFFFFD54F),
            bodyStartColor = Color(0xFFFF7043),
            bodyEndColor = Color(0xFFB71C1C),
            accentColor = Color(0xFFFFAB40),
            tongueColor = Color(0xFFFFEA00),
            bodyPattern = BodyPattern.STRIPES,
            headStyle = HeadStyle.CLASSIC,
            rarity = ItemRarity.RARE
        ),
        SnakeSkin(
            id = "frost",
            title = "Иней",
            price = 150,
            currency = Currency.Apple,
            head = Color(0xFFE1F5FE),
            bodyStartColor = Color(0xFF81D4FA),
            bodyEndColor = Color(0xFF0277BD),
            accentColor = Color(0xFFFFFFFF),
            tongueColor = Color(0xFF40C4FF),
            bodyPattern = BodyPattern.DOTS,
            headStyle = HeadStyle.FROST,
            rarity = ItemRarity.EPIC
        ),
        SnakeSkin(
            id = "ghost",
            title = "Призрак",
            price = 2,
            currency = Currency.Medal,
            head = Color(0xFFEA80FC),
            bodyStartColor = Color(0xFFB388FF),
            bodyEndColor = Color(0xFF4A148C),
            accentColor = Color(0xFFFFFFFF),
            tongueColor = Color(0xFF69F0AE),
            bodyPattern = BodyPattern.PULSE,
            headStyle = HeadStyle.CLASSIC,
            bodyAlpha = 0.65f,
            rarity = ItemRarity.EPIC
        ),
        SnakeSkin(
            id = "gold",
            title = "Золото",
            price = 5,
            currency = Currency.Medal,
            head = Color(0xFFFFF176),
            bodyStartColor = Color(0xFFFFC107),
            bodyEndColor = Color(0xFFFF6F00),
            accentColor = Color(0xFFFFE57F),
            tongueColor = Color(0xFFFF5252),
            bodyPattern = BodyPattern.STRIPES,
            headStyle = HeadStyle.CROWN,
            rarity = ItemRarity.EXCLUSIVE
        )
    )

    fun findSkinById(id: String): SnakeSkin =
        skins.find { it.id == id } ?: defaultSkin
}