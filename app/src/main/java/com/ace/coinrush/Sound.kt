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
import kotlin.math.floor
import kotlin.math.sin

// Every sound in Coin Rush is synthesized here as raw PCM: no audio files, no downloads.
// Short effects play once on a static AudioTrack; the music is a looping chiptune
// stream written continuously to a streaming track. 2.3: fuller per-world tracks
// (melody, arpeggio, bass, drums, 8-bar loop) and separate SFX / music volume.
object Sound {
    private const val SR = 22050
    private var appCtx: Context? = null
    private val cache = HashMap<String, ShortArray>()
    private val musicCache = HashMap<Int, ShortArray>()
    @Volatile private var musicStop = true
    private var musicThread: Thread? = null
    private var musicWorld = -1
    @Volatile private var currentTrack: AudioTrack? = null
    var soundOn = true
    var musicOn = true
    var sfxVol = 1f
    var musicVol = 1f

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
    }

    fun sync(save: SaveData) {
        soundOn = save.soundOn
        musicOn = save.musicOn
        sfxVol = save.sfxVol.coerceIn(0f, 1f)
        musicVol = save.musicVol.coerceIn(0f, 1f)
        try {
            currentTrack?.setVolume(0.42f * musicVol)
        } catch (e: Exception) {
            // ignore
        }
        if (!musicOn || musicVol <= 0.001f) stopMusic()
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
        if (!soundOn || sfxVol <= 0.001f) return
        if (appCtx == null) return
        val pcm = cache[name] ?: synthesize(name).also { cache[name] = it }
        if (pcm.isEmpty()) return
        val vol = sfxVol
        val outPcm = if (vol >= 0.999f) pcm else ShortArray(pcm.size) { (pcm[it] * vol).toInt().toShort() }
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
                    .setBufferSizeInBytes(outPcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(outPcm, 0, outPcm.size)
                track.play()
                val ms = (outPcm.size * 1000L / SR) + 60L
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

    private fun square(phase: Float): Float = if ((phase % 1f + 1f) % 1f < 0.5f) 1f else -1f

    private fun tri(phase: Float): Float {
        val p = (phase % 1f + 1f) % 1f
        return if (p < 0.5f) p * 4f - 1f else 3f - p * 4f
    }

    private fun saw(phase: Float): Float {
        val p = (phase % 1f + 1f) % 1f
        return 2f * p - 1f
    }

    private fun sine(phase: Float): Float = sin(phase * 2.0 * PI).toFloat()

    private fun sweep(out: ShortArray, start: Float, end: Float, freq0: Float, freq1: Float, wave: Int, vol: Float) {
        val i0 = (start * SR).toInt().coerceIn(0, out.size)
        val i1 = (end * SR).toInt().coerceIn(0, out.size)
        var phase = 0f
        for (i in i0 until i1) {
            val t = (i - i0).toFloat() / (i1 - i0).coerceAtLeast(1)
            val f = freq0 + (freq1 - freq0) * t
            phase += f / SR
            val w = if (wave == 0) square(phase) else if (wave == 2) saw(phase) else tri(phase)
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
            "select" -> {
                val o = buf(0.06f)
                sweep(o, 0f, 0.06f, 760f, 980f, 2, 0.3f)
                return o
            }
            "dash" -> {
                val o = buf(0.16f)
                noise(o, 0f, 0.16f, 0.4f, 57)
                sweep(o, 0f, 0.14f, 260f, 720f, 2, 0.26f)
                return o
            }
            "checkpoint" -> {
                val o = buf(0.34f)
                sweep(o, 0f, 0.16f, 659f, 659f, 1, 0.4f)
                sweep(o, 0.13f, 0.34f, 988f, 988f, 1, 0.4f)
                return o
            }
            "key" -> {
                val o = buf(0.5f)
                val notes = floatArrayOf(784f, 988f, 1175f, 1568f)
                for (i in notes.indices) sweep(o, i * 0.09f, i * 0.09f + 0.18f, notes[i], notes[i], 0, 0.38f)
                return o
            }
            "portal" -> {
                val o = buf(0.45f)
                sweep(o, 0f, 0.45f, 110f, 520f, 2, 0.35f)
                sweep(o, 0.1f, 0.45f, 440f, 1320f, 1, 0.22f)
                return o
            }
            "boss_hit" -> {
                val o = buf(0.16f)
                sweep(o, 0f, 0.16f, 150f, 55f, 1, 0.7f)
                noise(o, 0f, 0.1f, 0.45f, 77)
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
            "art" -> {
                // 2.19: Sword Art burst - rising sweep, bright chime and a burst of noise
                val o = buf(0.75f)
                sweep(o, 0f, 0.38f, 220f, 1320f, 2, 0.5f)
                sweep(o, 0.08f, 0.55f, 880f, 1760f, 0, 0.35f)
                sweep(o, 0.2f, 0.75f, 1760f, 440f, 1, 0.3f)
                noise(o, 0f, 0.3f, 0.35f, 61)
                return o
            }
            else -> return ShortArray(0)
        }
    }

    // ---------------------------------------------------------------- music
    private fun addNote(out: ShortArray, start: Float, dur: Float, freq: Float, wave: Int, vol: Float, vib: Float = 0f) {
        val i0 = (start * SR).toInt().coerceIn(0, out.size)
        val i1 = ((start + dur) * SR).toInt().coerceIn(0, out.size)
        if (i1 <= i0) return
        var phase = 0f
        val attackLen = (SR * 0.006f).coerceAtLeast(1f)
        for (i in i0 until i1) {
            val t = (i - i0).toFloat() / SR
            val f = freq * (1f + vib * sin(t * 34f))
            phase += f / SR
            val w = when (wave) {
                0 -> square(phase)
                1 -> tri(phase)
                2 -> saw(phase)
                else -> sine(phase)
            }
            val attack = ((i - i0) / attackLen).coerceIn(0f, 1f)
            val release = ((i1 - i) / (i1 - i0).coerceAtLeast(1) * 4f).coerceIn(0f, 1f)
            val v = (out[i] + w * attack * release * vol * 10000f).toInt().coerceIn(-30000, 30000)
            out[i] = v.toShort()
        }
    }

    private fun addDrum(out: ShortArray, start: Float, kind: Int, vol: Float) {
        val dur = when (kind) {
            0 -> 0.14f
            1 -> 0.10f
            else -> 0.035f
        }
        val i0 = (start * SR).toInt().coerceIn(0, out.size)
        val i1 = ((start + dur) * SR).toInt().coerceIn(0, out.size)
        if (i1 <= i0) return
        var phase = 0f
        var seed = 1234 + kind
        for (i in i0 until i1) {
            val p = (i - i0).toFloat() / (i1 - i0).toFloat()
            val env = (1f - p) * (1f - p)
            seed = seed * 1103515245 + 12345
            val n = ((seed ushr 16) and 0x7FFF) / 16383.5f - 1f
            val s: Float = when (kind) {
                0 -> {
                    val f = 150f * (1f - p * 0.82f)
                    phase += f / SR
                    sine(phase)
                }
                1 -> n * 0.75f + tri((i - i0) * 190f / SR) * 0.25f
                else -> n
            }
            val v = (out[i] + s * env * vol * 9500f).toInt().coerceIn(-30000, 30000)
            out[i] = v.toShort()
        }
    }

    // 8-bar loop per world: lead motif, chord arpeggio, bass line and drums.
    private fun buildMusic(world: Int): ShortArray {
        val idx = world.coerceIn(0, 4)
        val roots = floatArrayOf(220f, 196f, 174.6f, 207.6f, 164.8f)
        val root = roots[idx]
        val bpms = floatArrayOf(126f, 104f, 142f, 92f, 118f)
        val bpm = bpms[idx]
        val scales = listOf(
            intArrayOf(0, 2, 3, 5, 7, 8, 10, 12),
            intArrayOf(0, 2, 3, 5, 7, 9, 10, 12),
            intArrayOf(0, 1, 3, 5, 7, 8, 10, 12),
            intArrayOf(0, 2, 3, 5, 7, 8, 11, 12),
            intArrayOf(0, 2, 3, 5, 7, 8, 10, 12)
        )
        val scale = scales[idx]
        val motifs = listOf(
            intArrayOf(0, -1, 2, -1, 4, -1, 2, 0, 4, -1, 5, 4, 2, -1, 0, -1, 0, -1, 2, -1, 4, -1, 7, -1, 5, 4, 2, -1, 0, -1, -1, -1),
            intArrayOf(0, 2, -1, 4, -1, 2, 0, -1, 4, -1, 5, -1, 4, 2, 0, -1, 2, -1, 4, -1, 5, -1, 7, 4, -1, 5, -1, 2, 0, -1, 2, -1),
            intArrayOf(0, 0, -1, 1, -1, 3, 0, -1, 5, -1, 3, 1, 0, -1, 3, -1, 0, 0, -1, 1, -1, 3, 5, -1, 7, 5, 3, 1, 0, -1, -1, -1),
            intArrayOf(0, -1, -1, 2, -1, 3, -1, -1, 5, -1, 4, 3, 2, -1, 0, -1, 3, -1, 5, -1, 7, -1, 5, 3, 2, -1, 0, -1, -1, -1, -1, -1),
            intArrayOf(0, 1, -1, 3, -1, 5, -1, 6, 5, -1, 3, -1, 1, 0, -1, -1, 0, 1, 3, -1, 6, -1, 7, 6, 5, 3, 1, -1, 0, -1, -1, -1)
        )
        val motif = motifs[idx]
        val stepSec = 60f / bpm / 4f
        val bars = 8
        val steps = bars * 16
        val out = buf(steps * stepSec)
        fun degFreq(deg: Int, octave: Int): Float {
            val semi = scale[deg.coerceIn(0, scale.size - 1)]
            return root * Math.pow(2.0, semi / 12.0).toFloat() * (if (octave <= 0) 0.5f else 1f)
        }
        for (s in 0 until steps) {
            val t0 = s * stepSec
            val beat = s % 16
            val bar = s / 16
            // lead melody
            val deg = motif[s % motif.size]
            if (deg >= 0) {
                val oct = if ((bar / 2) % 2 == 1) 2 else 1
                val hold = if (motif[(s + 1) % motif.size] < 0 && s % 2 == 0) 1.9f else 0.92f
                addNote(out, t0, stepSec * hold, degFreq(deg, oct) * 2f, 0, if (s % 4 == 0) 0.20f else 0.13f, if (hold > 1f) 0.004f else 0f)
            }
            // chord arpeggio on the off-steps
            if (s % 2 == 0) {
                val ad = intArrayOf(0, 2, 4, 2)[(s / 2) % 4]
                addNote(out, t0, stepSec * 1.6f, degFreq(ad, 1) * 2f, 1, 0.07f)
            }
            // bass every quarter note, always on the beat
            if (s % 4 == 0) {
                val bd = intArrayOf(0, 0, 4, 2)[(s / 4) % 4]
                addNote(out, t0, stepSec * 3.4f, degFreq(bd, -1), 1, 0.34f)
                addNote(out, t0, stepSec * 3.4f, degFreq(bd, -1) * 2f, 3, 0.10f)
            }
            // drums
            if (beat == 0 || beat == 8 || (idx == 2 && beat == 11)) addDrum(out, t0, 0, 0.55f)
            if (beat == 4 || beat == 12) addDrum(out, t0, 1, 0.34f)
            if (s % 2 == 0) addDrum(out, t0, 2, if (beat % 4 == 2) 0.10f else 0.06f)
        }
        return out
    }

    fun startMusic(world: Int) {
        if (!musicOn || musicVol <= 0.001f) return
        if (!musicStop && musicWorld == world) return
        stopMusic()
        musicWorld = world
        musicStop = false
        musicThread = Thread {
            try {
                val pcm = musicCache[world] ?: buildMusic(world).also { musicCache[world] = it }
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
                track.setVolume(0.42f * musicVol)
                currentTrack = track
                track.play()
                while (!musicStop) {
                    var off = 0
                    while (off < pcm.size && !musicStop) {
                        if (musicPaused) {
                            try { Thread.sleep(25) } catch (e: Exception) { }
                            continue
                        }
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
                if (currentTrack === track) currentTrack = null
            } catch (e: Exception) {
                // music is optional
            }
        }
        musicThread?.start()
    }

    // 2.5: silence the looping track while the app is in the background, pick it up on return.
    @Volatile private var musicPaused = false

    fun pauseMusic() {
        musicPaused = true
        try {
            currentTrack?.pause()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun resumeMusic() {
        musicPaused = false
        try {
            if (!musicStop) currentTrack?.play()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun stopMusic() {
        musicStop = true
        musicThread = null
        musicWorld = -1
    }
}
