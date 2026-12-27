package com.dskmusic.clawmania.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.dskmusic.clawmania.game.Cam
import com.dskmusic.clawmania.game.Engine
import com.dskmusic.clawmania.game.SceneOpts
import com.dskmusic.clawmania.game.drawMachine
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renderiza la maquina tal como se ve ahora (misma camara) sobre fondo negro, 1080 px de ancho, y le pone la atribucion
 * al pie. Debe llamarse desde el hilo principal: lee el estado del motor, que el bucle del juego modifica ahi.
 */
fun renderMachineShot(eng: Engine, cam: Cam, opts: SceneOpts, viewW: Int, viewH: Int): Bitmap {
    val w = 1080
    val h = (viewH * (w / viewW.toFloat())).toInt().coerceAtLeast(1)
    val foot = 120
    val bmp = Bitmap.createBitmap(w, h + foot, Bitmap.Config.ARGB_8888)
    bmp.eraseColor(android.graphics.Color.BLACK)
    val img = bmp.asImageBitmap()
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(w.toFloat(), h.toFloat())) {
        drawMachine(eng, cam, opts, plainBg = true)
    }
    val c = android.graphics.Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); p.textSize = 44f; p.color = 0xFFFFFFFF.toInt()
    c.drawText("Claw Mania", w / 2f, h + 52f, p)
    p.typeface = Typeface.DEFAULT; p.textSize = 30f; p.color = 0xFF9E9E9E.toInt()
    c.drawText("by DSK", w / 2f, h + 95f, p)
    return bmp
}

/** Vista previa de una imagen con "Continuar" (hace la accion) y "Cancelar". */
@androidx.compose.runtime.Composable
fun ImagePreviewDialog(bmp: Bitmap, onConfirm: () -> Unit, onCancel: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onCancel,
        text = {
            androidx.compose.foundation.Image(
                bmp.asImageBitmap(), null,
                androidx.compose.ui.Modifier.fillMaxWidth().heightIn(max = 420.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            )
        },
        confirmButton = { androidx.compose.material3.TextButton(onConfirm) { androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(com.dskmusic.clawmania.R.string.continue_btn)) } },
        dismissButton = { androidx.compose.material3.TextButton(onCancel) { androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(com.dskmusic.clawmania.R.string.cancel)) } },
    )
}

/** Imagen de premio pendiente de confirmar: (bitmap, compartir?, nombre de archivo). */
typealias PrizePreview = Triple<Bitmap, Boolean, String>

/** Dialogo de vista previa de un premio; al continuar comparte o guarda en Descargas. */
@androidx.compose.runtime.Composable
fun PrizePreviewDialog(prev: PrizePreview, onClose: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val (bmp, share, name) = prev
    ImagePreviewDialog(bmp, onCancel = onClose, onConfirm = {
        onClose()
        if (share) com.dskmusic.clawmania.art.ShareImage.shareBitmap(ctx, bmp, name.replace(Regex("[^A-Za-z0-9_-]"), "").ifBlank { "image" })
        else kotlinx.coroutines.MainScope().launch {   // no el scope del dialogo: se cancelaria al cerrarlo
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { com.dskmusic.clawmania.art.ShareImage.saveToDownloads(ctx, bmp, name) }
            Toaster.show(ctx.getString(if (ok) com.dskmusic.clawmania.R.string.image_saved else com.dskmusic.clawmania.R.string.image_error))
        }
    })
}

/** Guarda el PNG en la carpeta Descargas. Devuelve false si no se pudo (p. ej. sin permiso en Android 8-9). */
fun saveToDownloads(ctx: Context, bmp: Bitmap): Boolean = runCatching {
    val name = "ClawMania_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".png"
    if (Build.VERSION.SDK_INT >= 29) {
        val cv = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, "image/png")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: return@runCatching false
        ctx.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: return@runCatching false
        cv.clear(); cv.put(MediaStore.Downloads.IS_PENDING, 0)
        ctx.contentResolver.update(uri, cv, null, null)
        true
    } else {
        // Android 8-9: escritura directa (WRITE_EXTERNAL_STORAGE, declarado hasta la API 28)
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).apply { mkdirs() }
        File(dir, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        true
    }
}.getOrDefault(false)

/** Abre el selector de compartir con la imagen (se guarda antes en cache/shared, que ya esta declarada en el FileProvider). */
fun shareImage(ctx: Context, bmp: Bitmap, title: String): Boolean = runCatching {
    val dir = File(ctx.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, "ClawMania.png")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply { type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
    ctx.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
}.getOrDefault(false)