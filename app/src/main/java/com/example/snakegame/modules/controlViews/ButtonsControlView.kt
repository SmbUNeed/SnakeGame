package com.example.snakegame.modules.controlViews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.ControlMode
import com.example.snakegame.modules.enums.Direction
import com.example.snakegame.modules.interfaces.DirectionInputHandler
import com.example.snakegame.modules.interfaces.GameControlView

class ButtonsControlView(
    override val inputHandler: DirectionInputHandler
) : GameControlView {
    override val mode: ControlMode = ControlMode.BUTTONS

    @Composable
    override fun Render(modifier: Modifier) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = { inputHandler.onDirection(Direction.UP) }) { Text("↑") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { inputHandler.onDirection(Direction.LEFT) }) { Text("←") }
                Button(onClick = { inputHandler.onDirection(Direction.DOWN) }) { Text("↓") }
                Button(onClick = { inputHandler.onDirection(Direction.RIGHT) }) { Text("→") }
            }
        }
    }
}