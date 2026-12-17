package com.akxop.games.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.sin

object SoundSynth {
    var enabled: Boolean = true
    private val executor = Executors.newSingleThreadExecutor()
    private const val SAMPLE_RATE = 22050

    fun play(type: SoundType) {
        if (!enabled) return
        executor.execute {
            when (type) {
                SoundType.CLICK -> playTone(600.0, 40)
                SoundType.JUMP -> playSweep(300.0, 750.0, 110)
                SoundType.SCORE -> {
                    playTone(880.0, 70)
                    playTone(1174.0, 100)
                }
                SoundType.HIT -> playSweep(220.0, 90.0, 120)
                SoundType.POWERUP -> {
                    playTone(523.0, 60)
                    playTone(659.0, 60)
                    playTone(784.0, 90)
                }
                SoundType.GAME_OVER -> {
                    playTone(392.0, 130)
                    playTone(330.0, 130)
                    playTone(261.0, 240)
                }
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val angle = 2.0 * Math.PI * i * freqHz / SAMPLE_RATE
            val wave = if (sin(angle) >= 0) 1.0 else -1.0
            val fade = 1.0 - (i.toDouble() / count)
            buffer[i] = (wave * fade * 8000).toInt().toShort()
        }
        writeBuffer(buffer)
    }

    private fun playSweep(startHz: Double, endHz: Double, durationMs: Int) {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE
            val wave = if (sin(phase) >= 0) 1.0 else -1.0
            val fade = 1.0 - t
            buffer[i] = (wave * fade * 8000).toInt().toShort()
        }
        writeBuffer(buffer)
    }

    private fun writeBuffer(buffer: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((buffer.size * 1000L / SAMPLE_RATE) + 15)
            track.release()
        } catch (_: Exception) {
        }
    }
}
