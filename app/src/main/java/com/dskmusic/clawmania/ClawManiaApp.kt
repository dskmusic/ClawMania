package com.dskmusic.clawmania

import android.app.Application
import android.content.Context
import com.dskmusic.clawmania.audio.AudioEngine
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Lang
import com.dskmusic.clawmania.data.AppDb
import com.dskmusic.clawmania.data.Repo
import com.dskmusic.clawmania.data.Settings
import com.dskmusic.clawmania.data.toPrize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ClawManiaApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this
        settings = Settings(this)
        com.dskmusic.clawmania.ui.FunBg.pick(settings)
        com.dskmusic.clawmania.content.Content.loadAll(applicationContext)
        db = AppDb.create(this)
        repo = Repo(db, settings, this)
        audio = AudioEngine(this, settings)
        appScope.launch(Dispatchers.IO) {
            repo.ensureInit(); com.dskmusic.clawmania.game.Cheat.grabAll = repo.stat("cheat_grab") != 0L
            db.customPrizes().observeAll().collect { l ->
                Content.setCustomPrizes(l.map { it.toPrize() })
                l.forEach { com.dskmusic.clawmania.art.PhotoCache.load(repo.photosDir, it.photo) }
            }
        }
    }

    companion object {
        lateinit var instance: ClawManiaApp
        lateinit var settings: Settings
        lateinit var db: AppDb
        lateinit var repo: Repo
        lateinit var audio: AudioEngine
        /** true mientras la actividad esta visible (para pausar musica y juego al salir). */
        @Volatile var visible = false

        fun settingsOrNull(ctx: Context): Settings? = if (ctx.applicationContext is ClawManiaApp) settings else null
        fun isEs(): Boolean = Lang.es
    }
}
