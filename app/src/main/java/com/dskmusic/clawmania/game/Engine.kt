package com.dskmusic.clawmania.game

import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.content.Prize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class Phase { IDLE, DESCEND, CLOSE, ASCEND, RETURN, RELEASE, WAIT, OVER }

/** Estadisticas de la garra ya resueltas (tipo + mejoras). */
class ClawSpec(val fingers: Int, val strength: Float, val speed: Float, val precision: Float, val reach: Float) {
    companion object {
        fun of(type: Int, upStrength: Int, upSpeed: Int, upPrecision: Int, machineClaw: Float = 1f): ClawSpec {
            val baseS = when (type) { 2 -> 0.85f; 4 -> 1.2f; else -> 1f }
            val baseV = when (type) { 2 -> 1.15f; 4 -> 0.85f; else -> 1f }
            val reach = when (type) { 2 -> 17f; 4 -> 13.5f; else -> 15f }
            return ClawSpec(type.coerceIn(2, 4), baseS * (1f + 0.12f * upStrength) * machineClaw, baseV * (1f + 0.1f * upSpeed), 1f + 0.15f * upPrecision, reach)
        }
    }
}

class Body(
    val id: Int, val prize: Prize, var x: Float, var y: Float, var z: Float, val r: Float, val mass: Float, val shiny: Boolean,
) {
    var vx = 0f; var vy = 0f; var vz = 0f
    var roll = 0f
    var spin = 0f
    var held = false
    /** Segundos durante los que la garra no empuja este premio (acaba de soltarse). */
    var ghost = 0f
    /** Ya cayo por el hueco: baja por el cajon sin chocar con nada y sin salirse de el. */
    var inChute = false
    var removed = false
    var calm = 0f
}

interface EngineListener {
    fun cue(name: String, vol: Float = 1f)
    fun won(b: Body)
    fun attemptEnded(won: Boolean)
    fun refilled()
}

/** Fisica 3D con esferas (x ancho, y altura, z profundidad hacia la camara), cable de Verlet y garra con maquina de estados. */
class Engine(
    val machine: MachineDef,
    val claw: ClawSpec,
    private val spawnList: () -> List<Prize>,
    private val listener: EngineListener,
    private val shinyChance: Float,
    seed: Long,
    var substeps: Int = 2,
) {
    val W = machine.w
    val D = machine.d
    val H = machine.h
    val hw = W * machine.hole
    val hd = D * machine.hole * 1.15f
    val hr = 9f
    val fl = 14f                      // largo de los dedos
    val restLen = 20f
    private val rng = Random(seed)
    private val G = 520f * machine.grav
    private val fixedDt = 1f / 120f

    val bodies = ArrayList<Body>()
    private var nextId = 1
    private var initialCount = 0

    // Carriage + cable
    var cx = W * 0.62f
    var cz = D * 0.45f
    private var cvx = 0f
    private var cvz = 0f
    var inX = 0f
    var inZ = 0f
    val N = 7
    val px = FloatArray(N); val py = FloatArray(N); val pz = FloatArray(N)
    private val qx = FloatArray(N); private val qy = FloatArray(N); private val qz = FloatArray(N)
    var cableLen = restLen
    var closeAmt = 0f
    var phase = Phase.IDLE
    var headVx = 0f; var headVz = 0f

    // Attempt state
    var timeLimit = machine.time.toFloat()      // 0 = sin limite
    var timeLeft = timeLimit
    var held: Body? = null
    private var slipAt = 0f
    private var liftT = 0f
    private var success = false
    private var phaseT = 0f
    private var winsThisAttempt = 0
    var forceGrab = false                         // tutorial: el agarre siempre sale bien
    var compassion = 0f                           // probabilidad extra por fallos seguidos
    var superNext = false
    var magnetNext = false
    private var magnetOn = false
    private var superOn = false
    var sens = 1f
    var shakeT = 0f

    // Info para la interfaz
    var gripShown = -1f
    var gripTarget: Body? = null
    var lastGripRoll = -1f
    private var hudT = 0f
    var movingNow = false
    var autoDropped = false

    init {
        for (i in 0 until N) { px[i] = cx; py[i] = H - i * restLen / (N - 1); pz[i] = cz; qx[i] = px[i]; qy[i] = py[i]; qz[i] = pz[i] }
        fillMachine(machine.count, presim = true)
    }

    val headX get() = px[N - 1]
    val headY get() = py[N - 1]
    val headZ get() = pz[N - 1]
    val inHoleRect get() = false

    fun holeCenterX() = hw * 0.5f
    fun holeCenterZ() = D - hd * 0.5f

    // ---------------------------------------------------------------- Contenido
    private fun fillMachine(n: Int, presim: Boolean) {
        val list = spawnList()
        for (i in 0 until n) {
            val p = list.getOrNull(i) ?: list.randomOrNull(rng) ?: break
            spawn(p, presim)
        }
        if (presim) {
            initialCount = bodies.size
            repeat(480) { stepWorld(fixedDt) }
            bodies.forEach { it.vx = 0f; it.vy = 0f; it.vz = 0f; it.roll = rng.nextFloat() * 0.6f - 0.3f }
        }
    }

    private fun spawn(p: Prize, presim: Boolean): Body {
        val r = 8f * p.size
        val mass = max(0.3f, p.weight * p.size * p.size * p.size)
        var x: Float; var z: Float
        var tries = 0
        do {
            x = r + rng.nextFloat() * (W - 2 * r)
            z = r + rng.nextFloat() * (D - 2 * r)
            tries++
        } while (tries < 20 && x < hw + r * 1.2f && z > D - hd - r * 1.2f)
        val y = if (presim) r + rng.nextFloat() * H * 0.55f else H * 0.9f + rng.nextFloat() * 20f
        val b = Body(nextId++, p, x, y, z, r, mass, rng.nextFloat() < shinyChance)
        b.roll = rng.nextFloat() * 6.28f
        bodies += b
        return b
    }

    private fun refillIfNeeded() {
        val alive = bodies.count { !it.removed }
        if (alive <= max(3, (initialCount * 0.3f).toInt())) {
            fillMachine(machine.count - alive, presim = false)
            listener.cue("refill")
            listener.refilled()
        }
    }

    // ---------------------------------------------------------------- Control
    fun startAttempt() {
        timeLeft = timeLimit
        winsThisAttempt = 0
        autoDropped = false
        phase = Phase.IDLE
    }

    fun drop() {
        if (phase != Phase.IDLE) return
        phase = Phase.DESCEND
        phaseT = 0f
        magnetOn = magnetNext; magnetNext = false
        superOn = superNext; superNext = false
        listener.cue("descend")
    }

    fun shake() {
        shakeT = 0.6f
        for (b in bodies) if (!b.held) {
            b.vy += 120f + rng.nextFloat() * 90f
            b.vx += (rng.nextFloat() - 0.5f) * 120f
            b.vz += (rng.nextFloat() - 0.5f) * 120f
        }
        listener.cue("shake")
    }

    /** Vuelve a repartir los premios al azar (solo con la garra quieta). Devuelve false si no se pudo. */
    fun reshuffle(): Boolean {
        if (phase != Phase.IDLE || held != null) return false
        bodies.clear()
        fillMachine(machine.count, presim = true)
        return true
    }

    fun addTime(s: Float) { if (timeLimit > 0f) timeLeft += s }

    // ---------------------------------------------------------------- Bucle
    private var acc = 0f
    fun update(dtFrame: Float) {
        acc += min(dtFrame, 0.05f)
        val sub = fixedDt
        var n = 0
        while (acc >= sub && n < 8) {
            stepAll(sub)
            acc -= sub
            n++
        }
        if (shakeT > 0f) shakeT -= dtFrame
    }

    private fun stepAll(dt: Float) {
        stepClaw(dt)
        stepWorld(dt)
        hudT += dt
        if (hudT > 0.08f) { hudT = 0f; updateHud() }
    }

    private fun spd() = 40f * claw.speed * sens

    private fun stepClaw(dt: Float) {
        phaseT += dt
        // Carriage
        var tvx = 0f; var tvz = 0f
        when (phase) {
            Phase.IDLE -> {
                tvx = inX * spd(); tvz = inZ * spd()
                if (timeLimit > 0f) {
                    timeLeft -= dt
                    if (timeLeft <= 0f) { timeLeft = 0f; autoDropped = true; drop() }
                }
            }
            Phase.RETURN -> {
                val ex = holeCenterX() - cx
                val ez = holeCenterZ() - cz
                val d = sqrt(ex * ex + ez * ez)
                val v = min(spd() * 1.1f, d / 0.12f)
                if (d > 0.01f) { tvx = ex / d * v; tvz = ez / d * v }
            }
            else -> {}
        }
        val a = min(1f, (if (phase == Phase.RETURN) 3f else 7f) * dt * (0.7f + 0.3f * claw.precision))
        val oldVx = cvx; val oldVz = cvz
        cvx += (tvx - cvx) * a
        cvz += (tvz - cvz) * a
        val m = 8f
        cx = (cx + cvx * dt).coerceIn(m, W - m)
        cz = (cz + cvz * dt).coerceIn(m, D - m)
        movingNow = abs(cvx) + abs(cvz) > 4f && phase == Phase.IDLE
        // pequeno tiron extra al arrancar/parar (balanceo): inercia del cabezal al mover el carro, como una garra real
        val ax = (cvx - oldVx) / dt; val az = (cvz - oldVz) / dt
        px[0] = cx; py[0] = H; pz[0] = cz
        // Cable
        val seg = cableLen / (N - 1)
        val damp = (0.9925f - (claw.precision - 1f) * 0.012f).coerceIn(0.97f, 0.998f)
        for (i in 1 until N) {
            val vx = (px[i] - qx[i]) * damp; val vy = (py[i] - qy[i]) * damp; val vz = (pz[i] - qz[i]) * damp
            qx[i] = px[i]; qy[i] = py[i]; qz[i] = pz[i]
            px[i] += vx; py[i] += vy - 900f * dt * dt; pz[i] += vz
            // el tiron se amplifica hacia abajo: el cabezal se retrasa respecto al carro y oscila un instante
            if (i == N - 1) { px[i] += -ax * dt * dt * 0.16f; pz[i] += -az * dt * dt * 0.16f }
        }
        qx[0] = px[0]; qy[0] = py[0]; qz[0] = pz[0]
        repeat(8) {
            for (i in 0 until N - 1) {
                val dx = px[i + 1] - px[i]; val dy = py[i + 1] - py[i]; val dz = pz[i + 1] - pz[i]
                val d = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(1e-4f)
                val diff = (d - seg) / d
                val w0 = if (i == 0) 0f else 1f
                val w1 = if (i + 1 == N - 1) 0.35f else 1f
                val tot = w0 + w1
                if (tot == 0f) continue
                px[i] += dx * diff * w0 / tot; py[i] += dy * diff * w0 / tot; pz[i] += dz * diff * w0 / tot
                px[i + 1] -= dx * diff * w1 / tot; py[i + 1] -= dy * diff * w1 / tot; pz[i + 1] -= dz * diff * w1 / tot
            }
        }
        // Velocidad del cabezal (para soltar premios con inercia)
        headVx = (px[N - 1] - qx[N - 1]) / dt
        headVz = (pz[N - 1] - qz[N - 1]) / dt

        val maxLen = H - (fl * 1.15f + 1f)
        val vDown = 62f * claw.speed
        val vUp = 70f * claw.speed
        when (phase) {
            Phase.DESCEND -> {
                closeAmt = max(0f, closeAmt - dt * 4f)
                cableLen += vDown * dt
                var blocked = false
                if (cableLen >= maxLen) { cableLen = maxLen; blocked = true }
                if (!blocked && tipsLandOnPrize()) blocked = true
                if (phaseT > 0.25f && blocked) { phase = Phase.CLOSE; phaseT = 0f; listener.cue("close") }
            }
            Phase.CLOSE -> {
                // cierre con fuerza: rapido al empezar, se frena al llegar al premio (easing), como una garra real
                closeAmt = min(1f, closeAmt + dt / 0.6f * (1.25f - 0.25f * closeAmt))
                if (closeAmt >= 1f) { evaluateGrab(); phase = Phase.ASCEND; phaseT = 0f; liftT = 0f }
            }
            Phase.ASCEND -> {
                cableLen -= vUp * dt
                liftT += dt
                checkSlip()
                if (cableLen <= restLen) { cableLen = restLen; phase = Phase.RETURN; phaseT = 0f }
            }
            Phase.RETURN -> {
                liftT += dt
                checkSlip()
                val ex = holeCenterX() - cx; val ez = holeCenterZ() - cz
                if (sqrt(ex * ex + ez * ez) < 1.6f && phaseT > 0.4f) { phase = Phase.RELEASE; phaseT = 0f; releaseHeld(); listener.cue("release") }
            }
            Phase.RELEASE -> {
                closeAmt = max(0f, closeAmt - dt * 2.2f)
                if (closeAmt <= 0f) { phase = Phase.WAIT; phaseT = 0f }
            }
            Phase.WAIT -> {
                if (phaseT > 1.7f) {
                    val won = winsThisAttempt > 0
                    refillIfNeeded()
                    phase = Phase.IDLE
                    listener.attemptEnded(won)
                }
            }
            else -> {}
        }
        // Premio sujeto
        val h = held
        if (h != null) {
            val tx = headX
            // centro a 13 bajo el cabezal: con los premios habituales (r 8-11) el borde superior queda en la palma (5-8) y el
            // inferior mas abajo que las puntas cerradas (fl * 1.1): la punta del gancho le pica por dentro y no flota
            val ty = headY - 13f - 0.7f * h.r
            val tz = headZ
            val k = min(1f, 14f * dt)
            h.x += (tx - h.x) * k; h.y += (ty - h.y) * k; h.z += (tz - h.z) * k
            h.vx = 0f; h.vy = 0f; h.vz = 0f
            h.roll += (-(headVx) * 0.004f - h.roll) * min(1f, 6f * dt)
        }
    }

    private fun tipPos(i: Int, out: FloatArray) {
        val n = claw.fingers
        val ang = i * 2f * PI.toFloat() / n + (if (n == 2) 0f else PI.toFloat() / n)
        val rad = claw.reach + (2.5f - claw.reach) * closeAmt
        out[0] = headX + cos(ang) * rad
        out[1] = headY - fl * (0.85f + 0.3f * closeAmt)
        out[2] = headZ + sin(ang) * rad
    }

    private val tip = FloatArray(3)

    private fun tipsLandOnPrize(): Boolean {
        for (i in 0 until claw.fingers) {
            tipPos(i, tip)
            for (b in bodies) {
                if (b.held || b.removed) continue
                val dx = tip[0] - b.x; val dy = tip[1] - b.y; val dz = tip[2] - b.z
                val d = sqrt(dx * dx + dy * dy + dz * dz)
                if (d < b.r + 3.2f && dy > 0.45f * d) return true
            }
        }
        // cubo central del cabezal
        for (b in bodies) {
            if (b.held || b.removed) continue
            val dx = headX - b.x; val dy = headY - 4f - b.y; val dz = headZ - b.z
            val d = sqrt(dx * dx + dy * dy + dz * dz)
            if (d < b.r + 6f && dy > 0.3f * d) return true
        }
        return false
    }

    // ---------------------------------------------------------------- Agarre
    private fun shapeFactor(shape: String) = when (shape) {
        "ball" -> 0.78f; "disc" -> 0.82f; "pixel" -> 0.92f; "star" -> 0.92f; "capsule" -> 0.86f; "drop" -> 0.9f; "blob" -> 0.92f; "gem" -> 0.95f
        else -> 1f
    }

    /** Probabilidad (0..1) de agarrar [b] con la garra donde esta ahora, sin contar la compasion. */
    fun gripChance(b: Body, dHoriz: Float): Float {
        val massF = b.mass.pow(0.7f)
        val base = claw.strength * machine.grip / (0.55f + 0.35f * massF)
        val center = 1f - (dHoriz / (claw.reach * 0.95f)).coerceIn(0f, 1f)
        val sizeF = 1f - max(0f, b.r / claw.reach - 0.62f) * 1.3f
        var p = base * (0.3f + 0.7f * center) * shapeFactor(b.prize.gripShape) * sizeF * 0.88f
        if (superNext || superOn) p *= 1.55f
        if (Cheat.grabAll) return 1f
        return p.coerceIn(0.02f, 0.92f)
    }

    private fun candidate(): Pair<Body, Float>? {
        var best: Body? = null
        var bd = Float.MAX_VALUE
        for (b in bodies) {
            if (b.held || b.removed) continue
            if (b.y - b.r > headY + 2f) continue
            if (b.y + b.r < headY - fl * 1.7f) continue
            val dx = b.x - headX; val dz = b.z - headZ
            val d = sqrt(dx * dx + dz * dz)
            if (d < bd && d <= claw.reach * 1.05f) { bd = d; best = b }
        }
        return best?.let { it to bd }
    }

    private fun evaluateGrab() {
        val c = candidate() ?: if (forceGrab) bodies.filter { !it.held && !it.removed }.minByOrNull { (it.x - headX) * (it.x - headX) + (it.z - headZ) * (it.z - headZ) }?.let { it to 0f } else null
        if (c == null) { listener.cue("miss"); success = false; return }
        val (b, d) = c
        val p = min(0.97f, gripChance(b, d) + compassion)
        lastGripRoll = p
        success = Cheat.grabAll || forceGrab || rng.nextFloat() < p   // modo trampa: agarre siempre
        held = b
        b.held = true
        slipAt = if (success) Float.MAX_VALUE else 0.25f + rng.nextFloat() * 1.1f
        listener.cue("grab")
    }

    private fun checkSlip() {
        val h = held ?: return
        if (!success && liftT >= slipAt) {
            h.held = false
            h.vx = headVx * 0.1f; h.vz = headVz * 0.1f; h.vy = -20f
            held = null
            listener.cue("slip")
        }
    }

    private fun releaseHeld() {
        val h = held ?: return
        h.held = false
        // cae recto al centro del hueco y la garra no lo toca mientras baja
        h.x = holeCenterX(); h.z = holeCenterZ()
        h.vx = 0f; h.vz = 0f; h.vy = 0f
        h.ghost = 1.2f
        held = null
    }

    private fun updateHud() {
        if (phase == Phase.IDLE) {
            val c = candidateHud()
            gripShown = if (c == null) -1f else min(0.97f, gripChance(c.first, c.second) + compassion)
            gripTarget = c?.first
        } else if (phase == Phase.DESCEND || phase == Phase.CLOSE) {
            // se mantiene el ultimo valor mostrado
        } else { gripShown = -1f; gripTarget = null }
    }

    private fun candidateHud(): Pair<Body, Float>? {
        var best: Body? = null
        var bd = Float.MAX_VALUE
        for (b in bodies) {
            if (b.held || b.removed) continue
            val dx = b.x - headX; val dz = b.z - headZ
            val d = sqrt(dx * dx + dz * dz)
            if (d < bd && d <= claw.reach * 1.05f) { bd = d; best = b }
        }
        return best?.let { it to bd }
    }

    // ---------------------------------------------------------------- Mundo
    private fun inHole(b: Body) = b.x < hw - 0.2f * b.r && b.z > D - hd + 0.2f * b.r

    private fun stepWorld(dt: Float) {
        val fric = machine.fric
        val e = machine.bounce
        // magnetismo
        if (magnetOn && (phase == Phase.DESCEND || phase == Phase.CLOSE)) {
            for (b in bodies) {
                if (b.held || b.removed) continue
                val dx = headX - b.x; val dz = headZ - b.z
                val d = sqrt(dx * dx + dz * dz)
                if (d < 32f && d > 0.5f && b.y < headY) { val f = 260f / b.mass * dt; b.vx += dx / d * f; b.vz += dz / d * f }
            }
        }
        val it = bodies.iterator()
        while (it.hasNext()) {
            val b = it.next()
            if (b.removed) { it.remove(); continue }
            if (b.held) continue
            if (b.ghost > 0f) b.ghost -= dt
            if (b.inChute) {
                // dentro del cajon: solo cae, centrado en el hueco
                b.vy -= G * dt; b.y += b.vy * dt; b.vx = 0f; b.vz = 0f
                b.x += (holeCenterX() - b.x) * min(1f, 8f * dt); b.z += (holeCenterZ() - b.z) * min(1f, 8f * dt)
                if (b.y < -b.r * 0.5f) { b.removed = true; winsThisAttempt++; listener.won(b); listener.cue("fall") }
                continue
            }
            b.vy -= G * dt
            // ponytail: resistencia del aire + tope lateral para que un premio que cae no salga disparado de lado (ajustar 110f si se quiere mas/menos)
            if (b.y > b.r + 1f) { val ad = exp(-1.2f * dt); b.vx *= ad; b.vz *= ad }
            val hs = sqrt(b.vx * b.vx + b.vz * b.vz)
            if (hs > 110f) { val k = 110f / hs; b.vx *= k; b.vz *= k }
            val sp2 = b.vx * b.vx + b.vy * b.vy + b.vz * b.vz
            if (sp2 > 640f * 640f) { val k = 640f / sqrt(sp2); b.vx *= k; b.vy *= k; b.vz *= k }   // evita atravesar paredes
            b.x += b.vx * dt; b.y += b.vy * dt; b.z += b.vz * dt
            val hole = inHole(b)
            // suelo
            if (!hole && b.y < b.r) {
                b.y = b.r
                if (b.vy < -25f) b.vy = -b.vy * e else b.vy = 0f
                val f = exp(-fric * 2.4f * dt)
                b.vx *= f; b.vz *= f
                b.roll += b.vx * dt * -0.06f
                if (abs(b.vx) + abs(b.vz) < 2.5f) { b.vx = 0f; b.vz = 0f }
            }
            // paredes
            if (b.x < b.r) { b.x = b.r; b.vx = abs(b.vx) * e * 0.6f }
            if (b.x > W - b.r) { b.x = W - b.r; b.vx = -abs(b.vx) * e * 0.6f }
            if (b.z < b.r) { b.z = b.r; b.vz = abs(b.vz) * e * 0.6f }
            if (b.z > D - b.r) { b.z = D - b.r; b.vz = -abs(b.vz) * e * 0.6f }
            // borde del hueco (los premios solo entran por arriba)
            if (!hole && b.y - b.r < hr) {
                val nx = b.x.coerceIn(0f, hw)
                val nz = b.z.coerceIn(D - hd, D)
                val dx = b.x - nx; val dz = b.z - nz
                val d = sqrt(dx * dx + dz * dz)
                if (d < b.r && !(b.x <= hw && b.z >= D - hd)) {
                    if (d > 1e-3f) {
                        val push = b.r - d
                        b.x += dx / d * push; b.z += dz / d * push
                        val vn = b.vx * dx / d + b.vz * dz / d
                        if (vn < 0) { b.vx -= vn * dx / d * 1.3f; b.vz -= vn * dz / d * 1.3f }
                    }
                }
            }
            // al hundirse bajo el nivel del suelo dentro del hueco entra en el cajon y ya no puede salir
            if (hole && b.y < b.r * 0.9f) b.inChute = true
        }
        // choques entre premios: 3 pasadas (la primera con impulsos, las otras solo corrigen posiciones) para pilas estables
        collidePairs(dt, true)
        collidePairs(dt, false)
        collidePairs(dt, false)
        clampBodies()
        // garra empuja premios (dedos y cabezal)
        if (phase != Phase.IDLE || cableLen > restLen + 2f || headY < fl * 3f) pushByClaw()
    }

    /** Choque esfera-esfera: reparto de posicion por masa y, en la pasada con impulsos, rebote y friccion de Coulomb. */
    private fun collidePairs(dt: Float, impulses: Boolean) {
        val e = machine.bounce
        val mu = (0.3f + 0.35f * machine.fric).coerceAtMost(0.85f)
        val n = bodies.size
        for (i in 0 until n) {
            val a = bodies[i]
            if (a.removed || a.held || a.inChute || a.ghost > 0f) continue
            for (j in i + 1 until n) {
                val b = bodies[j]
                if (b.removed || b.held || b.inChute || b.ghost > 0f) continue
                val dx = b.x - a.x; val dy = b.y - a.y; val dz = b.z - a.z
                val rr = a.r + b.r
                if (abs(dx) > rr || abs(dz) > rr || abs(dy) > rr) continue
                val d2 = dx * dx + dy * dy + dz * dz
                if (d2 >= rr * rr || d2 < 1e-6f) continue
                val d = sqrt(d2)
                val nx = dx / d; val ny = dy / d; val nz = dz / d
                val pen = rr - d
                val tot = a.mass + b.mass
                val wa = b.mass / tot; val wb = a.mass / tot
                val corr = if (impulses) 0.6f else 0.5f
                a.x -= nx * pen * wa * corr; a.y -= ny * pen * wa * corr; a.z -= nz * pen * wa * corr
                b.x += nx * pen * wb * corr; b.y += ny * pen * wb * corr; b.z += nz * pen * wb * corr
                if (!impulses) continue
                val rvx = b.vx - a.vx; val rvy = b.vy - a.vy; val rvz = b.vz - a.vz
                val vn = rvx * nx + rvy * ny + rvz * nz
                if (vn < 0f) {
                    val restit = if (-vn > 45f) e * 0.5f else 0f      // en reposo no rebotan: se asientan
                    val inv = 1f / a.mass + 1f / b.mass
                    val jj = -(1f + restit) * vn / inv
                    a.vx -= nx * jj / a.mass; a.vy -= ny * jj / a.mass; a.vz -= nz * jj / a.mass
                    b.vx += nx * jj / b.mass; b.vy += ny * jj / b.mass; b.vz += nz * jj / b.mass
                    // friccion de Coulomb: frena la velocidad tangencial relativa, limitada por mu * impulso normal
                    val tx = rvx - vn * nx; val ty = rvy - vn * ny; val tz = rvz - vn * nz
                    val tl = sqrt(tx * tx + ty * ty + tz * tz)
                    if (tl > 1e-3f) {
                        val jt = min(tl / inv, mu * jj)
                        val ux = tx / tl; val uy = ty / tl; val uz = tz / tl
                        a.vx += ux * jt / a.mass; a.vy += uy * jt / a.mass; a.vz += uz * jt / a.mass
                        b.vx -= ux * jt / b.mass; b.vy -= uy * jt / b.mass; b.vz -= uz * jt / b.mass
                    }
                }
                // amortiguacion del contacto para que las pilas dejen de temblar
                val c = 1f - min(0.5f, 1.6f * dt)
                a.vx *= c; a.vz *= c; b.vx *= c; b.vz *= c
            }
        }
    }

    /** Tras corregir posiciones los premios no pueden quedar bajo el suelo ni dentro de las paredes. */
    private fun clampBodies() {
        for (b in bodies) {
            if (b.removed || b.held || b.inChute) continue
            if (!inHole(b) && b.y < b.r) { b.y = b.r; if (b.vy < 0f) b.vy = 0f }
            if (b.x < b.r) { b.x = b.r; if (b.vx < 0f) b.vx = 0f }
            if (b.x > W - b.r) { b.x = W - b.r; if (b.vx > 0f) b.vx = 0f }
            if (b.z < b.r) { b.z = b.r; if (b.vz < 0f) b.vz = 0f }
            if (b.z > D - b.r) { b.z = D - b.r; if (b.vz > 0f) b.vz = 0f }
        }
    }

    /** Los dedos empujan como capsulas (varias esferas del arranque a la punta) y el cabezal como una esfera. */
    private fun pushByClaw() {
        for (i in 0 until claw.fingers) {
            tipPos(i, tip)
            val bx = headX + (tip[0] - headX) * 0.2f; val bz = headZ + (tip[2] - headZ) * 0.2f; val by = headY - 3f
            for (k in 0..2) {
                val f = 0.4f + 0.3f * k
                val last = k == 2
                pushSphere(bx + (tip[0] - bx) * f, by + (tip[1] - by) * f, bz + (tip[2] - bz) * f, if (last) 3.2f else 2.4f)
            }
        }
        pushSphere(headX, headY - 5f, headZ, 6.5f)
    }

    private fun pushSphere(sx: Float, sy: Float, sz: Float, sr: Float) {
        for (b in bodies) {
            if (b.held || b.removed || b.ghost > 0f || b.inChute) continue
            val dx = b.x - sx; val dy = b.y - sy; val dz = b.z - sz
            val rr = b.r + sr
            val d2 = dx * dx + dy * dy + dz * dz
            if (d2 >= rr * rr || d2 < 1e-6f) continue
            val d = sqrt(d2)
            val pen = rr - d
            val nx = dx / d; val ny = dy / d; val nz = dz / d
            val lighter = 1f / (0.6f + b.mass * 0.5f)       // lo ligero sale mas disparado que lo pesado
            b.x += nx * pen * 0.7f; b.y += ny * pen * 0.7f; b.z += nz * pen * 0.7f
            if (b.y < b.r) b.y = b.r
            // empuje lateral suavizado: antes 28f hacia los lados hacia saltar los premios ligeros al soltarlos
            val push = min(pen, 3f) * 12f * lighter
            b.vx += nx * push + headVx * 0.05f; b.vz += nz * push + headVz * 0.05f
            // tope de velocidad lateral: un premio empujado no sale despedido de lado
            val hs = sqrt(b.vx * b.vx + b.vz * b.vz)
            if (hs > 70f) { val k = 70f / hs; b.vx *= k; b.vz *= k }
            if (ny > 0.3f) b.vy += ny * push * 0.4f
        }
    }

    val remaining: Int get() = bodies.count { !it.removed }
}
