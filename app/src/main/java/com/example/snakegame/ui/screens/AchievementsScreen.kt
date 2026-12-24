package com.example.snakegame.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.data.repositories.AchievementsState
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.achievements.AchievementCatalog
import com.example.snakegame.modules.features.achievements.AchievementProgress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    state: AchievementsState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defs = AchievementCatalog.achievements
    val unlockedCount = defs.count { state.progressById[it.id]?.isUnlocked == true }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF0D1117),
        topBar = {
            TopAppBar(
                title = { Text("Достижения ($unlockedCount/${defs.size})", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF161B22))
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(defs, key = { it.id }) { def ->
                val progress = state.progressById[def.id] ?: AchievementProgress()
                val ratio = (progress.current.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                val borderColor = if (progress.isUnlocked) Color(0xFF2EA043) else Color(0xFF30363D)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF161B22), RoundedCornerShape(14.dp))
                        .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (def.isSecret && !progress.isUnlocked) "Секретное достижение" else def.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val rewardText = if (def.rewardAmount > 0) {
                            val icon = if (def.rewardCurrency == Currency.Apple) "🍎" else "🏅"
                            "+${def.rewardAmount} $icon"
                        } else {
                            ""
                        }
                        if (rewardText.isNotEmpty()) {
                            Text(
                                text = rewardText,
                                color = if (progress.isUnlocked) Color(0xFF7EE787) else Color(0xFFFFD54F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val secretClosed = def.isSecret && !progress.isUnlocked

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (secretClosed) "Продолжайте играть, чтобы открыть" else def.description,
                        color = Color(0xFF9EA7B3),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { if (secretClosed) 0f else ratio },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (progress.isUnlocked) Color(0xFF2EA043) else Color(0xFF58A6FF),
                        trackColor = Color(0xFF21262D)
                    )


                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (progress.isUnlocked) "Открыто" else if (!secretClosed) "${progress.current} / ${def.target}" else "?? / ??",
                        color = if (progress.isUnlocked) Color(0xFF7EE787) else Color(0xFF8B949E),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}