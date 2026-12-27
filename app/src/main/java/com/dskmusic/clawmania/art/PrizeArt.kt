package com.dskmusic.clawmania.art

import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.content.RARITY_COLORS
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

/** Fotos de los premios propios ya decodificadas (se precargan fuera del dibujo). */
object PhotoCache {
    private val map = HashMap<String, ImageBitmap>()
    fun get(name: String): ImageBitmap? = synchronized(map) { map[name] }
    fun put(name: String, img: ImageBitmap) { synchronized(map) { map[name] = img } }
    fun load(dir: File, name: String, maxPx: Int = 384): ImageBitmap? {
        get(name)?.let { return it }
        val f = File(dir, name)
        if (!f.exists()) return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, opts)
        var s = 1
        while (opts.outWidth / (s * 2) >= maxPx && opts.outHeight / (s * 2) >= maxPx) s *= 2
        val bmp = BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = s }) ?: return null
        val ib = bmp.asImageBitmap()
        synchronized(map) { map[name] = ib }
        return ib
    }
    fun evict(name: String) { synchronized(map) { map.remove(name) } }
    fun clear() { synchronized(map) { map.clear() } }
}

/** Instante para imagenes fijas (exportar/guardar): el parpadeo nunca empieza antes de 0.3 s, asi que los ojos siempre salen abiertos. */
const val STILL_T = 0.25f

/** Formas que se salen del circulo unidad: la luz de sala se agranda para no oscurecer sus extremos. */
private val WIDE_SHAPES = setOf("dino", "sea", "beast", "sausagedog", "hopper", "mantis", "scorpion", "spider", "butterfly", "bird", "noteface", "bone", "saucer")

private fun Color.lt(f: Float) = lerp(this, Color.White, f)
private fun Color.dk(f: Float) = lerp(this, Color.Black, f)

private fun shade(base: Color, c: Offset, r: Float) = Brush.radialGradient(
    listOf(base.lt(0.38f), base, base.dk(0.32f)), center = Offset(c.x - r * 0.3f, c.y - r * 0.38f), radius = r * 1.55f,
)

private class Ctx(
    val c0: Color, val c1: Color, val c2: Color, val f: Set<String>, val front: Boolean, val hq: Boolean, val t: Float,
)

/**
 * Dibuja un premio centrado en ([cx],[cy]) con radio [rad] en pixeles. [yaw] y [tilt] giran y inclinan el premio (visor).
 * [roll] es el giro en el plano de la pantalla.
 */
fun DrawScope.drawPrize(
    p: Prize, cx: Float, cy: Float, rad: Float, roll: Float = 0f, shiny: Boolean = false, t: Float = 0f,
    yaw: Float = 0f, tilt: Float = 0f, hq: Boolean = true, colorblind: Boolean = false,
) {
    if (rad < 1.5f) return
    val deg = (roll * 180f / PI.toFloat())
    withTransform({
        translate(cx, cy)
        rotate(deg, Offset.Zero)
    }) {
        if (p.rarity >= 1 || shiny) {
            val gc = if (shiny) Color(0xFFFFE57F) else RARITY_COLORS[p.rarity.coerceIn(0, 4)]
            withTransform({ scale(rad, rad, Offset.Zero) }) { drawCircle(glowBrush(gc, hq), 1.45f, Offset.Zero) }
        }
        // capa aparte: la iluminacion final solo afecta a los pixeles del premio (su silueta)
        if (hq) drawContext.canvas.saveLayer(Rect(-rad * 1.7f, -rad * 1.7f, rad * 1.7f, rad * 1.7f), Paint())
        if (p.custom) drawCustom(p, rad, yaw) else {
            withTransform({ scale(rad, rad, Offset.Zero) }) {
                val front = cos(yaw) > -0.15f
                val cx0 = p.colors[0]; val c1 = p.colors[1]; val c2 = p.colors[2]
                val ctx = Ctx(cx0, c1, c2, p.feats, front, hq, t)
                withTransform({
                    translate(sin(yaw) * 0.1f, 0f)
                    scale(max(0.82f, abs(cos(yaw)) * 0.18f + 0.82f), 1f, Offset.Zero)
                }) {
                    backFeatures(p.shape, ctx)
                    body(p, ctx)
                    frontFeatures(p, ctx, yaw, tilt)
                }
            }
        }
        if (hq) {
            // siluetas alargadas: la luz abarca todo el animal (con radio 1 la cabeza y la cola caian en la tinta del borde y salian grises)
            val lr = if (p.shape in WIDE_SHAPES) rad * 1.6f else rad
            withTransform({ rotate(-deg, Offset.Zero); scale(lr, lr, Offset.Zero) }) { lighting(p.custom) }
            drawContext.canvas.restore()
        }
        if (shiny) sparkles(rad, t)
        if (colorblind && p.rarity >= 1) rarityMark(p.rarity, rad)
    }
}

// Pinceles en espacio unitario (radio 1): se crean una sola vez y se escalan con la transformacion del lienzo, asi no se
// instancian gradientes nuevos por premio y fotograma (con ~30 premios en pantalla era lo mas caro del dibujo).
private class Light(val core: Brush, val fill: Brush, val glow: Brush, val rim: Brush, val ink: Brush, val spec: Brush)

private fun lightBrushes(k: Float): Light {
    val ink = Color(0xFF1A1033)
    return Light(
        core = Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.10f * k), Color.Black.copy(alpha = 0.42f * k)), Offset(-0.28f, -0.34f), 1.45f),
        fill = Brush.radialGradient(listOf(Color(0xFFFFE0B2).copy(alpha = 0.16f * k), Color.Transparent), Offset(0.1f, 0.95f), 0.7f),
        glow = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f * k), Color.Transparent), Offset(-0.36f, -0.46f), 0.78f),
        rim = Brush.radialGradient(listOf(Color.Transparent, Color.Transparent, Color(0xFF9FD8FF).copy(alpha = 0.22f * k)), Offset(-0.14f, -0.16f), 1.12f),
        ink = Brush.radialGradient(0.74f to Color.Transparent, 0.93f to ink.copy(alpha = 0.22f * k), 1f to ink.copy(alpha = 0.5f * k), center = Offset.Zero, radius = 1.02f),
        spec = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f * k), Color.Transparent), Offset(-0.4f, -0.5f), 0.2f),
    )
}

private val LIGHT_FULL by lazy { lightBrushes(1f) }
private val LIGHT_SOFT by lazy { lightBrushes(0.6f) }
private val glowCache = HashMap<Long, Brush>()
private fun glowBrush(c: Color, hq: Boolean): Brush = synchronized(glowCache) {
    glowCache.getOrPut(c.value.toLong() * 2 + (if (hq) 1 else 0)) { Brush.radialGradient(listOf(c.copy(alpha = if (hq) 0.45f else 0.3f), Color.Transparent), Offset.Zero, 1.45f) }
}

/** Luz fija de la sala sobre la silueta ya dibujada (el lienzo llega escalado: 1 unidad = radio del premio). */
private fun DrawScope.lighting(custom: Boolean) {
    val k = if (custom) 0.6f else 1f
    val l = if (custom) LIGHT_SOFT else LIGHT_FULL
    val r = 1.7f
    drawCircle(l.core, r, Offset.Zero, blendMode = BlendMode.SrcAtop)   // sombra de nucleo y oclusion en el borde inferior
    drawCircle(l.fill, r, Offset.Zero, blendMode = BlendMode.SrcAtop)   // luz de relleno calida desde abajo
    drawCircle(l.glow, r, Offset.Zero, blendMode = BlendMode.SrcAtop)   // brillo difuso arriba a la izquierda
    drawCircle(l.rim, r, Offset.Zero, blendMode = BlendMode.SrcAtop)    // luz de borde fria abajo a la derecha
    drawCircle(l.ink, r, Offset.Zero, blendMode = BlendMode.SrcAtop)    // contorno de tinta suave ("sticker" de vinilo)
    // reflejo de ventana suave (media luna clara)
    drawArc(
        Color.White.copy(alpha = 0.2f * k), 195f, 55f, false, Offset(-0.78f, -0.78f), androidx.compose.ui.geometry.Size(1.56f, 1.56f),
        style = Stroke(0.07f, cap = StrokeCap.Round), blendMode = BlendMode.SrcAtop,
    )
    drawCircle(l.spec, r, Offset.Zero, blendMode = BlendMode.SrcAtop)   // punto especular
}
private fun DrawScope.sparkles(rad: Float, t: Float) {
    val n = 4
    for (i in 0 until n) {
        val a = t * 1.4f + i * (2f * PI.toFloat() / n)
        val ph = (sin(t * 3f + i * 1.7f) + 1f) / 2f
        val x = cos(a) * rad * 0.85f
        val y = sin(a * 1.3f) * rad * 0.8f
        val s = rad * (0.12f + 0.16f * ph)
        val path = Path().apply {
            moveTo(x, y - s); lineTo(x + s * 0.25f, y - s * 0.25f); lineTo(x + s, y); lineTo(x + s * 0.25f, y + s * 0.25f)
            lineTo(x, y + s); lineTo(x - s * 0.25f, y + s * 0.25f); lineTo(x - s, y); lineTo(x - s * 0.25f, y - s * 0.25f); close()
        }
        drawPath(path, Color.White.copy(alpha = 0.4f + 0.6f * ph))
    }
}

/** Marca extra para daltonismo: circulos/barras segun rareza (ademas del color y el icono de la ficha). */
private fun DrawScope.rarityMark(r: Int, rad: Float) {
    val y = -rad * 1.05f
    for (i in 0 until r) drawCircle(Color.White, rad * 0.07f, Offset((i - (r - 1) / 2f) * rad * 0.2f, y))
}

// ====================================================================== caracteristicas traseras
private fun DrawScope.backFeatures(shape: String, c: Ctx) {
    if (shape in SHAPE_DATA) return   // esas formas dibujan todo en body()/frontOwn()
    val f = c.f
    // aro de planeta: la mitad de atras queda detras del cuerpo (la de delante se dibuja tras la cara)
    if ("ring" in f && shape == "ball") withTransform({ rotate(-18f, Offset.Zero) }) {
        drawArc(c.c2.dk(0.2f), 180f, 180f, false, Offset(-1.35f, -0.18f), Size(2.7f, 0.6f), style = Stroke(0.12f))
    }
    if ("ears_round" in f) for (s in listOf(-1f, 1f)) {
        drawCircle(shade(c.c0, Offset(s * 0.62f, -0.62f), 0.3f), 0.3f, Offset(s * 0.62f, -0.62f))
        drawCircle(c.c1, 0.16f, Offset(s * 0.62f, -0.62f))
    }
    if ("ears_point" in f) for (s in listOf(-1f, 1f)) {
        val p = Path().apply { moveTo(s * 0.25f, -0.7f); lineTo(s * 0.78f, -1.05f); lineTo(s * 0.8f, -0.35f); close() }
        drawPath(p, c.c0.dk(0.1f));
        val q = Path().apply { moveTo(s * 0.4f, -0.68f); lineTo(s * 0.72f, -0.9f); lineTo(s * 0.72f, -0.5f); close() }
        drawPath(q, c.c1)
    }
    if ("ears_long" in f) for (s in listOf(-1f, 1f)) {
        drawOval(shade(c.c0, Offset(s * 0.3f, -1.0f), 0.5f), Offset(s * 0.3f - 0.2f, -1.55f), Size(0.4f, 1.1f))
        drawOval(c.c1, Offset(s * 0.3f - 0.1f, -1.4f), Size(0.2f, 0.75f))
    }
    if ("ears_drop" in f) for (s in listOf(-1f, 1f)) {
        drawOval(c.c0.dk(0.25f), Offset(s * 0.78f - 0.2f, -0.55f), Size(0.4f, 0.9f))
    }
    if ("mane" in f) {
        for (i in 0 until 10) {
            val a = i * 2f * PI.toFloat() / 10f
            drawCircle(c.c2.dk(0.05f), 0.28f, Offset(cos(a) * 0.82f, sin(a) * 0.82f))
        }
    }
    if ("horns" in f && shape != "dino") for (s in listOf(-1f, 1f)) {
        val p = Path().apply { moveTo(s * 0.18f, -0.78f); lineTo(s * 0.5f, -1.2f); lineTo(s * 0.52f, -0.72f); close() }
        if (shape != "bear" || f.size > 0) drawPath(p, c.c2.lt(0.3f))
    }
    if ("wings" in f) for (s in listOf(-1f, 1f)) {
        val p = Path().apply {
            moveTo(s * 0.6f, -0.1f); cubicTo(s * 1.4f, -0.9f, s * 1.5f, -0.1f, s * 1.25f, 0.35f); cubicTo(s * 1.1f, 0.2f, s * 0.9f, 0.3f, s * 0.7f, 0.35f); close()
        }
        drawPath(p, c.c1.lt(0.2f)); drawPath(p, c.c0.dk(0.2f), style = Stroke(0.05f))
    }
    if ("tail" in f && shape != "fish" && shape != "dino") {
        val p = Path().apply { moveTo(0.6f, 0.45f); cubicTo(1.3f, 0.5f, 1.4f, -0.2f, 1.1f, -0.35f) }
        drawPath(p, c.c0.dk(0.1f), style = Stroke(0.26f, cap = StrokeCap.Round))
    }
    if ("antenna" in f) {
        drawLine(c.c0.dk(0.4f), Offset(0f, -0.8f), Offset(0f, -1.15f), 0.07f, StrokeCap.Round)
        drawCircle(c.c2, 0.13f, Offset(0f, -1.18f)); drawCircle(Color.White.copy(alpha = 0.7f), 0.045f, Offset(-0.04f, -1.22f))
    }
    if ("propellers" in f || "propeller" in f || "rotor" in f) {
        drawLine(c.c0.dk(0.5f), Offset(0f, -0.55f), Offset(0f, -0.8f), 0.07f)
        drawLine(c.c2.dk(0.3f), Offset(-1f, -0.85f), Offset(1f, -0.85f), 0.08f, StrokeCap.Round)
    }
    if ("tentacles" in f) for (i in -2..2) {
        val x = i * 0.32f
        val p = Path().apply { moveTo(x, 0.5f); cubicTo(x - 0.15f, 0.9f, x + 0.2f, 1.0f, x + 0.05f, 1.25f) }
        drawPath(p, c.c0.dk(0.08f), style = Stroke(0.2f, cap = StrokeCap.Round))
    }
    if ("spikes" in f && shape in listOf("ball", "blob")) for (i in 0 until 12) {
        val a = i * 2f * PI.toFloat() / 12f
        val p = Path().apply {
            moveTo(cos(a - 0.14f) * 0.85f, sin(a - 0.14f) * 0.85f); lineTo(cos(a) * 1.12f, sin(a) * 1.12f); lineTo(cos(a + 0.14f) * 0.85f, sin(a + 0.14f) * 0.85f); close()
        }
        drawPath(p, c.c2.dk(0.05f))
    }
    if ("halo" in f) drawOval(Color(0xFFFFE57F), Offset(-0.45f, -1.2f), Size(0.9f, 0.28f), style = Stroke(0.07f))
    if ("rays" in f) for (i in 0 until 12) {
        val a = i * 2f * PI.toFloat() / 12f + c.t * 0.5f
        drawLine(c.c2, Offset(cos(a) * 0.95f, sin(a) * 0.95f), Offset(cos(a) * 1.25f, sin(a) * 1.25f), 0.12f, StrokeCap.Round)
    }
    if ("stick" in f) drawLine(Color(0xFFF5F5F5), Offset(0f, 0.5f), Offset(0.1f, 1.4f), 0.1f, StrokeCap.Round)
    if ("sail" in f && shape != "dino") {
        val p = Path().apply { moveTo(-0.4f, -0.25f); lineTo(-0.1f, -0.95f); lineTo(0.2f, -0.3f); lineTo(0.5f, -0.85f); lineTo(0.7f, -0.2f); close() }
        drawPath(p, c.c2)
    }
}

// ====================================================================== cuerpos
private fun DrawScope.body(p: Prize, c: Ctx) {
    SHAPE_DATA[p.shape]?.let { drawLayers(it.value.body, c); return }   // formas dibujadas por datos (ShapeData.kt)
    val c0 = c.c0; val c1 = c.c1; val c2 = c.c2
    when (p.shape) {
        "ball" -> drawCircle(shade(c0, Offset.Zero, 0.92f), 0.92f, Offset.Zero)
        "bear" -> {
            drawCircle(shade(c0, Offset.Zero, 0.9f), 0.9f, Offset(0f, 0.04f))
            drawOval(shade(c1, Offset(0f, 0.55f), 0.5f), Offset(-0.5f, 0.22f), Size(1f, 0.62f))
        }
        "blob" -> {
            val path = Path().apply {
                moveTo(-0.9f, 0.55f); cubicTo(-1.05f, -0.9f, 1.05f, -0.9f, 0.9f, 0.55f)
                quadraticTo(0.78f, 0.9f, 0.5f, 0.7f); quadraticTo(0.25f, 0.95f, 0f, 0.72f)
                quadraticTo(-0.25f, 0.95f, -0.5f, 0.7f); quadraticTo(-0.78f, 0.9f, -0.9f, 0.55f); close()
            }
            drawPath(path, shade(c0, Offset(0f, -0.1f), 1f))
        }
        "box" -> drawRoundRect(shade(c0, Offset.Zero, 1.1f), Offset(-0.88f, -0.88f), Size(1.76f, 1.76f), CornerRadius(0.26f))
        "capsule" -> withTransform({ rotate(-25f, Offset.Zero) }) {
            drawRoundRect(shade(c0, Offset.Zero, 1.1f), Offset(-0.6f, -0.98f), Size(1.2f, 1.96f), CornerRadius(0.6f))
            drawRect(c1.copy(alpha = 0.55f), Offset(-0.6f, -0.12f), Size(1.2f, 0.24f))
        }
        "star" -> {
            val path = starPath(1f, 0.52f, 5)
            drawPath(path, shade(c0, Offset.Zero, 1f)); drawPath(path, c0, style = Stroke(0.16f, join = StrokeJoin.Round))
            drawPath(path, shade(c0, Offset.Zero, 1f))
        }
        "heart" -> {
            val path = Path().apply {
                moveTo(0f, 0.9f); cubicTo(-1.35f, 0.05f, -0.95f, -0.95f, 0f, -0.45f); cubicTo(0.95f, -0.95f, 1.35f, 0.05f, 0f, 0.9f); close()
            }
            drawPath(path, shade(c0, Offset(0f, -0.1f), 1.1f))
        }
        "fish" -> {
            // cola con aleta bifurcada
            val tail = Path().apply {
                moveTo(-0.45f, 0f); cubicTo(-0.8f, -0.12f, -1.05f, -0.48f, -1.25f, -0.66f)
                cubicTo(-1.12f, -0.2f, -1.12f, 0.2f, -1.25f, 0.66f); cubicTo(-1.05f, 0.48f, -0.8f, 0.12f, -0.45f, 0f); close()
            }
            drawPath(tail, Brush.horizontalGradient(listOf(c2.lt(0.3f), c2.dk(0.1f)), -1.25f, -0.45f))
            // aleta dorsal (detras del cuerpo)
            val dors = Path().apply { moveTo(-0.4f, -0.45f); cubicTo(-0.3f, -1.0f, 0.2f, -1.02f, 0.45f, -0.55f); close() }
            drawPath(dors, Brush.verticalGradient(listOf(c2.lt(0.2f), c2.dk(0.05f)), -1.0f, -0.45f))
            // cuerpo con vientre claro y escamas
            drawOval(shade(c0, Offset(0.15f, 0f), 0.95f), Offset(-0.72f, -0.64f), Size(1.8f, 1.28f))
            drawOval(c1.copy(alpha = 0.55f), Offset(-0.38f, 0.1f), Size(1.2f, 0.42f))
            for (row in 0..1) for (k in 0..3) {
                val sx = -0.45f + k * 0.28f + row * 0.14f; val sy = -0.2f + row * 0.26f
                drawArc(c0.dk(0.22f).copy(alpha = 0.55f), 200f, 140f, false, Offset(sx - 0.11f, sy - 0.11f), Size(0.22f, 0.22f), style = Stroke(0.025f, cap = StrokeCap.Round))
            }
            // branquia
            drawArc(c0.dk(0.35f).copy(alpha = 0.7f), -70f, 140f, false, Offset(0.3f, -0.42f), Size(0.36f, 0.84f), style = Stroke(0.035f, cap = StrokeCap.Round))
        }
        "dino" -> drawDino(p, c)
        "robot" -> {
            for (s in listOf(-0.5f, 0.5f)) drawRoundRect(c0.dk(0.4f), Offset(s - 0.2f, 0.7f), Size(0.4f, 0.3f), CornerRadius(0.08f))
            drawRoundRect(shade(c0, Offset.Zero, 1.1f), Offset(-0.85f, -0.8f), Size(1.7f, 1.55f), CornerRadius(0.22f))
            drawRoundRect(c0.dk(0.35f), Offset(-0.85f, -0.8f), Size(1.7f, 1.55f), CornerRadius(0.22f), style = Stroke(0.05f))
        }
        "cloud" -> {
            val cs = listOf(Offset(-0.5f, 0.15f) to 0.45f, Offset(0f, -0.15f) to 0.6f, Offset(0.5f, 0.15f) to 0.45f, Offset(-0.15f, 0.35f) to 0.5f, Offset(0.25f, 0.35f) to 0.5f)
            for ((o, r) in cs) drawCircle(shade(c0, o, r), r, o)
        }
        "rocket" -> {
            for (s in listOf(-1f, 1f)) {
                val fin = Path().apply { moveTo(s * 0.35f, 0.3f); lineTo(s * 0.9f, 0.95f); lineTo(s * 0.35f, 0.8f); close() }
                drawPath(fin, c1)
            }
            drawOval(shade(c0, Offset.Zero, 1f), Offset(-0.42f, -0.95f), Size(0.84f, 1.95f))
            val nose = Path().apply { moveTo(-0.4f, -0.55f); quadraticTo(0f, -1.45f, 0.4f, -0.55f); close() }
            drawPath(nose, c1)
            drawCircle(c2.lt(0.35f), 0.2f, Offset(0f, -0.15f)); drawCircle(Color.White.copy(alpha = 0.7f), 0.07f, Offset(-0.06f, -0.21f))
        }
        "drop" -> {
            val path = Path().apply {
                moveTo(0f, -1.0f); cubicTo(0.2f, -0.55f, 0.85f, -0.1f, 0.85f, 0.35f)
                cubicTo(0.85f, 0.85f, 0.45f, 1.0f, 0f, 1.0f); cubicTo(-0.45f, 1.0f, -0.85f, 0.85f, -0.85f, 0.35f)
                cubicTo(-0.85f, -0.1f, -0.2f, -0.55f, 0f, -1.0f); close()
            }
            drawPath(path, shade(c0, Offset(0f, 0.15f), 1f))
        }
        "cone" -> {
            val cone = Path().apply { moveTo(-0.62f, -0.05f); lineTo(0f, 1.1f); lineTo(0.62f, -0.05f); close() }
            drawPath(cone, Brush.verticalGradient(listOf(c0.lt(0.2f), c0.dk(0.2f)), -0.05f, 1.1f))
            for (i in 0..2) drawLine(c0.dk(0.35f), Offset(-0.5f + i * 0.28f, 0.1f + i * 0.0f), Offset(-0.05f + i * 0.28f, 0.75f), 0.04f)
            drawCircle(shade(c1, Offset(0f, -0.4f), 0.66f), 0.66f, Offset(0f, -0.38f))
            drawCircle(c2, 0.14f, Offset(0.1f, -1.05f))
        }
        "disc" -> {
            drawOval(c0.dk(0.35f), Offset(-1f, -0.5f), Size(2f, 1.25f))
            drawOval(shade(c0, Offset(0f, -0.1f), 1f), Offset(-1f, -0.62f), Size(2f, 1.2f))
            if ("dome" in c.f) drawArc(c2.lt(0.3f), 180f, 180f, true, Offset(-0.5f, -0.95f), Size(1f, 0.95f))
            if ("hole" in c.f) drawOval(Color(0xFF2A1033), Offset(-0.3f, -0.3f), Size(0.6f, 0.38f))
            if ("shellmark" in c.f) for (i in -2..2) drawLine(c0.dk(0.3f), Offset(0f, 0.5f), Offset(i * 0.35f, -0.45f), 0.05f)
        }
        "car" -> {
            val wheelY = 0.5f
            drawRoundRect(shade(c0, Offset(0f, 0.1f), 1.2f), Offset(-1f, -0.05f), Size(2f, 0.78f), CornerRadius(0.25f))
            val cab = Path().apply { moveTo(-0.55f, -0.05f); lineTo(-0.35f, -0.6f); lineTo(0.4f, -0.6f); lineTo(0.7f, -0.05f); close() }
            drawPath(cab, c0.lt(0.1f))
            if ("windows" in c.f || true) {
                val w = Path().apply { moveTo(-0.42f, -0.1f); lineTo(-0.28f, -0.5f); lineTo(0.35f, -0.5f); lineTo(0.55f, -0.1f); close() }
                drawPath(w, c1.lt(0.3f))
            }
            for (s in listOf(-0.58f, 0.58f)) { drawCircle(c2.dk(0.2f), 0.27f, Offset(s, wheelY)); drawCircle(Color(0xFFBDBDBD), 0.11f, Offset(s, wheelY)) }
            if ("wagon" in c.f) drawRoundRect(c1, Offset(0.3f, -0.4f), Size(0.7f, 0.4f), CornerRadius(0.06f))
        }
        "pixel" -> {
            val rows = p.px.split("/")
            val cell = 1.76f / rows.size   // 8x8 (paquetes antiguos) o 12x12
            val pal = mapOf('1' to c0, '2' to c1, '3' to c2, 'd' to c0.dk(0.28f), 'l' to c0.lt(0.45f), 'w' to Color.White, 'k' to Color(0xFF263238))
            for ((ry, row) in rows.withIndex()) for ((rx, ch) in row.withIndex()) {
                val col = pal[ch] ?: continue
                drawRect(col, Offset(-0.88f + rx * cell, -0.88f + ry * cell), Size(cell + 0.004f, cell + 0.004f))
            }
        }
        "moon" -> {
            val a = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(-0.95f, -0.95f), Size(1.9f, 1.9f))) }
            val b = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(-0.35f, -1.05f), Size(1.8f, 1.8f))) }
            val cres = Path.combine(PathOperation.Difference, a, b)
            drawPath(cres, shade(c0, Offset(-0.3f, 0f), 1f))
        }
        "tri" -> {
            val path = Path().apply { moveTo(0f, -1f); lineTo(0.95f, 0.8f); lineTo(-0.95f, 0.8f); close() }
            drawPath(path, shade(c0, Offset(0f, 0.2f), 1.1f))
            drawPath(path, c0.dk(0.3f), style = Stroke(0.1f, join = StrokeJoin.Round))
            if (p.feats.contains("ornaments")) {
                drawCircle(c1.lt(0.3f), 0.1f, Offset(-0.2f, 0.2f)); drawCircle(c2, 0.1f, Offset(0.25f, 0.45f)); drawCircle(c2, 0.1f, Offset(0.05f, -0.2f))
            }
            if (p.feats.contains("folds")) drawLine(c2, Offset(0f, -1f), Offset(0.1f, 0.8f), 0.05f)
        }
        "gem" -> {
            val path = Path().apply { moveTo(-0.5f, -0.8f); lineTo(0.5f, -0.8f); lineTo(1f, -0.1f); lineTo(0f, 1f); lineTo(-1f, -0.1f); close() }
            drawPath(path, Brush.linearGradient(listOf(c0.lt(0.5f), c0, c0.dk(0.35f)), Offset(-1f, -1f), Offset(1f, 1f)))
            drawPath(path, c0.dk(0.4f), style = Stroke(0.05f, join = StrokeJoin.Round))
            drawLine(Color.White.copy(alpha = 0.5f), Offset(-1f, -0.1f), Offset(1f, -0.1f), 0.04f)
            drawLine(Color.White.copy(alpha = 0.5f), Offset(-0.5f, -0.8f), Offset(-0.25f, -0.1f), 0.04f)
            drawLine(Color.White.copy(alpha = 0.5f), Offset(0.5f, -0.8f), Offset(0.25f, -0.1f), 0.04f)
        }
        "cup" -> {
            val wrap = Path().apply { moveTo(-0.75f, 0.1f); lineTo(-0.55f, 0.95f); lineTo(0.55f, 0.95f); lineTo(0.75f, 0.1f); close() }
            drawPath(wrap, Brush.horizontalGradient(listOf(c1.dk(0.15f), c1.lt(0.15f), c1.dk(0.15f)), -0.75f, 0.75f))
            for (i in -2..2) drawLine(c1.dk(0.3f), Offset(i * 0.28f, 0.15f), Offset(i * 0.22f, 0.9f), 0.035f)
            drawArc(shade(c0, Offset(0f, -0.3f), 1f), 180f, 180f, true, Offset(-0.95f, -0.95f), Size(1.9f, 1.9f).copy(height = 1.9f))
            drawCircle(shade(c2, Offset(0f, -1.0f), 0.2f), 0.2f, Offset(0f, -0.98f))
            if ("steam" in c.f) drawLine(Color.White.copy(alpha = 0.6f), Offset(0.2f, -1.1f), Offset(0.3f, -1.45f), 0.06f, StrokeCap.Round)
        }
        else -> drawCircle(shade(c0, Offset.Zero, 0.92f), 0.92f, Offset.Zero)
    }
}

/** Dino de perfil con el mismo lenguaje que los peluches: cuerpo en judia, vientre claro, cabeza redonda y rasgos propios. */
private fun DrawScope.drawDino(p: Prize, c: Ctx) {
    val f = c.f
    val c0 = c.c0; val c1 = c.c1; val c2 = c.c2
    val long = "longneck" in f
    val head = if (long) Offset(0.62f, -0.9f) else Offset(0.5f, -0.34f)
    val hr = if (long) 0.34f else 0.44f
    // cola
    val tail = Path().apply { moveTo(-0.55f, -0.05f); cubicTo(-1.0f, -0.1f, -1.3f, 0.3f, -1.42f, 0.72f); cubicTo(-1.1f, 0.6f, -0.8f, 0.64f, -0.45f, 0.62f); close() }
    drawPath(tail, c0.dk(0.14f))
    // placas del lomo (detras del cuerpo, asoman por arriba)
    if ("sail" in f) {
        drawOval(c2.dk(0.05f), Offset(-0.72f, -0.95f), Size(1.3f, 1.35f))
        for (k in -2..2) drawLine(c2.lt(0.35f), Offset(-0.07f, -0.12f), Offset(-0.07f + k * 0.22f, -0.84f + kotlin.math.abs(k) * 0.07f), 0.035f)
    }
    if ("spikes" in f) for (i in 0..4) {
        val a = (205f + i * 27f) * PI.toFloat() / 180f
        val px = -0.15f + cos(a) * 0.9f; val py = 0.18f + sin(a) * 0.66f
        val nx = cos(a); val ny = sin(a); val tx = -ny; val ty = nx
        val s = 0.3f - 0.03f * i
        drawPath(Path().apply { moveTo(px + tx * 0.13f, py + ty * 0.13f); lineTo(px + nx * s, py + ny * s); lineTo(px - tx * 0.13f, py - ty * 0.13f); close() }, c2)
    }
    // patas
    for (s in listOf(-0.5f, 0.22f)) drawRoundRect(c0.dk(0.28f), Offset(s - 0.17f, 0.5f), Size(0.34f, 0.46f), CornerRadius(0.15f))
    // cuello largo
    if (long) drawLine(c0.dk(0.05f), Offset(0.4f, 0.0f), head, 0.42f, StrokeCap.Round)
    // cuerpo y vientre
    drawOval(shade(c0, Offset(-0.25f, 0.05f), 0.95f), Offset(-0.98f, -0.42f), Size(1.8f, 1.22f))
    drawOval(c1.copy(alpha = 0.9f), Offset(-0.58f, 0.22f), Size(1.0f, 0.5f))
    if ("armor" in f) for (k in 0..4) {
        val a = (205f + k * 27f) * PI.toFloat() / 180f
        drawCircle(c2.dk(0.05f), 0.13f, Offset(-0.15f + cos(a) * 0.62f, 0.18f + sin(a) * 0.42f))
    }
    // cabeza con hocico
    drawCircle(shade(c0, head, hr), hr, head)
    drawOval(c1.lt(0.1f), Offset(head.x + hr * 0.15f, head.y + hr * 0.05f), Size(hr * 1.1f, hr * 0.7f))
    if ("horns" in f) {
        for (s in listOf(-0.04f, 0.2f)) drawPath(Path().apply { moveTo(head.x + s, head.y - hr * 0.85f); lineTo(head.x + s + 0.1f, head.y - hr * 1.5f); lineTo(head.x + s + 0.2f, head.y - hr * 0.8f); close() }, c1.lt(0.3f))
        drawPath(Path().apply { moveTo(head.x + hr * 0.85f, head.y - hr * 0.1f); lineTo(head.x + hr * 1.35f, head.y - hr * 0.55f); lineTo(head.x + hr * 1.1f, head.y + hr * 0.2f); close() }, c1.lt(0.3f))
    }
    if ("feathers" in f) for (k in 0..2) drawOval(c2, Offset(head.x - 0.22f + k * 0.13f, head.y - hr * 1.4f - k * 0.02f), Size(0.11f, 0.32f))
}

private fun starPath(outer: Float, inner: Float, n: Int): Path = Path().apply {
    for (i in 0 until n * 2) {
        val r = if (i % 2 == 0) outer else inner
        val a = -PI.toFloat() / 2f + i * PI.toFloat() / n
        val x = cos(a) * r; val y = sin(a) * r
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

// ====================================================================== caracteristicas delanteras y cara
private fun faceAnchor(shape: String, f: Set<String> = emptySet()): Triple<Float, Float, Float> = when (shape) {
    "ball" -> Triple(0f, 0.05f, 1f)
    "bear" -> Triple(0f, 0.1f, 0.95f)
    "blob" -> Triple(0f, -0.05f, 1f)
    "box" -> Triple(0f, 0f, 1f)
    "capsule" -> Triple(0f, 0f, 0.85f)
    "star" -> Triple(0f, 0.08f, 0.62f)
    "heart" -> Triple(0f, -0.08f, 0.72f)
    "fish" -> Triple(0.5f, -0.1f, 0.7f)
    "dino" -> if ("longneck" in f) Triple(0.62f, -0.9f, 0.46f) else Triple(0.5f, -0.34f, 0.52f)
    "robot" -> Triple(0f, -0.08f, 0.95f)
    "cloud" -> Triple(0f, 0.12f, 0.85f)
    "rocket" -> Triple(0f, 0.6f, 0.4f)
    "drop" -> Triple(0f, 0.25f, 0.75f)
    "cone" -> Triple(0f, -0.38f, 0.62f)
    "disc" -> Triple(0f, -0.02f, 0.7f)
    "moon" -> Triple(-0.45f, 0f, 0.5f)
    "tri" -> Triple(0f, 0.35f, 0.62f)
    "gem" -> Triple(0f, -0.1f, 0.55f)
    "cup" -> Triple(0f, -0.35f, 0.58f)
    else -> Triple(0f, 0f, 0.8f)
}

private fun DrawScope.frontFeatures(p: Prize, c: Ctx, yaw: Float, tilt: Float) {
    val f = c.f
    val c0 = c.c0; val c1 = c.c1; val c2 = c.c2
    if (p.shape == "pixel") {
        if ("glitch" in f) for (i in 0 until 6) {
            val y = -0.8f + ((c.t * 2f + i * 0.37f) % 1f) * 1.6f
            drawRect(Color.White.copy(alpha = 0.35f), Offset(-0.9f, y), Size(1.8f, 0.07f))
        }
        return
    }
    SHAPE_DATA[p.shape]?.let { frontOwn(p, c, it.value, yaw, tilt); return }
    if ("spots" in f) for ((i, o) in listOf(Offset(-0.45f, -0.4f), Offset(0.4f, -0.5f), Offset(0.55f, 0.35f), Offset(-0.5f, 0.45f), Offset(0f, 0.75f)).withIndex()) {
        drawCircle(c2.copy(alpha = 0.75f), 0.12f + 0.03f * (i % 2), o)
    }
    if ("stripes" in f) for (i in -1..1) drawLine(c2.copy(alpha = 0.5f), Offset(i * 0.45f - 0.15f, -0.8f), Offset(i * 0.45f + 0.15f, -0.45f), 0.12f, StrokeCap.Round)
    if ("sprinkles" in f) for ((i, o) in listOf(Offset(-0.5f, -0.4f), Offset(0.45f, -0.45f), Offset(-0.2f, 0.4f), Offset(0.5f, 0.3f), Offset(0f, -0.65f)).withIndex()) {
        val col = if (i % 2 == 0) Color.White else c2
        drawLine(col, o, o + Offset(0.1f, 0.05f * (i - 2)), 0.06f, StrokeCap.Round)
    }
    if ("rainbow" in f) {
        val cols = listOf(Color(0xFFFF5252), Color(0xFFFFB300), Color(0xFFFFEE58), Color(0xFF66BB6A), Color(0xFF42A5F5), Color(0xFFAB47BC))
        for ((i, col) in cols.withIndex()) drawArc(col.copy(alpha = 0.8f), 200f, 140f, false, Offset(-0.7f + i * 0.04f, -0.55f + i * 0.04f).let { it }, Size(1.4f - i * 0.08f, 1.4f - i * 0.08f), style = Stroke(0.05f))
    }
    if ("shellmark" in f && p.shape != "disc") {
        for (i in 0..2) drawArc(c2.dk(0.25f).copy(alpha = 0.7f), 190f, 160f, false, Offset(-0.7f + i * 0.1f, -0.2f + i * 0.2f - 0.5f), Size(1.4f - i * 0.2f, 1.2f - i * 0.2f), style = Stroke(0.06f))
    }
    if ("star_mark" in f) drawPath(starPath(0.28f, 0.13f, 5), c2.lt(0.15f).let { Color(0xFFFFEB3B) }.copy(alpha = 0.95f)).also { }
    if ("note" in f) {
        drawCircle(Color.White, 0.18f, Offset(-0.1f, 0.5f)); drawLine(Color.White, Offset(0.06f, 0.5f), Offset(0.06f, -0.4f), 0.07f)
        drawLine(Color.White, Offset(0.06f, -0.4f), Offset(0.45f, -0.25f), 0.1f, StrokeCap.Round)
    }
    if ("knobs" in f) for (i in -1..1) {
        val o = Offset(i * 0.45f, -0.45f)
        drawCircle(Color(0xFF263238), 0.17f, o); drawLine(c2.lt(0.4f), o, o + Offset(0.08f * i + 0.04f, -0.12f), 0.05f, StrokeCap.Round)
    }
    if ("keys" in f) {
        drawRect(Color.White, Offset(-0.8f, 0.2f), Size(1.6f, 0.55f))
        for (i in -3..3) drawLine(Color(0xFF212121), Offset(i * 0.2f + 0.1f, 0.2f), Offset(i * 0.2f + 0.1f, 0.5f), 0.07f)
    }
    if ("pads" in f) for (i in 0..2) for (j in 0..1) drawRoundRect(if ((i + j) % 2 == 0) c2 else c1.lt(0.4f), Offset(-0.7f + i * 0.5f, 0.05f + j * 0.4f), Size(0.4f, 0.32f), CornerRadius(0.05f))
    if ("cables" in f) {
        val pa = Path().apply { moveTo(-0.7f, 0.7f); cubicTo(-0.2f, 1.1f, 0.2f, 0.4f, 0.7f, 0.8f) }
        drawPath(pa, c2, style = Stroke(0.06f, cap = StrokeCap.Round))
    }
    if ("drumhead" in f) { drawOval(Color(0xFFF5F5F5), Offset(-0.8f, -0.5f), Size(1.6f, 0.9f)); drawOval(c0.dk(0.2f), Offset(-0.8f, -0.5f), Size(1.6f, 0.9f), style = Stroke(0.06f)) }
    if ("grooves" in f) for (i in 1..3) drawOval(c0.lt(0.2f), Offset(-1f + i * 0.2f, -0.62f + i * 0.12f), Size(2f - i * 0.4f, 1.2f - i * 0.24f), style = Stroke(0.025f))
    if ("strings" in f) for (i in -1..1) drawLine(Color.White.copy(alpha = 0.8f), Offset(i * 0.15f, -0.6f), Offset(i * 0.15f, 0.6f), 0.025f)
    if ("headphones" in f) {
        drawArc(Color(0xFF263238), 180f, 180f, false, Offset(-0.95f, -1.05f), Size(1.9f, 1.8f), style = Stroke(0.14f))
        for (s in listOf(-1f, 1f)) drawRoundRect(c2, Offset(s * 0.95f - 0.15f, -0.15f), Size(0.3f, 0.5f), CornerRadius(0.1f))
    }
    if ("panels" in f) for (s in listOf(-1f, 1f)) { drawRect(c1, Offset(s * 1.1f - 0.25f, -0.3f), Size(0.5f, 0.6f)); drawRect(c0.dk(0.4f), Offset(s * 1.1f - 0.25f, -0.3f), Size(0.5f, 0.6f), style = Stroke(0.03f)) }
    if ("lights" in f) for (i in -2..2) drawCircle(Color(0xFFFFEB3B).copy(alpha = 0.6f + 0.4f * sin(c.t * 6f + i)), 0.07f, Offset(i * 0.28f, 0.3f))
    if ("slots" in f) for (i in -1..1) drawRoundRect(Color(0xFF263238), Offset(i * 0.4f - 0.14f, -0.62f), Size(0.28f, 0.08f), CornerRadius(0.03f))
    if ("gears" in f) drawCircle(c2, 0.13f, Offset(0.55f, 0.5f), style = Stroke(0.06f))
    if ("bolt" in f) {
        val b = Path().apply { moveTo(0.1f, 0.35f); lineTo(-0.2f, 0.7f); lineTo(0f, 0.7f); lineTo(-0.1f, 0.98f); lineTo(0.25f, 0.6f); lineTo(0.05f, 0.6f); close() }
        drawPath(b, Color(0xFFFFEB3B))
    }
    if ("armor" in f && p.shape != "dino") for (i in -1..1) drawLine(c2, Offset(i * 0.35f, -0.35f), Offset(i * 0.35f, 0.1f), 0.12f, StrokeCap.Round)
    if ("bone" in f || "bones" in f) {
        drawLine(Color.White.copy(alpha = 0.8f), Offset(-0.5f, 0.55f), Offset(0.5f, 0.55f), 0.1f, StrokeCap.Round)
        for (s in listOf(-0.5f, 0.5f)) { drawCircle(Color.White.copy(alpha = 0.8f), 0.09f, Offset(s, 0.5f)); drawCircle(Color.White.copy(alpha = 0.8f), 0.09f, Offset(s, 0.6f)) }
    }
    if ("emblem" in f) { drawPath(starPath(0.3f, 0.14f, 5), c2.lt(0.2f)) }
    if ("bubbles" in f) { drawCircle(Color.White.copy(alpha = 0.6f), 0.09f, Offset(0.2f, -0.4f + 0.1f * sin(c.t * 3f))); drawCircle(Color.White.copy(alpha = 0.6f), 0.06f, Offset(-0.2f, -0.1f)) }
    if ("candles" in f) for (i in -1..1) {
        drawRect(Color.White, Offset(i * 0.35f - 0.04f, -1.25f), Size(0.08f, 0.3f)); drawCircle(Color(0xFFFFC107), 0.07f, Offset(i * 0.35f, -1.3f))
    }
    if ("ribbon" in f) { drawRect(c2, Offset(-0.09f, -0.88f), Size(0.18f, 1.76f)); drawRect(c2, Offset(-0.88f, -0.09f), Size(1.76f, 0.18f)) }
    if ("swirl" in f) drawArc(c1, 0f, 270f, false, Offset(-0.5f, -0.25f), Size(1f, 0.6f), style = Stroke(0.1f, cap = StrokeCap.Round))
    if ("confetti" in f) for (i in 0 until 7) {
        val a = i * 0.9f
        drawCircle(listOf(c1, c2, Color.White)[i % 3], 0.06f, Offset(cos(a) * 0.5f, sin(a * 1.7f) * 0.5f + 0.15f))
    }
    if ("ornaments" in f && p.shape != "tri") drawCircle(c2, 0.1f, Offset(0.3f, 0.3f))
    if ("snow" in f) { drawCircle(Color.White, 0.9f, Offset(0f, 0.04f)); drawCircle(Color(0xFFE3F2FD), 0.55f, Offset(0f, -0.62f)) }
    if ("jack" in f) {
        val tri = Path().apply { moveTo(-0.32f, -0.15f); lineTo(-0.12f, -0.4f); lineTo(0.02f, -0.15f); close() }
        drawPath(tri, Color(0xFF3E2723)); drawPath(Path().apply { moveTo(0.1f, -0.15f); lineTo(0.28f, -0.4f); lineTo(0.4f, -0.15f); close() }, Color(0xFF3E2723))
        drawLine(c1.dk(0.5f), Offset(0f, -0.9f), Offset(0.05f, -1.1f), 0.12f, StrokeCap.Round)
    }
    if ("leaf" in f) { val l = Path().apply { moveTo(0.5f, -0.85f); quadraticTo(1f, -1.05f, 0.9f, -0.5f); quadraticTo(0.5f, -0.55f, 0.5f, -0.85f); close() }; drawPath(l, c2) }
    if ("hat" in f) drawPath(Path().apply { moveTo(-0.3f, -0.8f); lineTo(0f, -1.45f); lineTo(0.3f, -0.8f); close() }, c2)
    if ("flame" in f && p.shape == "rocket") {
        val fl = Path().apply { moveTo(-0.25f, 0.95f); lineTo(0f, 1.5f + 0.15f * sin(c.t * 18f)); lineTo(0.25f, 0.95f); close() }
        drawPath(fl, Color(0xFFFFA726)); drawPath(Path().apply { moveTo(-0.12f, 0.95f); lineTo(0f, 1.25f); lineTo(0.12f, 0.95f); close() }, Color(0xFFFFEE58))
    } else if ("flame" in f) {
        val fl = Path().apply { moveTo(-0.2f, -0.9f); lineTo(0f, -1.45f + 0.1f * sin(c.t * 14f)); lineTo(0.2f, -0.9f); close() }
        drawPath(fl, Color(0xFFFFA726))
    }
    if ("fins" in f && p.shape != "fish") for (s in listOf(-1f, 1f)) {
        val fin = Path().apply { moveTo(s * 0.85f, 0f); lineTo(s * 1.25f, 0.25f); lineTo(s * 0.8f, 0.4f); close() }
        drawPath(fin, c2.lt(0.15f))
    }
    if ("fins" in f && p.shape == "fish") {
        val fin = Path().apply { moveTo(0.1f, 0.12f); cubicTo(-0.1f, 0.25f, -0.35f, 0.5f, -0.5f, 0.62f); cubicTo(-0.2f, 0.66f, 0.05f, 0.5f, 0.2f, 0.3f); close() }
        drawPath(fin, c2.lt(0.15f).copy(alpha = 0.95f))
    }
    if ("tail" in f && p.shape == "dino") { }
    if ("claws" in f) for (s in listOf(-1f, 1f)) { drawCircle(c0.dk(0.1f), 0.22f, Offset(s * 1.0f, 0.1f)); drawCircle(c1.copy(alpha = 0.6f), 0.07f, Offset(s * 1.05f, 0.05f)) }

    // ---- cara
    if (!c.front) return
    // toda mascota o personaje lleva cara: si no define ninguna, ojos y sonrisa por defecto
    val hasFace = listOf("eyes", "eyes_big", "eyes_patch", "visor", "screen").any { it in f }
    val ff = if (hasFace) f else f + setOf("eyes", "smile", "cheeks")
    val (fx, fy, fs) = faceAnchor(p.shape, f)
    val ox = sin(yaw) * 0.12f * fs
    val oy = sin(tilt) * 0.1f * fs
    withTransform({ translate(fx + ox, fy + oy); scale(fs, fs, Offset.Zero) }) {
        if ("snout" in ff) {
            drawOval(c1.lt(0.1f), Offset(-0.3f, 0.08f), Size(0.6f, 0.42f)); drawOval(Color(0xFF3E2723), Offset(-0.1f, 0.12f), Size(0.2f, 0.12f))
        }
        if ("eyes_patch" in ff) for (s in listOf(-1f, 1f)) drawOval(c1, Offset(s * 0.32f - 0.14f, -0.22f), Size(0.28f, 0.36f))
        // parpadeo aleatorio: cada tramo de 2.2 s decide (hash) si parpadea y cuando; ojos aplastados 0.14 s
        val slot = floor(c.t / 2.2f); val hr = (sin(slot * 12.9898f + p.id.hashCode() * 0.37f) * 43758.547f).let { it - floor(it) }
        val ph = c.t - slot * 2.2f - (0.3f + hr * 1.6f)
        val bk = if (hr < 0.7f && ph in 0f..0.14f) 0.12f else 1f
        withTransform({ scale(1f, bk, Offset(0f, -0.07f)) }) {
        if ("eyes_patch" in ff && "eyes" !in ff && "eyes_big" !in ff) for (s in listOf(-1f, 1f)) {
            // ojos sobre el parche: blancos si el parche es oscuro, oscuros si es claro
            val dark = c1.luminance() < 0.45f
            val px = s * 0.32f; val py = -0.04f
            if (dark) drawCircle(Color.White, 0.1f, Offset(px, py))
            drawCircle(if (dark) Color(0xFF111111) else Color(0xFF263238), if (dark) 0.06f else 0.09f, Offset(px + 0.01f, py))
            drawCircle(Color.White, 0.03f, Offset(px - 0.02f, py - 0.03f))
        }
        if ("eyes" in ff) for (s in listOf(-1f, 1f)) {
            if (p.shape == "fish" || p.shape == "dino") break
            drawCircle(Color(0xFF263238), 0.09f, Offset(s * 0.3f, -0.08f)); drawCircle(Color.White, 0.03f, Offset(s * 0.3f - 0.03f, -0.11f))
        }
        if (("eyes" in ff) && (p.shape == "fish" || p.shape == "dino")) {
            drawCircle(Color(0xFF263238), 0.1f, Offset(0.1f, -0.08f)); drawCircle(Color.White, 0.035f, Offset(0.07f, -0.11f))
        }
        if ("eyes_big" in ff) for (s in listOf(-1f, 1f)) {
            drawCircle(Color.White, 0.19f, Offset(s * 0.3f, -0.05f)); drawCircle(Color(0xFF263238), 0.1f, Offset(s * 0.3f + 0.02f, -0.04f)); drawCircle(Color.White, 0.035f, Offset(s * 0.3f - 0.01f, -0.09f))
        }
        }
        if ("visor" in ff) {
            drawRoundRect(Color(0xFF263238), Offset(-0.62f, -0.3f), Size(1.24f, 0.5f), CornerRadius(0.2f)); drawRoundRect(c2.copy(alpha = 0.45f), Offset(-0.56f, -0.26f), Size(0.8f, 0.14f), CornerRadius(0.07f))
        }
        if ("screen" in ff) {
            drawRoundRect(Color(0xFF102027), Offset(-0.58f, -0.32f), Size(1.16f, 0.62f), CornerRadius(0.1f))
            for (s in listOf(-1f, 1f)) drawLine(Color(0xFF69F0AE), Offset(s * 0.25f - 0.08f, -0.05f), Offset(s * 0.25f + 0.08f, -0.05f), 0.09f, StrokeCap.Round)
        }
        if ("cheeks" in ff) for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFFF8A80).copy(alpha = 0.55f), 0.1f, Offset(s * 0.5f, 0.12f))
        if ("whiskers" in ff) for (s in listOf(-1f, 1f)) for (k in -1..1) drawLine(Color(0xFF455A64), Offset(s * 0.5f, 0.1f + k * 0.04f), Offset(s * 0.85f, 0.04f + k * 0.12f), 0.025f)
        if ("smile" in ff) drawArc(Color(0xFF263238), 20f, 140f, false, Offset(-0.15f, 0.05f), Size(0.3f, 0.22f), style = Stroke(0.045f, cap = StrokeCap.Round))
        if ("beak" in ff) drawPath(Path().apply { moveTo(-0.12f, 0.08f); lineTo(0.12f, 0.08f); lineTo(0f, 0.28f); close() }, Color(0xFFFF9800))
        if ("glasses" in ff) for (s in listOf(-1f, 1f)) drawCircle(Color(0xFF263238), 0.2f, Offset(s * 0.3f, -0.08f), style = Stroke(0.04f))
    }
    if ("ring" in f && p.shape == "ball") withTransform({ rotate(-18f, Offset.Zero) }) {
        drawArc(c.c2.lt(0.15f), 0f, 180f, false, Offset(-1.35f, -0.18f), Size(2.7f, 0.6f), style = Stroke(0.12f))
    }
    if ("bow" in f) {
        val o = Offset(0.55f, -0.62f)
        drawPath(Path().apply { moveTo(o.x, o.y); lineTo(o.x - 0.3f, o.y - 0.18f); lineTo(o.x - 0.3f, o.y + 0.18f); close() }, c2)
        drawPath(Path().apply { moveTo(o.x, o.y); lineTo(o.x + 0.3f, o.y - 0.18f); lineTo(o.x + 0.3f, o.y + 0.18f); close() }, c2)
        drawCircle(c2.dk(0.2f), 0.08f, o)
    }
    if ("scarf" in f) { drawRoundRect(c2, Offset(-0.8f, 0.32f), Size(1.6f, 0.2f), CornerRadius(0.1f)); drawRoundRect(c2, Offset(0.2f, 0.4f), Size(0.22f, 0.5f), CornerRadius(0.08f)) }
    if ("crown" in f) withTransform({ if (p.shape == "dino") { translate(0.5f, 0.04f); scale(0.7f, 0.7f, Offset(0f, -0.75f)) } }) {
        val cr = Path().apply { moveTo(-0.45f, -0.75f); lineTo(-0.55f, -1.2f); lineTo(-0.2f, -0.95f); lineTo(0f, -1.3f); lineTo(0.2f, -0.95f); lineTo(0.55f, -1.2f); lineTo(0.45f, -0.75f); close() }
        drawPath(cr, Color(0xFFFFD54F)); drawPath(cr, Color(0xFFFF8F00), style = Stroke(0.04f, join = StrokeJoin.Round))
        drawCircle(Color(0xFFFF4081), 0.06f, Offset(0f, -1.1f))
    }
    if (("gloss" in f || p.rarity >= 2) && p.shape in listOf("ball", "bear", "blob", "cloud", "drop")) {
        drawOval(Color.White.copy(alpha = if ("gloss" in f) 0.5f else 0.28f), Offset(-0.62f, -0.78f), Size(0.55f, 0.28f))
    }
    if ("glow" in f && c.hq) drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.3f + 0.15f * sin(c.t * 3f)), Color.Transparent), Offset.Zero, 1.1f), 1.1f)
    if ("burst" in f) for (i in 0 until 10) {
        val a = i * 2f * PI.toFloat() / 10f + c.t
        drawLine(Color.White.copy(alpha = 0.8f), Offset(cos(a) * 0.5f, sin(a) * 0.5f), Offset(cos(a) * 0.85f, sin(a) * 0.85f), 0.06f, StrokeCap.Round)
    }
    if ("waves" in f) for (i in -1..1) drawArc(c2.copy(alpha = 0.7f), 200f, 140f, false, Offset(-0.5f + i * 0.0f, i * 0.3f - 0.1f), Size(1f, 0.4f), style = Stroke(0.05f, cap = StrokeCap.Round))
    if ("stars" in f) for (i in 0 until 4) {
        val a = i * 1.6f + 0.4f
        drawCircle(Color.White.copy(alpha = 0.5f + 0.4f * sin(c.t * 2f + i)), 0.05f, Offset(cos(a) * 0.55f, sin(a) * 0.45f - 0.1f))
    }
    if ("dome" in f && p.shape != "disc") { }
    if ("wand" in f) drawLine(Color(0xFFE1BEE7), Offset(0.5f, 0.5f), Offset(1.1f, 1.1f), 0.07f, StrokeCap.Round)
    if ("pearls" in f) for (i in 0 until 5) drawCircle(Color(0xFF3E2723), 0.07f, Offset(-0.4f + (i % 3) * 0.3f, 0.5f + (i / 3) * 0.2f))
    if ("basket" in f) drawRoundRect(Color(0xFF8D6E63), Offset(-0.25f, 0.85f), Size(0.5f, 0.3f), CornerRadius(0.05f))
}

// ====================================================================== premios propios con foto
private fun DrawScope.drawCustom(p: Prize, rad: Float, yaw: Float) {
    val base = p.colors[0]
    val img = PhotoCache.get(p.photo)
    val sw = if (p.frame == 0) 0f else rad * 0.1f
    val frameColor = when (p.frame) {
        1 -> Color(0xFFFFD54F); 2 -> Color(0xFF00E5FF); 3 -> Color(0xFF8D6E63); 4 -> Color.White; else -> base.dk(0.2f)
    }
    if (p.shape == "heart" || p.shape == "star" || p.shape == "hex") { drawCustomShape(p, rad, img, base, sw, frameColor); return }
    val w: Float; val h: Float; val corner: Float
    when (p.shape) {
        "card" -> { w = rad * 1.35f; h = rad * 1.8f; corner = rad * 0.14f }
        "capsule" -> { w = rad * 1.25f; h = rad * 1.9f; corner = rad * 0.62f }
        "ball" -> { w = rad * 1.85f; h = rad * 1.85f; corner = rad * 0.93f }
        "cushion" -> { w = rad * 1.8f; h = rad * 1.6f; corner = rad * 0.4f }
        else -> { w = rad * 1.7f; h = rad * 1.7f; corner = rad * 0.72f }          // peluche
    }
    if (p.shape == "plush") {
        for (s in listOf(-1f, 1f)) drawCircle(base.dk(0.1f), rad * 0.34f, Offset(s * rad * 0.68f, -rad * 0.72f))
    }
    val tl = Offset(-w / 2f, -h / 2f)
    drawRoundRect(base.dk(0.15f), tl + Offset(0f, rad * 0.05f), Size(w, h), CornerRadius(corner))
    drawRoundRect(Brush.linearGradient(listOf(base.lt(0.35f), base, base.dk(0.25f)), tl, tl + Offset(w, h)), tl, Size(w, h), CornerRadius(corner))
    if (p.shape == "cushion") for (s in listOf(-1f, 1f)) drawCircle(base.dk(0.3f), rad * 0.06f, Offset(s * w * 0.42f, -h * 0.4f))
    val inset = rad * 0.16f + sw
    val iw = w - inset * 2f; val ih = h - inset * 2f
    val inner = Path().apply { addRoundRect(RoundRect(Rect(Offset(-iw / 2f, -ih / 2f), Size(iw, ih)), CornerRadius(max(2f, corner - inset)))) }
    clipPath(inner) {
        if (img != null) {
            val scale = max(iw / img.width, ih / img.height)
            val dw = (img.width * scale).toInt().coerceAtLeast(1); val dh = (img.height * scale).toInt().coerceAtLeast(1)
            drawImage(img, dstOffset = IntOffset((-dw / 2f).toInt(), (-dh / 2f).toInt()), dstSize = IntSize(dw, dh))
        } else drawRect(base.lt(0.5f), Offset(-iw / 2f, -ih / 2f), Size(iw, ih))
    }
    if (sw > 0f) {
        drawRoundRect(frameColor, tl + Offset(inset - sw, inset - sw), Size(iw + sw * 2f, ih + sw * 2f), CornerRadius(max(2f, corner - inset + sw)), style = Stroke(sw))
        if (p.frame == 4) drawRoundRect(Color.Black, tl + Offset(inset - sw, inset - sw), Size(iw + sw * 2f, ih + sw * 2f), CornerRadius(1f), style = Stroke(sw * 0.3f))
    }
    drawOval(Color.White.copy(alpha = 0.25f), Offset(-w * 0.42f, -h * 0.46f), Size(w * 0.4f, h * 0.12f))
}

/** Formas propias con silueta (corazon, estrella, hexagono): la foto se recorta a la forma interior. */
private fun customPath(shape: String, k: Float): Path = when (shape) {
    "heart" -> Path().apply { moveTo(0f, 0.9f * k); cubicTo(-1.35f * k, 0.05f * k, -0.95f * k, -0.95f * k, 0f, -0.45f * k); cubicTo(0.95f * k, -0.95f * k, 1.35f * k, 0.05f * k, 0f, 0.9f * k); close() }
    "star" -> starPath(k, k * 0.55f, 5)
    else -> Path().apply { for (i in 0 until 6) { val a = (i * 60f - 90f) * PI.toFloat() / 180f; if (i == 0) moveTo(cos(a) * k, sin(a) * k) else lineTo(cos(a) * k, sin(a) * k) }; close() }
}

private fun DrawScope.drawCustomShape(p: Prize, rad: Float, img: ImageBitmap?, base: Color, sw: Float, frameColor: Color) {
    val k = rad * 0.98f
    val outer = customPath(p.shape, k)
    withTransform({ translate(0f, rad * 0.05f) }) { drawPath(outer, base.dk(0.15f)) }
    drawPath(outer, Brush.linearGradient(listOf(base.lt(0.35f), base, base.dk(0.25f)), Offset(-k, -k), Offset(k, k)))
    drawPath(outer, base.dk(0.3f), style = Stroke(rad * 0.04f, join = StrokeJoin.Round))
    val ik = k * (if (p.shape == "star") 0.62f else 0.76f)
    val inner = customPath(p.shape, ik)
    clipPath(inner) {
        if (img != null) {
            val side = ik * 2f
            val scale = max(side / img.width, side / img.height)
            val dw = (img.width * scale).toInt().coerceAtLeast(1); val dh = (img.height * scale).toInt().coerceAtLeast(1)
            drawImage(img, dstOffset = IntOffset((-dw / 2f).toInt(), (-dh / 2f).toInt()), dstSize = IntSize(dw, dh))
        } else drawRect(base.lt(0.5f), Offset(-ik, -ik), Size(ik * 2f, ik * 2f))
    }
    if (sw > 0f) drawPath(inner, frameColor, style = Stroke(sw, join = StrokeJoin.Round))
    drawOval(Color.White.copy(alpha = 0.25f), Offset(-k * 0.5f, -k * 0.62f), Size(k * 0.5f, k * 0.14f))
}


// ====================================================================== formas por datos (ShapeData.kt, generado desde tools/prize_shapes)
internal val NONE = emptyArray<String>()
internal val NOV = FloatArray(0)

/** Una capa de dibujo: op p=relleno de trazado, P=contorno, c=circulo, l=linea. role 0..2 = paleta del premio, 3 = color fijo [hex]. */
internal class L(
    val op: Char, val role: Int, val hex: Long, val mod: Float, val d: Path?, val v: FloatArray,
    val need: Array<String>, val none: Array<String>, val one: Array<String>, val sh: Boolean, val sw: Float, val a: Float,
) {
    val bounds by lazy(LazyThreadSafetyMode.NONE) { d?.getBounds() }
    // el degradado depende solo del color ya resuelto: se guarda para no crearlo en cada fotograma
    private val brushes = java.util.concurrent.ConcurrentHashMap<Color, Brush>()
    fun brush(col: Color, c: Offset, r: Float): Brush = brushes.getOrPut(col) { shade(col, c, r) }
}
internal class ShapeDef(val body: List<L>, val top: List<L>, val fx: Float, val fy: Float, val fs: Float, val eyes: Int)

/** Trazado a partir de comandos M/L/C/Q/Z separados por espacios (formato que genera tools/prize_shapes). */
internal fun svg(d: String): Path {
    val p = Path(); val t = d.split(' '); var i = 0
    while (i < t.size) {
        when (t[i]) {
            "M" -> { p.moveTo(t[i + 1].toFloat(), t[i + 2].toFloat()); i += 3 }
            "L" -> { p.lineTo(t[i + 1].toFloat(), t[i + 2].toFloat()); i += 3 }
            "C" -> { p.cubicTo(t[i + 1].toFloat(), t[i + 2].toFloat(), t[i + 3].toFloat(), t[i + 4].toFloat(), t[i + 5].toFloat(), t[i + 6].toFloat()); i += 7 }
            "Q" -> { p.quadraticTo(t[i + 1].toFloat(), t[i + 2].toFloat(), t[i + 3].toFloat(), t[i + 4].toFloat()); i += 5 }
            "Z" -> { p.close(); i += 1 }
            else -> i++
        }
    }
    return p
}

private fun DrawScope.drawLayers(ls: List<L>, c: Ctx) {
    for (l in ls) {
        if (l.need.isNotEmpty() && !l.need.all { it in c.f }) continue
        if (l.none.isNotEmpty() && l.none.any { it in c.f }) continue
        if (l.one.isNotEmpty() && l.one.none { it in c.f }) continue
        var col = when (l.role) { 0 -> c.c0; 1 -> c.c1; 2 -> c.c2; else -> Color(l.hex) }
        if (l.mod > 0f) col = col.lt(l.mod) else if (l.mod < 0f) col = col.dk(-l.mod)
        if (l.a < 1f) col = col.copy(alpha = col.alpha * l.a)
        when (l.op) {
            'p' -> { val d = l.d ?: continue; val b = l.bounds; if (l.sh && b != null && l.a >= 1f) drawPath(d, l.brush(col, b.center, max(b.width, b.height) / 2f)) else drawPath(d, col) }
            'P' -> drawPath(l.d ?: continue, col, style = Stroke(l.sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            'c' -> { val o = Offset(l.v[0], l.v[1]); if (l.sh && l.a >= 1f) drawCircle(l.brush(col, o, l.v[2]), l.v[2], o) else drawCircle(col, l.v[2], o) }
            'l' -> drawLine(col, Offset(l.v[0], l.v[1]), Offset(l.v[2], l.v[3]), l.sw, StrokeCap.Round)
        }
    }
}

/** Ojos (con parpadeo), capas superiores (corona, aureola...) y brillos para las formas por datos. */
private fun DrawScope.frontOwn(p: Prize, c: Ctx, s: ShapeDef, yaw: Float, tilt: Float) {
    val f = c.f
    if (c.front && s.eyes > 0) {
        // la nariz y la boca van dibujadas en el cuerpo: los ojos solo pueden insinuar el giro o la cara se descoloca
        val ox = sin(yaw) * 0.05f * s.fs; val oy = sin(tilt) * 0.07f * s.fs
        val slot = floor(c.t / 2.2f); val hr = (sin(slot * 12.9898f + p.id.hashCode() * 0.37f) * 43758.547f).let { it - floor(it) }
        val ph = c.t - slot * 2.2f - (0.3f + hr * 1.6f)
        val bk = if (hr < 0.7f && ph in 0f..0.14f) 0.12f else 1f
        val ink = Color(0xFF263238)
        withTransform({ translate(s.fx + ox, s.fy + oy); scale(s.fs, s.fs, Offset.Zero) }) {
            withTransform({ scale(1f, bk, Offset(0f, -0.07f)) }) {
                if (s.eyes == 2) {
                    drawCircle(ink, 0.09f, Offset(-0.3f, -0.08f)); drawCircle(Color.White, 0.03f, Offset(-0.33f, -0.11f))
                    drawCircle(ink, 0.09f, Offset(0.3f, -0.08f)); drawCircle(Color.White, 0.03f, Offset(0.27f, -0.11f))
                } else {
                    drawCircle(ink, 0.1f, Offset(0.1f, -0.08f)); drawCircle(Color.White, 0.035f, Offset(0.07f, -0.11f))
                }
            }
        }
    }
    drawLayers(s.top, c)
    if ("glow" in f && c.hq) drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.3f + 0.15f * sin(c.t * 3f)), Color.Transparent), Offset.Zero, 1.1f), 1.1f)
    if ("burst" in f) for (i in 0 until 10) {
        val a = i * 2f * PI.toFloat() / 10f + c.t
        drawLine(Color.White.copy(alpha = 0.8f), Offset(cos(a) * 0.5f, sin(a) * 0.5f), Offset(cos(a) * 0.85f, sin(a) * 0.85f), 0.06f, StrokeCap.Round)
    }
    if ("stars" in f) for (i in 0 until 4) {
        val a = i * 1.6f + 0.4f
        drawCircle(Color.White.copy(alpha = 0.5f + 0.4f * sin(c.t * 2f + i)), 0.05f, Offset(cos(a) * 0.55f, sin(a) * 0.45f - 0.1f))
    }
}
