package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class TacticalAudioEngine {
    private enum class SoundKind {
        MP5_SHOT,
        GLOCK_SHOT,
        AK47_SHOT,
        SNIPER_SHOT,
        KNIFE_SLASH,
        ENEMY_SHOT,
        RELOAD,
        HIT_MARKER,
        HEADSHOT_MARKER,
        PLAYER_HURT,
        ALARM_BEEP,
        TERMINAL_HACK,
        CAMERA_DESTROY,
        MEDKIT_USE,
        FOOTSTEP,
    }

    private class ActiveVoice(
        val samples: FloatArray,
        var pos: Int = 0,
        val gain: Float = 1f,
    )

    private val sampleRate = 22050
    private val voicesLock = Any()
    private val activeVoices = mutableListOf<ActiveVoice>()
    private val preRendered = HashMap<SoundKind, FloatArray>()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    private var running = false

    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    init {
        preRenderSounds()
    }

    private fun preRenderSounds() {
        val rng = Random(42)
        // Suppressed MP5SD3: crisp air-pneumatic thump
        preRendered[SoundKind.MP5_SHOT] = FloatArray((sampleRate * 0.11f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 42f)
            val body = sin(2.0 * PI * (190.0 - t * 900.0) * t).toFloat()
            val puff = (rng.nextFloat() * 2f - 1f) * 0.45f * exp(-t * 60f)
            (body * 0.55f + puff) * env * 0.6f
        }
        // Glock 17: sharp snap
        preRendered[SoundKind.GLOCK_SHOT] = FloatArray((sampleRate * 0.16f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 28f)
            val noise = (rng.nextFloat() * 2f - 1f) * exp(-t * 36f)
            val crack = sin(2.0 * PI * (310.0 - t * 1200.0) * t).toFloat()
            (noise * 0.65f + crack * 0.45f) * env * 0.7f
        }
        // AK-47: heavy punchy rifle crack
        preRendered[SoundKind.AK47_SHOT] = FloatArray((sampleRate * 0.22f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 19f)
            val noise = (rng.nextFloat() * 2f - 1f) * exp(-t * 24f)
            val thump = sin(2.0 * PI * (150.0 - t * 500.0) * t).toFloat()
            (noise * 0.72f + thump * 0.55f) * env * 0.78f
        }
        // Dragunov SVD: deep thunderous boom + echo
        preRendered[SoundKind.SNIPER_SHOT] = FloatArray((sampleRate * 0.42f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 9.5f)
            val noise = (rng.nextFloat() * 2f - 1f) * exp(-t * 15f)
            val boom = sin(2.0 * PI * (115.0 - t * 180.0) * t).toFloat()
            (noise * 0.68f + boom * 0.7f) * env * 0.85f
        }
        // Knife slash
        preRendered[SoundKind.KNIFE_SLASH] = FloatArray((sampleRate * 0.12f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = sin(PI * (t / 0.12f)).toFloat() * exp(-t * 12f)
            val whoosh = (rng.nextFloat() * 2f - 1f) * 0.5f
            whoosh * env * 0.55f
        }
        // Distant enemy gunshot
        preRendered[SoundKind.ENEMY_SHOT] = FloatArray((sampleRate * 0.15f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 25f)
            val noise = (rng.nextFloat() * 2f - 1f) * 0.5f
            val pop = sin(2.0 * PI * 220.0 * t).toFloat() * 0.35f
            (noise + pop) * env * 0.55f
        }
        // Mechanical reload click-clack
        preRendered[SoundKind.RELOAD] = FloatArray((sampleRate * 0.24f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val c1 = if (t < 0.04f) sin(2.0 * PI * 1400.0 * t).toFloat() * exp(-t * 90f) else 0f
            val c2 = if (t > 0.14f) {
                val dt = t - 0.14f
                sin(2.0 * PI * 1950.0 * dt).toFloat() * exp(-dt * 85f)
            } else 0f
            (c1 + c2) * 0.45f
        }
        // Hit marker tick
        preRendered[SoundKind.HIT_MARKER] = FloatArray((sampleRate * 0.055f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            sin(2.0 * PI * 2400.0 * t).toFloat() * exp(-t * 75f) * 0.45f
        }
        // Headshot double metallic ding
        preRendered[SoundKind.HEADSHOT_MARKER] = FloatArray((sampleRate * 0.11f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val tone = sin(2.0 * PI * 3200.0 * t).toFloat() + sin(2.0 * PI * 4100.0 * t).toFloat() * 0.5f
            tone * exp(-t * 32f) * 0.42f
        }
        // Player hurt dull impact
        preRendered[SoundKind.PLAYER_HURT] = FloatArray((sampleRate * 0.14f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            sin(2.0 * PI * 90.0 * t).toFloat() * exp(-t * 22f) * 0.65f
        }
        // Classic base alarm klaxon pulse
        preRendered[SoundKind.ALARM_BEEP] = FloatArray((sampleRate * 0.48f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val freq = if (t < 0.24f) 760.0 - t * 420.0 else 660.0
            val env = if (t < 0.44f) 1f else (0.48f - t) / 0.04f
            sin(2.0 * PI * freq * t).toFloat() * env * 0.28f
        }
        // Terminal hack success chime
        preRendered[SoundKind.TERMINAL_HACK] = FloatArray((sampleRate * 0.28f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val f = when {
                t < 0.09f -> 880.0
                t < 0.18f -> 1175.0
                else -> 1568.0
            }
            sin(2.0 * PI * f * t).toFloat() * exp(-t * 7f) * 0.35f
        }
        // Security camera shatter/spark
        preRendered[SoundKind.CAMERA_DESTROY] = FloatArray((sampleRate * 0.2f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val crackle = (rng.nextFloat() * 2f - 1f) * exp(-t * 20f)
            val zap = sin(2.0 * PI * 1800.0 * t).toFloat() * exp(-t * 30f) * 0.4f
            (crackle * 0.5f + zap) * 0.55f
        }
        // Medkit syringe hiss
        preRendered[SoundKind.MEDKIT_USE] = FloatArray((sampleRate * 0.25f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val hiss = (rng.nextFloat() * 2f - 1f) * 0.25f * exp(-t * 10f)
            val tone = sin(2.0 * PI * 620.0 * t).toFloat() * exp(-t * 12f) * 0.22f
            hiss + tone
        }
        // Soft boot step on snow/concrete
        preRendered[SoundKind.FOOTSTEP] = FloatArray((sampleRate * 0.07f).toInt()) { i ->
            val t = i.toFloat() / sampleRate
            val crunch = (rng.nextFloat() * 2f - 1f) * 0.18f
            val thud = sin(2.0 * PI * 95.0 * t).toFloat() * 0.25f
            (crunch + thud) * exp(-t * 48f)
        }
    }

    fun start() {
        if (running) return
        running = true
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(1024)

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
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        audioThread = thread(start = true, isDaemon = true, name = "IgiAudioMixer") {
            val chunkSize = 512
            val mix = FloatArray(chunkSize)
            val pcm = ShortArray(chunkSize)
            while (running) {
                mix.fill(0f)
                synchronized(voicesLock) {
                    val iter = activeVoices.iterator()
                    while (iter.hasNext()) {
                        val v = iter.next()
                        val remaining = v.samples.size - v.pos
                        val n = minOf(chunkSize, remaining)
                        for (i in 0 until n) {
                            mix[i] += v.samples[v.pos + i] * v.gain
                        }
                        v.pos += n
                        if (v.pos >= v.samples.size) {
                            iter.remove()
                        }
                    }
                }
                for (i in 0 until chunkSize) {
                    val clamped = mix[i].coerceIn(-0.95f, 0.95f)
                    pcm[i] = (clamped * 32767f).toInt().toShort()
                }
                try {
                    track.write(pcm, 0, chunkSize)
                } catch (_: Throwable) {
                    break
                }
            }
        }
    }

    fun stop() {
        running = false
        audioThread?.join(150)
        audioThread = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
        synchronized(voicesLock) {
            activeVoices.clear()
        }
    }

    private fun play(kind: SoundKind, gain: Float = 1f) {
        if (isMuted || !running) return
        val buf = preRendered[kind] ?: return
        synchronized(voicesLock) {
            if (activeVoices.size < 10) {
                activeVoices.add(ActiveVoice(buf, 0, gain))
            }
        }
    }

    fun playWeaponFire(weapon: com.example.game.WeaponType) {
        when (weapon) {
            com.example.game.WeaponType.KNIFE -> play(SoundKind.KNIFE_SLASH)
            com.example.game.WeaponType.MP5SD -> play(SoundKind.MP5_SHOT)
            com.example.game.WeaponType.GLOCK -> play(SoundKind.GLOCK_SHOT)
            com.example.game.WeaponType.AK47 -> play(SoundKind.AK47_SHOT)
            com.example.game.WeaponType.DRAGUNOV -> play(SoundKind.SNIPER_SHOT)
        }
    }

    fun playEnemyShot(distance: Float) {
        val gain = (1f - (distance / 55f)).coerceIn(0.12f, 0.85f)
        play(SoundKind.ENEMY_SHOT, gain)
    }

    fun playReload() = play(SoundKind.RELOAD)
    fun playHitMarker(headshot: Boolean) = play(if (headshot) SoundKind.HEADSHOT_MARKER else SoundKind.HIT_MARKER)
    fun playPlayerHurt() = play(SoundKind.PLAYER_HURT)
    fun playAlarmPulse() = play(SoundKind.ALARM_BEEP)
    fun playTerminalHack() = play(SoundKind.TERMINAL_HACK)
    fun playCameraDestroy() = play(SoundKind.CAMERA_DESTROY)
    fun playMedkit() = play(SoundKind.MEDKIT_USE)
    fun playFootstep() = play(SoundKind.FOOTSTEP, 0.6f)
}
