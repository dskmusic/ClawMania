package com.dskmusic.clawmania.audio

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.SoundPool
import com.dskmusic.clawmania.content.MusicDef
import com.dskmusic.clawmania.data.Settings
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** Sintesis de sonidos y musica originales (sin ficheros de audio ni derechos de autor). */
object Synth {
    const val SR = 22050

    /** Ondas suavizadas (pocos armonicos, sin aristas) para un sonido calido y no tan "pixel". */
    private fun wave(kind: String, ph: Double): Double {
        val x = ph - kotlin.math.floor(ph)
        val w = 2.0 * PI * x
        return when (kind) {
            "square" -> (sin(w) + 0.22 * sin(3 * w) + 0.07 * sin(5 * w)) / 1.15
            "pulse" -> (sin(w) + 0.3 * sin(2 * w) + 0.12 * sin(4 * w)) / 1.3
            "saw" -> (sin(w) + 0.38 * sin(2 * w) + 0.18 * sin(3 * w)) / 1.4
            "triangle" -> 0.75 * (4.0 * abs(x - 0.5) - 1.0) + 0.25 * sin(w)
            else -> sin(w)
        }
    }

    fun midiHz(n: Int): Double = 440.0 * 2.0.pow((n - 69) / 12.0)

    private fun env(i: Int, n: Int, atk: Int, rel: Int): Float {
        val a = if (i < atk) i / atk.toFloat() else 1f
        val r = if (i > n - rel) (n - i) / rel.toFloat() else 1f
        return min(a, r).coerceIn(0f, 1f)
    }

    /** Nota con glissando de [f0] a [f1] Hz. */
    fun glide(f0: Double, f1: Double, dur: Double, kind: String = "square", vol: Float = 0.5f, vib: Double = 0.0): FloatArray {
        val n = (dur * SR).toInt()
        val out = FloatArray(n)
        var ph = 0.0
        for (i in 0 until n) {
            val t = i / n.toDouble()
            val f = (f0 + (f1 - f0) * t) * (1.0 + vib * sin(2 * PI * 9.0 * i / SR))
            ph += f / SR
            out[i] = (wave(kind, ph) * vol * env(i, n, 330, (n * 0.55).toInt().coerceAtLeast(200))).toFloat()
        }
        return out
    }

    fun noise(dur: Double, vol: Double = 0.4, decay: Double = 6.0, seed: Int = 1): FloatArray {
        val n = (dur * SR).toInt()
        val r = Random(seed)
        return FloatArray(n) { i -> ((r.nextFloat() * 2f - 1f) * vol.toFloat() * exp(-decay * i / n.toDouble()).toFloat()) }
    }

    fun concat(vararg parts: FloatArray): FloatArray {
        val out = FloatArray(parts.sumOf { it.size })
        var o = 0
        for (p in parts) { p.copyInto(out, o); o += p.size }
        return out
    }

    fun silence(dur: Double) = FloatArray((dur * SR).toInt())

    fun mix(into: FloatArray, src: FloatArray, at: Int, gain: Float = 1f) {
        for (i in src.indices) { val j = at + i; if (j in into.indices) into[j] += src[i] * gain }
    }

    fun toPcm(src: FloatArray): ShortArray {
        // filtro paso bajo suave: quita el "siseo" y el aire de 8 bits
        val x = FloatArray(src.size)
        var y = 0f
        for (i in src.indices) { y += 0.42f * (src[i] - y); x[i] = y }
        var peak = 0.001f
        for (v in x) peak = max(peak, abs(v))
        val g = if (peak > 0.95f) 0.95f / peak else 1f
        return ShortArray(x.size) { (x[it] * g * 32767f).toInt().coerceIn(-32768, 32767).toShort() }
    }

    fun wav(pcm: ShortArray): ByteArray {
        val bb = ByteBuffer.allocate(44 + pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        bb.put("RIFF".toByteArray()); bb.putInt(36 + pcm.size * 2); bb.put("WAVE".toByteArray())
        bb.put("fmt ".toByteArray()); bb.putInt(16); bb.putShort(1); bb.putShort(1); bb.putInt(SR); bb.putInt(SR * 2); bb.putShort(2); bb.putShort(16)
        bb.put("data".toByteArray()); bb.putInt(pcm.size * 2)
        pcm.forEach { bb.putShort(it) }
        return bb.array()
    }

    private fun arp(notes: List<Int>, step: Double, kind: String = "square", vol: Float = 0.45f): FloatArray =
        concat(*notes.map { glide(midiHz(it), midiHz(it), step, kind, vol) }.toTypedArray())

    /** Campana suave: fundamental + parciales inarmonicos que se apagan rapido. */
    fun bell(f: Double, dur: Double, vol: Float = 0.4f): FloatArray {
        val n = (dur * SR).toInt()
        val out = FloatArray(n)
        for (i in 0 until n) {
            val t = i / SR.toDouble()
            val e = exp(-t * 5.0) * min(1.0, i / 120.0)
            val s = sin(2 * PI * f * t) + 0.35 * sin(2 * PI * f * 2.76 * t) * exp(-t * 4.0) + 0.15 * sin(2 * PI * f * 5.4 * t) * exp(-t * 9.0)
            out[i] = (s * e * vol).toFloat()
        }
        return out
    }

    /** Notas de campana encadenadas (se solapan al apagarse). */
    private fun bells(notes: List<Int>, step: Double, vol: Float = 0.4f, tail: Double = 0.7): FloatArray {
        val out = FloatArray(((step * (notes.size - 1) + tail) * SR).toInt())
        notes.forEachIndexed { k, n -> mix(out, bell(midiHz(n), tail, vol), (k * step * SR).toInt()) }
        return out
    }

    /** Efectos de sonido por nombre (sintetizados, suaves). Se pueden sustituir con ficheros en assets/sounds/sfx. */
    fun sfx(): Map<String, FloatArray> = mapOf(
        // zumbido grave en bucle: ciclos enteros en 0.25 s para que no haya clic al repetirse
        "motor" to FloatArray((0.25 * SR).toInt()) { i ->
            val t = i / SR.toDouble()
            ((sin(2 * PI * 52.0 * t) * 0.10 + sin(2 * PI * 104.0 * t) * 0.05) * (0.8 + 0.2 * sin(2 * PI * 12.0 * t))).toFloat()
        },
        "descend" to glide(520.0, 300.0, 0.5, "sine", 0.28f),
        "close" to concat(noise(0.05, 0.3, 38.0, 3), silence(0.07), noise(0.05, 0.3, 38.0, 4)),
        "grab" to bells(listOf(67, 74), 0.09, 0.35f),
        "slip" to glide(700.0, 220.0, 0.55, "sine", 0.3f, 0.02),
        "release" to glide(320.0, 520.0, 0.1, "sine", 0.3f),
        "fall" to concat(glide(440.0, 160.0, 0.3, "sine", 0.3f), noise(0.12, 0.25, 18.0, 7)),
        "miss" to bells(listOf(55, 50), 0.16, 0.3f, 0.5),
        "button" to glide(880.0, 880.0, 0.04, "sine", 0.22f),
        "coin" to bells(listOf(86, 93), 0.07, 0.3f, 0.5),
        "refill" to glide(220.0, 620.0, 0.45, "sine", 0.22f, 0.01),
        "shake" to noise(0.5, 0.28, 2.5, 9),
        "win0" to bells(listOf(72, 76, 79), 0.1, 0.35f),
        "win1" to bells(listOf(72, 76, 79, 84), 0.1, 0.35f),
        "win2" to bells(listOf(67, 72, 76, 79, 84, 88), 0.09, 0.35f, 0.9),
        "win3" to bells(listOf(60, 64, 67, 72, 76, 79, 84, 88), 0.085, 0.35f, 1.2),
        "win4" to bells(listOf(60, 63, 67, 70, 72, 75, 79, 82, 84, 87, 91, 96), 0.07, 0.33f, 1.5),
        "levelup" to bells(listOf(65, 69, 72, 77, 81), 0.11, 0.35f, 1.1),
    )

    /**
     * Grito propio de cada premio (tipo "pokemon"), determinista segun su id: 1 a 3 silabas suaves con
     * contornos de tono distintos. Lo grande suena mas grave y la rareza anade un brillo final.
     */
    fun cry(seed: Int, size: Float, rarity: Int): ShortArray {
        val r = Random(seed)
        val base = (330.0 + r.nextInt(0, 480)) / size.coerceIn(0.7f, 1.5f).toDouble().pow(0.6)
        val kind = if (r.nextBoolean()) "sine" else "triangle"
        val syll = 1 + r.nextInt(0, 3)
        val parts = ArrayList<FloatArray>()
        repeat(syll) { s ->
            val dur = 0.09 + r.nextDouble() * 0.15
            val vib = r.nextDouble() * 0.06
            val lvl = base * (0.9 + 0.35 * r.nextDouble()) * (1.0 + 0.12 * s)
            when (r.nextInt(5)) {
                0 -> parts += glide(lvl * 0.8, lvl * 1.35, dur, kind, 0.4f, vib)              // sube
                1 -> parts += glide(lvl * 1.3, lvl * 0.75, dur, kind, 0.4f, vib)              // baja
                2 -> { parts += glide(lvl * 0.8, lvl * 1.4, dur * 0.5, kind, 0.4f, vib); parts += glide(lvl * 1.4, lvl * 0.9, dur * 0.6, kind, 0.4f, vib) }  // arco
                3 -> parts += glide(lvl, lvl * 1.02, dur * 1.3, kind, 0.4f, 0.05 + vib)     // trino
                else -> { parts += glide(lvl, lvl, dur * 0.45, kind, 0.4f); parts += glide(lvl * 1.25, lvl * 1.25, dur * 0.45, kind, 0.4f) }  // dos notas
            }
            parts += silence(0.025)
        }
        var out = concat(*parts.toTypedArray())
        if (rarity >= 2) {
            val tail = bell(base * 2.0, 0.45, 0.18f)
            val big = FloatArray(out.size + tail.size / 2)
            out.copyInto(big)
            mix(big, tail, out.size / 2)
            out = big
        }
        return toPcm(out)
    }

    // ------------------------------------------------------------ musica
    private val scales = mapOf(
        "major" to intArrayOf(0, 2, 4, 5, 7, 9, 11), "minor" to intArrayOf(0, 2, 3, 5, 7, 8, 10),
        "pentatonic" to intArrayOf(0, 2, 4, 7, 9), "dorian" to intArrayOf(0, 2, 3, 5, 7, 9, 10), "harmonic" to intArrayOf(0, 2, 3, 5, 7, 8, 11),
    )

    private fun degreeNote(root: Int, scale: IntArray, deg: Int): Int {
        val n = scale.size
        val oct = Math.floorDiv(deg, n)
        return root + oct * 12 + scale[Math.floorMod(deg, n)]
    }

    /** Nota pulsada suave (tipo marimba/piano electrico): fundamental + armonicos que se apagan antes. */
    private fun pluck(f: Double, dur: Double, vol: Float, bright: Double, decay: Double, odd: Boolean = false): FloatArray {
        val n = (dur * SR).toInt()
        val out = FloatArray(n)
        for (i in 0 until n) {
            val t = i / SR.toDouble()
            val h2 = if (odd) sin(2 * PI * f * 3.0 * t) else sin(2 * PI * f * 2.0 * t)
            val s = sin(2 * PI * f * t) + bright * 0.5 * h2 * exp(-t * decay * 1.8) + bright * 0.18 * sin(2 * PI * f * 4.0 * t) * exp(-t * decay * 3.0)
            out[i] = (s * exp(-t * decay) * min(1.0, i / 150.0) * min(1.0, (n - i) / 400.0) * vol).toFloat()
        }
        return out
    }

    /** Colchon de acorde: seno con dos voces ligeramente desafinadas, ataque y cola lentos. */
    private fun pad(f: Double, dur: Double, vol: Float): FloatArray {
        val n = (dur * SR).toInt()
        val ramp = 0.55 * SR
        return FloatArray(n) { i ->
            val t = i / SR.toDouble()
            val s = sin(2 * PI * f * t) + 0.7 * sin(2 * PI * f * 1.004 * t) + 0.25 * sin(2 * PI * f * 2.0 * t)
            (s * min(1.0, i / ramp) * min(1.0, (n - i) / ramp) * vol).toFloat()
        }
    }

    /** Cancion de 32 compases (4 secciones, A B A B') con acordes, arpegio, bajo, batería suave y melodia por frases. */
    fun music(def: MusicDef): ShortArray {
        val sc = scales[def.scale] ?: scales.getValue("major")
        val n = sc.size
        val rng = Random(def.seed)
        val beat = 60.0 / def.tempo
        val eighth = beat / 2.0
        val bars = 32
        val total = (bars * 4 * beat * SR).toInt()
        val out = FloatArray(total)
        val pool = listOf(listOf(0, 4, 5, 3), listOf(0, 5, 3, 4), listOf(0, 3, 4, 0), listOf(5, 3, 0, 4), listOf(0, 2, 5, 4), listOf(0, 4, 3, 4))
        val ia = rng.nextInt(pool.size)
        var ib = rng.nextInt(pool.size - 1); if (ib >= ia) ib++
        val progs = listOf(pool[ia], pool[ib], pool[ia], pool[ib])
        val rhythms = listOf(intArrayOf(4, 2, 2), intArrayOf(2, 2, 4), intArrayOf(3, 1, 2, 2), intArrayOf(2, 2, 2, 2), intArrayOf(6, 2), intArrayOf(2, 1, 1, 4), intArrayOf(1, 1, 2, 4))
        val bright = when (def.wave) { "saw" -> 0.9; "square", "pulse" -> 0.6; else -> 0.3 }
        val odd = def.wave == "pulse"
        val arps = listOf(intArrayOf(0, 1, 2, 1, 0, 1, 2, 1), intArrayOf(0, 2, 1, 2, 0, 2, 1, 2), intArrayOf(0, 1, 2, 3, 2, 1, 2, 1))

        fun chordTone(chord: Int, near: Int): Int {
            var best = chord; var bd = 99
            for (oct in -1..2) for (c in intArrayOf(chord, chord + 2, chord + 4)) { val v = c + oct * n; val d = abs(v - near); if (d < bd) { bd = d; best = v } }
            return best
        }
        // melodia: 8 compases por seccion; frase de 4 compases, repetida con un final distinto (pregunta/respuesta)
        fun genBar(chord: Int, start: Int, last: Boolean, bar: Int, ev: ArrayList<IntArray>): Int {
            var cur = start
            var pos = 0
            val rh = rhythms[rng.nextInt(rhythms.size)]
            for ((k, len) in rh.withIndex()) {
                val end = k == rh.size - 1
                if (!(k == 0) && !end && rng.nextFloat() < 0.14f) { pos += len; continue }
                cur = if (end) chordTone(if (last) 0 else chord, cur) else (cur + rng.nextInt(-2, 3)).coerceIn(n - 3, 2 * n)
                ev.add(intArrayOf(bar, pos, len, cur))
                pos += len
            }
            return cur
        }
        val melodies = List(2) { s ->
            val prog = progs[s]
            val ev = ArrayList<IntArray>()
            var cur = chordTone(prog[0], n + 1)
            for (b in 0 until 4) cur = genBar(prog[b], cur, false, b, ev)
            for (b in 0 until 3) ev.filter { it[0] == b }.forEach { ev.add(intArrayOf(b + 4, it[1], it[2], it[3])) }
            genBar(prog[3], cur, true, 7, ev)
            ev
        }

        for (gb in 0 until bars) {
            val s = gb / 8
            val b8 = gb % 8
            val chord = progs[s][gb % 4]
            val t0 = gb * 4 * beat
            val at0 = (t0 * SR).toInt()
            val tri = intArrayOf(chord, chord + 2, chord + 4, chord + 7)
            // colchon
            for (k in 0 until 3) mix(out, pad(midiHz(degreeNote(def.root - 12, sc, tri[k])), 4 * beat + 0.5, 0.06f), at0)
            // arpegio
            val arp = arps[(s + ia) % arps.size]
            for (st in 0 until 8) {
                val vv = if (st % 4 == 0) 0.13f else 0.095f
                mix(out, pluck(midiHz(degreeNote(def.root, sc, tri[arp[st]])), 0.55, vv, 0.4, 6.0), at0 + (st * eighth * SR).toInt())
            }
            // bajo
            val bass = fun(beatPos: Double, deg: Int, len: Double) { mix(out, pluck(midiHz(degreeNote(def.root - 24, sc, deg)), len, 0.34f, 0.2, 3.5), at0 + (beatPos * beat * SR).toInt()) }
            bass(0.0, chord, beat * 1.6)
            if (b8 % 2 == 0) { bass(2.0, chord, beat * 1.2); bass(3.5, chord + 4, beat * 0.5) } else { bass(1.5, chord + 4, beat * 0.5); bass(2.0, chord + 7, beat * 1.0); bass(3.0, chord + 4, beat * 0.8) }
            // bateria suave
            val drums = when (s) { 0 -> b8 >= 4; 3 -> b8 < 6; else -> true }
            if (drums) {
                for (st in 0 until 8) mix(out, noise(0.035, 0.3, 45.0, gb * 8 + st), at0 + (st * eighth * SR).toInt(), if (st % 2 == 1) 0.22f else 0.12f)
                mix(out, kick(), at0, 0.6f); mix(out, kick(), at0 + (2 * beat * SR).toInt(), 0.5f)
                if (s in 1..2 && b8 % 2 == 1) mix(out, kick(), at0 + (3.5 * beat * SR).toInt(), 0.4f)
                if (s in 1..2) { mix(out, noise(0.16, 0.4, 12.0, gb), at0 + (beat * SR).toInt(), 0.3f); mix(out, noise(0.16, 0.4, 12.0, gb + 99), at0 + (3 * beat * SR).toInt(), 0.3f) }
            }
            // melodia
            val melOn = when (s) { 0 -> b8 >= 4; 3 -> b8 < 6; else -> true }
            if (melOn) for (e in melodies[s % 2]) if (e[0] == b8) {
                val f = midiHz(degreeNote(def.root, sc, e[3]))
                mix(out, pluck(f, (e[2] * eighth * 1.7).coerceAtLeast(0.35), 0.27f, bright, 3.6, odd), at0 + (e[1] * eighth * SR).toInt())
            }
        }
        // ecos suaves
        val dl = (beat * 0.75 * SR).toInt()
        for (i in dl until total) out[i] += out[i - dl] * 0.26f
        val d2 = (beat * 1.5 * SR).toInt()
        for (i in d2 until total) out[i] += out[i - d2] * 0.12f
        // fundidos de 20 ms en los extremos para que el bucle no haga clic
        for (i in 0 until 440) { val g = i / 440f; out[i] *= g; out[total - 1 - i] *= g }
        return toPcm(out)
    }

    private fun kick(): FloatArray {
        val n = (0.14 * SR).toInt()
        var ph = 0.0
        return FloatArray(n) { i ->
            val t = i / n.toDouble()
            ph += (110.0 - 80.0 * t) / SR
            (sin(2 * PI * ph) * exp(-5.0 * t) * 0.8).toFloat()
        }
    }
}

/**
 * Reproduce efectos (SoundPool) y musica en bucle segun los ajustes.
 * Si existe un fichero propio en assets/sounds/ (ogg, mp3, wav o m4a) se usa ese; si no, el sonido sintetizado.
 *   assets/sounds/sfx/<nombre>.ogg   (motor, descend, close, grab, slip, release, fall, miss, button, coin, refill, shake, win0..win4, levelup)
 *   assets/sounds/music/<clave>.ogg  (menu, o el id de cada maquina: m_plush, m_orbit, ...)
 */
class AudioEngine(private val ctx: Context, private val settings: Settings) {
    private val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val pool = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build()
    private val ids = HashMap<String, Int>()
    @Volatile var ready = false
    private var motorStream = 0
    private var motorOn = false
    private var track: AudioTrack? = null
    private var player: MediaPlayer? = null
    private var currentKey: String? = null
    private var paused = false
    /** Pausa pedida por el usuario (notificacion): se respeta aunque la app vuelva a primer plano. */
    @Volatile var userPaused = false
    @Volatile var currentTitle: String? = null
    @Volatile var onChange: (() -> Unit)? = null
    val isPlaying: Boolean get() = !userPaused && musicOn && (player?.isPlaying == true || track?.playState == AudioTrack.PLAYSTATE_PLAYING)
    private val musicCache = LinkedHashMap<String, ShortArray>()
    @Volatile private var wanted: String? = null

    private fun openAsset(base: String): AssetFileDescriptor? {
        for (ext in listOf("ogg", "mp3", "wav", "m4a")) {
            val a = runCatching { ctx.assets.openFd("sounds/$base.$ext") }.getOrNull()
            if (a != null) return a
        }
        return null
    }

    init {
        Thread {
            runCatching {
                val dir = File(ctx.cacheDir, "sfx").also { it.mkdirs() }
                for ((name, data) in Synth.sfx()) {
                    val own = openAsset("sfx/$name")
                    if (own != null) {
                        ids[name] = pool.load(own, 1)
                        own.close()
                    } else {
                        val f = File(dir, "$name.wav")
                        f.writeBytes(Synth.wav(Synth.toPcm(data)))
                        ids[name] = pool.load(f.path, 1)
                    }
                }
                ready = true
            }
        }.start()
    }

    private val sfxOn get() = settings.audioMode == 0 || settings.audioMode == 2
    private val musicOn get() = settings.audioMode == 0 || settings.audioMode == 1

    fun sfx(name: String, vol: Float = 1f) {
        if (!ready || !sfxOn) return
        val id = ids[name] ?: return
        val v = (settings.sfxVol * vol).coerceIn(0f, 1f)
        pool.play(id, v, v, 1, 0, 1f)
    }

    fun motor(on: Boolean) {
        if (!ready) return
        if (on && sfxOn && !motorOn) {
            val id = ids["motor"] ?: return
            val v = settings.sfxVol * 0.5f
            motorStream = pool.play(id, v, v, 1, -1, 1f)
            motorOn = true
        } else if ((!on || !sfxOn) && motorOn) {
            pool.stop(motorStream); motorOn = false
        }
    }

    private val queues = HashMap<String, ArrayDeque<String>>()
    // La ultima pista se guarda entre arranques: al abrir la app nunca empieza por la misma que sono la vez anterior
    // (con 2 pistas se alternan; con mas, barajado sin repetir).
    private val musicPrefs by lazy { ctx.getSharedPreferences("music_state", Context.MODE_PRIVATE) }
    private var lastTrack: String? = null
        get() = field ?: musicPrefs.getString("last", null).also { field = it }
        set(v) { field = v; musicPrefs.edit().putString("last", v).apply() }

    /** Pistas incluidas: los audios sueltos en assets/sounds/music (sin subcarpetas). */
    val bundled: List<String> by lazy { bundledTracks() }

    fun bundledTracks(): List<String> = runCatching {
        val ok = listOf(".ogg", ".mp3", ".wav", ".m4a")
        ctx.assets.list("sounds/music").orEmpty().filter { n -> ok.any { n.lowercase().endsWith(it) } }.sorted()
    }.getOrDefault(emptyList())

    /** Siguiente pista de la lista barajada: no se repite ninguna hasta agotar todas. */
    private fun nextTrack(group: String, all: List<String>): String {
        val q = queues.getOrPut(group) { ArrayDeque() }
        q.removeAll { it !in all }
        if (q.isEmpty()) {
            val s = all.shuffled().toMutableList()
            if (s.size > 1 && s[0] == lastTrack) s.add(s.removeAt(0))   // que no coincida la ultima con la primera
            q.addAll(s)
        }
        return q.removeFirst().also { lastTrack = it }
    }

    /**
     * Musica de fondo. Prioridad: fichero suelto music/<clave>.ext, luego la lista de la carpeta
     * music/<clave>/ o music/menu|game/ (aleatoria, sin repetir hasta agotarla) y, si no hay nada, el bucle sintetizado.
     */
    /** Musica unica para menu y juego: lista aleatoria sin repetir con los audios de assets/sounds/music. Una maquina propia puede traer su audio. */
    fun playMusic(key: String, def: MusicDef) {
        val own = def.file.isNotBlank()
        val tracks = bundled
        val k = if (own) "own:" + def.file else if (tracks.isNotEmpty()) "bgm" else key
        if (currentKey == k && (track != null || player != null)) { applyVolume(); if (!paused) resume(); return }
        wanted = k
        Thread {
            if (own) {
                val afd = if (def.file.startsWith("asset:")) runCatching { ctx.assets.openFd("sounds/music/" + def.file.removePrefix("asset:")) }.getOrNull()
                else java.io.File(ctx.filesDir, "music/${def.file}").takeIf { it.isFile }?.let { f ->
                    runCatching { AssetFileDescriptor(android.os.ParcelFileDescriptor.open(f, android.os.ParcelFileDescriptor.MODE_READ_ONLY), 0, AssetFileDescriptor.UNKNOWN_LENGTH) }.getOrNull()
                }
                if (afd != null) { if (wanted == k) startPlayer(k, afd, loop = true) else afd.close(); return@Thread }
            }
            if (tracks.isNotEmpty()) {
                if (wanted == k) playNext(k, "bgm", tracks)
                return@Thread
            }
            val pcm = synchronized(musicCache) { musicCache[key] } ?: Synth.music(def).also {
                synchronized(musicCache) { musicCache[key] = it; if (musicCache.size > 4) musicCache.remove(musicCache.keys.first()) }
            }
            if (wanted != k) return@Thread
            startTrack(k, pcm)
        }.start()
    }

    /** Hay varias canciones en la lista general: se puede saltar a la siguiente. */
    fun canSkip(): Boolean = bundled.size > 1

    /** Nombre de archivo -> titulo legible: sin extension ni guiones/subguiones, conservando el resto de la puntuacion. */
    fun titleOf(file: String): String = file.substringBeforeLast('.').replace(Regex("[_-]+"), " ").replace(Regex("\\s+"), " ").trim()

    /** Salta a la siguiente cancion de la lista (no hace nada si suena el audio propio de una maquina). Devuelve su titulo. */
    fun skip(): String? {
        if (!canSkip() || currentKey != "bgm") return null
        userPaused = false
        val f = nextTrack("bgm", bundled)
        Thread { playFile("bgm", "bgm", bundled, f) }.start()
        return titleOf(f)
    }

    private fun playNext(key: String, group: String, files: List<String>) {
        if (wanted != key) return
        playFile(key, group, files, nextTrack(group, files))
    }

    private fun playFile(key: String, group: String, files: List<String>, f: String) {
        if (wanted != key) return
        val afd = runCatching { ctx.assets.openFd("sounds/music/$f") }.getOrNull() ?: return
        currentTitle = titleOf(f)
        startPlayer(key, afd, loop = false) { Thread { playNext(key, group, files) }.start() }
    }

    private fun stopCurrent() {
        track?.let { it.stop(); it.release() }; track = null
        player?.let { it.stop(); it.release() }; player = null
    }

    @Synchronized
    private fun startPlayer(key: String, afd: AssetFileDescriptor, loop: Boolean, onEnd: (() -> Unit)? = null) {
        runCatching {
            stopCurrent()
            val mp = MediaPlayer()
            mp.setAudioAttributes(attrs)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.isLooping = loop
            if (onEnd != null) mp.setOnCompletionListener { onEnd() }
            mp.prepare()
            player = mp
            currentKey = key
            applyVolume()
            if (!paused && !userPaused && musicOn) mp.start()
            onChange?.invoke()
        }
    }

    @Synchronized
    private fun startTrack(key: String, pcm: ShortArray) {
        runCatching {
            stopCurrent()
            val t = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(Synth.SR).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            t.write(pcm, 0, pcm.size)
            t.setLoopPoints(0, pcm.size, -1)
            track = t
            currentKey = key
            applyVolume()
            if (!paused && !userPaused && musicOn) t.play()
        }
    }

    /** Play/pausa del usuario (controles de la notificacion). */
    fun togglePlay() {
        userPaused = !userPaused
        if (userPaused) runCatching { track?.pause(); player?.pause() } else applyVolume()
        onChange?.invoke()
    }

    fun applyVolume() {
        runCatching {
            val v = (settings.musicVol * 0.8f).coerceIn(0f, 1f)
            val t = track; val p = player
            if (!musicOn) {
                if (t != null && t.playState == AudioTrack.PLAYSTATE_PLAYING) t.pause()
                if (p != null && p.isPlaying) p.pause()
            } else {
                t?.setVolume(v); p?.setVolume(v, v)
                if (!paused && !userPaused) {
                    if (t != null && t.playState != AudioTrack.PLAYSTATE_PLAYING) t.play()
                    if (p != null && !p.isPlaying) p.start()
                }
            }
        }
        if (!sfxOn) motor(false)
    }

    private val cryCache = HashMap<String, ShortArray>()
    private var cryTrack: AudioTrack? = null

    /** Grito de un premio. Fichero propio opcional en assets/sounds/cry/<id>.ogg (los ":" del id pasan a "_"). */
    fun cry(prizeId: String, size: Float, rarity: Int) {
        if (!sfxOn) return
        Thread {
            val own = openAsset("cry/" + prizeId.replace(':', '_'))
            if (own != null) { playOwnCry(own); return@Thread }
            val pcm = synchronized(cryCache) { cryCache.getOrPut(prizeId) { Synth.cry(prizeId.hashCode(), size, rarity) } }
            playCry(pcm)
        }.start()
    }

    @Synchronized
    private fun playCry(pcm: ShortArray) {
        runCatching {
            cryTrack?.let { it.stop(); it.release() }
            val t = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(Synth.SR).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            t.write(pcm, 0, pcm.size)
            t.setVolume(settings.sfxVol.coerceIn(0f, 1f))
            t.play()
            cryTrack = t
        }
    }

    private fun playOwnCry(afd: AssetFileDescriptor) {
        runCatching {
            val mp = MediaPlayer()
            mp.setAudioAttributes(attrs)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setVolume(settings.sfxVol, settings.sfxVol)
            mp.setOnCompletionListener { it.release() }
            mp.prepare()
            mp.start()
        }
    }

    @Synchronized fun pause() { paused = true; motor(false); runCatching { track?.pause(); player?.pause() } }
    @Synchronized fun resume() { paused = false; applyVolume() }
    fun stopMusic() { wanted = null; runCatching { track?.pause(); player?.pause() }; currentKey = null }
    fun release() { runCatching { stopCurrent(); cryTrack?.release() }; pool.release() }
}
