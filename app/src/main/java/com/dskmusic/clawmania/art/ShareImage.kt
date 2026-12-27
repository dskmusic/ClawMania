package com.dskmusic.clawmania.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.content.RARITY_COLORS
import com.dskmusic.clawmania.util.Share

/** Imagenes para compartir (premio o vitrina), dibujadas por codigo en un bitmap. */
object ShareImage {
    fun renderBitmap(w: Int, h: Int, block: DrawScope.() -> Unit): Bitmap {
        val ib = ImageBitmap(w, h)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(ib), Size(w.toFloat(), h.toFloat()), block)
        return ib.asAndroidBitmap()
    }

    fun text(bmp: Bitmap, s: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = true) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color; textSize = size; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        android.graphics.Canvas(bmp).drawText(s, x, y, p)
    }

    /** Pie comun: "Claw Mania" y "Hecho con <corazon dibujado> por DSK", centrado en x = ancho / 2. */
    fun footer(ctx: Context, bmp: Bitmap, y: Float) {
        val cx = bmp.width / 2f
        text(bmp, "Claw Mania", cx, y, 46f, android.graphics.Color.WHITE)
        val pa = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFFFFFF.toInt(); textSize = 34f; typeface = Typeface.SANS_SERIF }
        val s1 = ctx.getString(R.string.made_with) + " "
        val s2 = " " + ctx.getString(R.string.made_by) + " DSK"
        val hw = 34f
        val w1 = pa.measureText(s1); val w2 = pa.measureText(s2)
        var x = cx - (w1 + hw + w2) / 2f
        val c = android.graphics.Canvas(bmp)
        val yy = y + 56f
        c.drawText(s1, x, yy, pa); x += w1
        val hp = android.graphics.Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF4081.toInt() }
        val path = android.graphics.Path().apply {   // corazon con dos arcos y un triangulo
            val top = yy - hw * 0.8f
            addCircle(x + hw * 0.27f, top + hw * 0.27f, hw * 0.27f, android.graphics.Path.Direction.CW)
            addCircle(x + hw * 0.73f, top + hw * 0.27f, hw * 0.27f, android.graphics.Path.Direction.CW)
            moveTo(x + hw * 0.02f, top + hw * 0.4f); lineTo(x + hw * 0.5f, top + hw * 0.95f); lineTo(x + hw * 0.98f, top + hw * 0.4f); close()
        }
        c.drawPath(path, hp); x += hw
        c.drawText(s2, x, yy, pa)
    }

    /** Imagen del premio (1080x1080) lista para compartir o guardar. */
    fun prizeBitmap(ctx: Context, p: Prize, shiny: Boolean): Bitmap {
        val rc = RARITY_COLORS[p.rarity.coerceIn(0, 4)]
        val bmp = renderBitmap(1080, 1440) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2A1450), Color(0xFF0E0820))))
            drawCircle(Brush.radialGradient(listOf(rc.copy(alpha = 0.5f), Color.Transparent), Offset(540f, 600f), 560f), 560f, Offset(540f, 600f))
            drawPrize(p, 540f, 600f, 330f, 0f, shiny, STILL_T, 0f, 0f, true, false)
        }
        text(bmp, p.name, 540f, 1115f, 84f, android.graphics.Color.WHITE)
        footer(ctx, bmp, 1270f)
        return bmp
    }

    fun sharePrize(ctx: Context, p: Prize, shiny: Boolean) = Share.image(ctx, prizeBitmap(ctx, p, shiny), "prize", ctx.getString(R.string.share))

    /** Guarda el PNG directamente en la carpeta Descargas (sin preguntar). En Android 10+ no necesita permisos. */
    fun saveToDownloads(ctx: Context, bmp: Bitmap, name: String): Boolean = runCatching {
        val file = (name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "prize" }) + ".png"
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Downloads.DISPLAY_NAME, file)
                put(android.provider.MediaStore.Downloads.MIME_TYPE, "image/png")
                put(android.provider.MediaStore.Downloads.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = ctx.contentResolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)!!
            ctx.contentResolver.openOutputStream(uri)!!.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } else {
            val dir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS).also { it.mkdirs() }
            java.io.File(dir, file).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        true
    }.getOrDefault(false)

    fun shareBitmap(ctx: Context, bmp: Bitmap, name: String) = Share.image(ctx, bmp, name, ctx.getString(R.string.share))
}
