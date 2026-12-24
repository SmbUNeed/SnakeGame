package com.example.snakegame.ui.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.game.SnakeGridState
import com.example.snakegame.ui.render.SnakeBoardRenderer
import com.example.snakegame.modules.features.visual.themes.EnvironmentTheme
import com.example.snakegame.modules.features.visual.skins.SnakeSkin
import com.example.snakegame.modules.skills.HookVisualState

@Composable
fun SnakeGridBoard(
    modifier: Modifier = Modifier,
    state: SnakeGridState,
    renderer: SnakeBoardRenderer = remember { SnakeBoardRenderer() },
    environmentTheme: EnvironmentTheme? = null,
    snakeSkin: SnakeSkin? = null,
    showGridLines: Boolean = true,
    hookVisual: HookVisualState? = null,
    ghostCastPulse: Float = 0f,
    slowMoCastPulse: Float = 0f
) {
    val grid = state.grid

    val frameProgress by produceState(initialValue = 1f, key1 = state, key2 = state.isGameOver) {
        if (state.isGameOver) {
            value = 1f
            return@produceState
        }
        while (true) {
            withInfiniteAnimationFrameMillis { _ ->
                value = state.smoothProgress(System.currentTimeMillis())
            }
        }
    }

    val eatPulse = remember { Animatable(0f) }
    var lastSnakeSize by remember { mutableIntStateOf(state.snake.size) }

    LaunchedEffect(state.snake.size) {
        if (state.snake.size > lastSnakeSize) {
            eatPulse.snapTo(1f)
            eatPulse.animateTo(0f, tween(durationMillis = 220))
        }
        lastSnakeSize = state.snake.size
    }

    Canvas(
        modifier = modifier
            .aspectRatio(grid.cols.toFloat() / grid.rows.toFloat())
            .background(Color(0xFF14181F))
            .border(2.dp, Color(0xFF2D3542))
    ) {
        renderer.render(
            drawScope = this,
            state = state,
            progress = frameProgress,
            showGridLines = showGridLines,
            environmentTheme = environmentTheme,
            snakeSkin = snakeSkin,
            eatPulse = eatPulse.value,
            hookVisual = hookVisual,
            ghostCastPulse = ghostCastPulse,
            slowMoCastPulse = slowMoCastPulse
        )
    }
}