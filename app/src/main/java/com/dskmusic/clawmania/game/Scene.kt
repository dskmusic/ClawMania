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
import kotlin.math.sin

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

class SceneOpts(val hq: Boolean, val reduceMotion: Boolean, val colorblind: Boolean, val time: Float)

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

private fun DrawScope.floorCircle(cam: Cam, x: Float, z: Float, r: Float, color: Color, stroke: Boolean = false, sw: Float = 2f) {
    val path = Path()
    val n = 24
    for (i in 0..n) {
        val a = i * 2f * PI.toFloat() / n
        cam.project(x + cos(a) * r, 0.2f, z + sin(a) * r)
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

/** Dibuja toda la maquina: cabina con volumen, suelo, premios, garra metalica, guia de profundidad y cristal. */
fun DrawScope.drawMachine(eng: Engine, cam: Cam, o: SceneOpts) {
    val m = eng.machine
    val W = eng.W; val D = eng.D; val H = eng.H
    val neon = parseColor(m.neon)
    val cab = parseColor(m.cab)
    val bg = parseColor(m.bg)
    cam.setup(size.width, size.height)

    // sala oscura con foco
    drawRect(Brush.verticalGradient(listOf(bg.dk(0.55f), bg.dk(0.82f))))
    drawRect(Brush.radialGradient(listOf(neon.copy(alpha = 0.18f), Color.Transparent), Offset(size.width / 2f, size.height * 0.45f), size.maxDimension * 0.7f))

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
        // botones y palanca decorativos
        for ((i, bx) in listOf(W * 0.38f, W * 0.48f).withIndex()) {
            cam.project(bx, -BASE * 0.55f, zf)
            val r = 4.6f * cam.out[2]
            val c = Offset(cam.out[0], cam.out[1])
            drawCircle(Color.Black.copy(alpha = 0.5f), r * 1.25f, c)
            drawCircle(Brush.radialGradient(listOf((if (i == 0) Color(0xFFFF8A80) else neon.lt(0.4f)), (if (i == 0) Color(0xFFD50000) else neon.dk(0.2f))), c - Offset(r * 0.3f, r * 0.3f), r * 1.4f), r, c)
        }
        line3(cam, P(2f, -3f, zf), P(W - 2f, -3f, zf), neon.copy(alpha = 0.8f), 2.5f)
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
    quad(cam, listOf(P(0f, 0f, D - hd), P(hw, 0f, D - hd), P(hw, -5f, D - hd), P(0f, -5f, D - hd)), Color(0xFF0A0614))
    quad(cam, listOf(P(0f, 0f, D - hd), P(0f, 0f, D), P(0f, -5f, D), P(0f, -5f, D - hd)), Color(0xFF130B22))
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
    floorCircle(cam, hx, hz, reach * 1.05f, shadow.copy(alpha = 0.3f))
    floorCircle(cam, hx, hz, reach * 1.05f, neon.copy(alpha = 0.9f), true, 2.5f)
    floorCircle(cam, hx, hz, 2.5f, neon.copy(alpha = 0.95f))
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
    for (b in eng.bodies) {
        if (b.removed) continue
        cam.project(b.x, b.y, b.z)
        val sx = cam.out[0]; val sy = cam.out[1]; val s = cam.out[2]; val dep = cam.out[3]
        items += Item(dep) {
            val rr = b.r * s * 1.12f
            drawPrize(b.prize, sx, sy, rr, b.roll, b.shiny, o.time + b.id, cam.yaw, 0f, o.hq, o.colorblind)
        }
    }
    val dHead = cam.depth(hx, hy, hz)
    items += Item(dHead - 12f) { drawClawBack(eng, cam, neon, cab) }
    items += Item(dHead + 12f) { drawClawFront(eng, cam, neon, cab) }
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
            val on = if (o.reduceMotion) true else ((i + (o.time * 3f).toInt()) % 2 == 0)
            cam.project(bx, H + HEAD / 2f, bz)
            val c = Offset(cam.out[0], cam.out[1]); val r = 3.4f * cam.out[2].coerceAtLeast(0.6f)
            if (on) drawCircle(neon.copy(alpha = 0.18f), r * 1.7f, c)
            drawCircle(if (on) neon.lt(0.6f) else neon.dk(0.55f), r, c)
        }
    }

    // cristal: tinte, brillo diagonal y destellos
    cam.project(0f, H, D); val tl = Offset(cam.out[0], cam.out[1])
    cam.project(W, 0f, D); val br = Offset(cam.out[0], cam.out[1])
    quad(cam, listOf(P(0f, 0f, D), P(W, 0f, D), P(W, H, D), P(0f, H, D)), glass, null, 1f,
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.11f), neon.copy(alpha = 0.03f), Color.White.copy(alpha = 0.05f)), tl, br))
    quad(cam, listOf(P(0f, 0f, D), P(W * 0.22f, 0f, D), P(W * 0.52f, H, D), P(W * 0.3f, H, D)), Color.White.copy(alpha = 0.06f))
    quad(cam, listOf(P(W * 0.34f, 0f, D), P(W * 0.4f, 0f, D), P(W * 0.7f, H, D), P(W * 0.64f, H, D)), Color.White.copy(alpha = 0.04f))
}

private fun DrawScope.drawClawBack(eng: Engine, cam: Cam, neon: Color, cab: Color) {
    val N = eng.N
    val H = eng.H
    // carro sobre el puente
    box3(cam, eng.cx - 9f, H - 6f, eng.cz - 9f, eng.cx + 9f, H + 1f, eng.cz + 9f, Color(0xFF90A4AE))
    // cable
    val path = Path()
    for (i in 0 until N) {
        cam.project(eng.px[i], eng.py[i], eng.pz[i])
        if (i == 0) path.moveTo(cam.out[0], cam.out[1]) else path.lineTo(cam.out[0], cam.out[1])
    }
    cam.project(eng.headX, eng.headY, eng.headZ)
    val s = cam.out[2]
    drawPath(path, Color(0xFF263238), style = Stroke(max(3f, 2.8f * s), cap = StrokeCap.Round))
    drawPath(path, Color(0xFFB0BEC5), style = Stroke(max(1.6f, 1.4f * s), cap = StrokeCap.Round))
    // cabezal como el del logo: cuerpo de acero con collar y franja de neon, bisagras con perno y varilla inferior
    val hubC = Offset(cam.out[0], cam.out[1] + 3f * s)
    val w = 9.5f * s; val h = 11f * s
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
    // dedos traseros
    for (i in 0 until eng.claw.fingers) if (fingerIsBack(eng, cam, i)) drawFinger(eng, cam, i, neon)
}

private fun DrawScope.drawClawFront(eng: Engine, cam: Cam, neon: Color, cab: Color) {
    for (i in 0 until eng.claw.fingers) if (!fingerIsBack(eng, cam, i)) drawFinger(eng, cam, i, neon)
}

private fun fingerAngle(eng: Engine, i: Int): Float {
    val n = eng.claw.fingers
    return i * 2f * PI.toFloat() / n + (if (n == 2) 0f else PI.toFloat() / n)
}

/** Un dedo esta "detras" si su punta queda mas lejos de la camara que el eje del cabezal. */
private fun fingerIsBack(eng: Engine, cam: Cam, i: Int): Boolean {
    val a = fingerAngle(eng, i)
    val tipY = eng.headY - eng.fl
    val d1 = cam.depth(eng.headX + cos(a) * 10f, tipY, eng.headZ + sin(a) * 10f)
    val d0 = cam.depth(eng.headX, tipY, eng.headZ)
    return d1 < d0 - 0.5f
}

/** Dedo como el del logo: trazo grueso de acero con contorno oscuro (hombro, codo hacia fuera, bajada y gancho hacia dentro). */
private fun DrawScope.drawFinger(eng: Engine, cam: Cam, i: Int, neon: Color) {
    val a = fingerAngle(eng, i)
    val ca = cos(a); val sa = sin(a)
    val rad = (eng.claw.reach + (2.5f - eng.claw.reach) * eng.closeAmt) * 0.8f   // el dibujo es algo mas pequeno que la zona de agarre
    val hx = eng.headX; val hy = eng.headY; val hz = eng.headZ
    val tipY = hy - eng.fl * (0.7f + 0.25f * eng.closeAmt)
    fun pr(r: Float, y: Float): Offset { cam.project(hx + ca * r, y, hz + sa * r); return Offset(cam.out[0], cam.out[1]) }
    val j = pr(5f, hy - 0.5f)
    val s = cam.out[2]
    val el = pr(rad + 3.2f, hy - eng.fl * 0.45f)
    val tp = pr(rad - 1f, tipY)
    val hk = pr(rad - 3.6f, tipY + 1.2f)
    val steel = lerp(Color(0xFF78909C), Color(0xFFD5DEE3), 0.5f + 0.5f * cos(a - 2.18f))
    val path = Path().apply { moveTo(j.x, j.y); lineTo(el.x, el.y); lineTo(tp.x, tp.y); lineTo(hk.x, hk.y) }
    drawPath(path, Color(0xFF1A1033), style = Stroke(4.4f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, steel, style = Stroke(2.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    withTransform({ translate(-0.7f * s, -0.7f * s) }) { drawPath(path, Color.White.copy(alpha = 0.45f), style = Stroke(0.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
    drawCircle(Color(0xFF1A1033), 1.9f * s, el)
    drawCircle(Color(0xFFECEFF1), 1.1f * s, el)
}
