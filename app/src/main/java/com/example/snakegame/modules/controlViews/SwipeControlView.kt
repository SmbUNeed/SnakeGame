package com.example.snakegame.modules.controlViews

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.interfaces.GameControlView
import com.example.snakegame.ui.composables.SwipeControlBox

class SwipeControlView(
    override val inputHandler: DirectionInputHandler
) : GameControlView {
    override val mode: ControlMode = ControlMode.SWIPE

    @Composable
    override fun Render(modifier: Modifier) {
        SwipeControlBox(
            onDirection = { inputHandler.onDirection(it) },
            modifier = modifier
        ) {
            Box(modifier = modifier)
        }
    }
}