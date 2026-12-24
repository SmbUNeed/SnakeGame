package com.example.snakegame.modules.controlViews

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.interfaces.GameControlView
import com.example.snakegame.ui.composables.VirtualJoystick

class JoystickControlView(
    override val inputHandler: DirectionInputHandler
) : GameControlView {
    override val mode: ControlMode = ControlMode.JOYSTICK

    @Composable
    override fun Render(modifier: Modifier) {
        VirtualJoystick(
            onDirection = { inputHandler.onDirection(it) },
            modifier = modifier
        )
    }
}