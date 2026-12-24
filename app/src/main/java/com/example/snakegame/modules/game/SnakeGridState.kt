package com.example.snakegame.modules.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.snakegame.modules.enums.DifficultyConfig
import com.example.snakegame.modules.enums.Direction
import com.example.snakegame.modules.hardware.AudioManager
import com.example.snakegame.modules.hardware.HapticsManager
import kotlin.random.Random

class SnakeGridState(
    val grid: GameGrid = GameGrid(cols = 20, rows = 20),
    val difficulty: DifficultyConfig = DifficultyConfig.Medium,
    private val haptics: HapticsManager? = null,
    private val isVibrationEnabled: () -> Boolean = { true },
    private val audioManager: AudioManager? = null,
    private val random: Random = Random.Default,
    private val onAppleEaten: (Double, Int) -> Unit = { _, _ -> },
    private val onVictory: (Int) -> Unit = {},
    private val onGameOver: () -> Unit = {}
) {
    private val initialSnake = createInitialSnake(grid)

    var snake by mutableStateOf(initialSnake)
        private set

    var previousSnake by mutableStateOf(initialSnake)
        private set

    var lastTickTimeMs by mutableStateOf(System.currentTimeMillis())
        private set

    var direction by mutableStateOf(Direction.RIGHT)
        private set

    private var pendingDirection: Direction = Direction.RIGHT

    var food by mutableStateOf<Cell?>(null)
        private set

    var isGameOver by mutableStateOf(false)
        private set

    var isVictory by mutableStateOf(false)
        private set

    val gridSize: Int = grid.cols * grid.rows
    val foodRate: Double = difficulty.foodRate

    val currentTickDurationMs: Long
        get() {
            if (gridSize <= 0) return difficulty.tickDuration.toLong().coerceAtLeast(30L)
            val progress = (snake.size.toDouble() / gridSize.toDouble()).coerceIn(0.0, 1.0)
            val speedMultiplier = 1.0 + (difficulty.endAcceleration - 1.0) * progress
            val baseTick = (difficulty.tickDuration / speedMultiplier)
                .toLong()
                .coerceAtLeast(30L)
            return if (isSlowMoActive) (baseTick * 1.8f).toLong() else baseTick
        }

    init {
        food = spawnFood(grid, snake.toSet())
        lastTickTimeMs = System.currentTimeMillis()
    }

    fun smoothProgress(nowMs: Long = System.currentTimeMillis()): Float {
        if (isGameOver || isVictory) return 1f
        val duration = currentTickDurationMs.coerceAtLeast(1L).toFloat()
        return ((nowMs - lastTickTimeMs).coerceAtLeast(0L) / duration).coerceIn(0f, 1f)
    }

    fun queueDirection(newDir: Direction) {
        if (!newDir.isOpposite(direction)) {
            pendingDirection = newDir
        }
    }

    var isGhostActive by mutableStateOf(false)
    var isSlowMoActive by mutableStateOf(false)

    fun tick(nowMs: Long = System.currentTimeMillis()) {
        if (isGameOver || isVictory) return

        direction = pendingDirection
        val currentSnake = snake
        val currentHead = currentSnake.first()
        val rawNextHead = grid.step(currentHead, direction)

        val blocked = grid.isBlocked(currentHead, rawNextHead)
        if (blocked && !isGhostActive) {
            triggerGameOver(currentSnake, nowMs)
            return
        }

        val nextHead = if (blocked && isGhostActive) {
            Cell(
                x = ((rawNextHead.x % grid.cols) + grid.cols) % grid.cols,
                y = ((rawNextHead.y % grid.rows) + grid.rows) % grid.rows
            )
        } else {
            rawNextHead
        }

        val willEatFood = nextHead == food
        val bodyToCheck = if (willEatFood) currentSnake else currentSnake.dropLast(1)
        if (!isGhostActive && nextHead in bodyToCheck) {
            triggerGameOver(currentSnake, nowMs)
            return
        }

        val nextSnake = ArrayDeque<Cell>(currentSnake.size + 1).apply {
            addFirst(nextHead)
            addAll(currentSnake)
            if (!willEatFood) {
                removeLast()
            }
        }.toList()

        previousSnake = if (willEatFood) {
            currentSnake + currentSnake.last()
        } else {
            currentSnake
        }
        snake = nextSnake
        lastTickTimeMs = nowMs

        if (willEatFood) {
            handleFoodEaten(nextSnake)
        }
    }

    fun consumeHookFood(): Cell? {
        if (isGameOver || isVictory) return null
        val target = food ?: return null

        val currentSnake = snake
        val grownSnake = currentSnake + currentSnake.last()

        previousSnake = currentSnake
        snake = grownSnake
        handleFoodEaten(grownSnake)
        return target
    }

    private fun handleFoodEaten(newSnake: List<Cell>) {
        onAppleEaten(foodRate, newSnake.size)
        audioManager?.playSfx(AudioManager.Sfx.EAT)

        val nextFood = spawnFood(grid, newSnake.toSet())
        if (newSnake.size >= gridSize || nextFood == null) {
            food = null
            isVictory = true
            onVictory(difficulty.coinReward)
            audioManager?.playSfx(AudioManager.Sfx.VICTORY)
        } else {
            food = nextFood
        }
    }

    fun restart(nowMs: Long = System.currentTimeMillis()) {
        grid.regenerateWalls(difficulty.wallsRatio)

        val freshSnake = createInitialSnake(grid)
        snake = freshSnake
        previousSnake = freshSnake
        direction = Direction.RIGHT
        pendingDirection = Direction.RIGHT
        isGameOver = false
        isVictory = false
        lastTickTimeMs = nowMs

        food = spawnFood(grid, freshSnake.toSet())
    }

    private fun triggerGameOver(currentSnake: List<Cell>, nowMs: Long) {
        previousSnake = currentSnake
        lastTickTimeMs = nowMs
        isGameOver = true
        haptics?.vibrateGameOver(isVibrationEnabled())
        audioManager?.playSfx(AudioManager.Sfx.GAME_OVER)
        onGameOver()
    }

    private fun createInitialSnake(grid: GameGrid): List<Cell> {
        val midY = grid.rows / 2
        val startX = (grid.cols / 2).coerceAtLeast(2)
        return listOf(
            Cell(startX, midY),
            Cell(startX - 1, midY),
            Cell(startX - 2, midY)
        )
    }

    private fun spawnFood(
        grid: GameGrid,
        occupied: Set<Cell>,
        random: Random = Random.Default
    ): Cell? {
        val freeCells = grid.allCells().filterNot { it in occupied }.toList()
        if (freeCells.isEmpty()) return null
        return freeCells.random(random)
    }
}