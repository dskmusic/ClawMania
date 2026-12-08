package com.dskmusic.clawmania.ui

import android.net.Uri
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.room.withTransaction
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.data.Backup
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.game.Cheat
import com.dskmusic.clawmania.data.OwnedPrize
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

private const val CHEAT_PW = "orionm45"

/** Se recuerda mientras viva el proceso: la clave se vuelve a pedir en la siguiente sesion. */
private var unlockedThisSession = false

/** Ejecuta [onHold] si se mantiene pulsado [ms] milisegundos sin soltar. */
fun Modifier.holdToUnlock(ms: Long, onHold: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var released = false
        withTimeoutOrNull(ms) { waitForUpOrCancellation(); released = true }
        if (!released) { onHold(); waitForUpOrCancellation() }
    }
}

private fun snapFile(ctx: android.content.Context) = File(ctx.filesDir, "cheat_snapshot.clawbackup")

/** Puerta del modo trampa: pide la clave y despues muestra el menu. Antes del primer cambio se guarda una copia del estado. */
@Composable
fun CheatGate(onDismiss: () -> Unit) {
    var pw by remember { mutableStateOf("") }
    var ok by remember { mutableStateOf(unlockedThisSession) }
    var wrong by remember { mutableStateOf(false) }
    if (!ok) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.cheat_pw_title)) },
            text = {
                OutlinedTextField(
                    pw, { pw = it; wrong = false }, Modifier.fillMaxWidth(), singleLine = true, isError = wrong,
                    visualTransformation = PasswordVisualTransformation(),
                    supportingText = { if (wrong) Text(stringResource(R.string.cheat_wrong)) },
                )
            },
            confirmButton = { TextButton({ if (pw == CHEAT_PW) { ok = true; unlockedThisSession = true } else wrong = true }) { Text(stringResource(R.string.ok)) } },
            dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
        )
    } else CheatMenu(onDismiss)
}

@Composable
private fun CheatMenu(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasSnap by remember { mutableStateOf(snapFile(ctx).exists()) }
    var busy by remember { mutableStateOf(false) }

    /** Guarda el estado previo (solo la primera vez) y aplica el cambio. */
    fun act(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            val f = snapFile(ctx)
            val saved = f.exists() || Backup.export(ctx, Uri.fromFile(f)).also { if (!it) f.delete() }
            if (!saved) Toaster.show(ctx.getString(R.string.cheat_fail))
            else { runCatching { block() }.onSuccess { Toaster.show(ctx.getString(R.string.cheat_done)) }.onFailure { Toaster.show(ctx.getString(R.string.cheat_fail)) }; hasSnap = f.exists() }
            busy = false
        }
    }
    val repo = ClawManiaApp.repo
    val db = ClawManiaApp.db

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cheat_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(if (hasSnap) R.string.cheat_snap_yes else R.string.cheat_snap_no), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                Button({ act { repo.setStat("cheat_inf", 1); repo.setStat("coins", 999_999_999L) } }, Modifier.fillMaxWidth(), enabled = !busy) { Text(stringResource(R.string.cheat_money)) }
                Button({
                    act {
                        db.withTransaction {
                            Content.machines.forEach { repo.setStat("mu:${it.id}", 1) }
                            for (t in 2..4) repo.setStat("claw_have_$t", 1)
                            val have = db.owned().all().map { it.prizeId }.toSet()
                            val now = System.currentTimeMillis()
                            (Content.prizes + Content.customPrizes).filter { it.id !in have }.forEach { db.owned().put(OwnedPrize(it.id, 1, 0, now, now, false)) }
                        }
                    }
                }, Modifier.fillMaxWidth(), enabled = !busy) { Text(stringResource(R.string.cheat_unlock)) }
                Button({
                    act {
                        db.withTransaction {
                            for (t in 2..4) { repo.setStat("claw_have_$t", 1); for (w in listOf("strength", "speed", "precision")) repo.setStat("up_${t}_$w", Econ.MAX_UP.toLong()) }
                        }
                    }
                }, Modifier.fillMaxWidth(), enabled = !busy) { Text(stringResource(R.string.cheat_upgrades)) }
                Button({ act { db.withTransaction { Econ.powerCost.keys.forEach { repo.setStat("pu_$it", 99) } } } }, Modifier.fillMaxWidth(), enabled = !busy) { Text(stringResource(R.string.cheat_powers)) }
                Button({ act { repo.setStat("xp", Econ.xpFor(50)) } }, Modifier.fillMaxWidth(), enabled = !busy) { Text(stringResource(R.string.cheat_level)) }
                // conseguir todo: el agarre siempre sale bien (se puede activar y desactivar)
                var grab by remember { mutableStateOf(Cheat.grabAll) }
                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(stringResource(R.string.cheat_grab), Modifier.weight(1f))
                    androidx.compose.material3.Switch(grab, { on -> grab = on; act { repo.setStat("cheat_grab", if (on) 1 else 0); Cheat.grabAll = on } }, enabled = !busy)
                }
                OutlinedButton({
                    if (busy) return@OutlinedButton
                    busy = true
                    scope.launch {
                        val f = snapFile(ctx)
                        val ok = f.exists() && Backup.import(ctx, Uri.fromFile(f))
                        if (ok) { f.delete(); hasSnap = false; Cheat.grabAll = false; grab = false }
                        Toaster.show(ctx.getString(if (ok) R.string.cheat_restored else R.string.cheat_fail))
                        busy = false
                    }
                }, Modifier.fillMaxWidth(), enabled = hasSnap && !busy) { Text(stringResource(R.string.cheat_restore)) }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text(stringResource(R.string.close)) } },
    )
}
