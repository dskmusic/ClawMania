package com.dskmusic.clawmania.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen

/** Tutorial guiado: 0-3 informativos en Inicio, 4 pulsar JUGAR, 5-6 informativos en Seleccion, 7 pulsar JUGAR, 8 partida guiada (la lleva GameScreen). */
object Tour {
    var step by mutableIntStateOf(-1)
    const val IN_GAME = 8
    fun start(nav: Nav) { nav.home(); step = 0 }
    fun end() { step = -1; ClawManiaApp.settings.tutorialDone = true }
}

/** Tarjeta comun del tutorial (guia de interfaz y partida guiada). */
@Composable
fun TutorialCard(
    text: String, modifier: Modifier = Modifier, dots: Int = 0, dot: Int = 0,
    primary: String? = null, onPrimary: () -> Unit = {}, onSkip: (() -> Unit)? = null,
    title: String = stringResource(R.string.tut_label), icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.School, skipLabel: String = stringResource(R.string.skip),
) {
    // tarjeta clara con cabecera de color y borde: no se confunde con la interfaz oscura del juego
    val accent = Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF7043)))
    val ink = Color(0xFF2A1F44)
    Card(
        modifier.border(2.5.dp, accent, RoundedCornerShape(26.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(18.dp),
    ) {
        Column {
            Row(Modifier.fillMaxWidth().background(accent).padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, null, Modifier.size(20.dp), tint = Color.White)
                Text(title.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 1.5.sp)
                Spacer(Modifier.weight(1f))
                repeat(dots) { i -> Box(Modifier.size(if (i == dot) 18.dp else 7.dp, 7.dp).clip(CircleShape).background(Color.White.copy(alpha = if (i <= dot) 1f else 0.4f))) }
            }
            Column(Modifier.padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text, style = MaterialTheme.typography.bodyLarge, color = ink, modifier = Modifier.padding(end = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    if (onSkip != null) TextButton(onSkip) { Text(skipLabel, color = ink.copy(alpha = 0.6f)) }
                    if (primary != null) Button(onPrimary, contentPadding = PaddingValues(horizontal = 22.dp), modifier = Modifier.height(40.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4081), contentColor = Color.White)) { Text(primary, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** Capa del tutorial guiado: tarjetas centradas que avanzan solas cuando el jugador hace lo que se le pide. */
@Composable
fun TourOverlay(nav: Nav) {
    val step = Tour.step
    val cur = nav.current
    LaunchedEffect(cur, step) {
        when {
            step == 4 && cur == Screen.Select -> Tour.step = 5
            step in 5..7 && cur == Screen.Home -> Tour.step = 4
            step == 7 && cur == Screen.Game -> Tour.step = Tour.IN_GAME
            step == Tour.IN_GAME && cur != Screen.Game -> Tour.end()
        }
    }
    if (step < 0 || step >= Tour.IN_GAME) return
    val onHome = step <= 4
    if ((onHome && cur != Screen.Home) || (!onHome && cur != Screen.Select)) return
    val info = step != 4 && step != 7                       // los pasos de accion dejan tocar la pantalla
    val text = stringResource(when (step) {
        0 -> R.string.tour_0; 1 -> R.string.tour_1; 2 -> R.string.tour_2; 3 -> R.string.tour_3
        4 -> R.string.tour_play; 5 -> R.string.tour_5; 6 -> R.string.tour_6; else -> R.string.tour_play2
    })
    Box(
        Modifier.fillMaxSize().let { if (info) it.background(Color.Black.copy(alpha = 0.6f)).clickable(indication = null, interactionSource = MutableInteractionSource()) {} else it }
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp),
        contentAlignment = if (info) Alignment.Center else if (step == 4) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        TutorialCard(
            text, Modifier.fillMaxWidth().padding(top = if (step == 4) 70.dp else 0.dp, bottom = if (step == 7) 200.dp else 0.dp),
            dots = 8, dot = step, primary = if (info) stringResource(R.string.tour_next) else null, onPrimary = { Tour.step++ }, onSkip = { Tour.end() },
        )
    }
}

/** Activa o desactiva el modo musica (sigue sonando con la pantalla bloqueada y muestra la notificacion con controles). */
fun toggleMusicMode(ctx: android.content.Context) {
    val s = ClawManiaApp.settings
    s.bgMusic = !s.bgMusic
    com.dskmusic.clawmania.audio.MusicService.sync(ctx)
    if (s.bgMusic && android.os.Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
        (ctx as? android.app.Activity)?.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)   // sin permiso no se ven los controles
    Toaster.show(ctx.getString(if (s.bgMusic) R.string.bg_music_on else R.string.bg_music_off), Icons.Filled.MusicNote)
}

/** Pantallita explicativa del modo musica, con el mismo estilo que el tutorial. */
@Composable
fun MusicModeDialog(onDismiss: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val on = ClawManiaApp.settings.bgMusic
    androidx.compose.ui.window.Dialog(onDismiss) {
        TutorialCard(
            stringResource(R.string.music_mode_body), Modifier.fillMaxWidth(),
            primary = stringResource(if (on) R.string.music_mode_off else R.string.music_mode_on), onPrimary = { toggleMusicMode(ctx); onDismiss() },
            onSkip = onDismiss, title = stringResource(R.string.music_mode), icon = Icons.Filled.MusicNote, skipLabel = stringResource(R.string.bgm_close),
        )
    }
}

/** Resalta un elemento con un borde amarillo parpadeante (pasos del tutorial que piden una accion). */
fun Modifier.tourPulse(on: Boolean, radius: androidx.compose.ui.unit.Dp = 33.dp): Modifier = if (!on) this else this.composed {
    val a by androidx.compose.animation.core.rememberInfiniteTransition(label = "tp").animateFloat(
        0.15f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(600), androidx.compose.animation.core.RepeatMode.Reverse), label = "a",
    )
    drawBehind {
        val w = 5.dp.toPx(); val g = w * 1.5f
        drawRoundRect(Color(0xFFFFEB3B).copy(alpha = a), androidx.compose.ui.geometry.Offset(-g, -g), androidx.compose.ui.geometry.Size(size.width + 2 * g, size.height + 2 * g),
            androidx.compose.ui.geometry.CornerRadius(radius.toPx() + g), style = androidx.compose.ui.graphics.drawscope.Stroke(w))
    }
}
