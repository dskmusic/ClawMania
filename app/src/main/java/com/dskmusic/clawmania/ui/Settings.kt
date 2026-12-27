package com.dskmusic.clawmania.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.BuildConfig
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.MainActivity
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.data.Backup
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.startGame
import com.dskmusic.clawmania.util.Reminder
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(nav: Nav, gvm: GameViewModel) {
    val s = ClawManiaApp.settings
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var reset1 by remember { mutableStateOf(false) }
    var reset2 by remember { mutableStateOf(false) }
    var importUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        s.reminder = ok; Reminder.schedule(ctx)
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch { Toaster.show(ctx.getString(if (Backup.export(ctx, uri)) R.string.backup_ok else R.string.backup_fail)) }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) importUri = uri }

    ScreenScaffold(stringResource(R.string.settings), onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Section(R.string.set_general)
            Text(stringResource(R.string.set_language), style = MaterialTheme.typography.labelLarge)
            SegRow(listOf(stringResource(R.string.lang_system), "Español", "English"), s.lang, { MainActivity.applyLanguage(ctx, it) })
            Text(stringResource(R.string.set_theme), style = MaterialTheme.typography.labelLarge)
            SegRow(listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark), "OLED"), s.theme, { s.theme = it })
            if (Build.VERSION.SDK_INT >= 31) SwitchRow(R.string.set_dynamic, R.string.set_dynamic_h, s.dynamicColor) { s.dynamicColor = it }
            if (!s.dynamicColor) {
                Text(stringResource(R.string.set_arcade), style = MaterialTheme.typography.labelLarge)
                SegRow(listOf("1", "2", "3", "4", "5"), s.arcade, { s.arcade = it })
            }

            Text(stringResource(R.string.set_bg), style = MaterialTheme.typography.labelLarge)
            SegRow(listOf(stringResource(R.string.bg_fixed), stringResource(R.string.bg_rotate), stringResource(R.string.bg_random)), s.bgMode, { s.bgMode = it })
            if (s.bgMode == 0) {
                val names = stringArrayResource(R.array.bg_names)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    names.forEachIndexed { i, n -> androidx.compose.material3.FilterChip(s.bgIndex == i, { s.bgIndex = i }, { Text(n, maxLines = 1) }) }
                }
            }

            Section(R.string.set_audio)
            Text(stringResource(R.string.set_audio_mode), style = MaterialTheme.typography.labelLarge)
            SegRow(listOf(stringResource(R.string.audio_both), stringResource(R.string.audio_music), stringResource(R.string.audio_sfx), stringResource(R.string.audio_off)), s.audioMode, { s.audioMode = it; ClawManiaApp.audio.applyVolume() })
            LabeledSlider(stringResource(R.string.set_music_vol), s.musicVol, 0f..1f, "${(s.musicVol * 100).roundToInt()}%") { s.musicVol = it; ClawManiaApp.audio.applyVolume() }
            LabeledSlider(stringResource(R.string.set_sfx_vol), s.sfxVol, 0f..1f, "${(s.sfxVol * 100).roundToInt()}%") { s.sfxVol = it; ClawManiaApp.audio.applyVolume() }
            SwitchRow(R.string.set_vibration, null, s.vibration) { s.vibration = it }
            if (s.vibration) LabeledSlider(stringResource(R.string.set_haptic), s.hapticLevel, 0.2f..1f, "${(s.hapticLevel * 100).roundToInt()}%") { s.hapticLevel = it }

            Section(R.string.set_controls)
            SegRow(listOf(stringResource(R.string.ctl_joystick), stringResource(R.string.ctl_buttons)), s.controlType, { s.controlType = it })
            LabeledSlider(stringResource(R.string.set_sensitivity), s.sensitivity, 0.5f..1.5f, "${(s.sensitivity * 100).roundToInt()}%") { s.sensitivity = it }
            SwitchRow(R.string.set_left, null, s.leftHanded) { s.leftHanded = it }

            Section(R.string.set_graphics)
            SegRow(listOf(stringResource(R.string.q_low), stringResource(R.string.q_mid), stringResource(R.string.q_high)), s.quality, { s.quality = it })
            val fpsOpts = listOf(0, 30, 60, 90, 120)
            Text(stringResource(R.string.set_fps), style = MaterialTheme.typography.labelLarge)
            SegRow(fpsOpts.map { if (it == 0) stringResource(R.string.fps_max) else "$it" }, fpsOpts.indexOf(s.fpsLimit).coerceAtLeast(0), { s.fpsLimit = fpsOpts[it]; (ctx as? MainActivity)?.applyRefreshRate() })
            SwitchRow(R.string.set_battery, R.string.set_battery_h, s.batterySaver) { s.batterySaver = it }

            Section(R.string.set_access)
            SwitchRow(R.string.set_colorblind, R.string.set_colorblind_h, s.colorblind) { s.colorblind = it }
            SwitchRow(R.string.set_reduce, R.string.set_reduce_h, s.reduceMotion) { s.reduceMotion = it }
            LabeledSlider(stringResource(R.string.set_font), s.fontScale, 0.85f..1.4f, "${(s.fontScale * 100).roundToInt()}%") { s.fontScale = it }
            SwitchRow(R.string.set_hint_scroll, null, s.hintScroll) { s.hintScroll = it }

            Section(R.string.set_reminder)
            SwitchRow(R.string.set_reminder_on, R.string.set_reminder_h, s.reminder) { on ->
                if (on && Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                else { s.reminder = on; Reminder.schedule(ctx) }
            }
            if (s.reminder) LabeledSlider(stringResource(R.string.set_reminder_hour), s.reminderHour.toFloat(), 8f..22f, "${s.reminderHour}:00") { s.reminderHour = it.roundToInt(); Reminder.schedule(ctx) }

            Section(R.string.set_data)
            Button({ exporter.launch("clawmania-backup.clawbackup") }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.backup_export)) }
            OutlinedButton({ importer.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.backup_import)) }
            OutlinedButton({ Tour.start(nav) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.repeat_tutorial)) }
            OutlinedButton({ reset1 = true }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.reset_progress), color = MaterialTheme.colorScheme.error) }

            OutlinedButton({ nav.push(com.dskmusic.clawmania.Screen.About) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.about)) }

            if (BuildConfig.DEBUG) {
                Section("Debug")
                OutlinedButton({ scope.launch { ClawManiaApp.repo.addCoins(5000) } }, Modifier.fillMaxWidth()) { Text("+5000") }
                OutlinedButton({ scope.launch { Content.machines.forEach { ClawManiaApp.repo.setStat("mu:${it.id}", 1) }; ClawManiaApp.repo.addStat("xp", 20000) } }, Modifier.fillMaxWidth()) { Text("Unlock all + XP") }
                OutlinedButton({
                    scope.launch {
                        Toaster.show("Generando hojas...")
                        val n = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { com.dskmusic.clawmania.art.ContactSheet.export(ctx) }.getOrDefault(-1) }
                        Toaster.show(if (n > 0) "$n hojas en Descargas/ClawMania_hojas" else "Error al generar las hojas")
                    }
                }, Modifier.fillMaxWidth()) { Text("Hojas A4 de premios") }
            }
        }
    }

    importUri?.let { u ->
        ConfirmDialog(stringResource(R.string.backup_import), stringResource(R.string.backup_import_body), stringResource(R.string.backup_import), {
            importUri = null
            scope.launch { Toaster.show(ctx.getString(if (Backup.import(ctx, u)) R.string.backup_restored else R.string.backup_fail)) }
        }, { importUri = null })
    }
    if (reset1) ConfirmDialog(stringResource(R.string.reset_progress), stringResource(R.string.reset_body1), stringResource(R.string.continue_btn), { reset1 = false; reset2 = true }, { reset1 = false })
    if (reset2) ConfirmDialog(stringResource(R.string.reset_title2), stringResource(R.string.reset_body2), stringResource(R.string.reset_confirm), {
        reset2 = false
        scope.launch { ClawManiaApp.repo.resetProgress(); com.dskmusic.clawmania.art.PhotoCache.clear(); Content.setCustomPrizes(emptyList()); Toaster.show(ctx.getString(R.string.reset_done)) }
    }, { reset2 = false })
}
