package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    UI_CLICK,
    UI_HOVER_CHIME,
    UI_CONFIRM,
    UI_CANCEL,
    UNLOCK_BELLS,
    LEGENDARY_CHOIR,
    CREATOR_HARMONICS,
    CARE_FEED,
    CARE_BATH,
    CARE_PLAY,
    BREED_VORTEX,
    EGG_TAP,
    PET_COTTON_CANDY,
    PET_CRYSTAL,
    PET_ROCK_CANDY,
    PET_RADIOACTIVE,
    PET_COSMIC,
    ABILITY_CANDY_BLAST,
    ABILITY_CRYSTAL_SPEAR,
    ABILITY_GAMMA_BEAM,
    ABILITY_FROST_BEAM,
    ABILITY_SUGAR_NOVA,
    COIN_PICKUP,
    DASH_BURST,
    WEATHER_STARFALL,
    WEATHER_THUNDER
}

object SoundEngine {
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun play(effect: SoundEffect) {
        if (_isMuted.value) return
        scope.launch {
            try {
                val samples = synthesize(effect)
                playPcm(samples)
            } catch (_: Throwable) {
                // Gracefully ignore audio hardware unavailability on headless/restricted emulators
            }
        }
    }

    fun playSpeciesVoice(speciesId: String) {
        val effect = when {
            "cotton" in speciesId || "sakura" in speciesId || "slime" in speciesId -> SoundEffect.PET_COTTON_CANDY
            "crystal" in speciesId || "frost" in speciesId -> SoundEffect.PET_CRYSTAL
            "rock" in speciesId || "cube" in speciesId -> SoundEffect.PET_ROCK_CANDY
            "radioactive" in speciesId || "mecha" in speciesId || "cyber" in speciesId -> SoundEffect.PET_RADIOACTIVE
            else -> SoundEffect.PET_COSMIC
        }
        play(effect)
    }

    private fun synthesize(effect: SoundEffect): ShortArray {
        return when (effect) {
            SoundEffect.UI_CLICK -> toneSweep(760.0, 1080.0, 65, 0.24)
            SoundEffect.UI_HOVER_CHIME -> chimeChord(listOf(1046.5, 1318.5), 110, 0.18)
            SoundEffect.UI_CONFIRM -> arpeggio(listOf(523.25, 659.25, 783.99, 1046.5), 55, 0.25)
            SoundEffect.UI_CANCEL -> toneSweep(480.0, 300.0, 140, 0.22)
            SoundEffect.UNLOCK_BELLS -> arpeggio(listOf(587.33, 739.99, 880.0, 1174.66, 1479.98), 70, 0.28)
            SoundEffect.LEGENDARY_CHOIR -> chimeChord(listOf(261.63, 329.63, 392.0, 523.25, 659.25, 783.99), 520, 0.30)
            SoundEffect.CREATOR_HARMONICS -> arpeggio(listOf(392.0, 493.88, 587.33, 783.99, 987.77, 1174.66, 1567.98), 65, 0.30)
            SoundEffect.CARE_FEED -> arpeggio(listOf(587.33, 880.0), 60, 0.25)
            SoundEffect.CARE_BATH -> bubblePops(4, 180)
            SoundEffect.CARE_PLAY -> arpeggio(listOf(659.25, 783.99, 1046.5), 55, 0.25)
            SoundEffect.BREED_VORTEX -> toneSweep(240.0, 1320.0, 340, 0.26)
            SoundEffect.EGG_TAP -> toneSweep(920.0, 1280.0, 80, 0.28)
            SoundEffect.PET_COTTON_CANDY -> bubblePops(3, 150)
            SoundEffect.PET_CRYSTAL -> chimeChord(listOf(1318.5, 1760.0, 2093.0), 220, 0.22)
            SoundEffect.PET_ROCK_CANDY -> rumbleCrunch(190)
            SoundEffect.PET_RADIOACTIVE -> reactorBuzz(240)
            SoundEffect.PET_COSMIC -> chimeChord(listOf(440.0, 659.25, 987.77, 1318.5), 300, 0.20)
            SoundEffect.ABILITY_CANDY_BLAST -> rumbleCrunch(160)
            SoundEffect.ABILITY_CRYSTAL_SPEAR -> chimeChord(listOf(1567.98, 2349.32), 180, 0.28)
            SoundEffect.ABILITY_GAMMA_BEAM -> reactorBuzz(260)
            SoundEffect.ABILITY_FROST_BEAM -> toneSweep(1400.0, 520.0, 220, 0.24)
            SoundEffect.ABILITY_SUGAR_NOVA -> arpeggio(listOf(523.25, 783.99, 1046.5, 1567.98), 45, 0.30)
            SoundEffect.COIN_PICKUP -> arpeggio(listOf(987.77, 1318.51), 40, 0.24)
            SoundEffect.DASH_BURST -> toneSweep(320.0, 1100.0, 140, 0.26)
            SoundEffect.WEATHER_STARFALL -> chimeChord(listOf(880.0, 1318.5, 1760.0), 260, 0.22)
            SoundEffect.WEATHER_THUNDER -> rumbleCrunch(280)
        }
    }

    private fun toneSweep(fStart: Double, fEnd: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = fStart + (fEnd - fStart) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * t) * exp(-2.0 * t)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun chimeChord(freqs: List<Double>, durationMs: Int, gain: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-4.5 * i.toDouble() / count)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            val sample = (sum / freqs.size) * env * gain * Short.MAX_VALUE
            out[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun arpeggio(freqs: List<Double>, stepMs: Int, gain: Double): ShortArray {
        val stepCount = (SAMPLE_RATE * stepMs / 1000).coerceAtLeast(1)
        val total = stepCount * freqs.size
        val out = ShortArray(total)
        freqs.forEachIndexed { idx, freq ->
            val start = idx * stepCount
            for (i in 0 until stepCount) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-3.5 * i.toDouble() / stepCount)
                val v = sin(2.0 * PI * freq * t) * env * gain * Short.MAX_VALUE
                out[start + i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun bubblePops(pops: Int, durationMs: Int): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        val perPop = (count / pops).coerceAtLeast(1)
        for (p in 0 until pops) {
            val baseFreq = 420.0 + p * 170.0
            for (i in 0 until perPop) {
                val idx = p * perPop + i
                if (idx >= count) break
                val t = i.toDouble() / perPop
                val freq = baseFreq + 450.0 * t
                val env = sin(PI * t) * exp(-2.5 * t)
                val v = sin(2.0 * PI * freq * (i.toDouble() / SAMPLE_RATE)) * env * 0.28 * Short.MAX_VALUE
                out[idx] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun rumbleCrunch(durationMs: Int): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        val rng = Random(42)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val env = exp(-4.0 * t)
            val low = sin(2.0 * PI * 95.0 * i / SAMPLE_RATE)
            val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.45
            val v = (low * 0.65 + noise) * env * 0.30 * Short.MAX_VALUE
            out[i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun reactorBuzz(durationMs: Int): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * i.toDouble() / count)
            val hum = sin(2.0 * PI * 130.0 * t) + 0.5 * sin(2.0 * PI * 260.0 * t) + 0.3 * sin(2.0 * PI * 520.0 * t)
            val v = (hum / 1.8) * env * 0.22 * Short.MAX_VALUE
            out[i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufSize = maxOf(minBuf, samples.size * 2)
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
            .setBufferSizeInBytes(bufSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        // Release after playback finishes
        val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 80L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }
}
