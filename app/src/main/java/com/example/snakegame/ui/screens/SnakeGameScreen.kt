package com.example.snakegame.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.factories.createGameControlView
import com.example.snakegame.modules.features.balance.PlayerBalance
import com.example.snakegame.modules.features.settings.SettingsConfig
import com.example.snakegame.modules.features.visual.skins.SkinCatalog
import com.example.snakegame.modules.features.visual.themes.ThemeCatalog
import com.example.snakegame.modules.game.SnakeGridState
import com.example.snakegame.modules.hardware.AudioManager
import com.example.snakegame.modules.hardware.AudioManager.Sfx
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.skills.HookVisualState
import com.example.snakegame.modules.skills.SkillButton
import com.example.snakegame.modules.skills.SkillManager
import com.example.snakegame.modules.skills.SkillSoundEvent
import com.example.snakegame.modules.skills.SkillType
import com.example.snakegame.modules.skills.SkillsState
import com.example.snakegame.ui.composables.BalanceBar
import com.example.snakegame.ui.composables.SnakeGridBoard
import com.example.snakegame.ui.composables.SwipeControlBox
import com.example.snakegame.ui.render.SnakeBoardRenderer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SnakeGameScreen(
    modifier: Modifier = Modifier,
    state: SnakeGridState,
    settings: SettingsConfig,
    balance: PlayerBalance,
    audioManager: AudioManager,
    onConfigChange: (SettingsConfig) -> Unit = {},
    onBackToMenu: () -> Unit = {}
) {
    var isSettingsOpen by remember { mutableStateOf(false) }
    val isFinished = state.isGameOver || state.isVictory
    val isPaused = isSettingsOpen || isFinished
    val controlMode = remember(settings.controlMode) { settings.controlMode }

    val scope = rememberCoroutineScope()
    val skillManager = remember { SkillManager() }
    var skillsState by remember { mutableStateOf(SkillsState()) }
    var hookFlight by remember { mutableStateOf<HookVisualState?>(null) }
    val ghostCastPulse = remember { Animatable(0f) }
    val slowMoCastPulse = remember { Animatable(0f) }

    val resetRound: () -> Unit = {
        hookFlight = null
        skillsState = SkillsState()
        state.isGhostActive = false
        state.isSlowMoActive = false
        scope.launch { ghostCastPulse.snapTo(0f) }
        state.restart(System.currentTimeMillis())
    }

    LaunchedEffect(isFinished, isPaused, skillsState.slowMo.isActive) {
        while (!isFinished && !isPaused) {
            delay(state.currentTickDurationMs.milliseconds)
            state.tick(System.currentTimeMillis())
        }
    }

    LaunchedEffect(isPaused, isFinished) {
        var lastFrameMs = 0L

        while (!isPaused) {
            withFrameMillis { frameMs ->
                val deltaMs = if (lastFrameMs == 0L) 0L else (frameMs - lastFrameMs).coerceAtMost(100L)
                lastFrameMs = frameMs
                if (deltaMs > 0L) {
                    skillsState = skillManager.tick(skillsState, deltaMs)

                    val nowSlowMo = skillsState.slowMo.isActive
                    val nowGhost = skillsState.ghost.isActive

                    state.isGhostActive = nowGhost
                    state.isSlowMoActive = nowSlowMo

                    val currentHook = hookFlight
                    if (currentHook != null && !currentHook.consumed) {
                        val updatedHook = currentHook.copy(elapsedMs = currentHook.elapsedMs + deltaMs)
                        if (updatedHook.isFinished) {
                            hookFlight = null
                            if (state.snake.isNotEmpty()) {
                                state.consumeHookFood()
                            }
                        } else {
                            hookFlight = updatedHook
                        }
                    }
                }
            }
        }
    }

    val renderer = remember(settings.selectedThemeId, settings.selectedSkinId) {
        SnakeBoardRenderer(
            environmentTheme = ThemeCatalog.findThemeById(settings.selectedThemeId),
            snakeSkin = SkinCatalog.findSkinById(settings.selectedSkinId)
        )
    }

    val inputHandler = remember(state) {
        DirectionInputHandler { direction -> state.queueDirection(direction) }
    }

    val controlView = remember(controlMode, inputHandler) {
        createGameControlView(controlMode, inputHandler)
    }

    fun activateSkill(type: SkillType) {
        if (isFinished || isPaused) return
        if (!skillManager.canActivate(skillsState, type)) { //gfg
            audioManager.playSfx(Sfx.COOLDOWN)
            return }

        when (type) {
            SkillType.HOOK -> {
                if (hookFlight != null) return
                val head = state.snake.firstOrNull() ?: return
                val targetApple = state.food ?: return

                skillsState = skillManager.activate(
                    state = skillsState,
                    type = SkillType.HOOK,
                    head = head,
                    targetApple = targetApple
                )
                hookFlight = HookVisualState(
                    from = head,
                    target = targetApple,
                    elapsedMs = 0L,
                    flyDurationMs = 700L,
                    pullDurationMs = 300L
                )
                audioManager.playSkillSound(SkillType.HOOK)
            }

            SkillType.SLOW_MO -> {
                skillsState = skillManager.activate(skillsState, SkillType.SLOW_MO)
                state.isSlowMoActive = skillsState.slowMo.isActive
                audioManager.playSkillSound(SkillType.SLOW_MO)
            }

            SkillType.GHOST -> {
                skillsState = skillManager.activate(skillsState, SkillType.GHOST)
                state.isGhostActive = skillsState.ghost.isActive
                audioManager.playSkillSound(SkillType.GHOST)
                scope.launch {
                    ghostCastPulse.snapTo(1f)
                    ghostCastPulse.animateTo(0f, tween(durationMillis = 240))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Длина: ${state.snake.size}",
                    color = Color.White
                )
                BalanceBar(balance = balance)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBackToMenu,
                    border = BorderStroke(1.dp, Color(0xFF30363D)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC9D1D9))
                ) {
                    Text("Меню")
                }

                Surface(
                    color = Color(0xFF161B22),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF30363D))
                ) {
                    IconButton(onClick = { isSettingsOpen = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Настройки",
                            tint = Color(0xFFC9D1D9)
                        )
                    }
                }
            }
        }

        val boardContent: @Composable () -> Unit = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                SnakeGridBoard(
                    state = state,
                    showGridLines = settings.showGridLines,
                    modifier = Modifier.fillMaxSize(),
                    renderer = renderer,
                    hookVisual = hookFlight ?: skillsState.activeHookVisual,
                    ghostCastPulse = ghostCastPulse.value,
                    slowMoCastPulse = slowMoCastPulse.value
                )

                if (isFinished && !isSettingsOpen) {
                    if (state.isVictory) {
                        VictoryOverlay(
                            state = state,
                            onRestart = resetRound,
                            onBackToMenu = onBackToMenu
                        )
                    } else {
                        GameSummaryOverlay(
                            state = state,
                            onRestart = resetRound,
                            onBackToMenu = onBackToMenu
                        )
                    }
                }
            }
        }

        if (controlMode == ControlMode.SWIPE) {
            SwipeControlBox(
                onDirection = { inputHandler.onDirection(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                boardContent()
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                boardContent()
            }

            controlView.Render(
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkillType.entries.forEach { type ->
                SkillButton(
                    type = type,
                    runtime = skillsState.get(type),
                    onClick = { activateSkill(type) }
                )
            }
        }

        if (isSettingsOpen) {
            Dialog(
                onDismissRequest = { isSettingsOpen = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                SettingsScreen(
                    config = settings,
                    onConfigChange = onConfigChange,
                    onBack = { isSettingsOpen = false },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun GameSummaryOverlay(
    state: SnakeGridState,
    onRestart: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val isVictory = state.isVictory
    val title = if (isVictory) "Победа!" else "Игра окончена"
    val accentColor = if (isVictory) Color(0xFFFFCA28) else Color(0xFFF85149)
    val eatenApples = (state.snake.size - 3).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            color = Color(0xFF161B22),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF30363D))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = accentColor,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = Color(0xFF30363D))

                SummaryRow(label = "Итоговая длина", value = "${state.snake.size}")
                SummaryRow(label = "Съедено яблок", value = "$eatenApples")
                SummaryRow(label = "Сложность", value = state.difficulty.name)

                if (isVictory) {
                    SummaryRow(
                        label = "Награда",
                        value = "+${state.difficulty.coinReward} 🏅",
                        valueColor = Color(0xFFFFCA28)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackToMenu,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color(0xFF30363D)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Меню")
                    }
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2EA043),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Рестарт")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF8B949E),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun VictoryOverlay(
    state: SnakeGridState,
    onRestart: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val eatenApples = (state.snake.size - 3).coerceAtLeast(0)
    val reward = state.difficulty.coinReward

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07130C).copy(alpha = 0.72f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            color = Color(0xFF131D18),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, Color(0xFFFFCA28).copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = Color(0xFFFFCA28).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "ПОЛЕ ЗАЧИЩЕНО",
                        color = Color(0xFFFFCA28),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "Победа!",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = Color(0xFF2B3A32))

                SummaryRow(label = "Итоговая длина", value = "${state.snake.size}")
                SummaryRow(label = "Съедено яблок", value = "$eatenApples")
                SummaryRow(label = "Сложность", value = state.difficulty.name)
                SummaryRow(
                    label = "Награда",
                    value = "+$reward 🏅",
                    valueColor = Color(0xFFFFCA28)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackToMenu,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color(0xFF3B4D43)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Меню")
                    }
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFCA28),
                            contentColor = Color(0xFF11181C)
                        )
                    ) {
                        Text("Сыграть ещё", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}