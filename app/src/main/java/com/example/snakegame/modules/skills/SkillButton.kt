package com.example.snakegame.modules.skills

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SkillButton(
    type: SkillType,
    runtime: SkillRuntimeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = when {
        runtime.isActive && type.durationMs > 0L ->
            (runtime.remainingActiveMs.toFloat() / type.durationMs).coerceIn(0f, 1f)
        runtime.remainingCooldownMs > 0L ->
            (runtime.remainingCooldownMs.toFloat() / type.cooldownMs).coerceIn(0f, 1f)
        else -> 0f
    }

    val overlayColor = when {
        runtime.isActive -> Color(0x4438BDF8)
        runtime.remainingCooldownMs > 0L -> Color(0x990E1117)
        else -> Color.Transparent
    }

    val imageAlpha = when {
        runtime.isReady || runtime.isActive -> 1f
        else -> 0.45f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF161B22))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = type.imageRes),
            contentDescription = type.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(imageAlpha)
        )

        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            color = overlayColor,
                            size = Size(size.width, size.height * progress)
                        )
                    }
            )
        }

        if (runtime.remainingCooldownMs > 0L && !runtime.isActive) {
            val seconds = (runtime.remainingCooldownMs + 999L) / 1000L
            Text(
                text = "${seconds}s",
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
            )
        }
    }
}