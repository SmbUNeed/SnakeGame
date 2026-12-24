package com.example.snakegame.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.enums.Currency
import com.example.snakegame.modules.features.balance.PlayerBalance
import com.example.snakegame.modules.features.visual.themes.EnvironmentTheme
import com.example.snakegame.modules.features.visual.skins.SnakeSkin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    state: ShopUiState,
    onBack: () -> Unit,
    onSelectSkin: (SnakeSkin) -> Unit,
    onBuySkin: (SnakeSkin) -> Unit,
    onSelectTheme: (EnvironmentTheme) -> Unit,
    onBuyTheme: (EnvironmentTheme) -> Unit,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(state.selectedTab) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearMessage()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF0D1117),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Магазин", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                },
                actions = { BalanceChips(balance = state.balance) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF161B22))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = Color(0xFF161B22),
                contentColor = Color.White
            ) {
                ShopTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            when (selectedTab) {
                ShopTab.SKINS -> SkinsList(
                    skins = state.skins,
                    selectedId = state.settings.selectedSkinId,
                    unlockedIds = state.inventory.unlockedSkinIds,
                    balance = state.balance,
                    onSelect = onSelectSkin,
                    onBuy = onBuySkin
                )

                ShopTab.THEMES -> ThemesList(
                    themes = state.themes,
                    selectedId = state.settings.selectedThemeId,
                    unlockedIds = state.inventory.unlockedThemeIds,
                    balance = state.balance,
                    onSelect = onSelectTheme,
                    onBuy = onBuyTheme
                )
            }
        }
    }
}

@Composable
private fun BalanceChips(balance: PlayerBalance) {
    Row(
        modifier = Modifier.padding(end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFF21262D), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "🍎 ${balance.apples.toInt()}",
                color = Color(0xFFFF8A80),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .background(Color(0xFF21262D), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "🏅 ${balance.medals}",
                color = Color(0xFFFFD54F),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SkinsList(
    skins: List<SnakeSkin>,
    selectedId: String,
    unlockedIds: Set<String>,
    balance: PlayerBalance,
    onSelect: (SnakeSkin) -> Unit,
    onBuy: (SnakeSkin) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(skins, key = { it.id }) { skin ->
            val isUnlocked = skin.id in unlockedIds
            val isSelected = skin.id == selectedId
            val canAfford = canAfford(balance, skin.currency, skin.price)

            ShopItemCard(
                title = skin.title,
                subtitle = if (skin.price == 0) "Базовый" else formatPrice(skin.price, skin.currency),
                isUnlocked = isUnlocked,
                isSelected = isSelected,
                canAfford = canAfford,
                onSelect = { onSelect(skin) },
                onBuy = { onBuy(skin) },
                preview = { SkinPreviewCanvas(skin = skin) }
            )
        }
    }
}

@Composable
private fun ThemesList(
    themes: List<EnvironmentTheme>,
    selectedId: String,
    unlockedIds: Set<String>,
    balance: PlayerBalance,
    onSelect: (EnvironmentTheme) -> Unit,
    onBuy: (EnvironmentTheme) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(themes, key = { it.id }) { theme ->
            val isUnlocked = theme.id in unlockedIds
            val isSelected = theme.id == selectedId
            val canAfford = canAfford(balance, theme.currency, theme.price)

            ShopItemCard(
                title = theme.id.replaceFirstChar { it.uppercase() },
                subtitle = if (theme.price == 0) "Базовая" else formatPrice(theme.price, theme.currency),
                isUnlocked = isUnlocked,
                isSelected = isSelected,
                canAfford = canAfford,
                onSelect = { onSelect(theme) },
                onBuy = { onBuy(theme) },
                preview = { ThemePreviewCanvas(theme = theme) }
            )
        }
    }
}

@Composable
private fun ShopItemCard(
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    isSelected: Boolean,
    canAfford: Boolean,
    onSelect: () -> Unit,
    onBuy: () -> Unit,
    preview: @Composable () -> Unit
) {
    val borderColor = when {
        isSelected -> Color(0xFF58A6FF)
        isUnlocked -> Color(0xFF30363D)
        else -> Color(0xFF21262D)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF161B22), RoundedCornerShape(14.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(width = 92.dp, height = 56.dp)) {
            preview()
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color(0xFF9EA7B3),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        when {
            isSelected -> {
                OutlinedButton(onClick = {}, enabled = false) {
                    Text("Выбран")
                }
            }
            isUnlocked -> {
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF238636))
                ) {
                    Text("Выбрать")
                }
            }
            else -> {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6FEB))
                ) {
                    Text("Купить")
                }
            }
        }
    }
}

@Composable
private fun SkinPreviewCanvas(skin: SnakeSkin) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        val y = size.height * 0.5f
        val points = listOf(
            Offset(size.width * 0.14f, y),
            Offset(size.width * 0.36f, y),
            Offset(size.width * 0.58f, y),
            Offset(size.width * 0.80f, y)
        )
        val stroke = size.height * 0.38f

        for (i in 1 until points.size) {
            val t = (i - 1).toFloat() / (points.size - 2).coerceAtLeast(1)
            val color = lerp(skin.bodyStartColor, skin.bodyEndColor, t)
            val path = Path().apply {
                moveTo(points[i - 1].x, points[i - 1].y)
                lineTo(points[i].x, points[i].y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        drawCircle(color = skin.head, radius = stroke * 0.62f, center = points.last())
    }
}

@Composable
private fun ThemePreviewCanvas(theme: EnvironmentTheme) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117), RoundedCornerShape(10.dp))
    ) {
        val cols = 4
        val rows = 3
        val cw = size.width / cols
        val ch = size.height / rows

        for (x in 1 until cols) {
            drawLine(theme.gridLineColor, Offset(x * cw, 0f), Offset(x * cw, size.height), 1f)
        }
        for (y in 1 until rows) {
            drawLine(theme.gridLineColor, Offset(0f, y * ch), Offset(size.width, y * ch), 1f)
        }
        drawLine(
            color = theme.wallColor,
            start = Offset(cw, ch),
            end = Offset(cw * 3, ch),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        drawCircle(color = theme.foodColor, radius = minOf(cw, ch) * 0.28f, center = Offset(cw * 2.5f, ch * 2.2f))
    }
}

private fun canAfford(balance: PlayerBalance, currency: Currency, price: Int): Boolean =
    when (currency) {
        Currency.Apple -> balance.apples >= price
        Currency.Medal -> balance.medals >= price
        Currency.Coin -> balance.coins >= price
    }

private fun formatPrice(price: Int, currency: Currency): String =
    when (currency) {
        Currency.Apple -> "$price 🍎"
        Currency.Medal -> "$price 🏅"
        Currency.Coin -> "$price \uD83E\uDE99"
    }