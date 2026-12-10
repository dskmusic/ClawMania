package com.dskmusic.clawmania.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.art.drawPrize
import com.dskmusic.clawmania.content.Prize
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val DSK_URL = "https://www.dskmusic.com/dsk_dev_redirect.php"
const val DSK_MAIL = "dskmusicapps@gmail.com"

val SPRING_BOUNCY = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)

// ---------------------------------------------------------------------------- Avisos centrados
class ToastMsg(val id: Int, val text: String, val icon: ImageVector)

object Toaster {
    var current by mutableStateOf<ToastMsg?>(null)
    private var seq = 0
    fun show(text: String, icon: ImageVector = Icons.Filled.Info) { current = ToastMsg(++seq, text, icon) }
}

/** Tarjeta centrada que se desvanece sola y no intercepta toques. Se dibuja a nivel de pantalla. */
@Composable
fun ToastHost() {
    val m = Toaster.current
    var last by remember { mutableStateOf<ToastMsg?>(null) }
    if (m != null) last = m
    LaunchedEffect(m?.id) {
        if (m != null) { delay(2400); if (Toaster.current?.id == m.id) Toaster.current = null }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = m != null,
            enter = fadeIn(tween(160)) + scaleIn(spring(Spring.DampingRatioMediumBouncy), initialScale = 0.8f),
            exit = fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 0.9f),
        ) {
            val t = last
            if (t != null) Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHighest, tonalElevation = 8.dp, shadowElevation = 10.dp) {
                Row(Modifier.padding(horizontal = 22.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(t.icon, null, tint = MaterialTheme.colorScheme.primary)
                    Text(t.text, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------- Audio (siempre visible)
@Composable
fun AudioButton(modifier: Modifier = Modifier) {
    val s = ClawManiaApp.settings
    val icon = when (s.audioMode) { 0 -> Icons.Filled.VolumeUp; 1 -> Icons.Filled.MusicNote; 2 -> Icons.Filled.GraphicEq; else -> Icons.Filled.VolumeOff }
    val labels = listOf(R.string.audio_both, R.string.audio_music, R.string.audio_sfx, R.string.audio_off)
    val label = stringResource(labels[s.audioMode.coerceIn(0, 3)])
    val desc = stringResource(R.string.audio_button) + ": " + label
    IconButton(
        onClick = {
            s.audioMode = (s.audioMode + 1) % 4
            ClawManiaApp.audio.applyVolume()
            ClawManiaApp.audio.sfx("button")
            Toaster.show(
                ClawManiaApp.instance.getString(labels[s.audioMode]), when (s.audioMode) { 0 -> Icons.Filled.VolumeUp; 1 -> Icons.Filled.MusicNote; 2 -> Icons.Filled.GraphicEq; else -> Icons.Filled.VolumeOff },
            )
        },
        modifier = modifier.size(40.dp).semantics { contentDescription = desc },
    ) { Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)) }
}

/** Saltar a la siguiente cancion: solo aparece si hay mas de una en la lista. */
@Composable
fun SkipButton(modifier: Modifier = Modifier) {
    if (!ClawManiaApp.audio.canSkip()) return
    val desc = stringResource(R.string.next_song)
    IconButton(
        onClick = {
            val title = ClawManiaApp.audio.skip(); ClawManiaApp.audio.sfx("button")
            Toaster.show(ClawManiaApp.instance.getString(R.string.next_song) + (title?.let { "\n" + it } ?: ""), Icons.Filled.SkipNext)
        },
        modifier = modifier.size(40.dp).semantics { contentDescription = desc },
    ) { Icon(Icons.Filled.SkipNext, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)) }
}

// ---------------------------------------------------------------------------- Estructura
@Composable
fun BackButton(onClick: () -> Unit) {
    androidx.compose.material3.FilledTonalIconButton(onClick, Modifier.padding(start = 6.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
}

/** Pantalla con barra superior (atras + titulo + acciones). El hueco final deja sitio al boton de audio global. */
@Composable
fun ScreenScaffold(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}, content: @Composable (PaddingValues) -> Unit) {
    val skipW = if (ClawManiaApp.audio.canSkip()) 40.dp else 0.dp
    Column(Modifier.fillMaxSize().funBackground().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) BackButton(onBack) else Spacer(Modifier.width(12.dp))
            Text(title, Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.headlineSmall, maxLines = 1)
            actions()
            Spacer(Modifier.width(56.dp + skipW))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) { content(PaddingValues(0.dp)) }
    }
}

@Composable
fun Section(text: String) = Row(Modifier.padding(top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
    androidx.compose.material3.Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
    }
}

@Composable
fun Section(r: Int) = Section(stringResource(r))

@Composable
fun PanelCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
    ) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() } }
}

@Composable
fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) =
    LabeledSlider(label, value, range, "", onChange)

@Composable
fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}

@Composable
fun SwitchRow(label: Int, hint: Int?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Switch(checked, onChange)
        }
        if (hint != null) Text(stringResource(hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Eleccion corta en una sola fila. */
@Composable
fun SegRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { i, label ->
            SegmentedButton(
                selected = i == selected, onClick = { onSelect(i) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                icon = {},   // sin simbolo de visto: el color ya indica la seleccion
                label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) },
            )
        }
    }
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(text) },
        confirmButton = { Button(onConfirm) { Text(confirm, maxLines = 1) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Scroll vertical con un pequeno rebote al entrar (se desactiva en Ajustes). */
fun Modifier.hintedScroll(): Modifier = this.composed {
    val st = rememberScrollState()
    LaunchedEffect(Unit) {
        if (!ClawManiaApp.settings.hintScroll || ClawManiaApp.settings.reduceMotion) return@LaunchedEffect
        delay(700)
        if (st.maxValue > 40) {
            val d = (st.maxValue / 2).coerceIn(40, 120)
            st.animateScrollTo(d, tween(320))
            st.animateScrollTo(0, tween(380))
        }
    }
    this.verticalScroll(st)
}

// ---------------------------------------------------------------------------- Marca
@Composable
fun AppLogo(size: Dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 4))) {
        Image(painterResource(R.drawable.ic_launcher_bg), null, Modifier.size(size))
        Image(painterResource(R.drawable.ic_launcher_fg), null, Modifier.size(size))
    }
}

/** "Claw Mania" con un degradado que fluye por las letras. */
@Composable
fun ClawTitle(fontSize: TextUnit, modifier: Modifier = Modifier, animate: Boolean = true) {
    val shift = if (animate && !ClawManiaApp.settings.reduceMotion) {
        val t = rememberInfiniteTransition(label = "title")
        t.animateFloat(0f, 1f, infiniteRepeatable(tween(4500, easing = LinearEasing)), label = "shift").value
    } else 0.3f
    val span = with(LocalDensity.current) { fontSize.toPx() * 8f }
    val colors = listOf(Color(0xFFFF4081), Color(0xFFFFAB40), Color(0xFFFFEB3B), Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF4081))
    val brush = Brush.linearGradient(colors, Offset(shift * span, 0f), Offset(shift * span + span, 0f), TileMode.Repeated)
    Text(
        "Claw Mania", modifier,
        style = TextStyle(brush = brush, fontSize = fontSize, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontFamily = FontFamily.SansSerif, letterSpacing = 0.5.sp),
    )
}

/** "Made with [corazon] by DSK" con el enlace a la web. */
@Composable
fun AttributionFooter(modifier: Modifier = Modifier) {
    val link = MaterialTheme.colorScheme.primary
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.made_with), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Icon(Icons.Filled.Favorite, null, Modifier.padding(horizontal = 4.dp).size(14.dp), tint = Color(0xFFFF4081))
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.made_by)); append(" ")
                withLink(LinkAnnotation.Url(DSK_URL, TextLinkStyles(SpanStyle(color = link, textDecoration = TextDecoration.Underline)))) { append("DSK") }
            },
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
    }
}

// ---------------------------------------------------------------------------- Rareza y monedas
/** Icono de rareza dibujado (forma distinta por rareza, ademas del color). */
@Composable
fun RarityIcon(r: Int, size: Dp = 16.dp, color: Color = rarityColor(r)) {
    Canvas(Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val R = this.size.minDimension / 2f
        when (r) {
            0 -> drawCircle(color, R * 0.8f, c)
            1 -> drawPath(Path().apply { moveTo(c.x, c.y - R); lineTo(c.x + R * 0.95f, c.y + R * 0.8f); lineTo(c.x - R * 0.95f, c.y + R * 0.8f); close() }, color)
            2 -> drawPath(Path().apply { moveTo(c.x, c.y - R); lineTo(c.x + R * 0.85f, c.y); lineTo(c.x, c.y + R); lineTo(c.x - R * 0.85f, c.y); close() }, color)
            3 -> drawPath(Path().apply {
                for (i in 0 until 10) {
                    val rr = if (i % 2 == 0) R else R * 0.45f
                    val a = -PI.toFloat() / 2f + i * PI.toFloat() / 5f
                    if (i == 0) moveTo(c.x + cos(a) * rr, c.y + sin(a) * rr) else lineTo(c.x + cos(a) * rr, c.y + sin(a) * rr)
                }
                close()
            }, color)
            else -> drawPath(Path().apply {
                for (i in 0 until 8) {
                    val rr = if (i % 2 == 0) R else R * 0.3f
                    val a = i * PI.toFloat() / 4f
                    if (i == 0) moveTo(c.x + cos(a) * rr, c.y + sin(a) * rr) else lineTo(c.x + cos(a) * rr, c.y + sin(a) * rr)
                }
                close()
            }, color)
        }
    }
}

@Composable
fun rarityName(r: Int): String = stringResource(
    when (r.coerceIn(0, 4)) { 0 -> R.string.rarity_0; 1 -> R.string.rarity_1; 2 -> R.string.rarity_2; 3 -> R.string.rarity_3; else -> R.string.rarity_4 },
)

@Composable
fun RarityBadge(r: Int, modifier: Modifier = Modifier) {
    val c = rarityColor(r)
    Row(
        modifier.clip(RoundedCornerShape(50)).background(c.copy(alpha = 0.18f)).border(1.dp, c.copy(alpha = 0.7f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RarityIcon(r, 14.dp, c)
        Text(rarityName(r), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun CoinIcon(size: Dp = 18.dp) {
    Canvas(Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val R = this.size.minDimension / 2f
        drawCircle(Color(0xFFFF8F00), R, c)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF176), Color(0xFFFFC107)), c, R), R * 0.88f, c)
        drawCircle(Color(0xFFFF8F00), R * 0.5f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(R * 0.14f))
    }
}

@Composable
fun CoinBadge(amount: Long, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHighest).padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = "$amount" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CoinIcon(18.dp)
        Text(amount.toString(), style = MaterialTheme.typography.titleSmall)
    }
}

// ---------------------------------------------------------------------------- Premio dibujado
/** Dibuja un premio en un cuadrado. [locked] lo muestra como silueta. */
@Composable
fun PrizeThumb(p: Prize, size: Dp, modifier: Modifier = Modifier, shiny: Boolean = false, locked: Boolean = false, animated: Boolean = false, yaw: Float = 0f, tilt: Float = 0f) {
    val t = if (animated && !ClawManiaApp.settings.reduceMotion) {
        val tr = rememberInfiniteTransition(label = "idle")
        tr.animateFloat(0f, 6.2832f, infiniteRepeatable(tween(5200, easing = LinearEasing)), label = "t").value
    } else 0f
    val hq = ClawManiaApp.settings.quality > 0
    val cb = ClawManiaApp.settings.colorblind
    Canvas(modifier.size(size).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val bob = if (animated) sin(t) * this.size.height * 0.03f else 0f
        val roll = if (animated) sin(t * 0.7f) * 0.06f else 0f
        drawPrize(p, this.size.width / 2f, this.size.height / 2f + bob, this.size.minDimension * 0.3f, roll, shiny && !locked, t, yaw, tilt, hq, cb)
        if (locked) drawRect(Color(0xFF2A1F44), blendMode = BlendMode.SrcIn)
    }
}

/** Atras del sistema: una pantalla con cambios sin guardar registra aqui su aviso. */
object BackGuard { var handler: (() -> Boolean)? = null }

/** Devuelve la accion "atras": si hay cambios sin guardar pregunta antes de salir (tambien con el gesto del dispositivo). */
@Composable
fun UnsavedGuard(dirty: Boolean, onDiscard: () -> Unit): () -> Unit {
    var dlg by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val d = androidx.compose.runtime.rememberUpdatedState(dirty)
    androidx.compose.runtime.DisposableEffect(Unit) {
        BackGuard.handler = { if (d.value) { dlg = true; true } else false }
        onDispose { BackGuard.handler = null }
    }
    if (dlg) ConfirmDialog(stringResource(R.string.unsaved_title), stringResource(R.string.unsaved_body), stringResource(R.string.discard), { dlg = false; onDiscard() }, { dlg = false })
    return { if (d.value) dlg = true else onDiscard() }
}

/** Rejilla de [cols] columnas del mismo ancho (la ultima fila queda alineada a la izquierda). */
@Composable
fun <T> GridN(items: List<T>, cols: Int = 4, gap: androidx.compose.ui.unit.Dp = 8.dp, cell: @Composable (T) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        items.chunked(cols).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) { cell(it) } }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun LoadingMoment(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        Text(stringResource(R.string.loading_moment), Modifier.padding(start = 12.dp), style = MaterialTheme.typography.titleSmall)
    }
}

private class RainDrop(val p: Prize, val x: Float, val speed: Float, val spin: Float, val ph: Float, var y: Float)

/** Lluvia infinita y aleatoria de premios semitransparentes para fondo de botones (se recorta con el clip del botón). */
@Composable
fun PrizeRain(modifier: Modifier = Modifier, alpha: Float = 0.5f) {
    if (ClawManiaApp.settings.reduceMotion) return
    val all = androidx.compose.runtime.remember { com.dskmusic.clawmania.content.Content.prizes.filter { !it.custom } }
    if (all.isEmpty()) return
    val drops = androidx.compose.runtime.remember { ArrayList<RainDrop>() }
    var tick by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    fun spawn(y: Float) = drops.add(RainDrop(all.random(), kotlin.random.Random.nextFloat(), 0.25f + kotlin.random.Random.nextFloat() * 0.3f,
        (kotlin.random.Random.nextFloat() - 0.5f) * 2f, kotlin.random.Random.nextFloat() * 6.28f, y))
    androidx.compose.runtime.LaunchedEffect(Unit) {
        repeat(6) { spawn(kotlin.random.Random.nextFloat() * 1.2f - 0.3f) }
        var last = 0L
        while (true) androidx.compose.runtime.withFrameNanos { n ->
            val dt = if (last == 0L) 0f else ((n - last) / 1e9f).coerceAtMost(0.1f); last = n
            drops.forEach { it.y += it.speed * dt }
            drops.removeAll { it.y > 1.35f }
            if (drops.size < 9 && kotlin.random.Random.nextFloat() < dt * 2f) spawn(-0.3f)
            tick = n
        }
    }
    Canvas(modifier.graphicsLayer { this.alpha = alpha; compositingStrategy = CompositingStrategy.Offscreen }) {
        tick // lee el reloj para redibujar cada fotograma
        val r = size.height * 0.2f
        drops.forEach { d -> drawPrize(d.p, size.width * d.x, d.y * size.height, r, sin(d.y * 4f * d.spin + d.ph) * 0.5f, false, 0f, 0f, 0f, false, false) }
    }
}
