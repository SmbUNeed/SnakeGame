package com.example.snakegame.modules.skills

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.snakegame.R

enum class SkillType(
    val title: String,
    val cooldownMs: Long,
    val durationMs: Long = 0L,
    @DrawableRes val imageRes: Int,
    val soundKey: String
) {
    HOOK(
        title = "Хук",
        cooldownMs = 12_000L,
        durationMs = 0L,
        imageRes = R.drawable.skill_hook,
        soundKey = "sfx_skill_hook"
    ),
    SLOW_MO(
        title = "Слоумо",
        cooldownMs = 20_000L,
        durationMs = 5_000L,
        imageRes = R.drawable.skill_slowmo,
        soundKey = "sfx_skill_slowmo"
    ),
    GHOST(
        title = "Призрак",
        cooldownMs = 18_000L,
        durationMs = 5_000L,
        imageRes = R.drawable.skill_ghost,
        soundKey = "sfx_skill_ghost"
    )
}