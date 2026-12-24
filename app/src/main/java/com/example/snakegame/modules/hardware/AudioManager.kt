package com.example.snakegame.modules.hardware

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.example.snakegame.R
import com.example.snakegame.modules.skills.SkillSoundEvent
import com.example.snakegame.modules.skills.SkillType

class AudioManager(private val context: Context) {
    enum class Sfx {
        EAT,
        GAME_OVER,
        VICTORY,
        ACHIEVEMENT,
        BUY,
        COOLDOWN
    }

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(audioAttributes)
        .build()

    private val soundIds = mutableMapOf<Sfx, Int>()
    private var mediaPlayer: MediaPlayer? = null
    private var currentMusicKey: String? = null
    private var musicVolume: Float = 0.5f
    private var soundsVolume: Float = 0.5f
    private var isPausedByLifecycle = false
    private val skillSoundIds = mutableMapOf<SkillType, Int>()

    init {
        loadSfx(Sfx.EAT, "sfx_eat")
        loadSfx(Sfx.GAME_OVER, "sfx_game_over")
        loadSfx(Sfx.VICTORY, "sfx_victory")
        loadSfx(Sfx.ACHIEVEMENT, "sfx_achievement")
        loadSfx(Sfx.BUY, "sfx_buy")
        loadSfx(Sfx.COOLDOWN, "sfx_cooldown")
        loadSkillSound(SkillType.HOOK)
        loadSkillSound(SkillType.SLOW_MO)
        loadSkillSound(SkillType.GHOST)
    }

    private fun loadSfx(sfx: Sfx, resName: String) {
        val resId = resolveRawResId(resName) ?: return
        soundIds[sfx] = soundPool.load(context, resId, 1)
    }

    private fun loadSkillSound(type: SkillType) {
        val resId = resolveRawResId(type.soundKey) ?: return
        skillSoundIds[type] = soundPool.load(context, resId, 1)
    }

    fun playSkillSound(type: SkillType) {
        if (soundsVolume <= 0f) return
        val soundId = skillSoundIds[type] ?: return
        soundPool.play(soundId, soundsVolume, soundsVolume, 1, 0, 1f)
    }

    private fun resolveRawResId(nameOrKey: String): Int? {
        if (nameOrKey.isBlank()) return null
        val clean = nameOrKey.substringAfterLast('/').substringBeforeLast('.')
        val id = context.resources.getIdentifier(clean, "raw", context.packageName)
        return id.takeIf { it != 0 }
    }

    fun updateVolumes(music: Float, sounds: Float) {
        musicVolume = music.coerceIn(0f, 1f)
        soundsVolume = sounds.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(musicVolume, musicVolume)
    }

    fun playSfx(sfx: Sfx) {
        if (soundsVolume <= 0f) return
        val soundId = soundIds[sfx] ?: return
        soundPool.play(soundId, soundsVolume, soundsVolume, 1, 0, 1f)
    }

    fun playBackgroundMusic(musicKey: String, @RawRes fallbackResId: Int? = null) {
        val normalizedKey = musicKey.trim()
        if (normalizedKey == currentMusicKey && mediaPlayer != null) {
            if (!isPausedByLifecycle && mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
            return
        }

        val resId = resolveRawResId(normalizedKey) ?: fallbackResId ?: return
        stopMusic()

        currentMusicKey = normalizedKey
        mediaPlayer = MediaPlayer.create(context, resId)?.apply {
            isLooping = true
            setVolume(musicVolume, musicVolume)
            if (!isPausedByLifecycle) {
                start()
            }
        }
    }

    fun pauseMusic() {
        isPausedByLifecycle = true
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun resumeMusic() {
        isPausedByLifecycle = false
        if (musicVolume > 0f && mediaPlayer != null && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }

    fun stopMusic() {
        currentMusicKey = null
        mediaPlayer?.run {
            stop()
            release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopMusic()
        soundPool.release()
        soundIds.clear()
    }
}