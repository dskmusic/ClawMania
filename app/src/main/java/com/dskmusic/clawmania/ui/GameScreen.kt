package com.dskmusic.clawmania.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.FilledTonalButton
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen
import com.dskmusic.clawmania.content.parseColor
import com.dskmusic.clawmania.game.Cam
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.game.Particles
import com.dskmusic.clawmania.game.Phase
import com.dskmusic.clawmania.game.SceneOpts
import com.dskmusic.clawmania.game.drawMachine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val DEF_PITCH = 0.3f

@Composable
fun GameScreen(nav: Nav, vm: GameViewModel) {
    val s = ClawManiaApp.settings
    val eng = vm.engine
    val h = vm.hud
    var showPause by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    val reduce = s.reduceMotion

    BackHandler(true) { showPause = true }
    vm.paused = showPause || vm.celebration != null

    // Al terminar la sesion se muestra el resumen
    LaunchedEffect(vm.result) { if (vm.result != null) { nav.replace(Screen.Result) } }

    var shuffleDlg by remember { mutableStateOf(false) }
    // camara: se gira deslizando sobre la maquina (doble toque la recentra)
    var yawT by remember { mutableFloatStateOf(0f) }
    var pitchT by remember { mutableFloatStateOf(DEF_PITCH) }
    val camSpec = spring<Float>(stiffness = if (reduce) Spring.StiffnessHigh else Spring.StiffnessMedium)
    val yaw by animateFloatAsState(yawT, camSpec, label = "yaw")
    val pitch by animateFloatAsState(pitchT, camSpec, label = "pitch")
    var frame by remember { mutableLongStateOf(0L) }
    var time by remember { mutableFloatStateOf(0f) }
    var cvSize by remember { mutableStateOf(IntSize.Zero) }
    val particles = remember { Particles() }
    val rng = remember { Random(7) }
    val cam = remember(eng) { eng?.let { Cam(it.W, it.D, it.H) } }
    // guardar la vista actual de la maquina (fondo negro + atribucion) en Descargas
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf<Pair<android.graphics.Bitmap, Boolean>?>(null) }
    fun shot(share: Boolean) {
        val e = eng; val c = cam
        if (e == null || c == null || cvSize.width <= 0) return
        c.yaw = yaw; c.pitch = pitch
        preview = renderMachineShot(e, c, SceneOpts(s.quality > 0, reduce, s.colorblind, time, still = true), cvSize.width, cvSize.height) to share
    }
    // la accion real se hace al confirmar la vista previa
    fun doShot(bmp: android.graphics.Bitmap, share: Boolean) {
        Toast.makeText(context, R.string.saving_image, Toast.LENGTH_SHORT).show()
        scope.launch(Dispatchers.IO) {
            if (share) {
                val title = context.getString(R.string.share)
                withContext(Dispatchers.Main) { if (!shareImage(context, bmp, title)) Toast.makeText(context, R.string.image_error, Toast.LENGTH_SHORT).show() }
            } else {
                val ok = saveToDownloads(context, bmp)
                withContext(Dispatchers.Main) { Toast.makeText(context, if (ok) R.string.image_saved else R.string.image_error, Toast.LENGTH_SHORT).show() }
            }
        }
    }
    var permBmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }   // captura esperando el permiso (Android 8-9)
    val storagePerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val b = permBmp; permBmp = null
        if (granted && b != null) doShot(b, false) else Toast.makeText(context, R.string.image_error, Toast.LENGTH_SHORT).show()
    }
    val machineColors = remember(vm.machine) { vm.machine?.let { listOf(parseColor(it.neon), Color.White, parseColor(it.cab), Color(0xFFFFEB3B)) } ?: listOf(Color.White) }

    val jx = remember { mutableFloatStateOf(0f) }
    val jy = remember { mutableFloatStateOf(0f) }
    fun pushInput() {
        val c = kotlin.math.cos(yaw); val sn = kotlin.math.sin(yaw)
        val x = jx.floatValue; val y = jy.floatValue
        vm.setInput(x * c - y * sn, x * sn + y * c)   // el joystick es relativo a la pantalla
    }

    // Bucle del juego sincronizado con la pantalla (con limite de fps opcional)
    LaunchedEffect(eng) {
        if (eng == null) return@LaunchedEffect
        var last = 0L
        var acc = 0f
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last == 0L) last = now
                val dt = (now - last) / 1e9f
                last = now
                val limit = if (s.batterySaver) 30 else s.fpsLimit
                acc += dt
                if (limit > 0 && acc < 1f / limit - 0.003f) return@withFrameNanos
                val step = acc
                acc = 0f
                if (!vm.paused) {
                    pushInput()   // el joystick es relativo a la pantalla: se recalcula si la camara gira
                    vm.tick(step.coerceAtMost(0.05f))
                    particles.update(step)
                    while (vm.bursts.isNotEmpty()) {
                        val r = vm.bursts.removeFirst()
                        val c = cam
                        if (c != null && !reduce) {
                            c.yaw = yaw; c.pitch = pitch
                            c.setup(cvSize.width.toFloat(), cvSize.height.toFloat())
                            c.project(eng.holeCenterX(), 8f, eng.holeCenterZ())
                            particles.burst(c.out[0], c.out[1], 18 + r * 22, machineColors + listOf(Color(0xFFFF4081), Color(0xFF69F0AE)), 260f + r * 70f, rng)
                        }
                    }
                    time += step
                }
                frame++
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            // ---------------- barra superior
            TopHud(vm, onPause = { showPause = true })
            // ---------------- maquina
            Box(
                Modifier.weight(1.9f).fillMaxWidth().clipToBounds().onSizeChanged { cvSize = it }
                    .pointerInput(Unit) { detectDragGestures { _, d -> yawT = (yawT + d.x * 0.0028f).coerceIn(-1.5708f, 1.5708f); pitchT = (pitchT + d.y * 0.0015f).coerceIn(0.12f, 0.6f) } }
                    .pointerInput(Unit) { detectTapGestures(onDoubleTap = { yawT = 0f; pitchT = DEF_PITCH }) },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    frame.let { }
                    val e = eng
                    val c = cam
                    if (e != null && c != null) {
                        c.yaw = yaw; c.pitch = pitch
                        val sh = if (e.shakeT > 0f && !reduce) 4f else 0f
                        withTransform({ translate((rng.nextFloat() - 0.5f) * sh * 2f, (rng.nextFloat() - 0.5f) * sh * 2f) }) {
                            drawMachine(e, c, SceneOpts(s.quality > 0, reduce, s.colorblind, time))
                        }
                        particles.draw(this)
                    }
                }
                if (vm.loading || eng == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                // reajustar la vista
                IconButton({ yawT = 0f; pitchT = DEF_PITCH }, Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    Icon(Icons.Filled.CenterFocusStrong, stringResource(R.string.reset_view), tint = Color.White.copy(alpha = 0.75f))
                }
                // guardar la imagen de la maquina en Descargas
                IconButton({ shot(false) }, Modifier.align(Alignment.BottomEnd).padding(4.dp)) {
                    Icon(Icons.Filled.CameraAlt, stringResource(R.string.save_image), tint = Color.White.copy(alpha = 0.75f))
                }
                // compartir la imagen de la maquina (esquina inferior izquierda)
                IconButton({ shot(true) }, Modifier.align(Alignment.BottomStart).padding(4.dp)) {
                    Icon(Icons.Filled.Share, stringResource(R.string.share), tint = Color.White.copy(alpha = 0.75f))
                }
                // mezclar los premios al azar (con confirmacion)
                IconButton({ if (vm.hud.phase == Phase.IDLE) shuffleDlg = true }, Modifier.align(Alignment.TopStart).padding(4.dp)) {
                    Icon(Icons.Filled.Shuffle, stringResource(R.string.shuffle), tint = Color.White.copy(alpha = 0.75f))
                }
                // indicador de agarre
                GripBar(vm, Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
                // tutorial de la partida: tarjeta sobre la maquina, sin tocar la botonera de abajo (no hay saltos al terminar)
            }
            // ---------------- controles
            Controls(vm, nav, jx.floatValue, jy.floatValue, onJoy = { x, y -> jx.floatValue = x; jy.floatValue = y; pushInput() })
        }
        if (vm.tutorialStep in 0..3) Box(Modifier.fillMaxSize().statusBarsPadding().padding(top = 6.dp, start = 14.dp, end = 14.dp), contentAlignment = Alignment.TopCenter) { TutorialBubble(vm, Modifier.fillMaxWidth()) }   // arriba del todo: deja ver la garra
        if (vm.tutorialStep >= 4) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {}.padding(24.dp), contentAlignment = Alignment.Center) {
            TutorialCard(stringResource(R.string.tut_4), Modifier.fillMaxWidth(), primary = stringResource(R.string.ok), onPrimary = { vm.skipTutorial(); Tour.end(); nav.home() })
        }
        val rec = vm.celebration
        if (rec != null) CelebrationOverlay(rec, onDismiss = { vm.dismissCelebration() })
    }

    preview?.let { (bmp, share) ->
        vm.paused = true
        ImagePreviewDialog(bmp, onCancel = { preview = null }, onConfirm = {
            preview = null
            // el permiso (solo Android 8-9) se pide aqui, al guardar, no antes de la vista previa
            if (!share && Build.VERSION.SDK_INT < 29 && ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permBmp = bmp; storagePerm.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else doShot(bmp, share)
        })
    }

    if (shuffleDlg) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { shuffleDlg = false },
            title = { Text(stringResource(R.string.shuffle)) },
            text = { Text(stringResource(R.string.shuffle_ask)) },
            confirmButton = { TextButton({ shuffleDlg = false; vm.engine?.reshuffle() }) { Text(stringResource(R.string.ok)) } },
            dismissButton = { TextButton({ shuffleDlg = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (showPause) {
        AlertDialog(
            onDismissRequest = { showPause = false },
            title = { Text(stringResource(R.string.pause_title)) },
            text = { Text(stringResource(R.string.pause_body)) },
            confirmButton = { Button({ showPause = false }) { Text(stringResource(R.string.resume)) } },
            dismissButton = { TextButton({ showPause = false; confirmExit = true }) { Text(stringResource(R.string.leave_game)) } },
        )
    }
    if (confirmExit) {
        ConfirmDialog(stringResource(R.string.leave_game), stringResource(R.string.leave_game_body), stringResource(R.string.leave_game), { confirmExit = false; vm.leave() }, { confirmExit = false })
    }
}

@Composable
private fun TopHud(vm: GameViewModel, onPause: () -> Unit) {
    val h = vm.hud
    val m = vm.machine
    Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 4.dp, end = 96.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { // 96 = audio + skip (2x40) + margen
        IconButton(onPause) { Icon(Icons.Filled.Pause, stringResource(R.string.pause_title)) }
        Column(Modifier.weight(1f)) {
            Text(m?.name ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1)
            val sub = when (vm.mode) {
                Mode.TIME -> stringResource(R.string.hud_total, h.totalLeft.roundToInt())
                Mode.CHALLENGE -> stringResource(R.string.hud_attempts, h.attemptsLeft, vm.challengeGoal, h.wins)
                Mode.ZEN -> stringResource(R.string.mode_zen)
                else -> stringResource(R.string.hud_wins, h.wins)
            }
            Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        if (h.timeLimit > 0f) {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(if (h.timeLeft < 5f) Color(0xFFD32F2F) else MaterialTheme.colorScheme.surfaceContainerHighest).padding(horizontal = 12.dp, vertical = 6.dp)
                    .semantics { contentDescription = "${h.timeLeft.roundToInt()}" },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Timer, null, Modifier.size(18.dp), tint = if (h.timeLeft < 5f) Color.White else MaterialTheme.colorScheme.onSurface)
                Text("${h.timeLeft.roundToInt()}", style = MaterialTheme.typography.titleMedium, color = if (h.timeLeft < 5f) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun GripBar(vm: GameViewModel, modifier: Modifier) {
    val h = vm.hud
    if (h.grip < 0f || h.phase != Phase.IDLE) return
    val pct = (h.grip * 100).roundToInt()
    val col = when { pct >= 66 -> Color(0xFF66BB6A); pct >= 36 -> Color(0xFFFFB74D); else -> Color(0xFFEF5350) }
    // indicador minimo: punto de color y porcentaje pequeno, sin barra ni caja grande
    Row(
        modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 1.dp).semantics { contentDescription = "$pct%" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(col))
        Text("$pct%", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
        if (h.compassion > 0f) Text("+${(h.compassion * 100).roundToInt()}%", color = Color(0xFF80DEEA), fontSize = 11.sp)
        if (h.superArmed || h.magnetArmed) Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFFEB3B)))
    }
}

// ============================================================================ controles
@Composable
private fun ColumnScope.Controls(vm: GameViewModel, nav: Nav, jx: Float, jy: Float, onJoy: (Float, Float) -> Unit) {
    val s = ClawManiaApp.settings
    val left = s.leftHanded
    val h = vm.hud
    var info by remember { mutableStateOf<String?>(null) }   // poder que se esta manteniendo pulsado
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().weight(1f)
            .background(Brush.verticalGradient(listOf(cs.surfaceContainerHigh, cs.surfaceContainer)), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        PowerRow(vm, nav) { info = it }
        Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val stick: @Composable () -> Unit = {
                if (s.controlType == 0) Joystick(onJoy) else DPad(onJoy)
            }
            // boton rectangular que ocupa el espacio libre; la ayuda de poderes se superpone arriba
            val actions: @Composable () -> Unit = {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    // mas estrecho que la columna para no tapar la bola cuando el carro se va a los bordes
                    DropButton(enabled = h.phase == Phase.IDLE && !vm.over, onClick = { vm.drop() }, modifier = Modifier.fillMaxWidth(0.72f).height(84.dp))
                    info?.let { Box(Modifier.align(Alignment.TopCenter), contentAlignment = Alignment.Center) { PowerInfo(it) } }
                }
            }
            if (left) { actions(); stick() } else { stick(); actions() }
        }
    }
}

/** Nombre y descripcion del poder que se mantiene pulsado. */
@Composable
private fun PowerInfo(kind: String) {
    val (n, d) = when (kind) {
        "time" -> R.string.power_time to R.string.power_time_d
        "super" -> R.string.power_super to R.string.power_super_d
        "magnet" -> R.string.power_magnet to R.string.power_magnet_d
        else -> R.string.power_shake to R.string.power_shake_d
    }
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(n), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge)
        Text(stringResource(d), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun PowerRow(vm: GameViewModel, nav: Nav, onInfo: (String?) -> Unit) {
    val kinds = listOf("time" to R.string.power_time, "super" to R.string.power_super, "magnet" to R.string.power_magnet, "shake" to R.string.power_shake)
    // al volver de la tienda (se reentra en esta pantalla) se recargan las cantidades; la partida vive en el ViewModel
    LaunchedEffect(Unit) { vm.refreshPowers() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for ((k, label) in kinds) {
            val n = vm.powers[k] ?: 0
            val enabled = n > 0 && vm.hud.phase == Phase.IDLE
            val name = stringResource(label)
            val cs = MaterialTheme.colorScheme
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                    .background(if (enabled) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.6f))
                    .border(1.dp, if (enabled) cs.primary.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
                    .pointerInput(k, enabled) {
                        detectTapGestures(
                            onPress = { tryAwaitRelease(); onInfo(null) },       // al soltar se oculta la ayuda
                            onLongPress = { onInfo(k) },
                            onTap = { if (enabled) vm.usePower(k) },
                        )
                    }
                    .semantics { contentDescription = "$name: $n" },
                contentAlignment = Alignment.Center,
            ) {
                Column(Modifier.padding(horizontal = 2.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    PowerIcon(k, 26.dp, if (enabled) cs.onPrimaryContainer else cs.onSurfaceVariant.copy(alpha = 0.5f))
                    Text(name, fontSize = 10.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = if (enabled) cs.onPrimaryContainer else cs.onSurfaceVariant.copy(alpha = 0.6f))
                }
                Box(
                    Modifier.align(Alignment.TopEnd).padding(4.dp).size(20.dp).clip(CircleShape).background(if (n > 0) cs.primary else cs.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) { Text("$n", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (n > 0) cs.onPrimary else cs.onSurfaceVariant) }
            }
        }
        run {
            val cs = MaterialTheme.colorScheme
            val enabled = vm.hud.phase == Phase.IDLE && !vm.over
            val name = stringResource(R.string.shop)
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                    .background(if (enabled) cs.tertiaryContainer else cs.surfaceVariant.copy(alpha = 0.6f))
                    .border(1.dp, if (enabled) cs.tertiary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
                    .clickable(enabled = enabled) { nav.push(Screen.Shop) }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                val tint = if (enabled) cs.onTertiaryContainer else cs.onSurfaceVariant.copy(alpha = 0.5f)
                Column(Modifier.padding(horizontal = 2.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ShoppingCart, null, Modifier.size(26.dp), tint = tint)
                    Text(name, fontSize = 10.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = tint)
                }
            }
        }
    }
}

@Composable
private fun DropButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val reduce = ClawManiaApp.settings.reduceMotion
    val pulse = if (enabled && !reduce) {
        val tr = androidx.compose.animation.core.rememberInfiniteTransition(label = "pulse")
        tr.animateFloat(0f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1100, easing = androidx.compose.animation.core.FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse), label = "p").value
    } else 0f
    var pressed by remember { mutableStateOf(false) }
    val press by animateFloatAsState(if (pressed) 0.96f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "press")
    val dropDesc = stringResource(R.string.drop)
    val shape = RoundedCornerShape(24.dp)
    val hot = listOf(Color(0xFFFF5C8D), Color(0xFFFF2E63), Color(0xFFFF7A18))
    Box(
        modifier.scale(press * (1f + 0.012f * pulse))
            .shadow(if (enabled) 14.dp else 0.dp, shape, ambientColor = Color(0xFFFF2E63), spotColor = Color(0xFFFF2E63))
            .clip(shape)
            .background(if (enabled) Brush.verticalGradient(hot) else Brush.verticalGradient(listOf(cs.surfaceVariant, cs.surfaceContainerHighest)))
            .border(3.dp, Color.White.copy(alpha = if (enabled) 0.55f + 0.3f * pulse else 0.12f), shape)
            .pointerInput(enabled) {
                detectTapGestures(onPress = { if (enabled) { pressed = true; tryAwaitRelease(); pressed = false } }, onTap = { if (enabled) { ClawManiaApp.audio.sfx("button"); onClick() } })
            }
            .semantics { contentDescription = dropDesc },
        contentAlignment = Alignment.Center,
    ) {
        // franjas diagonales tipo maquina recreativa y brillo superior
        Canvas(Modifier.fillMaxSize()) {
            if (enabled) {
                val step = 38.dp.toPx()
                var x = -size.height
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.07f), Offset(x, size.height), Offset(x + size.height, 0f), 14.dp.toPx())
                    x += step
                }
            }
            drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (enabled) 0.3f else 0.06f), Color.Transparent), 0f, size.height * 0.5f), size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.5f))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Filled.KeyboardDoubleArrowDown, null, Modifier.size(34.dp), tint = if (enabled) Color.White else cs.onSurfaceVariant)
            Text(stringResource(R.string.drop).uppercase(), color = if (enabled) Color.White else cs.onSurfaceVariant, fontWeight = FontWeight.Black, fontSize = 24.sp, letterSpacing = 3.sp, maxLines = 1)
        }
    }
}

private fun Color.lt(f: Float) = androidx.compose.ui.graphics.lerp(this, Color.White, f)
private fun Color.dk(f: Float) = androidx.compose.ui.graphics.lerp(this, Color.Black, f)

@Composable
private fun Joystick(onChange: (Float, Float) -> Unit) {
    val radius = 62.dp
    var knob by remember { mutableStateOf(Offset.Zero) }
    val ring = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.surfaceVariant
    Box(
        Modifier.size(radius * 2 + 10.dp).semantics { contentDescription = "Joystick" }.pointerInput(Unit) {
            val r = radius.toPx()
            detectDragGestures(
                onDragStart = { o -> val v = (o - Offset(size.width / 2f, size.height / 2f)); val l = v.getDistance(); knob = if (l > r) v * (r / l) else v; onChange(knob.x / r, knob.y / r) },
                onDragEnd = { knob = Offset.Zero; onChange(0f, 0f) },
                onDragCancel = { knob = Offset.Zero; onChange(0f, 0f) },
            ) { c, _ ->
                val v = c.position - Offset(size.width / 2f, size.height / 2f)
                val l = v.getDistance()
                knob = if (l > r) v * (r / l) else v
                val nx = knob.x / r; val ny = knob.y / r
                onChange(if (abs(nx) < 0.1f) 0f else nx, if (abs(ny) < 0.1f) 0f else ny)
            }
        },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = radius.toPx()
            drawCircle(Brush.radialGradient(listOf(bg.lt(0.12f), bg.dk(0.35f)), c, r + 4.dp.toPx()), r + 4.dp.toPx(), c)
            drawCircle(ring.copy(alpha = 0.55f), r + 4.dp.toPx(), c, style = Stroke(3.dp.toPx()))
            drawCircle(ring.copy(alpha = 0.18f), r * 0.55f, c, style = Stroke(1.5.dp.toPx()))
            // marcas de direccion
            for (k in 0 until 4) {
                val ang = k * (Math.PI / 2).toFloat()
                val d = Offset(kotlin.math.cos(ang), kotlin.math.sin(ang))
                val base = c + d * (r * 0.8f)
                val perp = Offset(-d.y, d.x)
                val tri = Path().apply { moveTo((base + d * 7.dp.toPx()).x, (base + d * 7.dp.toPx()).y); lineTo((base + perp * 6.dp.toPx()).x, (base + perp * 6.dp.toPx()).y); lineTo((base - perp * 6.dp.toPx()).x, (base - perp * 6.dp.toPx()).y); close() }
                drawPath(tri, ring.copy(alpha = 0.35f))
            }
            // base del mando y bola con sombra y brillo
            val kc = c + knob
            drawCircle(Color.Black.copy(alpha = 0.3f), r * 0.44f, kc + Offset(0f, r * 0.06f))
            drawCircle(Brush.radialGradient(listOf(ring.lt(0.3f), ring, ring.dk(0.35f)), kc + Offset(-r * 0.12f, -r * 0.14f), r * 0.6f), r * 0.42f, kc)
            drawCircle(Color.White.copy(alpha = 0.4f), r * 0.12f, kc + Offset(-r * 0.12f, -r * 0.15f))
        }
    }
}

@Composable
private fun DPad(onChange: (Float, Float) -> Unit) {
    var up by remember { mutableStateOf(false) }
    var down by remember { mutableStateOf(false) }
    var lf by remember { mutableStateOf(false) }
    var rt by remember { mutableStateOf(false) }
    fun send() { onChange((if (rt) 1f else 0f) - (if (lf) 1f else 0f), (if (down) 1f else 0f) - (if (up) 1f else 0f)) }
    @Composable
    fun Arrow(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, pressed: Boolean, set: (Boolean) -> Unit) {
        Box(
            Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(if (pressed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                .semantics { contentDescription = desc }
                .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(); set(true); send(); waitForUpOrCancellation(); set(false); send() } },
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(34.dp), tint = if (pressed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface) }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Arrow(Icons.Filled.KeyboardArrowUp, stringResource(R.string.dir_up), up) { up = it }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Arrow(Icons.Filled.KeyboardArrowLeft, stringResource(R.string.dir_left), lf) { lf = it }
            Spacer(Modifier.size(54.dp))
            Arrow(Icons.Filled.KeyboardArrowRight, stringResource(R.string.dir_right), rt) { rt = it }
        }
        Arrow(Icons.Filled.KeyboardArrowDown, stringResource(R.string.dir_down), down) { down = it }
    }
}

// ============================================================================ tutorial
@Composable
private fun TutorialBubble(vm: GameViewModel, modifier: Modifier) {
    val step = vm.tutorialStep
    val text = stringResource(when (step) { 0 -> R.string.tut_0; 1 -> R.string.tut_1; 2 -> R.string.tut_2; else -> R.string.tut_3 })
    TutorialCard(text, modifier, dots = 5, dot = step, primary = if (step in 0..1) stringResource(R.string.got_it) else null, onPrimary = { vm.tutorialNext() }, onSkip = { vm.skipTutorial(); Tour.end() })
}

// ============================================================================ celebracion
@Composable
private fun CelebrationOverlay(rec: com.dskmusic.clawmania.game.WinRecord, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val p = rec.prize
    var imgPrev by remember { mutableStateOf<PrizePreview?>(null) }
    imgPrev?.let { PrizePreviewDialog(it) { imgPrev = null } }
    val pop by animateFloatAsState(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow), label = "pop")
    var appear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appear = true }
    val sc by animateFloatAsState(if (appear) 1f else 0.2f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow), label = "sc")
    val rc = rarityColor(p.rarity)
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)).clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {}, contentAlignment = Alignment.Center) {
        if (!ClawManiaApp.settings.reduceMotion) Confetti(p.rarity + (if (rec.shiny) 1 else 0), rc)
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(when { p.rarity >= 4 -> R.string.cele_secret; p.rarity == 3 -> R.string.cele_legend; p.rarity == 2 -> R.string.cele_epic; p.rarity == 1 -> R.string.cele_rare; else -> R.string.cele_common }),
                color = rc, fontWeight = FontWeight.Black, fontSize = 28.sp, textAlign = TextAlign.Center,
            )
            Box(Modifier.scale(sc * pop), contentAlignment = Alignment.Center) {
                PrizeThumb(p, 240.dp, shiny = rec.shiny, animated = true)
            }
            Text(p.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RarityBadge(p.rarity)
                if (rec.shiny) Text(stringResource(R.string.shiny), color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold)
                if (rec.reward.isNew) Text(stringResource(R.string.new_prize), color = Color(0xFF69F0AE), fontWeight = FontWeight.Bold)
            }
            if (p.custom && p.message.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f))) {
                    Text(p.message, Modifier.padding(14.dp), color = Color.White, textAlign = TextAlign.Center)
                }
            }
            if (rec.reward.coins > 0 || rec.reward.xp > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { CoinIcon(20.dp); Text("+${rec.reward.coins}", color = Color.White, fontWeight = FontWeight.Bold) }
                    Text("+${rec.reward.xp} XP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            if (rec.reward.levelUps > 0) Text(stringResource(R.string.level_up, rec.reward.newLevel), color = Color(0xFFFFEB3B), fontWeight = FontWeight.Black, fontSize = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton({ imgPrev = PrizePreview(com.dskmusic.clawmania.art.ShareImage.prizeBitmap(ctx, p, rec.shiny), true, p.name) }) { Text(stringResource(R.string.share), color = Color.White) }
                Button(onDismiss) { Text(stringResource(R.string.continue_btn)) }
            }
        }
    }
}

@Composable
private fun Confetti(power: Int, color: Color) {
    val ps = remember { Particles() }
    var tick by remember { mutableLongStateOf(0L) }
    val cols = remember { listOf(color, Color(0xFFFFEB3B), Color(0xFFFF4081), Color(0xFF00E5FF), Color.White) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(size) {
        if (size == IntSize.Zero) return@LaunchedEffect
        val rng = Random(3)
        ps.burst(size.width / 2f, size.height * 0.35f, 40 + power * 45, cols, 420f + power * 90f, rng)
        var last = 0L
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last == 0L) last = now
                ps.update(((now - last) / 1e9f).coerceAtMost(0.05f)); last = now; tick++
                if (power >= 3 && tick % 40L == 0L) ps.burst(rng.nextFloat() * size.width, size.height * 0.3f, 20, cols, 300f, rng)
            }
        }
    }
    Canvas(Modifier.fillMaxSize().onSizeChanged { size = it }) { tick.let { }; ps.draw(this) }
}

// ============================================================================ resumen
@Composable
fun ResultScreen(nav: Nav, vm: GameViewModel) {
    val r = vm.result
    LaunchedEffect(Unit) { ClawManiaApp.audio.playMusic("menu", com.dskmusic.clawmania.content.Content.MENU_MUSIC) }
    ScreenScaffold(stringResource(R.string.result_title), onBack = { nav.home() }) {
        if (r == null) { Text(stringResource(R.string.empty_generic), Modifier.padding(24.dp)); return@ScreenScaffold }
        Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(if (r.wins.isEmpty()) R.string.res_hero_none else R.string.res_hero_win), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            PanelCard {
                Text(r.machine.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    when (r.mode) { Mode.CLASSIC -> stringResource(R.string.mode_classic); Mode.TIME -> stringResource(R.string.mode_time); Mode.CHALLENGE -> stringResource(R.string.mode_challenge); Mode.ZEN -> stringResource(R.string.mode_zen) },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("${r.wins.size}", stringResource(R.string.res_prizes), Modifier.weight(1f))
                    StatTile("${r.attempts}", stringResource(R.string.res_attempts), Modifier.weight(1f))
                    StatTile("${r.coins}", stringResource(R.string.res_coins), Modifier.weight(1f), coin = true)
                    StatTile("${r.xp}", "XP", Modifier.weight(1f))
                }
                if (r.machine.custom) Text(stringResource(R.string.res_custom_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (r.mode == Mode.CHALLENGE) Text(if (r.goalReached) stringResource(R.string.res_goal_ok, r.bonus) else stringResource(R.string.res_goal_no, vm.challengeGoal), color = if (r.goalReached) Color(0xFF43A047) else MaterialTheme.colorScheme.onSurfaceVariant)
                if (r.levelUps > 0) Text(stringResource(R.string.level_up, r.newLevel), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
            }
            if (r.wins.isNotEmpty()) {
                Section(R.string.res_won)
                GridN(r.wins) { w ->
                    Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable { nav.push(Screen.Detail(w.prize.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        PrizeThumb(w.prize, 72.dp, shiny = w.shiny)
                        Text(w.prize.name, style = MaterialTheme.typography.labelSmall, maxLines = 2, textAlign = TextAlign.Center)
                    }
                }
            } else PanelCard {
                Column(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLogo(88.dp)
                    Text(stringResource(R.string.res_none), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.res_none_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton({ nav.home() }, Modifier.weight(1f).height(56.dp)) { Text(stringResource(R.string.go_home), maxLines = 1) }
            Button({ nav.home(); nav.push(Screen.Select) }, Modifier.weight(1.3f).height(56.dp)) { Text(stringResource(R.string.play_again), maxLines = 1, fontWeight = FontWeight.Black) }
        }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier, coin: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)).padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (coin) CoinIcon(16.dp)
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
