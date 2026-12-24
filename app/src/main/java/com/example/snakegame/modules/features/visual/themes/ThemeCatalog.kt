package com.example.snakegame.modules.features.visual.themes

import androidx.compose.ui.graphics.Color
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.visual.ItemRarity

object ThemeCatalog {
    val defaultTheme = EnvironmentTheme(
        id = "default",
        title = "Классика",
        price = 0,
        currency = Currency.Apple,
        backgroundColor = Color(0xFF0D1117),
        gridLineColor = Color(0xFF1F2633),
        wallColor = Color(0xFF90A4AE),
        foodColor = Color(0xFFE53935),
        gridStyle = GridStyle.LINES,
        ambientOverlay = AmbientOverlay.NONE,
        backgroundMusic = "bgm_default",
        rarity = ItemRarity.COMMON
    )

    val themes: List<EnvironmentTheme> = listOf(
        defaultTheme,
        EnvironmentTheme(
            id = "cyber",
            title = "Киберпанк",
            price = 80,
            currency = Currency.Apple,
            backgroundColor = Color(0xFF061018),
            gridLineColor = Color(0xFF1A3A4A),
            wallColor = Color(0xFF00E5FF),
            foodColor = Color(0xFFFF4081),
            gridStyle = GridStyle.CROSSES,
            ambientOverlay = AmbientOverlay.SCANLINES,
            backgroundMusic = "bgm_cyber",
            rarity = ItemRarity.RARE
        ),
        EnvironmentTheme(
            id = "blueprint",
            title = "Чертёж",
            price = 120,
            currency = Currency.Apple,
            backgroundColor = Color(0xFF0A2540),
            gridLineColor = Color(0xFF1E4976),
            wallColor = Color(0xFF90CAF9),
            foodColor = Color(0xFFFFCA28),
            gridStyle = GridStyle.DOTS,
            ambientOverlay = AmbientOverlay.NONE,
            backgroundMusic = "bgm_blueprint",
            rarity = ItemRarity.RARE
        ),
        EnvironmentTheme(
            id = "sunset",
            title = "Закат",
            price = 3,
            currency = Currency.Medal,
            backgroundColor = Color(0xFF1F1014),
            gridLineColor = Color(0xFF4A252B),
            wallColor = Color(0xFFFF8A65),
            foodColor = Color(0xFFFFD54F),
            gridStyle = GridStyle.LINES,
            ambientOverlay = AmbientOverlay.VIGNETTE,
            backgroundMusic = "bgm_sunset",
            rarity = ItemRarity.EPIC
        ),
        EnvironmentTheme(
            id = "minimal",
            title = "Минимализм",
            price = 4,
            currency = Currency.Medal,
            backgroundColor = Color(0xFF121212),
            gridLineColor = Color.Transparent,
            wallColor = Color(0xFFE0E0E0),
            foodColor = Color(0xFFFF5252),
            gridStyle = GridStyle.NONE,
            ambientOverlay = AmbientOverlay.VIGNETTE,
            backgroundMusic = "bgm_minimal",
            rarity = ItemRarity.EXCLUSIVE
        )
    )

    fun findThemeById(id: String): EnvironmentTheme =
        themes.find { it.id == id } ?: defaultTheme
}