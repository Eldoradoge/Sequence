package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure offline procedural sound synthesizer using Android AudioTrack.
 * Zero bundled audio files or network permissions required.
 */
class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    var isMuted: Boolean = false

    fun playCardSelect() {
        if (isMuted) return
        scope.launch {
            val samples = generateBuffer(0.055) { t ->
                val env = exp(-t * 65.0)
                val freq = 950.0 - t * 3800.0
                0.22 * env * sin(2.0 * PI * freq * t)
            }
            playSamples(samples)
        }
    }

    fun playChipPlace() {
        if (isMuted) return
        scope.launch {
            val rng = Random(42)
            val samples = generateBuffer(0.11) { t ->
                // Tactile ceramic poker chip clack + soft thud
                val clickEnv = exp(-t * 95.0)
                val bodyEnv = exp(-t * 36.0)
                val click = sin(2.0 * PI * 1950.0 * t) * 0.35 + (rng.nextDouble() * 2.0 - 1.0) * 0.28
                val body = sin(2.0 * PI * (310.0 - t * 650.0) * t) * 0.45
                (click * clickEnv + body * bodyEnv) * 0.55
            }
            playSamples(samples)
        }
    }

    fun playDeadSwap() {
        if (isMuted) return
        scope.launch {
            val rng = Random(99)
            val samples = generateBuffer(0.24) { t ->
                val env = sin(PI * (t / 0.24)).coerceAtLeast(0.0)
                val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.18 * env
                val tone = sin(2.0 * PI * (420.0 + t * 900.0) * t) * 0.18 * exp(-t * 8.0)
                noise + tone
            }
            playSamples(samples)
        }
    }

    fun playWildTwoEyedJack() {
        if (isMuted) return
        scope.launch {
            // Sparkling ascending crystalline arpeggio (C5 - E5 - G5 - B5 - E6)
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1318.51)
            val samples = generateBuffer(0.78) { t ->
                var sum = 0.0
                notes.forEachIndexed { idx, freq ->
                    val start = idx * 0.065
                    if (t >= start) {
                        val dt = t - start
                        val env = exp(-dt * 5.2) * (1.0 - exp(-dt * 120.0))
                        sum += env * (sin(2.0 * PI * freq * dt) * 0.22 +
                            sin(2.0 * PI * (freq * 2.0) * dt) * 0.08)
                    }
                }
                // Warm shimmer sweep underneath
                val sweepEnv = exp(-t * 2.8)
                sum += sweepEnv * 0.09 * sin(2.0 * PI * (261.63 + t * 380.0) * t)
                sum.coerceIn(-0.95, 0.95)
            }
            playSamples(samples)
        }
    }

    fun playOneEyedJackRemove() {
        if (isMuted) return
        scope.launch {
            val rng = Random(7)
            // Dramatic slash whoosh + deep bass impact + ceramic shatter burst
            val samples = generateBuffer(0.68) { t ->
                var sum = 0.0
                // Deep punch impact
                val punchEnv = exp(-t * 11.0)
                sum += punchEnv * 0.55 * sin(2.0 * PI * (165.0 - t * 180.0).coerceAtLeast(45.0) * t)
                // Metallic slash sweep
                if (t < 0.22) {
                    val slashEnv = sin(PI * t / 0.22)
                    sum += slashEnv * 0.22 * sin(2.0 * PI * (1400.0 - t * 4800.0) * t)
                }
                // Shatter fragments
                val crackEnv = exp(-t * 14.0)
                val noise = (rng.nextDouble() * 2.0 - 1.0) * crackEnv * 0.36
                sum += noise
                val shards = doubleArrayOf(1880.0, 2460.0, 1520.0, 2910.0)
                shards.forEachIndexed { idx, freq ->
                    val s = 0.03 + idx * 0.045
                    if (t >= s) {
                        val dt = t - s
                        sum += exp(-dt * 24.0) * 0.12 * sin(2.0 * PI * freq * dt)
                    }
                }
                sum.coerceIn(-0.95, 0.95)
            }
            playSamples(samples)
        }
    }

    fun playSequenceFormed() {
        if (isMuted) return
        scope.launch {
            // Royal triumphant chord fanfare
            val melody = listOf(
                0.00 to 523.25,
                0.09 to 659.25,
                0.18 to 783.99,
                0.27 to 1046.50,
            )
            val chord = doubleArrayOf(261.63, 392.00, 523.25, 659.25, 783.99, 1046.50)
            val samples = generateBuffer(1.15) { t ->
                var sum = 0.0
                for ((start, freq) in melody) {
                    if (t >= start) {
                        val dt = t - start
                        val env = exp(-dt * 3.8) * (1.0 - exp(-dt * 100.0))
                        sum += env * (sin(2.0 * PI * freq * dt) * 0.16 +
                            sin(2.0 * PI * freq * 2.0 * dt) * 0.06)
                    }
                }
                if (t >= 0.27) {
                    val dt = t - 0.27
                    val env = exp(-dt * 2.2) * (1.0 - exp(-dt * 70.0))
                    chord.forEach { freq ->
                        sum += env * 0.08 * sin(2.0 * PI * freq * dt)
                    }
                }
                sum.coerceIn(-0.95, 0.95)
            }
            playSamples(samples)
        }
    }

    fun playVictory() {
        if (isMuted) return
        scope.launch {
            val hits = listOf(
                0.00 to doubleArrayOf(523.25, 659.25),
                0.14 to doubleArrayOf(587.33, 739.99),
                0.28 to doubleArrayOf(659.25, 783.99),
                0.44 to doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1046.50),
            )
            val samples = generateBuffer(1.55) { t ->
                var sum = 0.0
                for ((start, freqs) in hits) {
                    if (t >= start) {
                        val dt = t - start
                        val decay = if (start > 0.4) 1.7 else 4.8
                        val env = exp(-dt * decay) * (1.0 - exp(-dt * 95.0))
                        for (f in freqs) {
                            sum += env * (sin(2.0 * PI * f * dt) * 0.11 +
                                sin(2.0 * PI * f * 1.5 * dt) * 0.025)
                        }
                    }
                }
                sum.coerceIn(-0.95, 0.95)
            }
            playSamples(samples)
        }
    }

    private fun generateBuffer(durationSec: Double, sampleAt: (Double) -> Double): ShortArray {
        val count = (durationSec * sampleRate).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val v = sampleAt(t).coerceIn(-1.0, 1.0)
            out[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playSamples(samples: ShortArray) {
        try {
            val byteLen = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(byteLen)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 120L
            Thread.sleep(durationMs)
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable or muted environment; ignore gracefully
        }
    }
}
