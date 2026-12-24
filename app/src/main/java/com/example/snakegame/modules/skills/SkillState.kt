package com.example.snakegame.modules.skills

data class SkillsState(
    val hook: SkillRuntimeState = SkillRuntimeState(),
    val slowMo: SkillRuntimeState = SkillRuntimeState(),
    val ghost: SkillRuntimeState = SkillRuntimeState(),
    val activeHookVisual: HookVisualState? = null
) {
    fun get(type: SkillType): SkillRuntimeState = when (type) {
        SkillType.HOOK -> hook
        SkillType.SLOW_MO -> slowMo
        SkillType.GHOST -> ghost
    }

    fun update(type: SkillType, state: SkillRuntimeState): SkillsState = when (type) {
        SkillType.HOOK -> copy(hook = state)
        SkillType.SLOW_MO -> copy(slowMo = state)
        SkillType.GHOST -> copy(ghost = state)
    }
}