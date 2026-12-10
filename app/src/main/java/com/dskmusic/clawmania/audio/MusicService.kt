package com.dskmusic.clawmania.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.MainActivity
import com.dskmusic.clawmania.R

/** Servicio en primer plano: mantiene viva la musica con la pantalla bloqueada y muestra los controles en la notificacion. */
class MusicService : Service() {
    override fun onBind(i: Intent?): IBinder? = null

    private var session: android.media.session.MediaSession? = null

    /** Sesion multimedia: necesaria para que Android muestre el reproductor en la pantalla de bloqueo. */
    private fun mediaSession(): android.media.session.MediaSession = session ?: android.media.session.MediaSession(this, "ClawMania").also { ms ->
        ms.setCallback(object : android.media.session.MediaSession.Callback() {
            override fun onPlay() { ClawManiaApp.audio.togglePlay() }
            override fun onPause() { ClawManiaApp.audio.togglePlay() }
            override fun onSkipToNext() { ClawManiaApp.audio.skip() }
            override fun onStop() { closeAll() }
            override fun onCustomAction(action: String, extras: android.os.Bundle?) { if (action == "stop") closeAll() }   // boton Detener del reproductor del sistema
        })
        ms.isActive = true
        session = ms
    }

    private fun action(name: String) = PendingIntent.getService(this, name.hashCode(), Intent(this, MusicService::class.java).setAction(name), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private fun build(): Notification {
        val a = ClawManiaApp.audio
        val playing = a.isPlaying
        val ms = mediaSession()
        ms.setMetadata(android.media.MediaMetadata.Builder().putString(android.media.MediaMetadata.METADATA_KEY_TITLE, a.currentTitle ?: getString(R.string.app_name))
            .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, getString(R.string.app_name)).build())
        ms.setPlaybackState(android.media.session.PlaybackState.Builder()
            .addCustomAction("stop", getString(R.string.bgm_stop), R.drawable.ic_np_stop)
            .setActions(android.media.session.PlaybackState.ACTION_STOP or android.media.session.PlaybackState.ACTION_PLAY or android.media.session.PlaybackState.ACTION_PAUSE or android.media.session.PlaybackState.ACTION_SKIP_TO_NEXT)
            .setState(if (playing) android.media.session.PlaybackState.STATE_PLAYING else android.media.session.PlaybackState.STATE_PAUSED, android.media.session.PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f).build())
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        fun act(icon: Int, label: Int, name: String) = Notification.Action.Builder(Icon.createWithResource(this, icon), getString(label), action(name)).build()
        return Notification.Builder(this, "bgmusic2").setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(a.currentTitle ?: getString(R.string.app_name)).setContentText(getString(R.string.bg_music_notif))
            .setContentIntent(open).setOngoing(playing).setDeleteIntent(action("close"))   // en pausa se puede descartar con un gesto (y eso detiene todo).setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC).setCategory(Notification.CATEGORY_TRANSPORT)
            .addAction(act(R.drawable.ic_np_stop, R.string.bgm_stop, "close"))
            .addAction(act(if (playing) R.drawable.ic_np_pause else R.drawable.ic_np_play, if (playing) R.string.bgm_pause else R.string.bgm_play, "play"))
            .addAction(act(R.drawable.ic_np_next, R.string.next_song, "next"))
            .setStyle(Notification.MediaStyle().setMediaSession(ms.sessionToken).setShowActionsInCompactView(0, 1, 2)).build()
    }

    private fun refresh() { getSystemService(NotificationManager::class.java).notify(77, build()) }

    /** Detiene todo: musica, modo musica, notificacion y la propia app. */
    private fun closeAll() {
        val a = ClawManiaApp.audio
        ClawManiaApp.settings.bgMusic = false
        a.userPaused = false; a.stopMusic()
        MainActivity.current?.finishAndRemoveTask()
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }

    override fun onStartCommand(i: Intent?, flags: Int, id: Int): Int {
        val a = ClawManiaApp.audio
        when (i?.action) {
            "play" -> a.togglePlay()
            "next" -> a.skip()
            "close" -> { closeAll(); return START_NOT_STICKY }
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("bgmusic2", getString(R.string.bg_music_notif), NotificationManager.IMPORTANCE_LOW).apply { lockscreenVisibility = Notification.VISIBILITY_PUBLIC; setShowBadge(false) })
        a.onChange = { refresh() }
        val n = build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(77, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) else startForeground(77, n)
        return START_NOT_STICKY
    }

    override fun onDestroy() { ClawManiaApp.audio.onChange = null; session?.release(); session = null; super.onDestroy() }

    companion object {
        /** Arranca o para el servicio segun el ajuste (llamar con la app visible: Android no deja arrancarlo desde segundo plano). */
        fun sync(ctx: Context) {
            val i = Intent(ctx, MusicService::class.java)
            runCatching { if (ClawManiaApp.settings.bgMusic) ctx.startForegroundService(i) else ctx.stopService(i) }
        }
    }
}
