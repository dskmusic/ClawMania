package com.dskmusic.clawmania.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Marca un elemento para la transicion compartida entre pantallas (misma [key] en origen y destino). */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedKey(key: String): Modifier {
    val ss = LocalSharedScope.current
    val av = LocalAnimScope.current
    return if (ss != null && av != null) with(ss) { this@sharedKey.sharedElement(rememberSharedContentState(key), av) } else this
}

/** Iconos propios de los cuatro potenciadores (tiempo, superagarre, iman, agitar). */
@Composable
fun PowerIcon(kind: String, size: Dp = 26.dp, color: Color = Color.White) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.1f
        val st = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            "time" -> {
                drawCircle(color, w * 0.38f, Offset(w / 2f, w * 0.54f), style = st)
                drawLine(color, Offset(w / 2f, w * 0.54f), Offset(w / 2f, w * 0.34f), sw, StrokeCap.Round)
                drawLine(color, Offset(w / 2f, w * 0.54f), Offset(w * 0.64f, w * 0.62f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.42f, w * 0.08f), Offset(w * 0.58f, w * 0.08f), sw, StrokeCap.Round)
            }
            "super" -> drawPath(
                Path().apply {
                    moveTo(w * 0.58f, w * 0.05f); lineTo(w * 0.22f, w * 0.56f); lineTo(w * 0.47f, w * 0.56f)
                    lineTo(w * 0.38f, w * 0.95f); lineTo(w * 0.8f, w * 0.38f); lineTo(w * 0.54f, w * 0.38f); close()
                },
                color,
            )
            "magnet" -> {
                drawArc(color, 180f, 180f, false, Offset(w * 0.18f, w * 0.12f), androidx.compose.ui.geometry.Size(w * 0.64f, w * 0.64f), style = Stroke(w * 0.2f))
                drawLine(color, Offset(w * 0.28f, w * 0.44f), Offset(w * 0.28f, w * 0.88f), w * 0.2f)
                drawLine(color, Offset(w * 0.72f, w * 0.44f), Offset(w * 0.72f, w * 0.88f), w * 0.2f)
            }
            else -> {
                val p = Path().apply {
                    moveTo(w * 0.12f, w * 0.5f)
                    for (i in 1..5) lineTo(w * (0.12f + 0.15f * i), w * (if (i % 2 == 1) 0.25f else 0.75f))
                }
                drawPath(p, color, style = st)
                drawArc(color, -50f, 100f, false, Offset(-w * 0.25f, w * 0.2f), androidx.compose.ui.geometry.Size(w * 0.5f, w * 0.6f), style = Stroke(sw * 0.8f, cap = StrokeCap.Round))
                drawArc(color, 130f, 100f, false, Offset(w * 0.75f, w * 0.2f), androidx.compose.ui.geometry.Size(w * 0.5f, w * 0.6f), style = Stroke(sw * 0.8f, cap = StrokeCap.Round))
            }
        }
    }
}
