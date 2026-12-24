package com.example.snakegame.modules.game

data class CellWall(
    val a: Cell,
    val b: Cell
){
    fun blocks(from: Cell, to: Cell): Boolean =
        (a == from && b == to) || (b == from && a == to);
}
