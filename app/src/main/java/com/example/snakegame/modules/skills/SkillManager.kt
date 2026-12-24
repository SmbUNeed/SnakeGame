package com.example.snakegame.modules.skills

import com.example.snakegame.modules.game.Cell

class SkillManager {
    fun tick(state: SkillsState, deltaMs: Long): SkillsState {
        if (deltaMs <= 0L) return state

        fun advance(s: SkillRuntimeState): SkillRuntimeState {
            val newActive = (s.remainingActiveMs - deltaMs).coerceAtLeast(0L)

            val newCooldown = if (newActive == 0L) {
                (s.remainingCooldownMs - deltaMs).coerceAtLeast(0L)
            } else {
                s.remainingCooldownMs
            }
            return s.copy(
                remainingActiveMs = newActive,
                remainingCooldownMs = newCooldown
            )
        }

        val updatedHookVisual = state.activeHookVisual?.let { visual ->
            val next = visual.copy(elapsedMs = visual.elapsedMs + deltaMs)
            if (next.isFinished) null else next
        }

        return state.copy(
            hook = advance(state.hook),
            slowMo = advance(state.slowMo),
            ghost = advance(state.ghost),
            activeHookVisual = updatedHookVisual
        )
    }

    fun canActivate(state: SkillsState, type: SkillType): Boolean =
        state.get(type).isReady

    fun activate(
        state: SkillsState,
        type: SkillType,
        head: Cell? = null,
        targetApple: Cell? = null
    ): SkillsState {
        if (!canActivate(state, type)) return state

        val newRuntime = SkillRuntimeState(
            remainingActiveMs = type.durationMs,
            remainingCooldownMs = type.cooldownMs
        )

        var next = state.update(type, newRuntime)
        if (type == SkillType.HOOK && head != null && targetApple != null) {
            next = next.copy(
                activeHookVisual = HookVisualState(
                    from = head,
                    target = targetApple,
                    elapsedMs = 0L,
                    flyDurationMs = 700L,
                    pullDurationMs = 300L
                )
            )
        }
        return next
    }
}