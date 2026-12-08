package com.dskmusic.clawmania.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.data.Settings
import kotlin.math.floor
import kotlin.math.sin

const val BG_COUNT = 7

/** Fondos animados ligeros. La eleccion (fijo / rotar / azar) se hace una vez al arrancar la app. */
object FunBg {
    private var session = 0
    fun pick(s: Settings) {
        session = when (s.bgMode) {
            1 -> (s.bgLast + 1).mod(BG_COUNT)
            2 -> (0 until BG_COUNT).random()
            else -> s.bgIndex
        }
        s.bgLast = session
    }
    fun kind(): Int { val s = ClawManiaApp.settings; return (if (s.bgMode == 0) s.bgIndex else session).mod(BG_COUNT) }
}

private fun rnd(i: Int, k: Int): Float { val x = sin(i * 12.9898f + k * 78.233f) * 43758.547f; return x - floor(x) }
private const val TAU = 6.2831855f

/** Fondo comun de las pantallas: degradado + fondo animado. El reloj solo invalida el dibujo, no recompone. */
@Composable
fun Modifier.funBackground(kind: Int = FunBg.kind()): Modifier {
    val cs = MaterialTheme.colorScheme
    val a = cs.primary; val b = cs.tertiary; val bg = cs.background
    val still = ClawManiaApp.settings.reduceMotion
    val ph = if (still) null else rememberInfiniteTransition(label = "bg").animateFloat(0f, 1f, infiniteRepeatable(tween(60000, easing = LinearEasing), RepeatMode.Restart), label = "ph")
    return this.drawBehind {
        drawRect(Brush.verticalGradient(listOf(a.copy(alpha = 0.26f).compositeOver(bg), bg, b.copy(alpha = 0.12f).compositeOver(bg))))
        drawFunBg(kind, ph?.value ?: 0.15f, a, b)
    }
}

fun DrawScope.drawFunBg(kind: Int, ph: Float, a: Color, b: Color) {
    val w = size.width; val h = size.height; val u = w / 360f
    when (kind) {
        0 -> for (i in 0 until 14) { // luces bokeh suaves que suben
            val x = rnd(i, 1) * w + sin((ph * 3 + rnd(i, 2)) * TAU) * 14 * u
            val y = h * (1.1f - ((rnd(i, 3) + ph * (1 + i % 3)) % 1f) * 1.25f)
            val r = (14 + rnd(i, 4) * 26) * u; val c = if (i % 2 == 0) a else b
            drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.3f), c.copy(alpha = 0.12f), Color.Transparent), Offset(x, y), r), r, Offset(x, y))
        }
        1 -> for (i in 0 until 44) { // estrellas que titilan
            val tw = 0.5f + 0.5f * sin((ph * (4 + i % 5) + rnd(i, 2)) * TAU)
            val x = rnd(i, 1) * w; val y = rnd(i, 3) * h; val r = (1f + rnd(i, 4) * 2.2f) * u
            val c = if (i % 3 == 0) b else Color.White
            drawCircle(c.copy(alpha = 0.15f + 0.6f * tw), r, Offset(x, y))
            if (i % 5 == 0) { val l = r * 4 * tw; drawLine(c.copy(alpha = 0.5f * tw), Offset(x - l, y), Offset(x + l, y), 1f * u); drawLine(c.copy(alpha = 0.5f * tw), Offset(x, y - l), Offset(x, y + l), 1f * u) }
        }
        2 -> for (j in 0 until 4) { // olas
            val path = Path().apply {
                moveTo(0f, h)
                var x = 0f
                while (x <= w + 1f) { lineTo(x, h * (0.22f + 0.2f * j) + sin((x / w * 2f + (if (j % 2 == 0) ph else -ph) * (j + 1)) * TAU) * 18 * u); x += w / 24f }
                lineTo(w, h); close()
            }
            drawPath(path, (if (j % 2 == 0) a else b).copy(alpha = 0.10f))
        }
        3 -> for (i in 0 until 30) { // confeti
            val x = rnd(i, 1) * w + sin((ph * 3 + rnd(i, 2)) * TAU) * 10 * u
            val y = h * (((rnd(i, 3) + ph * (2 + i % 3)) % 1f) * 1.1f - 0.05f)
            val col = when (i % 4) { 0 -> a; 1 -> b; 2 -> Color(0xFFFFD54F); else -> Color.White }
            rotate((ph * (3 + i % 4) + rnd(i, 4)) * 360f, Offset(x, y)) { drawRoundRect(col.copy(alpha = 0.35f), Offset(x - 4 * u, y - 2 * u), Size(8 * u, 4 * u), CornerRadius(1.5f * u)) }
        }
        4 -> for (j in 0 until 3) { // aurora
            val c = Offset(w / 2f + sin((ph + j / 3f) * TAU) * w * 0.3f, h * (0.2f + 0.3f * j) + sin((ph * 2 + j) * TAU) * h * 0.06f)
            drawCircle(Brush.radialGradient(listOf((if (j == 1) b else a).copy(alpha = 0.32f), Color.Transparent), c, w * 0.7f), w * 0.7f, c)
        }
        5 -> { // sol cortado por el horizonte y rejilla
            val hy = h * 0.62f
            clipRect(0f, 0f, w, hy) { drawCircle(Brush.verticalGradient(listOf(b.copy(alpha = 0.5f), a.copy(alpha = 0.18f)), hy - w * 0.24f, hy), w * 0.24f, Offset(w / 2f, hy)) }
            drawLine(a.copy(alpha = 0.5f), Offset(0f, hy), Offset(w, hy), 2f * u)
            clipRect(0f, hy, w, h) {
                for (k in 0 until 10) { val f = ((k + ph * 10f) % 10f) / 10f; val y = hy + (h - hy) * f * f; drawLine(a.copy(alpha = 0.4f * f), Offset(0f, y), Offset(w, y), 1.4f * u) }
                for (i in -6..6) drawLine(a.copy(alpha = 0.18f), Offset(w / 2f, hy), Offset(w / 2f + i * w / 3f, h), 1.2f * u)
            }
        }
        else -> rotate(-20f, Offset(w / 2f, h / 2f)) { // rayas de caramelo
            val step = 64 * u; val shift = ((ph * 3f) % 1f) * step   // 3 vueltas exactas por ciclo: sin saltos al reiniciar
            for (i in -2..((w * 3f) / (step / 2f)).toInt()) {
                drawRect((if (i and 1 == 0) a else b).copy(alpha = 0.2f), Offset(-w + i * step / 2f + shift, -h), Size(step / 2f, h * 3f))
            }
        }
    }
}
