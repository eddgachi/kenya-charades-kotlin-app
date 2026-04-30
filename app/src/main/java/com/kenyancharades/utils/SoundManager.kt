package com.kenyancharades.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.kenyancharades.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<String, Int>()
    private var volume = 0.8f
    private var enabled = true

    enum class SoundEffect {
        CORRECT, WRONG, SKIPPED, STEAL, ROUND_END, TICK, VICTORY
    }

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        // We'll load sounds on first play if needed
    }

    fun setVolume(newVolume: Float) {
        volume = (newVolume / 100f).coerceIn(0f, 1f)
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun play(effect: SoundEffect) {
        if (!enabled) return

        // Sound effects are optional - just play nothing if resource not available
        // In a full implementation, you'd add .ogg files to res/raw/
        try {
            val resourceId = when (effect) {
                SoundEffect.CORRECT -> R.raw.correct
                SoundEffect.WRONG -> R.raw.wrong
                SoundEffect.SKIPPED -> R.raw.skipped
                SoundEffect.STEAL -> R.raw.steal
                SoundEffect.ROUND_END -> R.raw.round_end
                SoundEffect.TICK -> R.raw.tick
                SoundEffect.VICTORY -> R.raw.victory
            }

            val soundId = soundIds.getOrPut(effect.name) {
                soundPool.load(context, resourceId, 1)
            }
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
        } catch (e: Exception) {
            // Sound files may not exist yet - silently ignore
        }
    }

    fun release() {
        soundPool.release()
        soundIds.clear()
    }
}
