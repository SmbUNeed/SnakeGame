package com.example.snakegame.ui.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.Direction
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun VirtualJoystick(
    onDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp,
    deadZoneRatio: Float = 0.25f,
    axisDominanceRatio: Float = 1.25f
) {
    var thumbOffset by remember { mutableStateOf(Offset.Zero) }
    var lastEmittedDir by remember { mutableStateOf<Direction?>(null) }

    Canvas(
        modifier = modifier
            .size(size)
            .pointerInput(deadZoneRatio, axisDominanceRatio) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val maxRadius = minOf(this.size.width, this.size.height).toFloat() / 2f * 0.72f
                val deadZone = maxRadius * deadZoneRatio.coerceIn(0.05f, 0.7f)

                fun updateThumb(pointerPos: Offset) {
                    val fromCenter = pointerPos - center
                    val dist = hypot(fromCenter.x, fromCenter.y)

                    val clamped = if (dist > maxRadius && dist > 0f) {
                        Offset(fromCenter.x / dist * maxRadius, fromCenter.y / dist * maxRadius)
                    } else {
                        fromCenter
                    }
                    thumbOffset = clamped

                    if (dist < deadZone) {
                        lastEmittedDir = null
                        return
                    }

                    val nextDir = resolveDirection(
                        dx = clamped.x,
                        dy = clamped.y,
                        currentDir = lastEmittedDir,
                        dominanceRatio = axisDominanceRatio
                    )

                    if (nextDir != null && nextDir != lastEmittedDir) {
                        onDirection(nextDir)
                        lastEmittedDir = nextDir
                    }
                }

                detectDragGestures(
                    onDragStart = { startOffset ->
                        lastEmittedDir = null
                        updateThumb(startOffset)
                    },
                    onDragEnd = {
                        thumbOffset = Offset.Zero
                        lastEmittedDir = null
                    },
                    onDragCancel = {
                        thumbOffset = Offset.Zero
                        lastEmittedDir = null
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        updateThumb(change.position)
                    }
                )
            }
    ) {
        val drawCenter = Offset(this.size.width / 2f, this.size.height / 2f)
        val baseRadius = this.size.minDimension / 2f * 0.88f
        val thumbRadius = this.size.minDimension / 2f * 0.26f

        drawCircle(
            color = Color(0xFF161B22),
            radius = baseRadius,
            center = drawCenter
        )
        drawCircle(
            color = Color(0xFF30363D),
            radius = baseRadius,
            center = drawCenter,
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = Color(0xFF66BB6A),
            radius = thumbRadius,
            center = drawCenter + thumbOffset
        )
    }
}

private fun resolveDirection(
    dx: Float,
    dy: Float,
    currentDir: Direction?,
    dominanceRatio: Float
): Direction? {
    val absX = abs(dx)
    val absY = abs(dy)

    val horizontalDominant = when (currentDir) {
        Direction.LEFT, Direction.RIGHT -> absX >= absY / dominanceRatio
        Direction.UP, Direction.DOWN -> absX > absY * dominanceRatio
        null -> absX > absY
    }

    return if (horizontalDominant) {
        if (dx > 0f) Direction.RIGHT else Direction.LEFT
    } else {
        if (dy > 0f) Direction.DOWN else Direction.UP
    }
}