package com.dskmusic.clawmania.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.MainActivity
import com.dskmusic.clawmania.R
import java.io.File
import java.util.Calendar

object Haptics {
    private fun vib(ctx: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        else @Suppress("DEPRECATION") ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    /** Vibracion corta; [strength] de 0 a 1, [ms] duracion. Respeta el ajuste de vibracion. */
    fun pulse(ctx: Context, strength: Float, ms: Long = 20) {
        val s = ClawManiaApp.settings
        if (!s.vibration) return
        val v = vib(ctx) ?: return
        if (!v.hasVibrator()) return
        val amp = (255 * (strength * s.hapticLevel).coerceIn(0.05f, 1f)).toInt().coerceIn(1, 255)
        runCatching {
            if (v.hasAmplitudeControl()) v.vibrate(VibrationEffect.createOneShot(ms, amp))
            else v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}

/** Recordatorio diario opcional (desactivado por defecto): una notificacion a la hora elegida. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) { Reminder.schedule(context); return }
        Reminder.notify(context)
        Reminder.schedule(context)
    }
}

object Reminder {
    private const val CH = "daily"

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(ctx, 1, Intent(ctx, ReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val s = ClawManiaApp.settingsOrNull(ctx)
        if (s == null || !s.reminder) { am.cancel(pi); return }
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, s.reminderHour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        // Alarma inexacta (no necesita permiso especial): puede retrasarse unos minutos.
        am.set(AlarmManager.RTC, c.timeInMillis, pi)
    }

    fun notify(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel(CH, ctx.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(ctx, 2, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, CH)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(ctx.getString(R.string.app_name))
            .setContentText(ctx.getString(R.string.reminder_text))
            .setContentIntent(open).setAutoCancel(true).build()
        runCatching { nm.notify(7, n) }
    }
}

object Share {
    /** Guarda un PNG en la cache y lanza el selector de "Compartir". */
    fun image(ctx: Context, bmp: android.graphics.Bitmap, name: String, title: String) {
        val dir = File(ctx.cacheDir, "shared").also { it.mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val f = File(dir, "$name.png")
        f.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(i, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
