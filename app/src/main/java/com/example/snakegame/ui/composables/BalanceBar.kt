package com.example.snakegame.ui.composables

import android.R.attr.fontWeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snakegame.modules.features.balance.PlayerBalance
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun BalanceBar(
    balance: PlayerBalance,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF161B22),
        border = BorderStroke(1.dp, Color(0xFF30363D))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🍎 ${balance.apples.formatClean()}",
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "🏅 ${balance.medals}",
                color = Color(0xFFFFCA28),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "\uD83E\uDE99 ${balance.coins}",
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

fun Double.formatClean(maxDecimals: Int = 4): String {
    if (!isFinite()) return toString()
    val bd = BigDecimal.valueOf(this)
        .setScale(maxDecimals, RoundingMode.HALF_UP)
        .stripTrailingZeros()
    return if (bd.scale() <= 0) {
        bd.toPlainString()
    } else {
        bd.toPlainString()
    }
}