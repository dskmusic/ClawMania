package com.dskmusic.clawmania.art

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AColor
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.ui.Toaster
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Hojas de contacto A4 (1654x2339 px = 200 dpi) con todos los premios del catalogo: miniatura + nombre + id/forma.
 * 25 por hoja (5x5): una coleccion por hoja. Escribe PNG en Descargas/ClawMania_hojas/<fecha_hora> (sin PDF: acumular las paginas en memoria agotaba la RAM). Herramienta de revision: Acerca de (y Debug).
 */
object ContactSheet {
    private const val W = 1654
    private const val H = 2339
    private const val COLS = 5
    private const val ROWS = 5

    /** Hojas hechas y total mientras se exporta; null si no hay exportacion en marcha. */
    var progress by mutableStateOf<Pair<Int, Int>?>(null)
        private set

    /** Exporta en segundo plano (sigue aunque se salga de la pantalla) y avisa al terminar. Llamar desde el hilo principal. */
    fun start(ctx: Context) {
        if (progress != null) return
        progress = 0 to 0
        CoroutineScope(Dispatchers.Main).launch {
            val n = withContext(Dispatchers.Default) { runCatching { export(ctx) }.getOrDefault(-1) }
            progress = null
            Toaster.show(if (n > 0) ctx.getString(R.string.sheets_done, n) else ctx.getString(R.string.sheets_error))
        }
    }

    private fun export(ctx: Context): Int {
        val prizes = Content.prizes.filter { !it.custom }
        val groups = prizes.groupBy { it.collection }
        var n = 0
        val total = groups.values.sumOf { (it.size + COLS * ROWS - 1) / (COLS * ROWS) }
        progress = 0 to total
        val sub = "ClawMania_hojas/" + java.text.SimpleDateFormat("yyyyMMdd_HHmm", java.util.Locale.US).format(java.util.Date())   // carpeta nueva por ejecucion: no se mezclan ni se renombran
        for ((col, list) in groups) for ((i, chunk) in list.chunked(COLS * ROWS).withIndex()) {
            n++
            val title = (Content.collection(col)?.name ?: col) + if (list.size > COLS * ROWS) " (${i + 1})" else ""
            val bmp = sheet(ctx, title, n, chunk)
            save(ctx, sub, "hoja_%02d_%s.png".format(n, col), bmp)
            bmp.recycle()
            progress = n to total
        }
        return n
    }

    private fun sheet(ctx: Context, title: String, page: Int, prizes: List<Prize>): Bitmap {
        val bmp = ShareImage.renderBitmap(W, H) { drawRect(Color.White) }
        val top = 190f; val bottom = 70f
        val cw = W / COLS.toFloat(); val ch = (H - top - bottom) / ROWS
        val bmpCanvas = android.graphics.Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textSize = 76f; p.color = 0xFF1A1033.toInt()
        bmpCanvas.drawText(title, W / 2f, 120f, p)
        p.textSize = 30f; p.typeface = Typeface.SANS_SERIF; p.color = 0xFF777777.toInt()
        bmpCanvas.drawText("Claw Mania - hoja $page", W / 2f, H - 28f, p)
        for ((k, pr) in prizes.withIndex()) {
            val x = (k % COLS) * cw; val y = top + (k / COLS) * ch
            val cell = ShareImage.renderBitmap(cw.toInt(), ch.toInt()) {
                // fondo oscuro de la app para ver el premio como en el juego
                drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF2A1450), Color(0xFF0E0820))), androidx.compose.ui.geometry.Offset(8f, 8f),
                    androidx.compose.ui.geometry.Size(size.width - 16f, size.height - 16f), androidx.compose.ui.geometry.CornerRadius(26f))
                drawPrize(pr, size.width / 2f, size.height * 0.43f, size.width * 0.27f, 0f, false, 0f, 0f, 0f, true, false)
            }
            bmpCanvas.drawBitmap(cell, x, y, null)
            cell.recycle()
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textSize = 29f; p.color = AColor.WHITE
            bmpCanvas.drawText(fit(pr.name, p, cw - 40f), x + cw / 2f, y + ch - 52f, p)
            p.typeface = Typeface.SANS_SERIF; p.textSize = 22f; p.color = 0xFFB9A8E0.toInt()
            bmpCanvas.drawText("${pr.id} - ${pr.shape}", x + cw / 2f, y + ch - 24f, p)
        }
        return bmp
    }

    private fun fit(s: String, p: Paint, max: Float): String {
        var t = s
        while (t.length > 3 && p.measureText(t) > max) t = t.dropLast(2).trimEnd() + "…"
        return t
    }

    private fun save(ctx: Context, sub: String, name: String, bmp: Bitmap) = write(ctx, sub, name, "image/png") { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    private fun write(ctx: Context, sub: String, name: String, mime: String, body: (java.io.OutputStream) -> Unit) {
        if (Build.VERSION.SDK_INT >= 29) {
            val cv = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + sub)
            }
            val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: return
            ctx.contentResolver.openOutputStream(uri)?.use(body)
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), sub).apply { mkdirs() }
            File(dir, name).outputStream().use(body)
        }
    }
}
