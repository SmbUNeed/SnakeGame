package com.example.snakegame.modules.game

import com.example.snakegame.modules.enums.Direction
import kotlin.random.Random

class GameGrid(
    val cols: Int,
    val rows: Int,
    wallsRatio: Int = 0,
    private val random: Random = Random.Default
) {
    val walls: MutableSet<CellWall> = mutableSetOf()

    private var activeWallsRatio: Int = wallsRatio.coerceIn(0, 60)

    init {
        if (activeWallsRatio > 0) {
            generateWalls(activeWallsRatio)
        }
    }

    fun regenerateWalls(
        wallsRatio: Int = activeWallsRatio,
        occupiedCells: Set<Cell> = emptySet()
    ) {
        activeWallsRatio = wallsRatio.coerceIn(0, 60)
        walls.clear()
        if (activeWallsRatio > 0) {
            generateWalls(activeWallsRatio, extraProtectedCells = occupiedCells)
        }
    }

    fun isInside(cell: Cell): Boolean =
        cell.x in 0 until cols && cell.y in 0 until rows

    fun step(from: Cell, direction: Direction): Cell {
        val rawX = from.x + direction.dx
        val rawY = from.y + direction.dy
        val wrappedX = ((rawX % cols) + cols) % cols
        val wrappedY = ((rawY % rows) + rows) % rows
        return Cell(wrappedX, wrappedY)
    }

    fun isBlocked(from: Cell, to: Cell): Boolean =
        walls.any { it.blocks(from, to) }

    fun allCells(): Sequence<Cell> = sequence {
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                yield(Cell(x, y))
            }
        }
    }

    private fun generateWalls(
        ratioPercent: Int,
        extraProtectedCells: Set<Cell> = emptySet()
    ) {
        walls.clear()
        if (cols < 3 || rows < 3) return

        val protectedCells = spawnSafeZone() + extraProtectedCells
        val candidates = buildCandidateWalls(protectedCells).shuffled(random)
        val targetCount = (candidates.size * ratioPercent) / 100

        for (wall in candidates) {
            if (walls.size >= targetCount) break
            if (!canPlaceWall(wall)) continue

            walls.add(wall)
            if (!isGridConnected()) {
                walls.remove(wall)
            }
        }
    }

    private fun spawnSafeZone(): Set<Cell> {
        val midY = rows / 2
        val startX = (cols / 2).coerceAtLeast(2)
        val snakeCells = listOf(
            Cell(startX, midY),
            Cell(startX - 1, midY),
            Cell(startX - 2, midY),
            Cell((startX + 1).coerceAtMost(cols - 1), midY)
        )

        return buildSet {
            for (anchor in snakeCells) {
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        val cell = Cell(anchor.x + dx, anchor.y + dy)
                        if (isInside(cell)) add(cell)
                    }
                }
            }
        }
    }

    private fun buildCandidateWalls(protectedCells: Set<Cell>): List<CellWall> {
        val result = mutableListOf<CellWall>()
        for (cell in allCells()) {
            val neighbors = listOfNotNull(
                Cell(cell.x + 1, cell.y).takeIf { isInside(it) },
                Cell(cell.x, cell.y + 1).takeIf { isInside(it) }
            )
            for (next in neighbors) {
                if (cell in protectedCells || next in protectedCells) continue
                result += CellWall(cell, next)
            }
        }
        return result
    }

    private fun canPlaceWall(wall: CellWall): Boolean {
        return wallDegree(wall.a) < 2 && wallDegree(wall.b) < 2
    }

    private fun wallDegree(cell: Cell): Int =
        walls.count { it.a == cell || it.b == cell }

    private fun isGridConnected(): Boolean {
        val start = Cell(0, 0)
        val totalCells = cols * rows
        val visited = ArrayDeque<Cell>()
        val seen = HashSet<Cell>(totalCells)

        visited.add(start)
        seen.add(start)

        while (visited.isNotEmpty()) {
            val current = visited.removeFirst()
            for (dir in Direction.entries) {
                val next = step(current, dir)
                if (!isInside(next) || next in seen) continue
                if (isBlocked(current, next)) continue

                seen.add(next)
                visited.add(next)
            }
        }

        return seen.size == totalCells
    }
}