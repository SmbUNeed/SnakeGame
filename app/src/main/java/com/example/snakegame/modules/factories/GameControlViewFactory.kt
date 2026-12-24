package com.example.snakegame.modules.factories

import com.example.snakegame.modules.controlViews.ButtonsControlView
import com.example.snakegame.modules.controlViews.GyroscopeControlView
import com.example.snakegame.modules.controlViews.JoystickControlView
import com.example.snakegame.modules.controlViews.SwipeControlView
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.interfaces.GameControlView

fun createGameControlView(
    mode: ControlMode,
    inputHandler: DirectionInputHandler
): GameControlView = when (mode) {
    ControlMode.SWIPE -> SwipeControlView(inputHandler)
    ControlMode.JOYSTICK -> JoystickControlView(inputHandler)
    ControlMode.BUTTONS -> ButtonsControlView(inputHandler)
    ControlMode.GYROSCOPE -> GyroscopeControlView(inputHandler)
}