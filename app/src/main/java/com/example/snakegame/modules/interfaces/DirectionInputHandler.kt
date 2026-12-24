package com.example.snakegame.modules.interfaces

import com.example.snakegame.modules.enums.Direction

fun interface DirectionInputHandler {
    fun onDirection(direction: Direction)
}