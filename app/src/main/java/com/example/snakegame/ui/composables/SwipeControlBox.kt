package com.example.snakegame.ui.composables

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.example.snakegame.modules.enums.Direction
import kotlin.math.abs

@Composable
fun SwipeControlBox(
    onDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier,
    swipeThresholdPx: Float = 48f,
    content: @Composable () -> Unit
) {
    var accumulatedDx by remember { mutableStateOf(0f) }
    var accumulatedDy by remember { mutableStateOf(0f) }
    var triggeredInGesture by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.pointerInput(swipeThresholdPx) {
            detectDragGestures(
                onDragStart = {
                    accumulatedDx = 0f
                    accumulatedDy = 0f
                    triggeredInGesture = false
                },
                onDragEnd = {
                    accumulatedDx = 0f
                    accumulatedDy = 0f
                    triggeredInGesture = false
                },
                onDragCancel = {
                    accumulatedDx = 0f
                    accumulatedDy = 0f
                    triggeredInGesture = false
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    if (triggeredInGesture) return@detectDragGestures

                    accumulatedDx += dragAmount.x
                    accumulatedDy += dragAmount.y

                    if (abs(accumulatedDx) < swipeThresholdPx && abs(accumulatedDy) < swipeThresholdPx) {
                        return@detectDragGestures
                    }

                    val dir = if (abs(accumulatedDx) > abs(accumulatedDy)) {
                        if (accumulatedDx > 0f) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (accumulatedDy > 0f) Direction.DOWN else Direction.UP
                    }

                    onDirection(dir)
                    triggeredInGesture = true
                }
            )
        }
    ) {
        content()
    }
}