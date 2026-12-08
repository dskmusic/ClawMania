package com.dskmusic.clawmania.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Visibility
import com.dskmusic.clawmania.data.PendingImport
import com.dskmusic.clawmania.data.ClawPack
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Remove
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen
import com.dskmusic.clawmania.art.PhotoCache
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.ItemCount
import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.content.MusicDef
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.data.AppJson
import com.dskmusic.clawmania.data.CustomMachine
import com.dskmusic.clawmania.data.CustomPrize
import com.dskmusic.clawmania.data.toDef
import com.dskmusic.clawmania.data.toPrize
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.startGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

/** Recarga en Content los premios propios y limpia la cache de fotos. */
private suspend fun syncCustom() {
    val list = ClawManiaApp.db.customPrizes().all().map { it.toPrize() }
    Content.setCustomPrizes(list)
}

// ============================================================================ hub
@Composable
fun CustomHubScreen(nav: Nav, gvm: GameViewModel) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val machines by ClawManiaApp.db.customMachines().observeAll().collectAsState(emptyList())
    val prizes by ClawManiaApp.db.customPrizes().observeAll().collectAsState(emptyList())
    var delMachine by remember { mutableStateOf<CustomMachine?>(null) }
    var delPrize by remember { mutableStateOf<CustomPrize?>(null) }

    ScreenScaffold(stringResource(R.string.custom_hub), onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ImportBar()
            Section(R.string.custom_machines)
            Button({ nav.push(Screen.MachineEditor(null)) }, Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text(stringResource(R.string.new_machine), Modifier.padding(start = 6.dp)) }
            machines.forEach { cm ->
                val def = cm.toDef()
                PanelCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        MachinePreview(def)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(cm.name, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                            if (def != null) Text(stringResource(R.string.custom_stats, def.items.sumOf { it.n }, def.time), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (def != null) Box(
                                Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(23.dp))
                                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF7043))))
                                    .clickable { ClawManiaApp.audio.sfx("button"); startGame(nav, gvm, def, Mode.CLASSIC, 3) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White)
                                    Text(stringResource(R.string.play).uppercase(), color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Black, letterSpacing = 1.sp)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                IconButton({ nav.push(Screen.MachineEditor(cm.id)) }, Modifier.size(40.dp)) { Icon(Icons.Filled.Edit, stringResource(R.string.edit)) }
                                IconButton({
                                    scope.launch {
                                        val id = "cm:" + UUID.randomUUID()
                                        val j = def?.let { AppJson.encodeToString(MachineDef.serializer(), it.copy(id = id, name_es = cm.name + " 2", name_en = cm.name + " 2")) } ?: cm.json
                                        ClawManiaApp.db.customMachines().put(CustomMachine(id, cm.name + " 2", j, System.currentTimeMillis()))
                                    }
                                }, Modifier.size(40.dp)) { Icon(Icons.Filled.ContentCopy, stringResource(R.string.duplicate)) }
                                IconButton({ scope.launch { if (!ClawPack.share(ctx, listOf(cm.id), emptyList(), cm.name)) Toaster.show(ctx.getString(R.string.image_error)) } }, Modifier.size(40.dp)) { Icon(Icons.Filled.Share, stringResource(R.string.share)) }
                                IconButton({ delMachine = cm }, Modifier.size(40.dp)) { Icon(Icons.Filled.Delete, stringResource(R.string.remove)) }
                            }
                        }
                    }
                }
            }
            Section(R.string.custom_prizes)
            Button({ nav.push(Screen.PrizeCreator(null)) }, Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text(stringResource(R.string.new_prize_btn), Modifier.padding(start = 6.dp)) }
            GridN(prizes) { cp ->
                Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable { nav.push(Screen.PrizeCreator(cp.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    PrizeThumb(cp.toPrize(), 72.dp)
                    Text(cp.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    Row {
                        IconButton({ scope.launch { if (!ClawPack.share(ctx, emptyList(), listOf(cp.id), cp.name)) Toaster.show(ctx.getString(R.string.image_error)) } }, Modifier.size(32.dp)) { Icon(Icons.Filled.Share, stringResource(R.string.share), Modifier.size(18.dp)) }
                        IconButton({ delPrize = cp }, Modifier.size(32.dp)) { Icon(Icons.Filled.Delete, stringResource(R.string.remove), Modifier.size(18.dp)) }
                    }
                }
            }
        }
    }
    delMachine?.let { m -> ConfirmDialog(stringResource(R.string.remove), stringResource(R.string.confirm_delete_x, m.name), stringResource(R.string.remove), { delMachine = null; scope.launch { ClawManiaApp.db.customMachines().delete(m.id) } }, { delMachine = null }) }
    delPrize?.let { p -> ConfirmDialog(stringResource(R.string.remove), stringResource(R.string.confirm_delete_x, p.name), stringResource(R.string.remove), { delPrize = null; scope.launch { ClawManiaApp.repo.deleteCustomPrize(p.id); PhotoCache.evict(p.photo); syncCustom() } }, { delPrize = null }) }
}

private fun Modifier.width88() = this.then(Modifier.size(width = 88.dp, height = 140.dp))


// ============================================================================ editor de maquinas
private val PALETTE = listOf("#E91E63", "#9C27B0", "#3F51B5", "#03A9F4", "#009688", "#4CAF50", "#FFC107", "#FF5722", "#795548", "#607D8B", "#00E676", "#FFEB3B", "#FFFFFF")
private val BGS = listOf("#2A1033", "#0D1B2A", "#102A1F", "#2B1D0E", "#1A1A1A", "#2A0F1F")
private val SCALES = listOf("major", "minor", "pentatonic", "blues", "dorian")
private val WAVES = listOf("square", "triangle", "sine", "saw")

@Composable
fun MachineEditorScreen(nav: Nav, id: String?) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val prizes by ClawManiaApp.db.customPrizes().observeAll().collectAsState(emptyList())
    var loaded by remember { mutableStateOf(id == null) }
    var name by remember { mutableStateOf("") }
    var cab by remember { mutableStateOf(PALETTE[0]) }
    var neon by remember { mutableStateOf(PALETTE[3]) }
    var bg by remember { mutableStateOf(BGS[0]) }
    var scale by remember { mutableIntStateOf(0) }
    var wave by remember { mutableIntStateOf(1) }
    var tempo by remember { mutableFloatStateOf(110f) }
    var difficulty by remember { mutableFloatStateOf(1f) }   // agarre 0.7..1.2
    var strength by remember { mutableFloatStateOf(1f) }
    var time by remember { mutableFloatStateOf(25f) }
    var count by remember { mutableFloatStateOf(30f) }
    var musicFile by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf<ItemCount>() }

    androidx.compose.runtime.LaunchedEffect(id) {
        if (id != null) ClawManiaApp.db.customMachines().get(id)?.toDef()?.let { d ->
            name = d.name_es.ifBlank { d.name_en }; cab = d.cab; neon = d.neon; bg = d.bg
            scale = SCALES.indexOf(d.music.scale).coerceAtLeast(0); wave = WAVES.indexOf(d.music.wave).coerceAtLeast(0)
            tempo = d.music.tempo.toFloat(); musicFile = d.music.file; difficulty = d.grip; strength = d.claw; time = d.time.toFloat(); count = d.count.toFloat()
            picked.clear(); picked.addAll(d.items)
        }
        loaded = true
    }

    val sig = listOf(name, cab, neon, bg, scale, wave, tempo, difficulty, strength, time, count, musicFile, picked.toList()).toString()
    var base by remember { mutableStateOf<String?>(null) }
    var ready by remember { mutableStateOf(false) }   // la lista de premios (muchos dibujos) se monta tras pintar el aviso de carga
    androidx.compose.runtime.LaunchedEffect(loaded) {
        if (loaded && base == null) base = sig
        if (loaded) { androidx.compose.runtime.withFrameNanos { }; androidx.compose.runtime.withFrameNanos { }; ready = true }
    }
    val tryBack = UnsavedGuard(base != null && sig != base) { nav.pop() }
    var bundledDlg by remember { mutableStateOf(false) }
    val bundled = remember { ClawManiaApp.audio.bundledTracks() }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val name = withContext(Dispatchers.IO) {
                runCatching {
                    val orig = ctx.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "audio"
                    val safe = orig.replace(Regex("[^A-Za-z0-9._ -]"), "").takeLast(40).ifBlank { "audio" }
                    val fn = UUID.randomUUID().toString().take(8) + "_" + safe
                    val dir = File(ctx.filesDir, "music").also { it.mkdirs() }
                    ctx.contentResolver.openInputStream(uri)!!.use { ins -> File(dir, fn).outputStream().use { ins.copyTo(it) } }
                    if (File(dir, fn).length() > 40L * 1024 * 1024) { File(dir, fn).delete(); null } else fn
                }.getOrNull()
            }
            if (name != null) musicFile = name else Toaster.show(ctx.getString(R.string.audio_error))
        }
    }
    fun doSave(exitAfter: Boolean, shareAfter: Boolean = false) {
        scope.launch {
                    val mid = id ?: ("cm:" + UUID.randomUUID())
                    val nm = name.trim().ifBlank { ctx.getString(R.string.untitled) }
                    val def = MachineDef(
                        id = mid, name_es = nm, name_en = nm, items = picked.toList(), count = count.toInt(), time = time.toInt(),
                        grip = difficulty, claw = strength, cab = cab, neon = neon, bg = bg, custom = true,
                        music = MusicDef(tempo.toInt(), 60, SCALES[scale], (nm.hashCode() and 0xFFFF) + 1, WAVES[wave], musicFile),
                    )
                    ClawManiaApp.db.customMachines().put(CustomMachine(mid, nm, AppJson.encodeToString(MachineDef.serializer(), def), System.currentTimeMillis()))
                    Toaster.show(ctx.getString(R.string.saved))
                    if (shareAfter) { base = sig; ClawPack.share(ctx, listOf(mid), emptyList(), nm) } else if (exitAfter) nav.pop() else base = sig
        }
    }
    if (bundledDlg) androidx.compose.material3.AlertDialog(
        onDismissRequest = { bundledDlg = false },
        title = { Text(stringResource(R.string.ed_audio_bundled_title)) },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                bundled.forEach { tr ->
                    Row(Modifier.fillMaxWidth().clickable { musicFile = "asset:$tr"; bundledDlg = false }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, null, Modifier.size(20.dp))
                        Column(Modifier.padding(start = 10.dp)) {
                            Text(tr.substringAfterLast("/"), maxLines = 1, style = MaterialTheme.typography.bodyMedium)
                            if ("/" in tr) Text(tr.substringBeforeLast("/"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton({ bundledDlg = false }) { Text(stringResource(R.string.cancel)) } },
    )
    ScreenScaffold(stringResource(if (id == null) R.string.new_machine else R.string.edit), onBack = tryBack, actions = {
        IconButton({ doSave(false, true) }, enabled = name.isNotBlank()) { Icon(Icons.Filled.Share, stringResource(R.string.share)) }
        IconButton({ doSave(true) }, enabled = name.isNotBlank()) { Icon(Icons.Filled.Check, stringResource(R.string.save)) }
    }) {
        if (!loaded) { LoadingMoment(Modifier.fillMaxSize().padding(top = 80.dp)); return@ScreenScaffold }
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(name, { name = it.take(24) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.name)) }, singleLine = true)
            Text(stringResource(R.string.ed_cab), style = MaterialTheme.typography.labelLarge)
            Swatches(PALETTE, cab) { cab = it }
            Text(stringResource(R.string.ed_lights), style = MaterialTheme.typography.labelLarge)
            Swatches(PALETTE, neon) { neon = it }
            Text(stringResource(R.string.ed_bg), style = MaterialTheme.typography.labelLarge)
            Swatches(BGS, bg) { bg = it }
            Text(stringResource(R.string.ed_music), style = MaterialTheme.typography.labelLarge)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilledTonalButton({ audioPicker.launch(arrayOf("audio/*")) }, Modifier.weight(1f)) {
                    Icon(Icons.Filled.FileOpen, null)
                    Text(if (musicFile.isBlank()) stringResource(R.string.ed_audio_pick) else if (musicFile.startsWith("asset:")) musicFile.substringAfterLast("/") else musicFile.substringAfter("_"), Modifier.padding(start = 6.dp), maxLines = 1)
                }
                if (musicFile.isNotBlank()) IconButton({ musicFile = "" }) { Icon(Icons.Filled.Delete, stringResource(R.string.remove)) }
            }
            if (bundled.isNotEmpty()) androidx.compose.material3.OutlinedButton({ bundledDlg = true }, Modifier.fillMaxWidth()) { Icon(Icons.Filled.LibraryMusic, null); Text(stringResource(R.string.ed_audio_bundled, bundled.size), Modifier.padding(start = 6.dp), maxLines = 1) }
            Text(stringResource(R.string.ed_audio_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SegRow(listOf("Major", "Minor", "Penta", "Blues", "Dorian"), scale, { scale = it })
            SegRow(WAVES.map { it.replaceFirstChar { c -> c.uppercase() } }, wave, { wave = it })
            LabeledSlider(stringResource(R.string.ed_tempo, tempo.toInt()), tempo, 70f..170f) { tempo = it }
            LabeledSlider(stringResource(R.string.ed_difficulty, (difficulty * 100).toInt()), difficulty, 0.7f..1.2f) { difficulty = it }
            LabeledSlider(stringResource(R.string.ed_strength, (strength * 100).toInt()), strength, 0.6f..1.6f) { strength = it }
            LabeledSlider(stringResource(R.string.ed_time, time.toInt()), time, 10f..60f) { time = it }
            LabeledSlider(stringResource(R.string.ed_count, count.toInt()), count, 10f..60f) { count = it }
            Text(stringResource(R.string.ed_prizes), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(R.string.ed_prizes_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            var query by remember { mutableStateOf("") }
            var grid by remember { mutableStateOf(false) }
            var preview by remember { mutableStateOf<Prize?>(null) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(query, { query = it }, Modifier.weight(1f), singleLine = true, label = { Text(stringResource(R.string.search)) }, leadingIcon = { Icon(Icons.Filled.Search, null) })
                androidx.compose.material3.FilledTonalIconButton({ grid = !grid }) { Icon(if (grid) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView, null) }
            }
            fun match(p: Prize) = query.isBlank() || p.name.contains(query.trim(), ignoreCase = true)
            val mine = prizes.map { it.toPrize() }.filter(::match)
            val catalog = Content.prizes.filter(::match)
            fun add(p: Prize, d: Int) {
                val i = picked.indexOfFirst { it.id == p.id }
                val n = ((if (i >= 0) picked[i].n else 0) + d).coerceAtMost(9)
                if (n <= 0) { if (i >= 0) picked.removeAt(i) } else if (i >= 0) picked[i] = ItemCount(p.id, n) else picked.add(ItemCount(p.id, n))
            }
            val render: @Composable (List<Prize>) -> Unit = { list ->
                if (grid) GridN(list, 4, 6.dp) { p ->
                    val n = picked.firstOrNull { it.id == p.id }?.n ?: 0
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (n > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh).padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PrizeThumb(p, 52.dp)
                        Text(p.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Stepper(n, { add(p, -1) }, { add(p, 1) }, small = true)
                    }
                } else Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    list.forEach { p ->
                        val n = picked.firstOrNull { it.id == p.id }?.n ?: 0
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (n > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh).padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(p.name, Modifier.weight(1f), maxLines = 1, style = MaterialTheme.typography.bodyMedium)
                            IconButton({ preview = p }, Modifier.size(36.dp)) { Icon(Icons.Filled.Visibility, stringResource(R.string.preview), Modifier.size(20.dp)) }
                            Stepper(n, { add(p, -1) }, { add(p, 1) })
                        }
                    }
                }
            }
            preview?.let { p ->
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { preview = null },
                    title = { Text(p.name) },
                    text = { Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) { PrizeThumb(p, 180.dp, animated = true); if (p.desc.isNotBlank()) Text(p.desc, style = MaterialTheme.typography.bodySmall) } },
                    confirmButton = { androidx.compose.material3.TextButton({ preview = null }) { Text(stringResource(R.string.ok)) } },
                )
            }
            // los propios van primero y separados del catalogo
            if (!ready) LoadingMoment() else {
                if (mine.isNotEmpty()) { Text(stringResource(R.string.custom_prizes), style = MaterialTheme.typography.titleSmall); render(mine) }
                if (catalog.isNotEmpty()) { Text(stringResource(R.string.prizes_catalog), style = MaterialTheme.typography.titleSmall); render(catalog) }
            }
            Button({ doSave(true) }, Modifier.fillMaxWidth(), enabled = name.isNotBlank()) { Text(stringResource(R.string.save)) }
        }
    }
}

@Composable
private fun Swatches(colors: List<String>, sel: String, onPick: (String) -> Unit) {
    var dlg by remember { mutableStateOf(false) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { c ->
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(com.dskmusic.clawmania.content.parseColor(c))
                    .then(if (c == sel) Modifier.background(Color.White.copy(alpha = 0.35f)) else Modifier)
                    .clickable { onPick(c) },
                contentAlignment = Alignment.Center,
            ) { if (c == sel) Box(Modifier.size(12.dp).clip(CircleShape).background(Color.White)) }
        }
        // multicolor: abre el selector libre; si el color actual no es de la paleta, se muestra aqui
        val custom = sel !in colors
        Box(
            Modifier.size(38.dp).clip(CircleShape)
                .background(androidx.compose.ui.graphics.Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
                .clickable { dlg = true },
            contentAlignment = Alignment.Center,
        ) { if (custom) Box(Modifier.size(22.dp).clip(CircleShape).background(com.dskmusic.clawmania.content.parseColor(sel)).border(2.dp, Color.White, CircleShape)) }
    }
    if (dlg) ColorPickerDialog(sel, onPick) { dlg = false }
}

// ============================================================================ creador de premios
private val SHAPES = listOf("plush", "cushion", "ball", "capsule", "card", "heart", "star")

@Composable
fun PrizeCreatorScreen(nav: Nav, id: String?) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var name by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var shape by remember { mutableIntStateOf(0) }
    var frame by remember { mutableIntStateOf(0) }
    var size by remember { mutableFloatStateOf(1f) }
    var weight by remember { mutableFloatStateOf(1f) }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var existingPhoto by remember { mutableStateOf("") }
    var z by remember { mutableFloatStateOf(1f) }
    var ox by remember { mutableFloatStateOf(0f) }
    var oy by remember { mutableFloatStateOf(0f) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    var color by remember { mutableIntStateOf(0xFFE91E63.toInt()) }
    var previewVer by remember { mutableIntStateOf(0) }
    var loadedP by remember { mutableStateOf(id == null) }
    // recorte de la vista previa en vivo (con un pequeno retardo mientras se arrastra o pellizca)
    androidx.compose.runtime.LaunchedEffect(bmp, z, ox, oy, box) {
        val b = bmp
        if (b != null && box.width > 0) {
            kotlinx.coroutines.delay(60)
            val out = withContext(Dispatchers.Default) { cropBitmap(b, box.width.toFloat(), z, ox, oy) }
            PhotoCache.put("__preview", out.asImageBitmap())
            previewVer++
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val b = withContext(Dispatchers.IO) {
                runCatching {
                    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
                    var s = 1; while (max(o.outWidth, o.outHeight) / s > 1600) s *= 2
                    val o2 = BitmapFactory.Options().apply { inSampleSize = s }
                    val raw = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o2) }
                    val rot = ctx.contentResolver.openInputStream(uri)?.use { when (android.media.ExifInterface(it).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)) { 6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f } } ?: 0f
                    if (raw != null && rot != 0f) Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, Matrix().apply { postRotate(rot) }, true) else raw
                }.getOrNull()
            }
            if (b != null) { bmp = b; z = 1f; ox = 0f; oy = 0f } else Toaster.show(ctx.getString(R.string.photo_error))
        }
    }

    androidx.compose.runtime.LaunchedEffect(id) {
        if (id != null) ClawManiaApp.db.customPrizes().get(id)?.let { c ->
            name = c.name; message = c.message; shape = SHAPES.indexOf(c.shape).coerceAtLeast(0); frame = c.frame
            size = c.size; weight = c.weight; existingPhoto = c.photo; color = c.color
        }
        loadedP = true
    }
    val sigP = listOf(name, message, shape, frame, size, weight, existingPhoto, color, bmp != null, z, ox, oy).toString()
    var baseP by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(loadedP) { if (loadedP && baseP == null) baseP = sigP }
    val tryBackP = UnsavedGuard(baseP != null && sigP != baseP) { nav.pop() }
    fun doSaveP(exitAfter: Boolean, shareAfter: Boolean = false) {
        scope.launch {
                    val pid = id ?: ("c:" + UUID.randomUUID())
                    var file = existingPhoto
                    val src = bmp
                    if (src != null) {
                        file = "$pid.jpg".replace(':', '_')
                        val out = withContext(Dispatchers.Default) { cropBitmap(src, box.width.toFloat().coerceAtLeast(1f), z, ox, oy) }
                        withContext(Dispatchers.IO) { File(ClawManiaApp.repo.photosDir, file).outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 88, it) } }
                        PhotoCache.evict(file)
                    }
                    if (file.isEmpty()) { Toaster.show(ctx.getString(R.string.photo_required)); return@launch }
                    val nm = name.trim().ifBlank { ctx.getString(R.string.untitled) }
                    ClawManiaApp.db.customPrizes().put(CustomPrize(pid, nm, message.trim(), SHAPES[shape], frame, size, weight, file, color, System.currentTimeMillis()))
                    withContext(Dispatchers.IO) { PhotoCache.load(ClawManiaApp.repo.photosDir, file) }
                    syncCustom()
                    Toaster.show(ctx.getString(R.string.saved))
                    if (shareAfter) { baseP = sigP; ClawPack.share(ctx, emptyList(), listOf(pid), nm) } else if (exitAfter) nav.pop() else baseP = sigP
        }
    }
    val canSaveP = name.isNotBlank() && (bmp != null || existingPhoto.isNotEmpty())

    ScreenScaffold(stringResource(if (id == null) R.string.new_prize_btn else R.string.edit), onBack = tryBackP, actions = {
        IconButton({ doSaveP(false, true) }, enabled = canSaveP) { Icon(Icons.Filled.Share, stringResource(R.string.share)) }
        IconButton({ doSaveP(true) }, enabled = canSaveP) { Icon(Icons.Filled.Check, stringResource(R.string.save)) }
    }) {
        Column(Modifier.fillMaxSize()) {
        // vista previa fija arriba: se ve el regalo tal y como saldra en la maquina mientras se edita
        Box(Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surfaceContainerLow), contentAlignment = Alignment.Center) {
            val key = if (bmp != null) "__preview" else existingPhoto
            val pv = remember(name, message, shape, frame, size, weight, color, key, previewVer) {
                CustomPrize("preview", name.ifBlank { "..." }, message, SHAPES[shape], frame, size, weight, key, color, 0L).toPrize()
            }
            if (key.isNotEmpty()) PrizeThumb(pv, 140.dp, animated = true)
            else Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(Modifier.weight(1f).fillMaxWidth().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // zona de recorte (cuadrada): arrastrar y pellizcar
            Box(
                Modifier.size(260.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).clipToBounds()
                    .onSizeChanged { box = it }
                    .pointerInput(bmp) { detectTransformGestures { _, pan, zm, _ -> z = (z * zm).coerceIn(1f, 5f); ox += pan.x; oy += pan.y } },
                contentAlignment = Alignment.Center,
            ) {
                val b = bmp
                if (b != null) {
                    Image(
                        b.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer { scaleX = z; scaleY = z; translationX = ox; translationY = oy },
                        contentScale = ContentScale.Crop,
                    )
                } else if (existingPhoto.isNotEmpty()) {
                    PhotoCache.get(existingPhoto)?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                } else Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(stringResource(R.string.crop_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Icon(Icons.Filled.PhotoLibrary, null); Text(stringResource(R.string.pick_photo), Modifier.padding(start = 6.dp)) }
            OutlinedTextField(name, { name = it.take(24) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.name)) }, singleLine = true)
            OutlinedTextField(message, { message = it.take(120) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.gift_message)) }, minLines = 2, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Text))
            Text(stringResource(R.string.shape_label), style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SHAPES.forEachIndexed { i, s -> FilterChip(shape == i, { shape = i }, { Text(stringResource(listOf(R.string.shape_plush, R.string.shape_cushion, R.string.shape_ball, R.string.shape_capsule, R.string.shape_card, R.string.shape_heart, R.string.shape_star)[i]), maxLines = 1) }) }
            }
            Text(stringResource(R.string.frame_label), style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth())
            SegRow(listOf(stringResource(R.string.frame_none), "1", "2", "3", "4"), frame, { frame = it })
            LabeledSlider(stringResource(R.string.ed_size, (size * 100).toInt()), size, 0.7f..1.4f) { size = it }
            LabeledSlider(stringResource(R.string.ed_weight, (weight * 100).toInt()), weight, 0.5f..1.8f) { weight = it }
            Button({ doSaveP(true) }, Modifier.fillMaxWidth(), enabled = canSaveP) { Text(stringResource(R.string.save)) }
        }
        }
    }
}

/** Replica el recorte de la vista previa (Crop + zoom + desplazamiento) en un bitmap cuadrado de 512 px. */
private fun cropBitmap(src: Bitmap, boxPx: Float, z: Float, ox: Float, oy: Float): Bitmap {
    val outSz = 512
    val f = outSz / boxPx
    val base = max(boxPx / src.width, boxPx / src.height)       // ContentScale.Crop
    val m = Matrix()
    m.postTranslate(-src.width / 2f, -src.height / 2f)
    m.postScale(base * z * f, base * z * f)
    m.postTranslate(outSz / 2f + ox * f, outSz / 2f + oy * f)
    val out = Bitmap.createBitmap(outSz, outSz, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(out).apply { drawColor(android.graphics.Color.BLACK); drawBitmap(src, m, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)) }
    return out
}

@Composable
private fun Stepper(n: Int, onMinus: () -> Unit, onPlus: () -> Unit, small: Boolean = false) {
    val b = if (small) 26.dp else 32.dp; val ic = if (small) 16.dp else 18.dp
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.IconButton(onMinus, Modifier.size(b), enabled = n > 0) { Icon(Icons.Filled.Remove, stringResource(R.string.remove), Modifier.size(ic)) }
        Text("$n", Modifier.padding(horizontal = if (small) 2.dp else 4.dp), style = MaterialTheme.typography.titleSmall)
        androidx.compose.material3.IconButton(onPlus, Modifier.size(b), enabled = n < 9) { Icon(Icons.Filled.Add, null, Modifier.size(ic)) }
    }
}

/** Importar y exportar todo: botones. La ventana de importacion es [ImportHost]. */
@Composable
private fun ImportBar() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val allMachines by ClawManiaApp.db.customMachines().observeAll().collectAsState(emptyList())
    val allPrizes by ClawManiaApp.db.customPrizes().observeAll().collectAsState(emptyList())
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val pk = ClawPack.read(ctx, uri)
            if (pk == null) Toaster.show(ctx.getString(R.string.import_invalid)) else PendingImport.pack = pk
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        androidx.compose.material3.FilledTonalButton({ picker.launch(arrayOf("*/*")) }, Modifier.weight(1f)) { Icon(Icons.Filled.FileOpen, null); Text(stringResource(R.string.import_claw), Modifier.padding(start = 6.dp), maxLines = 1) }
        androidx.compose.material3.FilledTonalButton({
            scope.launch { if (!ClawPack.share(ctx, allMachines.map { it.id }, allPrizes.map { it.id }, "claw-mania")) Toaster.show(ctx.getString(R.string.image_error)) }
        }, Modifier.weight(1f), enabled = allMachines.isNotEmpty() || allPrizes.isNotEmpty()) { Icon(Icons.Filled.Share, null); Text(stringResource(R.string.export_all), Modifier.padding(start = 6.dp), maxLines = 1) }
    }
}

/** Ventana de importacion de un .claw (abierto desde fuera o elegido): resume el contenido y avisa de lo que ya existe. */
@Composable
fun ImportHost() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pk = PendingImport.pack ?: return
    var dupes by remember(pk) { mutableStateOf<List<String>?>(null) }
    androidx.compose.runtime.LaunchedEffect(pk) { dupes = ClawPack.conflicts(pk) }
    val d = dupes ?: return
    fun done(r: Pair<Int, Int>) { PendingImport.pack = null; Toaster.show(ctx.getString(R.string.imported_n, r.second, r.first)) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = { PendingImport.pack = null },
        title = { Text(stringResource(if (d.isEmpty()) R.string.import_claw else R.string.import_exists_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.import_contents, pk.machines.size, pk.prizes.size))
                (pk.machines.map { it.name } + pk.prizes.map { it.name }).take(8).forEach { Text("- $it", style = MaterialTheme.typography.bodySmall) }
                if (d.isNotEmpty()) Text(stringResource(R.string.import_exists_body, d.joinToString(", ")), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            if (d.isEmpty()) androidx.compose.material3.TextButton({ scope.launch { done(ClawPack.apply(pk, false)) } }) { Text(stringResource(R.string.import_claw)) }
            else androidx.compose.material3.TextButton({ scope.launch { done(ClawPack.apply(pk, true)) } }) { Text(stringResource(R.string.import_replace)) }
        },
        dismissButton = {
            Row {
                androidx.compose.material3.TextButton({ PendingImport.pack = null }) { Text(stringResource(R.string.cancel)) }
                if (d.isNotEmpty()) androidx.compose.material3.TextButton({ scope.launch { done(ClawPack.apply(pk, false)) } }) { Text(stringResource(R.string.import_keep)) }
            }
        },
    )
}

/** Vista previa de una maquina propia con sus colores y algunos de sus premios. */
@Composable
private fun MachinePreview(def: MachineDef?, modifier: Modifier = Modifier) {
    val cab = com.dskmusic.clawmania.content.parseColor(def?.cab ?: "#E91E63")
    val neon = com.dskmusic.clawmania.content.parseColor(def?.neon ?: "#03A9F4")
    val bg = com.dskmusic.clawmania.content.parseColor(def?.bg ?: "#2A1033")
    fun dark(c: Color, f: Float) = androidx.compose.ui.graphics.lerp(c, Color.Black, f)
    Box(modifier.size(width = 96.dp, height = 120.dp), contentAlignment = Alignment.BottomCenter) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height; val u = w / 96f
            fun o(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x, y)
            fun sz(x: Float, y: Float) = androidx.compose.ui.geometry.Size(x, y)
            fun cr(r: Float) = androidx.compose.ui.geometry.CornerRadius(r)
            drawRoundRect(cab, o(0f, 0f), size, cr(12 * u))
            drawRoundRect(dark(cab, 0.45f), o(6 * u, 5 * u), sz(w - 12 * u, 13 * u), cr(5 * u))
            for (i in 0 until 5) drawCircle(neon, 2.2f * u, o(14 * u + i * (w - 28 * u) / 4f, 11.5f * u))
            val gTop = 23 * u; val gBot = h * 0.74f
            drawRoundRect(bg, o(7 * u, gTop), sz(w - 14 * u, gBot - gTop), cr(6 * u))
            drawRoundRect(neon.copy(alpha = 0.8f), o(7 * u, gTop), sz(w - 14 * u, gBot - gTop), cr(6 * u), style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f * u))
            val cx = w * 0.62f
            drawLine(Color.White.copy(alpha = 0.8f), o(cx, gTop), o(cx, gTop + 14 * u), 1.6f * u)
            drawLine(Color.White.copy(alpha = 0.9f), o(cx, gTop + 14 * u), o(cx - 6 * u, gTop + 22 * u), 2f * u, androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.9f), o(cx, gTop + 14 * u), o(cx + 6 * u, gTop + 22 * u), 2f * u, androidx.compose.ui.graphics.StrokeCap.Round)
            drawRoundRect(dark(cab, 0.3f), o(7 * u, gBot + 5 * u), sz(24 * u, h - gBot - 12 * u), cr(3 * u))
            drawCircle(Color(0xFFE53935), 4 * u, o(w * 0.58f, gBot + 15 * u)); drawCircle(neon, 4 * u, o(w * 0.76f, gBot + 15 * u))
        }
        val shown = def?.items?.mapNotNull { Content.prize(it.id) }?.distinctBy { it.id }?.take(3).orEmpty()
        Row(Modifier.padding(bottom = 34.dp), horizontalArrangement = Arrangement.spacedBy((-6).dp)) { shown.forEach { PrizeThumb(it, 32.dp) } }
    }
}
