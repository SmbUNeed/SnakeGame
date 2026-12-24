package com.example.snakegame.modules.features.achievements

import com.example.snakegame.modules.enums.Currency

object AchievementCatalog {
    val achievements: List<AchievementDefinition> = listOf(
        // Яблоки
        AchievementDefinition(
            id = "first_bite",
            title = "Первый укус",
            description = "Съешьте 1 яблоко",
            metric = AchievementMetric.APPLES_EATEN,
            target = 1,
            rewardAmount = 1,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "apple_hunter",
            title = "Охотник за яблоками",
            description = "Съешьте 100 яблок суммарно",
            metric = AchievementMetric.APPLES_EATEN,
            target = 100,
            rewardAmount = 2,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "orchard_lord",
            title = "Хозяин сада",
            description = "Съешьте 500 яблок суммарно",
            metric = AchievementMetric.APPLES_EATEN,
            target = 500,
            rewardAmount = 5,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "bottomless_pit",
            title = "Бездонный желудок",
            description = "Съешьте 1500 яблок суммарно",
            metric = AchievementMetric.APPLES_EATEN,
            target = 1500,
            rewardAmount = 10,
            rewardCurrency = Currency.Medal,
            isSecret = true
        ),

        // Партии и длина
        AchievementDefinition(
            id = "warm_up",
            title = "Разминка",
            description = "Сыграйте 10 партий",
            metric = AchievementMetric.GAMES_PLAYED,
            target = 10,
            rewardAmount = 2,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "marathoner",
            title = "Марафонец",
            description = "Сыграйте 50 партий",
            metric = AchievementMetric.GAMES_PLAYED,
            target = 50,
            rewardAmount = 6,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "long_boi",
            title = "Длиннохвост",
            description = "Достигните длины змейки 25",
            metric = AchievementMetric.MAX_SNAKE_LENGTH,
            target = 25,
            rewardAmount = 3,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "leviathan",
            title = "Левиафан",
            description = "Достигните длины змейки 60",
            metric = AchievementMetric.MAX_SNAKE_LENGTH,
            target = 60,
            rewardAmount = 8,
            rewardCurrency = Currency.Medal,
            isSecret = true
        ),

        // Победы
        AchievementDefinition(
            id = "first_win",
            title = "Поле зачищено",
            description = "Одержите первую победу",
            metric = AchievementMetric.VICTORIES,
            target = 1,
            rewardAmount = 5,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "champion",
            title = "Чемпион арены",
            description = "Одержите 10 побед",
            metric = AchievementMetric.VICTORIES,
            target = 10,
            rewardAmount = 12,
            rewardCurrency = Currency.Medal
        ),

        // Кастомизация
        AchievementDefinition(
            id = "fashion_snake",
            title = "Модник",
            description = "Откройте 2 скина",
            metric = AchievementMetric.SKINS_UNLOCKED,
            target = 2,
            rewardAmount = 5,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "wardrobe_full",
            title = "Полный гардероб",
            description = "Откройте все 6 скинов",
            metric = AchievementMetric.SKINS_UNLOCKED,
            target = 6,
            rewardAmount = 15,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "collector",
            title = "Коллекционер",
            description = "Откройте 2 темы окружения",
            metric = AchievementMetric.THEMES_UNLOCKED,
            target = 2,
            rewardAmount = 5,
            rewardCurrency = Currency.Medal
        ),
        AchievementDefinition(
            id = "world_builder",
            title = "Архитектор миров",
            description = "Откройте все 5 тем окружения",
            metric = AchievementMetric.THEMES_UNLOCKED,
            target = 5,
            rewardAmount = 15,
            rewardCurrency = Currency.Medal
        )
    )
}