package com.example.snakegame.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.DifficultyConfig
import com.example.snakegame.modules.features.balance.PlayerBalance
import com.example.snakegame.ui.composables.BalanceBar
import java.util.Locale

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    selectedDifficulty: DifficultyConfig,
    balance: PlayerBalance,
    onStartGame: (DifficultyConfig) -> Unit,
    onSelectDifficulty: (DifficultyConfig) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    var showDifficultyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.55f))

        Text(
            text = "SNAKE",
            color = Color(0xFF66BB6A),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(10.dp))
        BalanceBar(balance = balance)
        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MenuNavCard(
                title = "Играть",
                subtitle = "${selectedDifficulty.displayTitle()} • +${selectedDifficulty.coinReward}",
                icon = Icons.Rounded.PlayArrow,
                accentColor = Color(0xFF66BB6A),
                emphasized = true,
                onClick = { onStartGame(selectedDifficulty) }
            )

            MenuNavCard(
                title = "Сложность",
                subtitle = "${selectedDifficulty.displayTitle()} • ${selectedDifficulty.tickDuration} мс",
                icon = Icons.Rounded.Tune,
                accentColor = Color(0xFFFFCA28),
                onClick = { showDifficultyDialog = true }
            )

            MenuNavCard(
                title = "Магазин",
                subtitle = "Скины и темы поля",
                icon = Icons.Rounded.Storefront,
                accentColor = Color(0xFF4FC3F7),
                onClick = onOpenShop
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuNavCard(
                    modifier = Modifier.weight(1f),
                    title = "Награды",
                    icon = Icons.Rounded.EmojiEvents,
                    accentColor = Color(0xFFFFB74D),
                    onClick = onOpenAchievements
                )
                MenuNavCard(
                    modifier = Modifier.weight(1f),
                    title = "Опции",
                    icon = Icons.Rounded.Settings,
                    accentColor = Color(0xFFB0BEC5),
                    onClick = onOpenSettings
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.45f))
    }

    if (showDifficultyDialog) {
        DifficultyPickerDialog(
            selectedDifficulty = selectedDifficulty,
            onDismiss = { showDifficultyDialog = false },
            onConfirm = { chosen ->
                onSelectDifficulty(chosen)
                showDifficultyDialog = false
            }
        )
    }
}

@Composable
private fun MenuNavCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    emphasized: Boolean = false
) {
    val containerColor = if (emphasized) Color(0xFF1B3320) else Color(0xFF161B22)
    val borderColor = if (emphasized) Color(0xFF4CAF50) else Color(0xFF30363D)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (emphasized) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF9EA7B3),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (emphasized) accentColor else Color(0xFF7D8590)
            )
        }
    }
}

fun formatRate(value: Double): String =
    String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')