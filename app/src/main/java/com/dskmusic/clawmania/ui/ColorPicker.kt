package com.dskmusic.clawmania.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.parseColor

private fun hexOf(c: Color) = String.format("#%06X", c.toArgb() and 0xFFFFFF)

/** Detecta pulsar y arrastrar: devuelve la posicion dentro del area en cada evento. */
private fun Modifier.dragPos(onPos: (Offset, androidx.compose.ui.unit.IntSize) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val d = awaitFirstDown(); onPos(d.position, size); d.consume()
        drag(d.id) { onPos(it.position, size); it.consume() }
    }
}

/** Selector de color libre: cuadrado de saturacion/brillo, barra de tono y codigo hexadecimal. */
@Composable
fun ColorPickerDialog(initial: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val init = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(parseColor(initial).toArgb(), it) } }
    var hue by remember { mutableFloatStateOf(init[0]) }
    var sat by remember { mutableFloatStateOf(init[1]) }
    var v by remember { mutableFloatStateOf(init[2]) }
    val col = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, v)))
    var hex by remember { mutableStateOf(hexOf(col)) }
    val hueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pick_color)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // cuadrado: horizontal = saturacion, vertical = brillo
                Canvas(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)).dragPos { p, s ->
                    sat = (p.x / s.width).coerceIn(0f, 1f); v = 1f - (p.y / s.height).coerceIn(0f, 1f); hex = hexOf(Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, v))))
                }) {
                    drawRect(Brush.horizontalGradient(listOf(Color.White, hueColor)))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    val c = Offset(sat * size.width, (1f - v) * size.height)
                    drawCircle(Color.Black, 11.dp.toPx(), c, style = Stroke(2.dp.toPx())); drawCircle(Color.White, 9.dp.toPx(), c, style = Stroke(2.dp.toPx()))
                }
                // barra de tono
                Canvas(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(14.dp)).dragPos { p, s ->
                    hue = (p.x / s.width).coerceIn(0f, 1f) * 359.9f; hex = hexOf(Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, v))))
                }) {
                    drawRect(Brush.horizontalGradient((0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f))) }))
                    val x = hue / 360f * size.width
                    drawRoundRect(Color.White, Offset(x - 3.dp.toPx(), 0f), Size(6.dp.toPx(), size.height), CornerRadius(3.dp.toPx()))
                    drawRoundRect(Color.Black, Offset(x - 3.dp.toPx(), 0f), Size(6.dp.toPx(), size.height), CornerRadius(3.dp.toPx()), style = Stroke(1.dp.toPx()))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(col).border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape))
                    OutlinedTextField(
                        hex, {
                            hex = it.take(7)
                            if (Regex("#[0-9A-Fa-f]{6}").matches(hex)) {
                                val a = FloatArray(3); android.graphics.Color.colorToHSV(android.graphics.Color.parseColor(hex), a); hue = a[0]; sat = a[1]; v = a[2]
                            }
                        }, Modifier.weight(1f), singleLine = true, label = { Text("HEX") },
                    )
                }
            }
        },
        confirmButton = { TextButton({ onPick(hexOf(col)); onDismiss() }) { Text(stringResource(R.string.ok)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
