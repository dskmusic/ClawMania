package com.dskmusic.clawmania.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.art.PhotoCache
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.content.Season
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.data.Reward
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class Mode(val key: String) { CLASSIC("classic"), TIME("time"), CHALLENGE("challenge"), ZEN("zen") }

class WinRecord(val prize: Prize, val shiny: Boolean, val reward: Reward)

class Hud(
    val phase: Phase = Phase.IDLE, val timeLeft: Float = 0f, val timeLimit: Float = 0f, val totalLeft: Float = 0f,
    val grip: Float = -1f, val attemptsLeft: Int = 0, val wins: Int = 0, val remaining: Int = 0,
    val compassion: Float = 0f, val superArmed: Boolean = false, val magnetArmed: Boolean = false,
)

class SessionResult(
    val machine: MachineDef, val mode: Mode, val wins: List<WinRecord>, val coins: Int, val xp: Int, val levelUps: Int,
    val newLevel: Int, val bonus: Int, val attempts: Int, val goalReached: Boolean,
)

class GameViewModel : ViewModel(), EngineListener {
    private val repo get() = ClawManiaApp.repo
    private val audio get() = ClawManiaApp.audio
    private val settings get() = ClawManiaApp.settings

    var engine: Engine? by mutableStateOf(null); private set
    var machine: MachineDef? = null; private set
    var mode: Mode = Mode.CLASSIC; private set
    var loading by mutableStateOf(false); private set
    var hud by mutableStateOf(Hud()); private set
    var celebration by mutableStateOf<WinRecord?>(null); private set
    var over by mutableStateOf(false); private set
    var result by mutableStateOf<SessionResult?>(null); private set
    var powers by mutableStateOf(mapOf("time" to 0, "super" to 0, "magnet" to 0, "shake" to 0)); private set
    var sideView by mutableStateOf(false)
    var tutorialStep by mutableStateOf(-1); private set

    private val wins = ArrayList<WinRecord>()
    private val pendingCelebrations = ArrayDeque<WinRecord>()
    val bursts = ArrayDeque<Int>()
    private var attempts = 0
    private var attemptsLeft = 0
    private var totalLeft = 0f
    private var timeUp = false
    private var failStreak = 0
    private var coins = 0
    private var xp = 0
    private var levelUps = 0
    private var newLevel = 0
    private var usedPowerThisAttempt = false
    private var hudT = 0f
    private var moveAcc = 0f
    private val rng = Random(System.nanoTime())
    var paused = false

    val isTutorial get() = tutorialStep >= 0
    val challengeAttempts = 5
    val challengeGoal = 3
    val timeAttackSeconds = 90

    fun start(m: MachineDef, md: Mode, clawType: Int, forceTutorial: Boolean = false) {
        machine = m; mode = md
        wins.clear(); pendingCelebrations.clear(); bursts.clear()
        attempts = 0; coins = 0; xp = 0; levelUps = 0; newLevel = 0; timeUp = false; usedPowerThisAttempt = false
        attemptsLeft = if (md == Mode.CHALLENGE) challengeAttempts else 0
        totalLeft = if (md == Mode.TIME) timeAttackSeconds.toFloat() else 0f
        celebration = null; over = false; result = null; sideView = false
        tutorialStep = if (forceTutorial || com.dskmusic.clawmania.ui.Tour.step >= 0) 0 else -1
        engine = null
        loading = true
        viewModelScope.launch {
            val spec = withContext(Dispatchers.IO) {
                ClawSpec.of(
                    clawType, repo.clawUp(clawType, "strength"), repo.clawUp(clawType, "speed"), repo.clawUp(clawType, "precision"), m.claw,
                )
            }
            failStreak = withContext(Dispatchers.IO) { repo.stat("fails:${m.id}").toInt() }
            val pool = buildPoolSpec(m)
            // fotos de premios propios
            withContext(Dispatchers.IO) {
                val names = (m.items.mapNotNull { Content.prize(it.id)?.photo }).filter { it.isNotEmpty() }
                names.toSet().forEach { PhotoCache.load(repo.photosDir, it) }
            }
            val e = Engine(m, spec, { buildPool(m, pool) }, this@GameViewModel, Econ.SHINY_CHANCE, System.nanoTime(), 2)
            e.sens = settings.sensitivity
            val tutorial = isTutorial
            e.timeLimit = when {
                tutorial || md == Mode.ZEN -> 0f
                md == Mode.TIME -> (m.time * 0.6f).coerceAtLeast(8f)
                else -> m.time.toFloat()
            }
            e.timeLeft = e.timeLimit
            e.compassion = compassion()
            engine = e
            refreshPowers()
            loading = false
            audio.playMusic(m.id, m.music)
            publishHud()
        }
    }

    private class PoolSpec(val cols: List<String>)

    private fun buildPoolSpec(m: MachineDef) = PoolSpec(m.cols)

    /** Elige los premios de la maquina segun las probabilidades de rareza (y de temporada). */
    private fun buildPool(m: MachineDef, spec: PoolSpec): List<Prize> {
        if (m.items.isNotEmpty()) {
            val out = ArrayList<Prize>()
            m.items.forEach { ic -> val p = Content.prize(ic.id); if (p != null) repeat(ic.n) { out += p } }
            if (out.isEmpty()) out += Content.prizes.take(3)
            out.shuffle(rng)
            return out
        }
        val season = Season.current()
        val all = Content.prizes.filter { it.collection in spec.cols }
        if (all.isEmpty()) return Content.prizes.shuffled(rng).take(m.count)
        val rw = m.rw + List(5) { 1 }
        val out = ArrayList<Prize>()
        repeat(m.count + 12) {
            var r = pickWeighted(rw.take(5).map { it.toFloat() })
            var cand = all.filter { it.rarity == r }
            if (cand.isEmpty()) { r = 0; cand = all.filter { it.rarity == r }.ifEmpty { all } }
            val w = cand.map { p ->
                when {
                    p.season.isEmpty() -> 1f
                    season != null && p.season == season.id -> 4f
                    else -> 0.25f
                }
            }
            out += cand[pickWeighted(w)]
        }
        return out
    }

    private fun pickWeighted(w: List<Float>): Int {
        var t = rng.nextFloat() * w.sum()
        for (i in w.indices) { t -= w[i]; if (t <= 0f) return i }
        return w.lastIndex
    }

    fun compassion(): Float {
        val m = machine ?: return 0f
        return if (failStreak >= m.comp) (0.1f * (failStreak - m.comp + 1)).coerceAtMost(0.4f) else 0f
    }

    private fun refreshPowers() {
        viewModelScope.launch {
            val map = withContext(Dispatchers.IO) { listOf("time", "super", "magnet", "shake").associateWith { repo.powerCount(it).toInt() } }
            powers = map
        }
    }

    // ---------------------------------------------------------------- Bucle
    fun tick(dt: Float) {
        val e = engine ?: return
        if (over) return
        e.update(dt)
        if (mode == Mode.TIME && e.phase != Phase.OVER) {
            totalLeft -= dt
            if (totalLeft <= 0f) { totalLeft = 0f; timeUp = true; if (e.phase == Phase.IDLE) finishSession() }
        }
        audio.motor(e.movingNow)
        if (e.movingNow) {
            moveAcc += dt * 40f
            if (tutorialStep == 0 && moveAcc > 24f) tutorialStep = 1
        }
        hudT += dt
        if (hudT > 0.07f) { hudT = 0f; publishHud() }
    }

    private fun publishHud() {
        val e = engine ?: return
        hud = Hud(
            e.phase, e.timeLeft, e.timeLimit, totalLeft, e.gripShown, attemptsLeft, wins.size, e.remaining,
            compassion(), e.superNext, e.magnetNext,
        )
    }

    fun setInput(x: Float, z: Float) { engine?.let { it.inX = x; it.inZ = z } }

    fun drop() {
        val e = engine ?: return
        if (e.phase != Phase.IDLE || over || celebration != null) return
        if (mode == Mode.CHALLENGE) attemptsLeft--
        attempts++
        e.compassion = compassion()
        e.forceGrab = isTutorial   // en el tutorial siempre se gana un premio (se ve la celebracion)
        e.drop()
        if (tutorialStep in 0..2) tutorialStep = 3
        val m = machine ?: return
        val used = usedPowerThisAttempt
        usedPowerThisAttempt = false
        viewModelScope.launch(Dispatchers.IO) { repo.recordPlay(m, used) }
        publishHud()
    }

    fun toggleCamera() {
        sideView = !sideView
    }

    fun tutorialNext() { if (tutorialStep in 0..1) tutorialStep++ }

    /** Salta el tutorial: se activa el temporizador normal del modo. */
    fun skipTutorial() {
        tutorialStep = -1
        settings.tutorialDone = true
        val e = engine ?: return
        val m = machine ?: return
        e.timeLimit = when (mode) { Mode.ZEN -> 0f; Mode.TIME -> (m.time * 0.6f).coerceAtLeast(8f); else -> m.time.toFloat() }
        e.timeLeft = e.timeLimit
    }

    fun usePower(kind: String) {
        val e = engine ?: return
        if (over || celebration != null) return
        val ok = when (kind) {
            "time" -> e.timeLimit > 0f && e.phase == Phase.IDLE
            "super" -> e.phase == Phase.IDLE && !e.superNext
            "magnet" -> e.phase == Phase.IDLE && !e.magnetNext
            "shake" -> e.phase == Phase.IDLE || e.phase == Phase.WAIT
            else -> false
        }
        if (!ok) return
        viewModelScope.launch {
            val done = withContext(Dispatchers.IO) { repo.usePower(kind).also { if (it) repo.recordPower() } }
            if (done) {
                when (kind) {
                    "time" -> e.addTime(10f)
                    "super" -> e.superNext = true
                    "magnet" -> e.magnetNext = true
                    "shake" -> e.shake()
                }
                usedPowerThisAttempt = true
                audio.sfx("coin")
                refreshPowers()
                publishHud()
            }
        }
    }

    // ---------------------------------------------------------------- Eventos del motor
    override fun cue(name: String, vol: Float) {
        audio.sfx(name, vol)
        when (name) {
            "grab" -> hapticPulse(0.8f, 35)
            "slip" -> hapticPulse(0.5f, 25)
            "fall" -> hapticPulse(0.9f, 60)
            "shake" -> hapticPulse(1f, 120)
            "release" -> hapticPulse(0.4f, 20)
        }
    }

    private fun hapticPulse(s: Float, ms: Long) {
        com.dskmusic.clawmania.util.Haptics.pulse(appContext(), s, ms)
    }

    private fun appContext() = ClawManiaApp.instance

    override fun won(b: Body) {
        val m = machine ?: return
        val md = mode
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { repo.awardPrize(b.prize, m, md.key, b.shiny) }
            val rec = WinRecord(b.prize, b.shiny, r)
            wins += rec
            coins += r.coins; xp += r.xp; levelUps += r.levelUps; if (r.newLevel > 0) newLevel = r.newLevel
            bursts += b.prize.rarity + (if (b.shiny) 1 else 0)
            val sound = "win${b.prize.rarity.coerceIn(0, 4)}"
            audio.sfx(sound)
            if (r.levelUps > 0) audio.sfx("levelup")
            hapticPulse(1f, 150)
            if (celebration == null) celebration = rec else pendingCelebrations.addLast(rec)
            publishHud()
        }
    }

    override fun attemptEnded(won: Boolean) {
        val m = machine ?: return
        val e = engine ?: return
        failStreak = if (won) 0 else failStreak + 1
        val fs = failStreak
        val md = mode.key
        viewModelScope.launch(Dispatchers.IO) {
            if (!won) repo.recordFail(m, md)
            repo.setStat("fails:${m.id}", fs.toLong())
        }
        if (!won) audio.sfx("miss")
        if (tutorialStep in 0..4) tutorialStep = 5   // fin del tutorial: tarjeta final con Aceptar
        val endNow = (mode == Mode.CHALLENGE && attemptsLeft <= 0) || (mode == Mode.TIME && timeUp)
        if (endNow) finishSession() else { e.compassion = compassion(); e.startAttempt() }
        publishHud()
    }

    override fun refilled() { publishHud() }

    fun dismissCelebration() {
        celebration = pendingCelebrations.removeFirstOrNull()
        if (celebration == null && pendingFinish) { pendingFinish = false; buildResult() }
    }

    private var pendingFinish = false

    private fun finishSession() {
        val e = engine
        e?.phase = Phase.OVER
        over = true
        audio.motor(false)
        if (celebration != null || pendingCelebrations.isNotEmpty()) pendingFinish = true else buildResult()
    }

    /** El jugador sale (menu de pausa): se cierra la sesion y se muestra el resumen. */
    fun leave() {
        if (over && result != null) return
        engine?.phase = Phase.OVER
        over = true
        audio.motor(false)
        celebration = null; pendingCelebrations.clear()
        buildResult()
    }

    private fun buildResult() {
        val m = machine ?: return
        var bonus = 0
        val reached = mode == Mode.CHALLENGE && wins.size >= challengeGoal
        if (reached && !m.custom) {
            bonus = 150
            viewModelScope.launch(Dispatchers.IO) { repo.addCoins(bonus) }
        }
        result = SessionResult(m, mode, wins.toList(), coins + bonus, xp, levelUps, newLevel, bonus, attempts, reached)
    }

    override fun onCleared() { ClawManiaApp.audio.motor(false) }
}
