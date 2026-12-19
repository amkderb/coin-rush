package com.ace.coinrush

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// Every sound in 2.2 is synthesized here as raw PCM: no audio files, no downloads.
// Short effects play once on a static AudioTrack; the music is a looping chiptune
// stream written continuously to a streaming track.
object Sound {
    private const val SR = 22050
    private var appCtx: Context? = null
    private val cache = HashMap<String, ShortArray>()
    @Volatile private var musicStop = true
    private var musicThread: Thread? = null
    private var musicWorld = -1
    var soundOn = true
    var musicOn = true

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
    }

    fun sync(save: SaveData) {
        soundOn = save.soundOn
        musicOn = save.musicOn
        if (!musicOn) stopMusic()
    }

    fun vibrate(ms: Long) {
        val ctx = appCtx ?: return
        try {
            val v: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(ms.coerceIn(10L, 300L), VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (e: Exception) {
            // vibration is a nicety; never let it crash
        }
    }

    fun play(name: String) {
        if (!soundOn) return
        if (appCtx == null) return
        val pcm = cache[name] ?: synthesize(name).also { cache[name] = it }
        if (pcm.isEmpty()) return
        Thread {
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
                            .setSampleRate(SR)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val ms = (pcm.size * 1000L / SR) + 60L
                Thread.sleep(ms)
                track.release()
            } catch (e: Exception) {
                // ignore a failed sound
            }
        }.start()
    }

    // ------------------------------------------------------------ synthesis
    private fun buf(secs: Float): ShortArray = ShortArray((SR * secs).toInt())

    private fun env(i: Int, total: Int, attack: Float = 0.01f): Float {
        val t = i.toFloat() / SR
        val dur = total.toFloat() / SR
        val a = if (t < attack) t / attack else 1f
        val rel = ((dur - t) / (dur * 0.35f + 0.001f)).coerceIn(0f, 1f)
        return a * rel
    }

    private fun square(phase: Float): Float = if ((phase % 1f) < 0.5f) 1f else -1f

    private fun tri(phase: Float): Float {
        val p = phase % 1f
        return if (p < 0.5f) p * 4f - 1f else 3f - p * 4f
    }

    private fun sweep(out: ShortArray, start: Float, end: Float, freq0: Float, freq1: Float, wave: Int, vol: Float) {
        val i0 = (start * SR).toInt().coerceIn(0, out.size)
        val i1 = (end * SR).toInt().coerceIn(0, out.size)
        var phase = 0f
        for (i in i0 until i1) {
            val t = (i - i0).toFloat() / (i1 - i0).coerceAtLeast(1)
            val f = freq0 + (freq1 - freq0) * t
            phase += f / SR
            val w = if (wave == 0) square(phase) else tri(phase)
            val e = env(i - i0, i1 - i0)
            val v = (out[i] + w * e * vol * 14000f).toInt().coerceIn(-30000, 30000)
            out[i] = v.toShort()
        }
    }

    private fun noise(out: ShortArray, start: Float, end: Float, vol: Float, seed: Int = 7) {
        val i0 = (start * SR).toInt().coerceIn(0, out.size)
        val i1 = (end * SR).toInt().coerceIn(0, out.size)
        var s = seed
        for (i in i0 until i1) {
            s = s * 1103515245 + 12345
            val r = ((s ushr 16) and 0x7FFF) / 16383.5f - 1f
            val e = env(i - i0, i1 - i0)
            val v = (out[i] + r * e * vol * 9000f).toInt().coerceIn(-30000, 30000)
            out[i] = v.toShort()
        }
    }

    private fun synthesize(name: String): ShortArray {
        when (name) {
            "jump" -> {
                val o = buf(0.13f)
                sweep(o, 0f, 0.13f, 300f, 700f, 0, 0.5f)
                return o
            }
            "slash" -> {
                val o = buf(0.12f)
                noise(o, 0f, 0.12f, 0.55f, 13)
                sweep(o, 0f, 0.1f, 520f, 180f, 0, 0.22f)
                return o
            }
            "hit" -> {
                val o = buf(0.09f)
                sweep(o, 0f, 0.09f, 200f, 80f, 0, 0.55f)
                noise(o, 0f, 0.06f, 0.35f, 5)
                return o
            }
            "crit" -> {
                val o = buf(0.16f)
                sweep(o, 0f, 0.07f, 880f, 1320f, 0, 0.5f)
                sweep(o, 0.06f, 0.16f, 1320f, 1760f, 0, 0.45f)
                return o
            }
            "coin" -> {
                val o = buf(0.15f)
                sweep(o, 0f, 0.06f, 988f, 988f, 0, 0.42f)
                sweep(o, 0.06f, 0.15f, 1319f, 1319f, 0, 0.42f)
                return o
            }
            "hurt" -> {
                val o = buf(0.2f)
                sweep(o, 0f, 0.2f, 240f, 70f, 1, 0.6f)
                noise(o, 0f, 0.08f, 0.3f, 21)
                return o
            }
            "death" -> {
                val o = buf(0.55f)
                sweep(o, 0f, 0.3f, 420f, 180f, 0, 0.5f)
                sweep(o, 0.25f, 0.55f, 180f, 50f, 1, 0.55f)
                return o
            }
            "boss_roar" -> {
                val o = buf(0.65f)
                sweep(o, 0f, 0.65f, 95f, 45f, 1, 0.75f)
                sweep(o, 0.05f, 0.5f, 140f, 60f, 0, 0.25f)
                noise(o, 0f, 0.4f, 0.3f, 33)
                return o
            }
            "click" -> {
                val o = buf(0.04f)
                sweep(o, 0f, 0.04f, 640f, 620f, 0, 0.35f)
                return o
            }
            "merge" -> {
                val o = buf(0.55f)
                val notes = floatArrayOf(523f, 659f, 784f, 1047f, 1319f)
                for (i in notes.indices) {
                    sweep(o, i * 0.09f, i * 0.09f + 0.14f, notes[i], notes[i], 0, 0.4f)
                }
                return o
            }
            "victory" -> {
                val o = buf(0.75f)
                val notes = floatArrayOf(523f, 659f, 784f, 1047f, 1319f, 1568f)
                for (i in notes.indices) {
                    sweep(o, i * 0.1f, i * 0.1f + (if (i == notes.size - 1) 0.3f else 0.13f), notes[i], notes[i], 0, 0.42f)
                }
                return o
            }
            "proc" -> {
                val o = buf(0.18f)
                sweep(o, 0f, 0.1f, 880f, 1320f, 0, 0.4f)
                sweep(o, 0.08f, 0.18f, 1760f, 1760f, 0, 0.28f)
                return o
            }
            "break" -> {
                val o = buf(0.16f)
                noise(o, 0f, 0.16f, 0.7f, 91)
                sweep(o, 0f, 0.08f, 180f, 90f, 0, 0.4f)
                return o
            }
            "phase" -> {
                val o = buf(0.4f)
                sweep(o, 0f, 0.4f, 150f, 320f, 1, 0.6f)
                return o
            }
            "chest" -> {
                val o = buf(0.35f)
                val notes = floatArrayOf(659f, 784f, 988f, 1319f)
                for (i in notes.indices) sweep(o, i * 0.07f, i * 0.07f + 0.12f, notes[i], notes[i], 0, 0.4f)
                return o
            }
            else -> return ShortArray(0)
        }
    }

    // ---------------------------------------------------------------- music
    private fun buildMusic(world: Int): ShortArray {
        val roots = floatArrayOf(220f, 196f, 174.6f, 207.6f, 164.8f)
        val root = roots[world.coerceIn(0, 4)]
        val scales = listOf(
            intArrayOf(0, 3, 5, 7, 10, 12, 10, 7),
            intArrayOf(0, 2, 4, 7, 9, 12, 9, 7),
            intArrayOf(0, 1, 4, 5, 7, 8, 5, 4),
            intArrayOf(0, 2, 3, 7, 8, 10, 8, 7),
            intArrayOf(0, 1, 3, 5, 6, 8, 6, 5)
        )
        val scale = scales[world.coerceIn(0, 4)]
        val bpm = when (world) {
            0 -> 132f
            1 -> 108f
            2 -> 148f
            3 -> 96f
            else -> 126f
        }
        val stepSec = 60f / bpm / 2f
        val steps = 16
        val bars = 2
        val totalSteps = steps * bars
        val out = buf(totalSteps * stepSec)
        for (s in 0 until totalSteps) {
            val note = scale[s % scale.size]
            val freq = root * Math.pow(2.0, note / 12.0).toFloat()
            val t0 = s * stepSec
            val leadVol = if (s % 2 == 0) 0.26f else 0.16f
            sweep(out, t0, t0 + stepSec * 0.92f, freq * 2f, freq * 2f, 0, leadVol)
            if (s % 4 == 0) {
                val bass = root * 0.5f * (if ((s / 4) % 2 == 0) 1f else 1.5f)
                sweep(out, t0, t0 + stepSec * 1.9f, bass, bass, 1, 0.42f)
            }
            if (s % 8 == 4) noise(out, t0, t0 + 0.04f, 0.10f, 41 + world)
        }
        return out
    }

    fun startMusic(world: Int) {
        if (!musicOn) return
        if (!musicStop && musicWorld == world) return
        stopMusic()
        musicWorld = world
        musicStop = false
        musicThread = Thread {
            try {
                val pcm = buildMusic(world)
                val minBuf = AudioTrack.getMinBufferSize(SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SR)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.setVolume(0.42f)
                track.play()
                while (!musicStop) {
                    var off = 0
                    while (off < pcm.size && !musicStop) {
                        val n = track.write(pcm, off, minOf(2048, pcm.size - off))
                        if (n <= 0) break
                        off += n
                    }
                }
                try {
                    track.stop()
                } catch (e: Exception) {
                }
                track.release()
            } catch (e: Exception) {
                // music is optional
            }
        }
        musicThread?.start()
    }

    fun stopMusic() {
        musicStop = true
        musicThread = null
        musicWorld = -1
    }
}
