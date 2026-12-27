package com.dskmusic.clawmania.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.dskmusic.clawmania.art.drawPrize
import com.dskmusic.clawmania.content.parseColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val SHELL = 8f   // grosor de postes y vigas
private const val HEAD = 14f    // altura de las vigas superiores
private const val BASE = 28f    // altura de la base de la cabina

/** Camara 2.5D: gira (yaw) y se inclina (pitch) alrededor del centro de la maquina con proyeccion en perspectiva. */
class Cam(private val W: Float, private val D: Float, private val H: Float) {
    var yaw = 0f
    var pitch = 0.3f              // ~17 grados
    private var f = 1f
    private var dist = 1f
    private var vcx = 0f
    private var vcy = 0f
    private val ox = W / 2f
    private val oy = H * 0.36f
    private val oz = D / 2f
    val out = FloatArray(4)       // sx, sy, escala, profundidad

    val cpos = FloatArray(3)

    fun setup(vw: Float, vh: Float) {
        val m = max(W, max(D, H))
        dist = 3.6f * m
        val cy = cos(yaw); val sy = sin(yaw); val cp = cos(pitch); val sp = sin(pitch)
        val ww = W + 2f * SHELL; val dd = D + 2f * SHELL
        val extH = abs(ww * cy) + abs(dd * sy) + 8f
        val extV = (H + HEAD + BASE + 8f) * cp + (abs(dd * cy) + abs(ww * sy)) * sp + 8f
        val u = min(vw * 0.97f / extH, vh * 0.97f / extV) * 0.98f
        f = u * dist
        vcx = vw / 2f
        vcy = vh / 2f
        project(ox, (H + HEAD - BASE) / 2f, oz)
        vcy += vh / 2f - out[1]
    }

    /** Posicion de la camara en el mundo. */
    private fun camWorld() {
        val cy = cos(yaw); val sy = sin(yaw); val cp = cos(pitch); val sp = sin(pitch)
        val zr = dist * cp
        cpos[0] = -zr * sy + ox
        cpos[1] = dist * sp + oy
        cpos[2] = zr * cy + oz
    }

    /** true si una cara con normal (nx,ny,nz) y centro dado mira hacia la camara. */
    fun facing(nx: Float, ny: Float, nz: Float, cx: Float, cy: Float, cz: Float): Boolean {
        camWorld()
        return nx * (cpos[0] - cx) + ny * (cpos[1] - cy) + nz * (cpos[2] - cz) > 0f
    }

    fun project(x: Float, y: Float, z: Float) {
        val X = x - ox; val Y = y - oy; val Z = z - oz
        val cy = cos(yaw); val sy = sin(yaw); val cp = cos(pitch); val sp = sin(pitch)
        val xr = X * cy + Z * sy
        val zr = -X * sy + Z * cy
        val yp = Y * cp - zr * sp
        val zp = zr * cp + Y * sp
        val s = f / (dist - zp)
        out[0] = vcx + xr * s
        out[1] = vcy - yp * s
        out[2] = s
        out[3] = zp
    }

    fun depth(x: Float, y: Float, z: Float): Float { project(x, y, z); return out[3] }
}

class Particle(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val color: Color, val size: Float, val star: Boolean)

class Particles {
    val list = ArrayList<Particle>()
    fun burst(x: Float, y: Float, n: Int, colors: List<Color>, power: Float, rng: kotlin.random.Random) {
        repeat(n) {
            val a = rng.nextFloat() * 2f * PI.toFloat()
            val v = power * (0.35f + rng.nextFloat())
            list += Particle(x, y, cos(a) * v, sin(a) * v - power * 0.5f, 0.9f + rng.nextFloat() * 0.9f, colors[rng.nextInt(colors.size)], 3f + rng.nextFloat() * 5f, rng.nextFloat() < 0.35f)
        }
    }
    fun update(dt: Float) {
        val it = list.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            if (p.life <= 0f) { it.remove(); continue }
            p.vy += 520f * dt
            p.x += p.vx * dt; p.y += p.vy * dt
            p.vx *= (1f - 0.8f * dt)
        }
    }
    fun draw(d: DrawScope) {
        for (p in list) {
            val a = (p.life / 1.2f).coerceIn(0f, 1f)
            if (p.star) {
                val s = p.size * 1.4f
                val path = Path().apply { moveTo(p.x, p.y - s); lineTo(p.x + s * 0.3f, p.y - s * 0.3f); lineTo(p.x + s, p.y); lineTo(p.x + s * 0.3f, p.y + s * 0.3f); lineTo(p.x, p.y + s); lineTo(p.x - s * 0.3f, p.y + s * 0.3f); lineTo(p.x - s, p.y); lineTo(p.x - s * 0.3f, p.y - s * 0.3f); close() }
                d.drawPath(path, p.color.copy(alpha = a))
            } else d.drawCircle(p.color.copy(alpha = a), p.size, Offset(p.x, p.y))
        }
    }
}

class SceneOpts(val hq: Boolean, val reduceMotion: Boolean, val colorblind: Boolean, val time: Float, val still: Boolean = false)

private data class Item(val depth: Float, val draw: () -> Unit)

private fun Color.lt(f: Float) = lerp(this, Color.White, f)
private fun Color.dk(f: Float) = lerp(this, Color.Black, f)

private fun DrawScope.quad(cam: Cam, pts: List<Triple<Float, Float, Float>>, brush: Color, stroke: Color? = null, sw: Float = 2f, fill: Brush? = null) {
    val path = Path()
    pts.forEachIndexed { i, (x, y, z) ->
        cam.project(x, y, z)
        if (i == 0) path.moveTo(cam.out[0], cam.out[1]) else path.lineTo(cam.out[0], cam.out[1])
    }
    path.close()
    if (fill != null) drawPath(path, fill) else drawPath(path, brush)
    if (stroke != null) drawPath(path, stroke, style = Stroke(sw))
}

private fun DrawScope.line3(cam: Cam, a: Triple<Float, Float, Float>, b: Triple<Float, Float, Float>, color: Color, w: Float, cap: StrokeCap = StrokeCap.Round) {
    cam.project(a.first, a.second, a.third); val ax = cam.out[0]; val ay = cam.out[1]
    cam.project(b.first, b.second, b.third)
    drawLine(color, Offset(ax, ay), Offset(cam.out[0], cam.out[1]), w, cap)
}

private fun DrawScope.floorCircle(cam: Cam, x: Float, z: Float, r: Float, color: Color, stroke: Boolean = false, sw: Float = 2f, y: Float = 0.2f) {
    val path = Path()
    val n = 24
    for (i in 0..n) {
        val a = i * 2f * PI.toFloat() / n
        cam.project(x + cos(a) * r, y, z + sin(a) * r)
        if (i == 0) path.moveTo(cam.out[0], cam.out[1]) else path.lineTo(cam.out[0], cam.out[1])
    }
    path.close()
    if (stroke) drawPath(path, color, style = Stroke(sw)) else drawPath(path, color)
}

private fun P(x: Float, y: Float, z: Float) = Triple(x, y, z)

private fun Color.shade(k: Float): Color = if (k < 0.75f) dk((0.75f - k) * 1.3f) else lt((k - 0.75f) * 1.1f)

/** Luz fija de la sala: arriba, a la izquierda y delante. */
private fun faceK(nx: Float, ny: Float, nz: Float): Float = (0.42f + 0.58f * max(0f, nx * -0.35f + ny * 0.8f + nz * 0.5f)).coerceIn(0.3f, 1f)

/** Caja con las caras visibles sombreadas segun su orientacion. */
private fun DrawScope.box3(cam: Cam, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, base: Color, top: Boolean = true) {
    val cx = (x0 + x1) / 2f; val cy = (y0 + y1) / 2f; val cz = (z0 + z1) / 2f
    fun face(nx: Float, ny: Float, nz: Float, pts: List<Triple<Float, Float, Float>>, fx: Float, fy: Float, fz: Float) {
        if (!cam.facing(nx, ny, nz, fx, fy, fz)) return
        val c = base.shade(faceK(nx, ny, nz))
        quad(cam, pts, c, c.dk(0.4f), 1.4f)
    }
    face(1f, 0f, 0f, listOf(P(x1, y0, z0), P(x1, y0, z1), P(x1, y1, z1), P(x1, y1, z0)), x1, cy, cz)
    face(-1f, 0f, 0f, listOf(P(x0, y0, z0), P(x0, y0, z1), P(x0, y1, z1), P(x0, y1, z0)), x0, cy, cz)
    face(0f, 0f, 1f, listOf(P(x0, y0, z1), P(x1, y0, z1), P(x1, y1, z1), P(x0, y1, z1)), cx, cy, z1)
    face(0f, 0f, -1f, listOf(P(x0, y0, z0), P(x1, y0, z0), P(x1, y1, z0), P(x0, y1, z0)), cx, cy, z0)
    if (top) face(0f, 1f, 0f, listOf(P(x0, y1, z0), P(x1, y1, z0), P(x1, y1, z1), P(x0, y1, z1)), cx, y1, cz)
}

/** Barra metalica (dos tonos: sombra y brillo) entre dos puntos. */
private fun DrawScope.bar3(cam: Cam, a: Triple<Float, Float, Float>, b: Triple<Float, Float, Float>, w: Float) {
    line3(cam, a, b, Color(0xFF37474F), w)
    line3(cam, a, b, Color(0xFFB0BEC5), w * 0.55f)
    line3(cam, a, b, Color(0xFFFFFFFF).copy(alpha = 0.5f), w * 0.2f)
}

/** Poligono (elipse o estrella) en un plano de pared: ax=2 -> plano XY a z=f; ax=0 -> plano ZY a x=f. */
private fun DrawScope.shape3(cam: Cam, ax: Int, u: Float, v: Float, f: Float, ru: Float, rv: Float, color: Color, star: Boolean = false, stroke: Color? = null) {
    val n = if (star) 10 else 16
    val pts = (0 until n).map { k ->
        val a = k * 2f * PI.toFloat() / n - PI.toFloat() / 2f
        val m = if (star && k % 2 == 1) 0.45f else 1f
        val pu = u + cos(a) * ru * m; val pv = v + sin(a) * rv * m
        if (ax == 2) P(pu, pv, f) else P(f, pv, pu)
    }
    quad(cam, pts, color, stroke, 1.2f)
}

/** Dibuja toda la maquina: cabina con volumen, suelo, premios, garra metalica, guia de profundidad y cristal. */
fun DrawScope.drawMachine(eng: Engine, cam: Cam, o: SceneOpts, plainBg: Boolean = false) {
    val m = eng.machine
    val W = eng.W; val D = eng.D; val H = eng.H
    val neon = parseColor(m.neon)
    val cab = parseColor(m.cab)
    val bg = parseColor(m.bg)
    cam.setup(size.width, size.height)

    // sala oscura con foco
    if (!plainBg) {   // plainBg: captura para guardar, sobre fondo negro liso
        drawRect(Brush.verticalGradient(listOf(bg.dk(0.55f), bg.dk(0.82f))))
        drawRect(Brush.radialGradient(listOf(neon.copy(alpha = 0.18f), Color.Transparent), Offset(size.width / 2f, size.height * 0.45f), size.maxDimension * 0.7f))
    }

    // reflejo de neon en el suelo bajo la maquina (mas vivo al soltar premio)
    val floorGlow = if (eng.phase == Phase.RELEASE) 1.8f else 1f
    for ((ex, al) in listOf(22f to 0.04f, 12f to 0.05f, 5f to 0.06f))
        quad(cam, listOf(P(-SHELL - ex, -BASE, -SHELL - ex), P(W + SHELL + ex, -BASE, -SHELL - ex), P(W + SHELL + ex, -BASE, D + SHELL + ex), P(-SHELL - ex, -BASE, D + SHELL + ex)), neon.copy(alpha = al * floorGlow))
    // base de la cabina (con cubierta); el suelo del interior se dibuja encima
    val baseCol = cab.dk(0.2f)
    box3(cam, -SHELL, -BASE, -SHELL, W + SHELL, 0f, D + SHELL, baseCol)
    if (cam.facing(0f, 0f, 1f, W / 2f, -BASE / 2f, D + SHELL)) {
        val zf = D + SHELL
        val hwc = min(eng.hw, W * 0.4f)
        // puerta de recogida (bajo el hueco de premios)
        quad(cam, listOf(P(3f, -BASE + 5f, zf), P(hwc - 2f, -BASE + 5f, zf), P(hwc - 2f, -6f, zf), P(3f, -6f, zf)), Color(0xFF07040C), neon.copy(alpha = 0.9f), 2.5f)
        // ranura de monedas
        quad(cam, listOf(P(W * 0.66f, -BASE * 0.62f, zf), P(W * 0.66f + 12f, -BASE * 0.62f, zf), P(W * 0.66f + 12f, -BASE * 0.5f, zf), P(W * 0.66f, -BASE * 0.5f, zf)), Color(0xFF07040C), Color(0xFFFFD54F), 1.8f)
        // placa metalica de mandos con tornillos, y rejilla de ventilacion
        quad(cam, listOf(P(W * 0.34f, -BASE * 0.78f, zf), P(W * 0.52f, -BASE * 0.78f, zf), P(W * 0.52f, -BASE * 0.32f, zf), P(W * 0.34f, -BASE * 0.32f, zf)), Color(0xFF2A2230), Color(0xFF90A4AE).copy(alpha = 0.7f), 1.6f)
        for (sx in listOf(W * 0.35f, W * 0.51f)) for (sy in listOf(-BASE * 0.73f, -BASE * 0.37f)) {
            cam.project(sx, sy, zf); drawCircle(Color(0xFFB0BEC5), 1.1f * cam.out[2], Offset(cam.out[0], cam.out[1]))
        }
        for (n in 0..4) line3(cam, P(W * 0.80f, -BASE * (0.8f - n * 0.1f), zf), P(W * 0.94f, -BASE * (0.8f - n * 0.1f), zf), Color(0xFF07040C), 2.2f)
        // botones decorativos: empotrados en la cara (elipses proyectadas), se encienden segun la fase y al azar
        for ((i, bx) in listOf(W * 0.395f, W * 0.465f).withIndex()) {
            val by = -BASE * 0.55f
            fun ring(r: Float, z: Float) = Path().apply {
                for (k in 0..20) {
                    val a = k * 2f * PI.toFloat() / 20
                    cam.project(bx + cos(a) * r, by + sin(a) * r, z)
                    if (k == 0) moveTo(cam.out[0], cam.out[1]) else lineTo(cam.out[0], cam.out[1])
                }
                close()
            }
            val t = o.time
            val flick = sin(t * (1.3f + i * 0.9f) + i * 2.1f) * sin(t * 0.7f + i * 1.7f) > 0.5f   // parpadeo aleatorio ponytail: pseudo-azar, sin RNG
            val lit = if (o.reduceMotion) i == 0 else when (eng.phase) {
                Phase.DESCEND, Phase.CLOSE, Phase.ASCEND, Phase.RETURN -> i == 0 || flick
                Phase.RELEASE, Phase.WAIT -> i == 1 || flick
                Phase.OVER -> ((t * 4f).toInt() + i) % 2 == 0
                else -> flick
            }
            val base = if (i == 0) Color(0xFFFF5252) else neon.lt(0.35f)
            if (lit) drawPath(ring(4f, zf), base.copy(alpha = 0.22f))        // halo
            drawPath(ring(3.1f, zf), Color(0xFF07040C))                       // hueco
            drawPath(ring(3.1f, zf), Color.Black.copy(alpha = 0.6f), style = Stroke(2f))
            val face = ring(2.4f, zf - 1f)                                   // boton hundido
            drawPath(face, if (lit) base.lt(0.25f) else base.dk(0.6f))
            drawPath(face, base.dk(0.7f), style = Stroke(1.4f))
        }
        // remaches tenues en el borde inferior
        var rx = 8f
        while (rx < W - 4f) { cam.project(rx, -BASE + 3.2f, zf); drawCircle(Color.White.copy(alpha = 0.16f), 0.8f * cam.out[2], Offset(cam.out[0], cam.out[1])); rx += 14f }
        // ficha y luz de "insert coin" junto a la ranura
        cam.project(W * 0.66f - 6f, -BASE * 0.56f, zf)
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.7f), 2.4f * cam.out[2], Offset(cam.out[0], cam.out[1]), style = Stroke(1f))
        cam.project(W * 0.66f + 18f, -BASE * 0.56f, zf)
        val coinLit = !o.reduceMotion && eng.phase == Phase.IDLE && sin(o.time * 3f) > 0f
        drawCircle(if (coinLit) Color(0xFFFFD54F) else Color(0xFF4E3B10), 1.3f * cam.out[2], Offset(cam.out[0], cam.out[1]))
        // tubo de neon: late mas rapido mientras la garra trabaja
        val pulse = if (o.reduceMotion) 0.8f else 0.65f + 0.3f * sin(o.time * (if (eng.phase == Phase.IDLE) 2f else 5f))
        line3(cam, P(2f, -3f, zf), P(W - 2f, -3f, zf), neon.copy(alpha = 0.18f * pulse), 6f)
        line3(cam, P(2f, -3f, zf), P(W - 2f, -3f, zf), neon.copy(alpha = pulse), 2.5f)
        // destello que recorre el tubo (una cometa de luz en movimiento), tipico de las recreativas
        if (!o.reduceMotion) {
            val sweep = (o.time * 0.22f) % 1.6f
            val sx = if (sweep < 1f) 2f + (W - 12f) * sweep else 2f + (W - 12f) * (2f - sweep)
            line3(cam, P(sx, -3f, zf), P(sx + 10f, -3f, zf), Color.White.copy(alpha = 0.85f), 4.2f)
            line3(cam, P(sx, -3f, zf), P(sx + 10f, -3f, zf), neon.lt(0.4f), 2.2f)
        }
        line3(cam, P(2f, -BASE + 2f, zf), P(W - 2f, -BASE + 2f, zf), neon.copy(alpha = 0.3f * pulse), 1.6f)
        // pantalla LED: barra de tiempo restante (sin limite: ciclo continuo)
        quad(cam, listOf(P(W * 0.58f, -BASE * 0.92f, zf), P(W * 0.76f, -BASE * 0.92f, zf), P(W * 0.76f, -BASE * 0.74f, zf), P(W * 0.58f, -BASE * 0.74f, zf)), Color(0xFF05100A), Color(0xFF455A64), 1.2f)
        val frac = if (eng.timeLimit > 0f) (eng.timeLeft / eng.timeLimit).coerceIn(0f, 1f) else (o.time * 0.5f) % 1f
        for (k in 0 until 8) {
            val on = (k + 1) / 8f <= frac + 0.001f
            val x0 = W * (0.59f + k * 0.0205f)
            quad(cam, listOf(P(x0, -BASE * 0.88f, zf), P(x0 + W * 0.014f, -BASE * 0.88f, zf), P(x0 + W * 0.014f, -BASE * 0.78f, zf), P(x0, -BASE * 0.78f, zf)),
                if (on) (if (k < 2) Color(0xFFFF5252) else if (k < 4) Color(0xFFFFD54F) else Color(0xFF69F0AE)) else Color(0xFF0E2217))
        }
        // bandeja de premios: se ilumina por dentro al soltar y deja ver la trampilla inclinada
        if (eng.phase == Phase.RELEASE && !o.reduceMotion) quad(cam, listOf(P(3f, -BASE + 5f, zf), P(hwc - 2f, -BASE + 5f, zf), P(hwc - 2f, -6f, zf), P(3f, -6f, zf)), neon.copy(alpha = 0.25f))
        line3(cam, P(5f, -9f, zf), P(hwc - 4f, -13f, zf), Color(0xFF90A4AE).copy(alpha = 0.5f), 1.6f)
    }
    // laterales de la base: pegatinas de estrella y cerradura con llave
    for (sd in listOf(-1f, 1f)) {
        val x = if (sd < 0f) -SHELL else W + SHELL
        if (!cam.facing(sd, 0f, 0f, x, -BASE / 2f, D / 2f)) continue
        var rz = 8f
        while (rz < D) { cam.project(x, -BASE + 3.2f, rz); drawCircle(Color.White.copy(alpha = 0.16f), 0.8f * cam.out[2], Offset(cam.out[0], cam.out[1])); rz += 14f }
        shape3(cam, 0, D * 0.3f, -BASE * 0.5f, x, 5f, 5f, neon.copy(alpha = 0.85f), star = true, stroke = neon.lt(0.5f))
        line3(cam, P(x, -BASE * 0.3f, D * 0.5f), P(x, -BASE * 0.3f, D * 0.9f), neon.copy(alpha = 0.5f), 1.6f)
        line3(cam, P(x, -BASE * 0.7f, D * 0.5f), P(x, -BASE * 0.7f, D * 0.9f), neon.copy(alpha = 0.5f), 1.6f)
        if (sd > 0f) {
            shape3(cam, 0, D * 0.75f, -BASE * 0.5f, x, 3.2f, 3.2f, Color(0xFF90A4AE), stroke = Color(0xFF37474F))
            line3(cam, P(x, -BASE * 0.5f - 1.6f, D * 0.75f), P(x, -BASE * 0.5f + 1.6f, D * 0.75f), Color(0xFF07040C), 1.4f)
        }
    }

    // paredes lejanas
    data class Wall(val name: String, val cx: Float, val cz: Float)
    val walls = listOf(Wall("back", W / 2f, 0f), Wall("front", W / 2f, D), Wall("left", 0f, D / 2f), Wall("right", W, D / 2f))
    val order = walls.sortedBy { cam.depth(it.cx, H / 2f, it.cz) }
    val far = order.take(2).map { it.name }.toSet()
    val glass = neon.copy(alpha = 0.06f)
    val wallCol = bg.lt(0.1f)
    for (w in far) when (w) {
        "back" -> {
            cam.project(W / 2f, H, 0f); val ty = cam.out[1]
            cam.project(W / 2f, 0f, 0f); val by = cam.out[1]
            quad(cam, listOf(P(0f, 0f, 0f), P(W, 0f, 0f), P(W, H, 0f), P(0f, H, 0f)), wallCol, neon.copy(alpha = 0.5f), 2f,
                Brush.verticalGradient(listOf(wallCol.lt(0.05f), wallCol.dk(0.45f)), ty, by))
            val blink = if (o.reduceMotion) 1f else 0.65f + 0.35f * sin(o.time * 3f)
            for (i in 1..3) line3(cam, P(0f, H * i / 4f, 0f), P(W, H * i / 4f, 0f), neon.copy(alpha = 0.22f * blink), 3f)
        }
        "left" -> quad(cam, listOf(P(0f, 0f, 0f), P(0f, 0f, D), P(0f, H, D), P(0f, H, 0f)), wallCol.lt(0.04f), neon.copy(alpha = 0.4f), 2f)
        "right" -> quad(cam, listOf(P(W, 0f, 0f), P(W, 0f, D), P(W, H, D), P(W, H, 0f)), wallCol.lt(0.04f), neon.copy(alpha = 0.4f), 2f)
    }

    // suelo: baldosas alternas + rejilla (da lectura de profundidad)
    val floorCol = lerp(bg, cab, 0.35f).dk(0.25f)
    quad(cam, listOf(P(0f, 0f, 0f), P(W, 0f, 0f), P(W, 0f, D), P(0f, 0f, D)), floorCol, neon.copy(alpha = 0.6f), 2.5f)
    val tile = 12f
    if (o.hq) {
        var gx = 0f; var ix = 0
        while (gx < W) {
            var gz = 0f; var iz = 0
            while (gz < D) {
                if ((ix + iz) % 2 == 0) {
                    val x2 = min(gx + tile, W); val z2 = min(gz + tile, D)
                    quad(cam, listOf(P(gx, 0f, gz), P(x2, 0f, gz), P(x2, 0f, z2), P(gx, 0f, z2)), Color.White.copy(alpha = 0.05f))
                }
                gz += tile; iz++
            }
            gx += tile; ix++
        }
    }
    val grid = neon.copy(alpha = 0.10f)
    var gxl = tile
    while (gxl < W) { line3(cam, P(gxl, 0f, 0f), P(gxl, 0f, D), grid, 1.2f); gxl += tile }
    var gzl = tile
    while (gzl < D) { line3(cam, P(0f, 0f, gzl), P(W, 0f, gzl), grid, 1.2f); gzl += tile }

    // hueco de premios con borde luminoso
    val hw = eng.hw; val hd = eng.hd
    // hueco hundido: pared trasera e izquierda interiores (poca profundidad para no salirse de la boca) y boca oscura
    quad(cam, listOf(P(0f, 0.1f, D - hd), P(hw, 0.1f, D - hd), P(hw, 0.1f, D), P(0f, 0.1f, D)), Color(0xFF05030A))
    // reborde bajo en la parte trasera y derecha (es la barrera que impide que entren premios rodando), con filo luminoso
    box3(cam, 0f, 0f, D - hd - 1.6f, hw + 1.6f, eng.hr * 0.55f, D - hd, cab.lt(0.08f))
    box3(cam, hw, 0f, D - hd, hw + 1.6f, eng.hr * 0.55f, D, cab.lt(0.08f))
    line3(cam, P(0f, eng.hr * 0.55f, D - hd), P(hw + 1.6f, eng.hr * 0.55f, D - hd), neon, 2.2f)
    line3(cam, P(hw + 1.6f, eng.hr * 0.55f, D - hd), P(hw + 1.6f, eng.hr * 0.55f, D), neon, 2.2f)

    // postes y vigas traseros
    val postCol = cab.dk(0.05f)
    class Post(val x0: Float, val z0: Float)
    val posts = listOf(Post(-SHELL, -SHELL), Post(W, -SHELL), Post(-SHELL, D), Post(W, D))
    val ref = cam.depth(W / 2f, H / 2f, D / 2f)
    val backPosts = posts.filter { cam.depth(it.x0 + SHELL / 2f, H / 2f, it.z0 + SHELL / 2f) < ref }
    val frontPosts = posts.filter { it !in backPosts }
    class Beam(val x0: Float, val z0: Float, val x1: Float, val z1: Float, val nx: Float, val nz: Float)
    val beams = listOf(
        Beam(-SHELL, D, W + SHELL, D + SHELL, 0f, 1f),
        Beam(-SHELL, -SHELL, W + SHELL, 0f, 0f, -1f),
        Beam(-SHELL, 0f, 0f, D, -1f, 0f),
        Beam(W, 0f, W + SHELL, D, 1f, 0f),
    )
    val farBeams = beams.filter { cam.depth((it.x0 + it.x1) / 2f, H, (it.z0 + it.z1) / 2f) < ref }
    val nearBeams = beams.filter { it !in farBeams }
    for (p in backPosts) box3(cam, p.x0, 0f, p.z0, p.x0 + SHELL, H + HEAD, p.z0 + SHELL, postCol)
    for (b in farBeams) box3(cam, b.x0, H, b.z0, b.x1, H + HEAD, b.z1, cab)

    // sombras
    val shadow = Color.Black
    for (b in eng.bodies) {
        if (b.removed) continue
        val hgt = ((b.y - b.r) / 70f).coerceIn(0f, 1f)
        floorCircle(cam, b.x, b.z, b.r * (0.95f - 0.25f * hgt), shadow.copy(alpha = 0.34f * (1f - 0.7f * hgt)))
    }
    // foco, sombra y guia de la garra
    val hx = eng.headX; val hy = eng.headY; val hz = eng.headZ
    val reach = eng.claw.reach
    cam.project(hx, 0f, hz)
    val gl = Offset(cam.out[0], cam.out[1]); val glr = 70f * cam.out[2]
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent), gl, glr), glr, gl)
    // el circulo objetivo no se dibuja cuando la garra esta sobre el cajon de soltar premios (no hay nada que agarrar ahi)
    if (!(hx < eng.hw && hz > eng.D - eng.hd)) {
        floorCircle(cam, hx, hz, reach * 1.05f, shadow.copy(alpha = 0.3f))
        floorCircle(cam, hx, hz, reach * 1.05f, neon.copy(alpha = 0.9f), true, 2.5f)
        floorCircle(cam, hx, hz, 2.5f, neon.copy(alpha = 0.95f))
    }
    cam.project(hx, hy - 14f, hz); val gx0 = cam.out[0]; val gy0 = cam.out[1]
    cam.project(hx, 0.3f, hz)
    if (eng.phase == Phase.IDLE || eng.phase == Phase.DESCEND) {
        drawLine(Color.White.copy(alpha = 0.4f), Offset(gx0, gy0), Offset(cam.out[0], cam.out[1]), 2f, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(10f, 9f)))
    }

    // rieles del carro (barras metalicas)
    bar3(cam, P(0f, H, 0f), P(0f, H, D), 6f)
    bar3(cam, P(W, H, 0f), P(W, H, D), 6f)
    bar3(cam, P(0f, H, eng.cz), P(W, H, eng.cz), 7f)

    // premios y garra ordenados por profundidad
    val items = ArrayList<Item>(eng.bodies.size + 4)
    val dHead = cam.depth(hx, hy, hz)
    // premio agarrado: va entre los dedos de atras y los de delante (encajado en el gancho, no flotando por delante)
    val heldPrize = eng.held
    for (b in eng.bodies) {
        if (b.removed) continue
        cam.project(b.x, b.y, b.z)
        val sx = cam.out[0]; val sy = cam.out[1]; val s = cam.out[2]; val dep = cam.out[3]
        items += Item(if (b === heldPrize) dHead + 2f else dep) {
            val rr = b.r * s
            drawPrize(b.prize, sx, sy, rr, b.roll, b.shiny, if (o.still) com.dskmusic.clawmania.art.STILL_T else o.time + b.id, cam.yaw, 0f, o.hq, o.colorblind)
        }
    }
    items += Item(dHead - 12f) { drawClawBack(eng, cam, neon, cab) }
    // todos los dedos por delante del cabezal: dibujarlos por detras lo tapaba al recoger el premio y la garra
    // parecia un tubo de metal; el orden entre dedos sigue siendo el de su profundidad
    items += Item(dHead + 12f) { drawClawFront(eng, cam, neon, prizeRip = true) }
    items.sortBy { it.depth }
    for (it in items) it.draw()

    // objetivo (anillo) sobre el premio bajo la garra
    val tgt = eng.gripTarget
    if (tgt != null && eng.phase == Phase.IDLE && !tgt.removed) {
        cam.project(tgt.x, tgt.y, tgt.z)
        val ring = Color(0xFFFFFFFF).copy(alpha = 0.55f + 0.35f * (if (o.reduceMotion) 1f else sin(o.time * 6f)))
        drawCircle(ring, tgt.r * cam.out[2] * 1.28f, Offset(cam.out[0], cam.out[1]), style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), o.time * 30f)))
    }

    // postes y vigas delanteros (con la hilera de luces del rotulo)
    for (p in frontPosts) box3(cam, p.x0, 0f, p.z0, p.x0 + SHELL, H + HEAD, p.z0 + SHELL, postCol)
    // de lejos a cerca: las vigas laterales no deben pintarse sobre la delantera
    for (b in nearBeams.sortedBy { cam.depth((it.x0 + it.x1) / 2f, H, (it.z0 + it.z1) / 2f) }) {
        box3(cam, b.x0, H, b.z0, b.x1, H + HEAD, b.z1, cab)
        val fx = if (b.nx > 0f) b.x1 else if (b.nx < 0f) b.x0 else (b.x0 + b.x1) / 2f
        val fz = if (b.nz > 0f) b.z1 else if (b.nz < 0f) b.z0 else (b.z0 + b.z1) / 2f
        if (!cam.facing(b.nx, 0f, b.nz, fx, H + HEAD / 2f, fz)) continue
        val n = 14
        for (i in 0..n) {
            val t = i / n.toFloat()
            val bx = if (b.nz != 0f) b.x0 + 6f + (b.x1 - b.x0 - 12f) * t else fx
            val bz = if (b.nx != 0f) b.z0 + 3f + (b.z1 - b.z0 - 6f) * t else fz
            val party = !o.reduceMotion && (eng.phase == Phase.RELEASE || eng.phase == Phase.OVER)   // barrido de luz al ganar / fin
            val hot = party && abs(i - (o.time * 14f) % (n + 8f)) < 1.6f
            val on = hot || (if (o.reduceMotion) true else ((i + (o.time * 3f).toInt()) % 2 == 0))
            cam.project(bx, H + HEAD / 2f, bz)
            val c = Offset(cam.out[0], cam.out[1]); val r = 3.4f * cam.out[2].coerceAtLeast(0.6f)
            if (on) drawCircle(neon.copy(alpha = if (hot) 0.32f else 0.18f), r * (if (hot) 2.1f else 1.7f), c)
            drawCircle(if (on) neon.lt(0.6f) else neon.dk(0.55f), r, c)
        }
    }

    // cristal: tinte, brillo diagonal y destellos
    cam.project(0f, H, D); val tl = Offset(cam.out[0], cam.out[1])
    cam.project(W, 0f, D); val br = Offset(cam.out[0], cam.out[1])
    quad(cam, listOf(P(0f, 0f, D), P(W, 0f, D), P(W, H, D), P(0f, H, D)), glass, null, 1f,
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.05f), neon.copy(alpha = 0.02f), Color.White.copy(alpha = 0.03f)), tl, br))
    quad(cam, listOf(P(0f, 0f, D), P(W * 0.22f, 0f, D), P(W * 0.52f, H, D), P(W * 0.3f, H, D)), Color.White.copy(alpha = 0.03f))
    quad(cam, listOf(P(W * 0.34f, 0f, D), P(W * 0.4f, 0f, D), P(W * 0.7f, H, D), P(W * 0.64f, H, D)), Color.White.copy(alpha = 0.02f))
}

private fun DrawScope.drawClawBack(eng: Engine, cam: Cam, neon: Color, cab: Color) {
    val N = eng.N
    val H = eng.H
    // cable (se dibuja antes que el carro: arranca dentro de el y asoma por debajo, nunca por delante)
    val path = Path()
    for (i in 0 until N) {
        cam.project(eng.px[i], eng.py[i], eng.pz[i])
        if (i == 0) path.moveTo(cam.out[0], cam.out[1]) else path.lineTo(cam.out[0], cam.out[1])
    }
    cam.project(eng.headX, eng.headY, eng.headZ)
    val s = cam.out[2]
    val hubX = cam.out[0]; val hubY = cam.out[1]   // guardar ya: box3 reproyecta y machaca cam.out
    drawPath(path, Color(0xFF263238), style = Stroke(max(3f, 2.8f * s), cap = StrokeCap.Round))
    // trenzado del cable: trazos diagonales cortos a lo largo, como un cable metalico real
    for (i in 0 until N - 1) {
        cam.project(eng.px[i], eng.py[i], eng.pz[i]); val ax = cam.out[0]; val ay = cam.out[1]; val asc = cam.out[2]
        cam.project(eng.px[i + 1], eng.py[i + 1], eng.pz[i + 1]); val bx = cam.out[0]; val by = cam.out[1]
        val dx = bx - ax; val dy = by - ay; val dl = max(0.001f, sqrt(dx * dx + dy * dy))
        val nx = -dy / dl; val ny = dx / dl
        val off = 0.75f * max(1.4f, 1.15f * asc) * 0.5f
        drawLine(Color(0xFF607D8B), Offset(ax - nx * off, ay - ny * off), Offset(bx + nx * off, by + ny * off), max(0.8f, 0.55f * asc), StrokeCap.Round)
        drawLine(Color(0xFF78909C), Offset(ax + nx * off, ay + ny * off), Offset(bx - nx * off, by - ny * off), max(0.7f, 0.45f * asc), StrokeCap.Round)
    }
    drawPath(path, Color(0xFFB0BEC5), style = Stroke(max(1.6f, 1.4f * s), cap = StrokeCap.Round))
    // mosqueton: eslabon de cierre donde el cable se une al cabezal
    cam.project(eng.px[N - 1], eng.py[N - 1], eng.pz[N - 1])
    val mk = Offset(cam.out[0], cam.out[1]); val ms = cam.out[2]
    drawOval(Color(0xFF1A1033), Offset(mk.x - 2.6f * ms, mk.y - 3.6f * ms), Size(5.2f * ms, 7.2f * ms), style = Stroke(1.2f * ms))
    drawOval(Color(0xFFB0BEC5), Offset(mk.x - 1.9f * ms, mk.y - 2.9f * ms), Size(3.8f * ms, 5.8f * ms), style = Stroke(0.7f * ms))
    // carro sobre el puente
    box3(cam, eng.cx - 9f, H - 6f, eng.cz - 9f, eng.cx + 9f, H + 1f, eng.cz + 9f, Color(0xFF90A4AE))
    // dedos de atras y de los lados: antes que el cabezal, que tapa sus bisagras (salen de debajo, nunca por encima del mecanismo)
    val backR = eng.held?.r ?: 0f
    for (i in (0 until eng.claw.fingers).filter { !fingerIsFront(eng, cam, it) }.sortedBy { fingerDepth(eng, cam, it) }) drawFinger(eng, cam, i, neon, prizeR = backR)
    // cabezal como el del logo: cuerpo de acero con collar y franja de neon, bisagras con perno y varilla inferior
    val hubC = Offset(hubX, hubY + 3f * s)
    val w = 11.4f * s; val h = 13.2f * s   // cabezal ~20 % mas grande
    val dark = Color(0xFF1A1033)
    drawRect(Brush.horizontalGradient(listOf(Color(0xFF455A64), Color(0xFFB0BEC5), Color(0xFF37474F)), hubC.x - 1.4f * s, hubC.x + 1.4f * s), Offset(hubC.x - 1.4f * s, hubC.y + h / 2f - 1f * s), Size(2.8f * s, 5f * s))
    drawRoundRect(
        Brush.horizontalGradient(listOf(Color(0xFF455A64), Color(0xFFF5F7F8), Color(0xFF37474F)), hubC.x - w / 2f, hubC.x + w / 2f),
        Offset(hubC.x - w / 2f, hubC.y - h / 2f), Size(w, h), CornerRadius(2.6f * s),
    )
    drawRoundRect(dark, Offset(hubC.x - w / 2f, hubC.y - h / 2f), Size(w, h), CornerRadius(2.6f * s), style = Stroke(1.1f * s))
    drawRect(Color(0xFF455A64), Offset(hubC.x - w / 2f, hubC.y + 0.4f * s), Size(w, 2.8f * s))
    drawRect(neon, Offset(hubC.x - w / 2f, hubC.y + 1.2f * s), Size(w, 1f * s))
    for (sd in listOf(-1f, 1f)) {
        val bx = hubC.x + sd * (w / 2f + 0.3f * s)
        drawCircle(dark, 2f * s, Offset(bx, hubC.y + 1.8f * s))
        drawCircle(Color(0xFFECEFF1), 1.1f * s, Offset(bx, hubC.y + 1.8f * s))
    }
}

private fun fingerAngle(eng: Engine, i: Int): Float {
    val n = eng.claw.fingers
    // vista de frente: 2 = uno a cada lado; 3 = uno al centro (hacia la camara) y uno a cada lado por detras; 4 = una por esquina
    return i * 2f * PI.toFloat() / n + when (n) { 2 -> 0f; 3 -> PI.toFloat() / 2f; else -> PI.toFloat() / n }
}

/** Angulos de los dos eslabones para un grado de cierre dado (los mismos que usa el dibujo del dedo). */
private fun armAngles(close: Float): Pair<Float, Float> {
    val fA = (0.30f + 0.12f * close) * PI.toFloat()
    val fB = (0.47f - 0.33f * close) * PI.toFloat()
    return fA to fB
}

/**
 * Angulos de los eslabones para un cierre [close] en el que la punta del gancho debe caer sobre el borde de un premio de
 * radio [prizeR] (pisandolo un poco: se apunta a prizeR * 0.9). Si [prizeR] no es positivo, se usa el cierre normal.
 * fB se mantiene con su formula y se busca el fA que deja la punta en el radio pedido, asi la pinza abraza premios
 * estrechos (cierra mas) y anchos (queda mas abierta) en vez de juntarse siempre igual.
 */
private fun armAnglesForPrize(close: Float, prizeR: Float): Pair<Float, Float> {
    val (_, fB) = armAngles(close)
    val target = prizeR * 0.9f
    var lo = 0.30f * PI.toFloat()
    var hi = 0.78f * PI.toFloat()
    for (k in 0 until 24) {
        val mid = (lo + hi) * 0.5f
        val kx = 6f + 8f * cos(mid)
        val tip = kx + 10f * cos(mid - fB)
        if (tip > target) lo = mid else hi = mid
    }
    val fA = (lo + hi) * 0.5f
    return fA to fB
}

/** Radio horizontal de las puntas del gancho para un cierre dado (el ancho real que "abraza" la garra). */
private fun clawTipRadius(close: Float): Float {
    val (fA, fB) = armAngles(close)
    val sx = 6f
    val kx = sx + 8f * cos(fA)
    val d = fA - fB
    return kx + 10f * cos(d)
}

/**
 * Dedos de la garra. Con un premio agarrado:
 * - se dibujan TODOS (tambien los que estan detras), por delante del cabezal: si no, al recogerse desaparecen tras el
 *   y la garra parece un tubo de metal;
 * - se ponen tornillos pequenos en los dedos de los LADOS (los de perfil y los de atras, que no tapan el premio) y no en
 *   el central, que pasa por delante y estorba;
 * - el premio se repinta encima (con el parametro prizeRip), asi se ve ENTRE los brazos y deja de parecer que flota.
 */
private fun DrawScope.drawClawFront(eng: Engine, cam: Cam, neon: Color, prizeRip: Boolean) {
    val held = eng.held
    val prizeR = held?.r ?: 0f
    val order = (0 until eng.claw.fingers).filter { held != null || fingerIsFront(eng, cam, it) }.sortedBy { fingerDepth(eng, cam, it) }
    for (i in order) drawFinger(eng, cam, i, neon, highlight = held != null, prizeR = prizeR)
    if (held == null) return
    // sombra de contacto de la garra sobre el premio: una elipse oscura tras los dedos que "asienta" el agarre
    cam.project(held.x, held.y, held.z)
    val pr = cam.out[2]
    val pc = Offset(cam.out[0], cam.out[1])
    drawCircle(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Black.copy(alpha = 0f)), pc, held.r * pr * 0.85f), held.r * pr * 0.85f, pc)
    // costados del premio repintados: le devuelven el volumen frente a los dedos que queden delante de el
    if (prizeRip) {
        cam.project(held.x, held.y, held.z)
        val s = cam.out[2]
        val r = held.r * s
        val c = Offset(cam.out[0], cam.out[1])
        val col = held.prize.colors[0]
        val rr = r * 1.15f
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.95f), col.copy(alpha = 0f)), c, rr), rr, c)
    }
}

private fun fingerIsFront(eng: Engine, cam: Cam, i: Int): Boolean {
    val a = fingerAngle(eng, i)
    val tipY = eng.headY - eng.fl
    return fingerDepth(eng, cam, i) - cam.depth(eng.headX, tipY, eng.headZ) > 4f   // >4 de 10 hacia la camara; de perfil (~0) no cuenta
}

/** Profundidad de la punta de un dedo (mayor = mas cerca de la camara), para ordenar los dedos entre si. */
private fun fingerDepth(eng: Engine, cam: Cam, i: Int): Float {
    val a = fingerAngle(eng, i)
    return cam.depth(eng.headX + cos(a) * 10f, eng.headY - eng.fl, eng.headZ + sin(a) * 10f)
}

/**
 * Dedo de doble articulacion, como las garras de recreativas: el eslabon 1 sale del hombro y el eslabon 2 (con el gancho
 * curvo en la punta) cuelga del codo. Los dos son barras rigidas que solo giran, asi que al cerrarse no se deforma la
 * silueta: se abre el codo hacia fuera y el gancho pica por dentro. Se rellena como una pieza que se afina hacia la punta,
 * con degradado, brillo, contorno oscuro y una pinza de goma del color neon de la maquina.
 */
private fun DrawScope.drawFinger(eng: Engine, cam: Cam, i: Int, neon: Color, highlight: Boolean = false, prizeR: Float = 0f) {
    val a = fingerAngle(eng, i)
    val ca = cos(a); val sa = sin(a)
    val close = eng.closeAmt
    val hx = eng.headX; val hy = eng.headY; val hz = eng.headZ
    // tornillo de la garra: hombro fijo en el cabezal, codo que se abre y segundo eslabon que gira hacia dentro al cerrar
    val sx = 6f; val sy = hy - 3f                                   // perno del hombro
    // con un premio agarrado la punta se ajusta a su radio real (lo pisa un poco); si no, cierre normal
    val (fA, fB) = if (prizeR > 0f) armAnglesForPrize(close, prizeR) else armAngles(close)
    val lA = 8f; val lB = 10f                                       // largo de cada eslabon: rigidos, solo giran
    val kx = sx + lA * cos(fA); val ky = sy - lA * sin(fA)           // codo
    // direccion del eslabon 2 y su normal (hacia dentro de la palma)
    val d = fA - fB
    val ux = cos(d); val uy = -sin(d)
    val nx = sin(d); val ny = cos(d)
    // perfil fijo del eslabon 2: sale del codo, se curva y acaba en el gancho; se gira entero, no cambia de forma
    val sh = listOf(0f to 0f, 5.5f to 2.2f, 10f to 1.7f, 13f to -1.9f, 14f to -4.2f).map { (v, w) -> (kx + ux * v + nx * w) to (ky + uy * v + ny * w) }
    val pts = listOf((sx - 2.5f * cos(fA)) to (sy + 2.5f * sin(fA)), kx to ky) + sh   // solape bajo el perno del hombro
    val m = pts.size
    val xs = FloatArray(m); val ys = FloatArray(m); val ss = FloatArray(m)
    for (k in 0 until m) {
        cam.project(hx + ca * pts[k].first, pts[k].second, hz + sa * pts[k].first)
        xs[k] = cam.out[0]; ys[k] = cam.out[1]; ss[k] = cam.out[2]
    }
    val s = ss[0]
    val left = ArrayList<Offset>(m); val right = ArrayList<Offset>(m); val hl = ArrayList<Offset>(m)
    // el brillo va por el lado del dedo que mira a la luz, decidido en el eslabon 1 (mismo criterio que el resto del dibujo)
    val side = if (xs[2] > xs[0] || xs[1] > xs[0]) -1f else 1f
    for (k in 0 until m) {
        val t = k / (m - 1).toFloat()
        val px = xs[min(k + 1, m - 1)] - xs[max(k - 1, 0)]; val py = ys[min(k + 1, m - 1)] - ys[max(k - 1, 0)]
        val len = max(0.001f, kotlin.math.sqrt(px * px + py * py))
        val nxp = -py / len; val nyp = px / len
        val hw = (2.3f - 1.9f * t.pow(1.4f)) * ss[k]             // medio ancho: grueso en el hombro, acaba en punta
        left += Offset(xs[k] + nxp * hw, ys[k] + nyp * hw)
        right += Offset(xs[k] - nxp * hw, ys[k] - nyp * hw)
        if (t < 0.9f) hl += Offset(xs[k] + side * nxp * hw * 0.45f, ys[k] + side * nyp * hw * 0.45f)
    }
    val steel = lerp(Color(0xFF5D6D7A), Color(0xFFC7D1D8), 0.45f + 0.55f * cos(a - 2.18f))   // acero apagado, mas real
    val dark = Color(0xFF141020)
    val body = Path().apply {
        moveTo(left[0].x, left[0].y)
        for (k in 1 until m) lineTo(left[k].x, left[k].y)
        for (k in m - 1 downTo 0) lineTo(right[k].x, right[k].y)
        close()
    }
    val x0 = xs.min(); val x1 = xs.max()
    val grad = Brush.horizontalGradient(listOf(steel.dk(0.22f), steel.lt(0.18f), steel.dk(0.34f)), x0 - 3f * s, x1 + 3f * s)
    drawPath(body, grad)
    drawPath(body, dark, style = Stroke(1.15f * s, join = StrokeJoin.Round))
    // brillo especular duro y desplazado (metal pulido) + sombra de oclusion junto al contorno
    if (hl.size > 1) {
        val hp = Path().apply { moveTo(hl[0].x, hl[0].y); for (k in 1 until hl.size) lineTo(hl[k].x, hl[k].y) }
        // franja de neon reflejada en el filo (lado que mira a la luz de la maquina)
        drawPath(hp, neon.copy(alpha = 0.14f), style = Stroke(1.1f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // especular fino cerca del contorno (metal pulido, no "plastico")
        drawPath(hp, Color.White.copy(alpha = if (highlight) 0.28f else 0.16f), style = Stroke(0.5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    // nervadura central fresada: una linea oscura a lo largo del eslabon 2 (resta aspecto de pincel)
    val ridge = Path().apply {
        moveTo(xs[0], ys[0]); for (k in 1 until m) lineTo(xs[k], ys[k])
    }
    drawPath(ridge, dark.copy(alpha = 0.18f), style = Stroke(0.9f * s, cap = StrokeCap.Round))
    drawPath(ridge, Color.White.copy(alpha = 0.05f), style = Stroke(0.35f * s, cap = StrokeCap.Round))
    // arañazos finos y sutiles en el eslabon 2 (desgaste), solo en la mitad superior para no ensuciar el gancho
    val kind = (i * 7 + 3) % 5
    for (sc in 0 until 2) {
        val t0 = 0.25f + 0.4f * (((sc * 0.37f + kind) % 10) / 10f)
        val t1 = t0 + 0.12f
        val ka = (t0 * (m - 1)).toInt().coerceIn(0, m - 1); val kb = (t1 * (m - 1)).toInt().coerceIn(0, m - 1)
        drawLine(Color.White.copy(alpha = 0.06f), Offset(xs[ka], ys[ka]), Offset(xs[kb], ys[kb]), 0.35f * ss[ka], StrokeCap.Round)
    }
    // articulaciones del brazo: tuerca hexagonal en el codo, siempre (reposo, descenso y agarre); la punta acaba en punta
    cam.project(hx + ca * kx, ky, hz + sa * kx)
    val js = cam.out[2]; val jc = Offset(cam.out[0], cam.out[1])
    drawHexNut(Color(0xFF1A1033), 1.6f * js, jc)
    drawHexNut(Color(0xFFB0BEC5), 1.02f * js, jc)
    drawCircle(Color(0xFFECEFF1), 0.5f * js, Offset(jc.x - 0.22f * js, jc.y - 0.22f * js))
    // perno del hombro: arandela + tuerca
    drawCircle(dark, 2.05f * s, Offset(xs[0], ys[0]))
    drawHexNut(Color(0xFF78909C), 1.5f * s, Offset(xs[0], ys[0]))
    drawCircle(dark, 0.55f * s, Offset(xs[0], ys[0]))
}

/** Tuerca hexagonal centrada en [c] con radio (apotema) [r]. */
private fun DrawScope.drawHexNut(color: Color, r: Float, c: Offset) {
    val p = Path()
    for (k in 0..6) {
        val ang = (k * 2f * PI.toFloat() / 6f) - PI.toFloat() / 2f
        val x = c.x + r * cos(ang); val y = c.y + r * sin(ang)
        if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
}
