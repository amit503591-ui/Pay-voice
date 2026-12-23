package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.ChimePreset
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

object ChimeSynthesizer {
    private const val SAMPLE_RATE = 44100

    private data class NoteSpec(
        val freqHz: Double,
        val startSec: Double,
        val durationSec: Double,
        val gain: Double,
        val decayRate: Double = 6.5,
        val harmonic2: Double = 0.25,
        val harmonic3: Double = 0.08,
    )

    fun buildPcmSamples(preset: ChimePreset, volume: Float): ShortArray {
        val notes = when (preset) {
            ChimePreset.EMERALD_PING -> listOf(
                NoteSpec(1046.50, 0.00, 0.36, 0.72, decayRate = 8.0, harmonic2 = 0.22), // C6
                NoteSpec(1318.51, 0.11, 0.56, 0.85, decayRate = 5.8, harmonic2 = 0.28), // E6
            )

            ChimePreset.CASH_REGISTER -> listOf(
                NoteSpec(1174.66, 0.00, 0.11, 0.45, decayRate = 24.0, harmonic2 = 0.55, harmonic3 = 0.25), // metallic clink
                NoteSpec(1567.98, 0.09, 0.14, 0.55, decayRate = 20.0, harmonic2 = 0.45, harmonic3 = 0.20),
                NoteSpec(2093.00, 0.16, 0.70, 0.82, decayRate = 4.6, harmonic2 = 0.32, harmonic3 = 0.15), // C7 ring
                NoteSpec(2637.02, 0.17, 0.58, 0.34, decayRate = 5.4, harmonic2 = 0.15), // shimmer
            )

            ChimePreset.GOLD_COIN -> listOf(
                NoteSpec(987.77, 0.00, 0.22, 0.68, decayRate = 11.0, harmonic2 = 0.30, harmonic3 = 0.12), // B5
                NoteSpec(1318.51, 0.08, 0.26, 0.74, decayRate = 9.5, harmonic2 = 0.30, harmonic3 = 0.10), // E6
                NoteSpec(1975.53, 0.16, 0.56, 0.85, decayRate = 5.5, harmonic2 = 0.22, harmonic3 = 0.10), // B6
            )

            ChimePreset.SOFT_BELL -> listOf(
                NoteSpec(587.33, 0.00, 1.05, 0.70, decayRate = 3.2, harmonic2 = 0.38, harmonic3 = 0.18), // D5
                NoteSpec(880.00, 0.00, 0.90, 0.40, decayRate = 4.0, harmonic2 = 0.20), // A5
                NoteSpec(1174.66, 0.02, 0.80, 0.28, decayRate = 4.6, harmonic2 = 0.12), // D6
            )

            ChimePreset.SHOP_CHIME -> listOf(
                NoteSpec(659.25, 0.00, 0.34, 0.66, decayRate = 6.8, harmonic2 = 0.20), // E5
                NoteSpec(783.99, 0.14, 0.36, 0.72, decayRate = 6.2, harmonic2 = 0.22), // G5
                NoteSpec(1046.50, 0.28, 0.58, 0.84, decayRate = 4.8, harmonic2 = 0.24), // C6
            )

            ChimePreset.DIGITAL_PULSE -> listOf(
                NoteSpec(880.00, 0.00, 0.16, 0.65, decayRate = 15.0, harmonic2 = 0.18),
                NoteSpec(1108.73, 0.08, 0.16, 0.70, decayRate = 14.0, harmonic2 = 0.18),
                NoteSpec(1318.51, 0.16, 0.18, 0.75, decayRate = 12.5, harmonic2 = 0.20),
                NoteSpec(1760.00, 0.24, 0.36, 0.85, decayRate = 7.5, harmonic2 = 0.20),
            )

            ChimePreset.CUSTOM -> buildPcmSamples(ChimePreset.EMERALD_PING, volume).let {
                return it
            }
        }

        val totalSec = notes.maxOf { it.startSec + it.durationSec } + 0.06
        val totalSamples = (totalSec * SAMPLE_RATE).toInt()
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startIndex = (note.startSec * SAMPLE_RATE).toInt()
            val lengthSamples = (note.durationSec * SAMPLE_RATE).toInt()
            val attackSamples = (0.006 * SAMPLE_RATE).toInt().coerceAtLeast(1)

            for (i in 0 until lengthSamples) {
                val idx = startIndex + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-note.decayRate * t)
                val envelope = attack * decay

                val fundamental = sin(2.0 * PI * note.freqHz * t)
                val h2 = sin(2.0 * PI * note.freqHz * 2.0 * t) * note.harmonic2 * exp(-note.decayRate * 1.3 * t)
                val h3 = sin(2.0 * PI * note.freqHz * 3.0 * t) * note.harmonic3 * exp(-note.decayRate * 1.9 * t)
                mix[idx] += (fundamental + h2 + h3) * envelope * note.gain
            }
        }

        val peak = mix.maxOfOrNull { kotlin.math.abs(it) }?.coerceAtLeast(0.001) ?: 1.0
        val scale = (0.90 * volume.coerceIn(0.05f, 1.0f)) / peak
        val output = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val sample = (mix[i] * scale * Short.MAX_VALUE).toInt()
            output[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return output
    }

    fun playPresetBlocking(preset: ChimePreset, volume: Float, useAlarmStream: Boolean) {
        val samples = buildPcmSamples(preset, volume)
        val byteSize = samples.size * 2
        val usage = if (useAlarmStream) {
            AudioAttributes.USAGE_ALARM
        } else {
            AudioAttributes.USAGE_MEDIA
        }
        val attributes = AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = ((samples.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong() + 40L
            Thread.sleep(min(durationMs, 1800L))
        } catch (_: Throwable) {
            // AudioTrack may fail in headless test environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
