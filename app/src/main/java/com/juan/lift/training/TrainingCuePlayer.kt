package com.juan.lift.training

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.VibratorManager
import com.juan.lift.R
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

enum class TrainingCue {
    SET_COMPLETE,
    REST_STARTED,
    REST_FINISHED,
    TIMER_FINISHED,
    WORKOUT_FINISHED,
}

class TrainingCuePlayer(context: Context) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val soundIds = ConcurrentHashMap<TrainingCue, Int>()
    private val loadedSoundIds = Collections.newSetFromMap(ConcurrentHashMap<Int, Boolean>())
    private val pendingCues = Collections.newSetFromMap(ConcurrentHashMap<TrainingCue, Boolean>())
    private val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
    private var released = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status != 0 || released) return@setOnLoadCompleteListener
            loadedSoundIds += sampleId
            soundIds.entries.firstOrNull { it.value == sampleId }?.key?.let { cue ->
                if (pendingCues.remove(cue)) playLoadedSound(cue, sampleId)
            }
        }
        soundIds[TrainingCue.SET_COMPLETE] = soundPool.load(context, R.raw.lift_set_complete, 1)
        soundIds[TrainingCue.REST_STARTED] = soundPool.load(context, R.raw.lift_rest_started, 1)
        soundIds[TrainingCue.REST_FINISHED] = soundPool.load(context, R.raw.lift_rest_finished, 1)
        soundIds[TrainingCue.TIMER_FINISHED] = soundPool.load(context, R.raw.lift_timer_finished, 1)
        soundIds[TrainingCue.WORKOUT_FINISHED] = soundPool.load(context, R.raw.lift_workout_finished, 1)
    }

    fun play(cue: TrainingCue) {
        if (released) return
        soundIds[cue]?.let { soundId ->
            if (soundId in loadedSoundIds) {
                playLoadedSound(cue, soundId)
            } else {
                pendingCues += cue
            }
        }
        when (cue) {
            TrainingCue.SET_COMPLETE -> vibrate(longArrayOf(0, 42))
            TrainingCue.REST_STARTED -> vibrate(longArrayOf(0, 30))
            TrainingCue.REST_FINISHED -> vibrate(longArrayOf(0, 55, 90, 55))
            TrainingCue.TIMER_FINISHED -> vibrate(longArrayOf(0, 70, 80, 70))
            TrainingCue.WORKOUT_FINISHED -> vibrate(longArrayOf(0, 55, 70, 55, 70, 90))
        }
    }

    fun release() {
        if (released) return
        released = true
        loadedSoundIds.clear()
        pendingCues.clear()
        soundPool.release()
    }

    private fun vibrate(pattern: LongArray) {
        runCatching {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun playLoadedSound(cue: TrainingCue, soundId: Int) {
        if (released) return
        val volume = cue.volume()
        soundPool.play(soundId, volume, volume, 1, 0, 1f)
    }
}

private fun TrainingCue.volume(): Float = when (this) {
    TrainingCue.SET_COMPLETE -> 0.72f
    TrainingCue.REST_STARTED -> 0.60f
    TrainingCue.REST_FINISHED -> 0.82f
    TrainingCue.TIMER_FINISHED -> 0.88f
    TrainingCue.WORKOUT_FINISHED -> 0.86f
}
