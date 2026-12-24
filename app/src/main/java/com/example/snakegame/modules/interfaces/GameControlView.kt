package com.example.snakegame.modules.interfaces

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.enums.Direction

interface GameControlView {
    val mode: ControlMode
    val inputHandler: DirectionInputHandler

    @Composable
    fun Render(modifier: Modifier)
}