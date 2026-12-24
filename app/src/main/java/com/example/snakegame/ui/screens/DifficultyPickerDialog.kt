package com.example.snakegame.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.DifficultyConfig

@Composable
fun DifficultyPickerDialog(
    selectedDifficulty: DifficultyConfig,
    onDismiss: () -> Unit,
    onConfirm: (DifficultyConfig) -> Unit
) {
    var draftDifficulty by remember(selectedDifficulty) {
        mutableStateOf(selectedDifficulty)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161B22),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFC9D1D9),
        title = {
            Text(
                text = "Выбор сложности",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DifficultyConfig.entries.forEach { difficulty ->
                    val isSelected = difficulty == draftDifficulty
                    DifficultyOptionCard(
                        difficulty = difficulty,
                        isSelected = isSelected,
                        onClick = { draftDifficulty = difficulty }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftDifficulty) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF388E3C),
                    contentColor = Color.White
                )
            ) {
                Text("Применить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color(0xFF8B949E))
            }
        }
    )
}

@Composable
private fun DifficultyOptionCard(
    difficulty: DifficultyConfig,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFF66BB6A) else Color(0xFF30363D)
    val containerColor = if (isSelected) Color(0xFF1F2D22) else Color(0xFF0E1117)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = difficulty.displayTitle(),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "+${difficulty.coinReward} монет",
                    color = Color(0xFFFFCA28),
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = "Тик: ${difficulty.tickDuration} мс • Разгон: x${formatRate(difficulty.endAcceleration)} • Яблоки: x${formatRate(difficulty.foodRate)}",
                color = Color(0xFF9EA7B3),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}