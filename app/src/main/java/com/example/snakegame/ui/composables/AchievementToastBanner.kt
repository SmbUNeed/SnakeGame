package com.example.snakegame.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.achievements.AchievementDefinition
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AchievementToastBanner(
    achievement: AchievementDefinition?,
    onAchievementShown: (AchievementDefinition) -> Unit = {},
    onDismiss: () -> Unit,
    onClick: (() -> Unit)? = null,
    durationMs: Long = 6000L,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(achievement?.id) {
        val current = achievement ?: return@LaunchedEffect
        onAchievementShown(current)
        delay(durationMs.milliseconds)
        onDismiss()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = achievement != null,
            enter = slideInVertically(initialOffsetY = { -it * 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it * 2 }) + fadeOut()
        ) {
            achievement?.let { def ->
                val rewardText = if (def.rewardAmount > 0) {
                    val icon = when (def.rewardCurrency) {
                        Currency.Apple -> "🍎"
                        Currency.Medal -> "🏅"
                        Currency.Coin -> "🪙"
                    }
                    "+${def.rewardAmount} $icon"
                } else {
                    null
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF161B22), RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color(0xFF2EA043), RoundedCornerShape(14.dp))
                        .clickable(enabled = onClick != null) {
                            onDismiss()
                            onClick?.invoke()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Достижение открыто",
                            color = Color(0xFF7EE787),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = def.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (rewardText != null) {
                        Text(
                            text = rewardText,
                            color = Color(0xFFFFD54F),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
    }
}