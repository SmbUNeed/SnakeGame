package com.example.snakegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.snakegame.data.BalanceRepository
import com.example.snakegame.data.SettingsRepository
import com.example.snakegame.data.repositories.AchievementsRepository
import com.example.snakegame.data.repositories.AchievementsState
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.enums.DifficultyConfig
import com.example.snakegame.modules.enums.ScreenRoute
import com.example.snakegame.modules.features.achievements.AchievementCatalog
import com.example.snakegame.modules.features.achievements.AchievementDefinition
import com.example.snakegame.modules.features.achievements.AchievementMetric
import com.example.snakegame.modules.features.achievements.AchievementRewardService
import com.example.snakegame.modules.features.balance.PlayerBalance
import com.example.snakegame.modules.features.settings.SettingsConfig
import com.example.snakegame.modules.features.visual.InventoryRepository
import com.example.snakegame.modules.features.visual.InventoryState
import com.example.snakegame.modules.features.visual.skins.SkinCatalog
import com.example.snakegame.modules.features.visual.themes.ThemeCatalog
import com.example.snakegame.modules.game.GameGrid
import com.example.snakegame.modules.game.SnakeGridState
import com.example.snakegame.modules.hardware.AudioManager
import com.example.snakegame.modules.hardware.HapticsManager
import com.example.snakegame.ui.composables.AchievementToastBanner
import com.example.snakegame.ui.screens.AchievementsScreen
import com.example.snakegame.ui.screens.MenuScreen
import com.example.snakegame.ui.screens.SettingsScreen
import com.example.snakegame.ui.screens.ShopScreen
import com.example.snakegame.ui.screens.ShopUiState
import com.example.snakegame.ui.screens.SnakeGameScreen
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.core.graphics.toColorInt
import android.graphics.Color as AndroidColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        window.decorView.setBackgroundColor("#0E1117".toColorInt())
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF0E1117),
                    surface = Color(0xFF0E1117)
                )
            ) {
                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current

                val settingsRepository = remember { SettingsRepository(applicationContext) }
                val balanceRepository = remember { BalanceRepository(applicationContext) }
                val inventoryRepository = remember { InventoryRepository(applicationContext) }
                val achievementRepository = remember { AchievementsRepository(applicationContext) }
                val rewardService = remember { AchievementRewardService(balanceRepository) }

                val settings by settingsRepository.settingsFlow.collectAsState(initial = SettingsConfig())
                val balance by balanceRepository.balanceFlow.collectAsState(initial = PlayerBalance())
                val inventory by inventoryRepository.inventoryFlow.collectAsState(initial = InventoryState())
                val achievementsState by achievementRepository.stateFlow.collectAsState(initial = AchievementsState())

                val haptics = remember { HapticsManager(applicationContext) }
                val audioManager = remember { AudioManager(applicationContext) }

                val toastQueue = remember { mutableStateListOf<AchievementDefinition>() }
                val activeToast = toastQueue.firstOrNull()
                val achievementsById = remember {
                    AchievementCatalog.achievements.associateBy { it.id }
                }

                fun notifyUnlocked(unlocked: List<AchievementDefinition>) {
                    if (unlocked.isEmpty()) return
                    toastQueue.addAll(unlocked)
                }

                val activeTheme = remember(settings.selectedThemeId) {
                    ThemeCatalog.findThemeById(settings.selectedThemeId)
                }

                LaunchedEffect(settings.musicVolume, settings.soundsVolume) {
                    audioManager.updateVolumes(settings.musicVolume, settings.soundsVolume)
                }

                LaunchedEffect(activeTheme.id, activeTheme.backgroundMusic) {
                    audioManager.playBackgroundMusic(activeTheme.backgroundMusic)
                }

                DisposableEffect(lifecycleOwner, audioManager) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> audioManager.pauseMusic()
                            Lifecycle.Event.ON_RESUME -> audioManager.resumeMusic()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        audioManager.release()
                    }
                }

                var shopMessage by remember { mutableStateOf<String?>(null) }
                var selectedDifficulty by remember { mutableStateOf(DifficultyConfig.Medium) }
                var currentRoute by remember { mutableStateOf(ScreenRoute.MENU) }

                fun updateSettings(transform: (SettingsConfig) -> SettingsConfig) {
                    val updated = transform(settings).normalized()
                    scope.launch {
                        settingsRepository.saveSettings(updated)
                    }
                }

                fun createGameState(difficulty: DifficultyConfig): SnakeGridState {
                    val rng = Random.Default
                    return SnakeGridState(
                        grid = GameGrid(cols = 15, rows = 15, difficulty.wallsRatio, rng),
                        difficulty = difficulty,
                        audioManager = audioManager,
                        haptics = haptics,
                        isVibrationEnabled = { settings.vibrationEnabled },
                        random = rng,
                        onAppleEaten = { eaten, size ->
                            scope.launch {
                                balanceRepository.addApples(eaten)
                                val unlockedApples = achievementRepository.incrementMetric(
                                    AchievementMetric.APPLES_EATEN,
                                    1
                                )
                                val unlockedLength = achievementRepository.setAtLeastMetric(
                                    AchievementMetric.MAX_SNAKE_LENGTH,
                                    size
                                )
                                val newlyUnlockedIds = (unlockedApples + unlockedLength).distinct()
                                val newlyUnlockedDefs = newlyUnlockedIds.mapNotNull { achievementsById[it] }
                                if (newlyUnlockedDefs.isNotEmpty()) {
                                    rewardService.grantRewards(newlyUnlockedIds)
                                    notifyUnlocked(newlyUnlockedDefs)
                                }
                            }
                        },
                        onVictory = { earned ->
                            scope.launch {
                                balanceRepository.addCoins(earned)
                                val unlocked = achievementRepository.incrementMetric(
                                    AchievementMetric.VICTORIES,
                                    1
                                )
                                if (unlocked.isNotEmpty()) {
                                    rewardService.grantRewards(unlocked)
                                    val newlyUnlockedDefs = unlocked.mapNotNull { achievementsById[it] }
                                    notifyUnlocked(newlyUnlockedDefs)
                                }
                            }
                        }
                    )
                }

                var gameState by remember { mutableStateOf(createGameState(selectedDifficulty)) }

                fun purchaseItem(
                    id: String,
                    title: String,
                    price: Int,
                    currency: Currency,
                    isSkin: Boolean
                ) {
                    scope.launch {
                        val bought = when (currency) {
                            Currency.Apple -> balanceRepository.spendApples(price)
                            Currency.Medal -> balanceRepository.spendMedals(price)
                            Currency.Coin -> balanceRepository.spendCoins(price)
                        }
                        if (!bought) {
                            shopMessage = "Недостаточно средств"
                            return@launch
                        }

                        if (isSkin) {
                            inventoryRepository.unlockSkin(id)
                            settingsRepository.updateSelectedSkin(id)
                            val unlocked = achievementRepository.setAtLeastMetric(
                                AchievementMetric.SKINS_UNLOCKED,
                                inventory.unlockedSkinIds.size + 1
                            )
                            rewardService.grantRewards(unlocked)
                            val newlyUnlockedDefs = unlocked.mapNotNull { achievementsById[it] }
                            notifyUnlocked(newlyUnlockedDefs)
                            audioManager.playSfx(AudioManager.Sfx.BUY)
                            shopMessage = "Куплен скин: $title"
                        } else {
                            inventoryRepository.unlockTheme(id)
                            settingsRepository.updateSelectedTheme(id)
                            val unlocked = achievementRepository.setAtLeastMetric(
                                AchievementMetric.THEMES_UNLOCKED,
                                inventory.unlockedThemeIds.size + 1
                            )
                            rewardService.grantRewards(unlocked)
                            val newlyUnlockedDefs = unlocked.mapNotNull { achievementsById[it] }
                            notifyUnlocked(newlyUnlockedDefs)
                            shopMessage = "Куплена тема: $title"
                        }
                    }
                }

                val shopState = remember(balance, settings, inventory, shopMessage) {
                    ShopUiState(
                        balance = balance,
                        settings = settings,
                        inventory = inventory,
                        skins = SkinCatalog.skins,
                        themes = ThemeCatalog.themes,
                        statusMessage = shopMessage
                    )
                }

                BackHandler(enabled = currentRoute != ScreenRoute.MENU) {
                    currentRoute = ScreenRoute.MENU
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val screenModifier = Modifier.padding(innerPadding)

                        when (currentRoute) {
                            ScreenRoute.MENU -> MenuScreen(
                                modifier = screenModifier,
                                selectedDifficulty = selectedDifficulty,
                                balance = balance,
                                onSelectDifficulty = { chosen -> selectedDifficulty = chosen },
                                onStartGame = { chosen ->
                                    selectedDifficulty = chosen
                                    gameState = createGameState(chosen)
                                    currentRoute = ScreenRoute.GAME
                                    scope.launch {
                                        val unlocked = achievementRepository.incrementMetric(
                                            AchievementMetric.GAMES_PLAYED,
                                            1
                                        )
                                        rewardService.grantRewards(unlocked)
                                    }
                                },
                                onOpenSettings = { currentRoute = ScreenRoute.SETTINGS },
                                onOpenShop = { currentRoute = ScreenRoute.SHOP },
                                onOpenAchievements = { currentRoute = ScreenRoute.ACHIEVEMENTS }
                            )

                            ScreenRoute.SETTINGS -> SettingsScreen(
                                config = settings,
                                onConfigChange = { updated -> updateSettings { updated } },
                                modifier = screenModifier,
                                onBack = { currentRoute = ScreenRoute.MENU },
                                onVolumePreview = { music, sounds -> audioManager.updateVolumes(music, sounds) }
                            )

                            ScreenRoute.GAME -> SnakeGameScreen(
                                modifier = screenModifier,
                                state = gameState,
                                settings = settings,
                                balance = balance,
                                audioManager = audioManager,
                                onConfigChange = { updated -> updateSettings { updated } },
                            ) { currentRoute = ScreenRoute.MENU }

                            ScreenRoute.SHOP -> ShopScreen(
                                state = shopState,
                                onBack = { currentRoute = ScreenRoute.MENU },
                                onSelectSkin = { skin ->
                                    scope.launch {
                                        settingsRepository.updateSelectedSkin(skin.id)
                                        shopMessage = "Выбран скин: ${skin.title}"
                                    }
                                },
                                onBuySkin = { skin ->
                                    purchaseItem(
                                        id = skin.id,
                                        title = skin.title,
                                        price = skin.price,
                                        currency = skin.currency,
                                        isSkin = true
                                    )
                                },
                                onSelectTheme = { theme ->
                                    scope.launch {
                                        settingsRepository.updateSelectedTheme(theme.id)
                                        shopMessage = "Выбрана тема: ${theme.id}"
                                    }
                                },
                                onBuyTheme = { theme ->
                                    purchaseItem(
                                        id = theme.id,
                                        title = theme.id,
                                        price = theme.price,
                                        currency = theme.currency,
                                        isSkin = false
                                    )
                                },
                                onClearMessage = { shopMessage = null }
                            )

                            ScreenRoute.ACHIEVEMENTS -> AchievementsScreen(
                                state = achievementsState,
                                onBack = { currentRoute = ScreenRoute.MENU },
                            )
                        }
                    }

                    AchievementToastBanner(
                        achievement = activeToast,
                        onAchievementShown = { d -> audioManager.playSfx(AudioManager.Sfx.ACHIEVEMENT) },
                        onDismiss = { if (toastQueue.isNotEmpty()) toastQueue.removeAt(0) },
                        onClick = { currentRoute = ScreenRoute.ACHIEVEMENTS }
                    )
                }
            }
        }
    }
}