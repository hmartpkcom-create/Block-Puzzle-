package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext

    private var soundEnabled = true
    private var musicEnabled = true
    private var vibrationEnabled = true
    private var isAppInForeground = false

    private val soundPool: SoundPool
    private val sfxPlaceId: Int
    private val sfxClearId: Int
    private val sfxComboId: Int
    private val sfxCoinId: Int
    private val sfxClickId: Int
    private val sfxGameOverId: Int

    private var bgmPlayer: MediaPlayer? = null

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        sfxPlaceId = soundPool.load(appContext, R.raw.sfx_place, 1)
        sfxClearId = soundPool.load(appContext, R.raw.sfx_clear, 1)
        sfxComboId = soundPool.load(appContext, R.raw.sfx_combo, 1)
        sfxCoinId = soundPool.load(appContext, R.raw.sfx_coin, 1)
        sfxClickId = soundPool.load(appContext, R.raw.sfx_click, 1)
        sfxGameOverId = soundPool.load(appContext, R.raw.sfx_gameover, 1)
    }

    fun updatePreferences(sound: Boolean, music: Boolean, vibration: Boolean) {
        soundEnabled = sound
        musicEnabled = music
        vibrationEnabled = vibration
        syncBgmState()
    }

    fun onAppForeground() {
        isAppInForeground = true
        syncBgmState()
    }

    fun onAppBackground() {
        isAppInForeground = false
        pauseBgm()
    }

    private fun syncBgmState() {
        if (isAppInForeground && musicEnabled) {
            startOrResumeBgm()
        } else {
            pauseBgm()
        }
    }

    private fun startOrResumeBgm() {
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_ambient)?.apply {
                    isLooping = true
                    setVolume(0.25f, 0.25f)
                }
            }
            bgmPlayer?.let {
                if (!it.isPlaying) it.start()
            }
        } catch (_: Exception) {
        }
    }

    private fun pauseBgm() {
        try {
            bgmPlayer?.let {
                if (it.isPlaying) it.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun playClick() {
        if (soundEnabled) soundPool.play(sfxClickId, 0.55f, 0.55f, 1, 0, 1.0f)
    }

    fun playPlace() {
        if (soundEnabled) soundPool.play(sfxPlaceId, 0.8f, 0.8f, 1, 0, 1.0f)
        vibrate(14L)
    }

    fun playClear(combo: Int) {
        if (soundEnabled) {
            if (combo > 1) {
                soundPool.play(sfxComboId, 0.9f, 0.9f, 1, 0, 1.0f)
            } else {
                soundPool.play(sfxClearId, 0.85f, 0.85f, 1, 0, 1.0f)
            }
        }
        vibrate(if (combo > 1) 36L else 24L)
    }

    fun playCoin() {
        if (soundEnabled) soundPool.play(sfxCoinId, 0.85f, 0.85f, 1, 0, 1.0f)
        vibrate(18L)
    }

    fun playGameOver() {
        if (soundEnabled) soundPool.play(sfxGameOverId, 0.85f, 0.85f, 1, 0, 1.0f)
        vibrate(50L)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        soundPool.release()
        bgmPlayer?.release()
        bgmPlayer = null
    }
}
