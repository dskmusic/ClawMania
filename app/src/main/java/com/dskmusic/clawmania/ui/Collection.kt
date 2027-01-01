package com.dskmusic.clawmania.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen
import com.dskmusic.clawmania.art.ShareImage
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.data.OwnedPrize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import kotlin.math.abs

@Composable
fun collectionName(id: String): String =
    if (id == "custom") stringResource(R.string.custom_prizes) else (Content.collection(id)?.name ?: id)

/** Filtros de la coleccion: viven fuera de la pantalla para conservarse al abrir una ficha y volver. */
private object ColFilters {
    var query by mutableStateOf("")
    var col by mutableStateOf("")   // "" = todas
    var sort by mutableIntStateOf(0)
    var onlyOwned by mutableStateOf(false)
    var onlyFav by mutableStateOf(false)
    val grid = androidx.compose.foundation.lazy.grid.LazyGridState()
    val tabs = androidx.compose.foundation.lazy.LazyListState()   // las pestanas siguen donde estaban al volver de una ficha
    var owned: List<OwnedPrize> = emptyList()   // ultimo valor conocido: al volver, la lista sale ya ordenada y filtrada
    var ids: List<String> = emptyList()         // fichas entre las que se puede deslizar
    var focus: String? = null                   // premio que se esta viendo: el catalogo vuelve a el
}

@Composable
fun CollectionScreen(nav: Nav) {
    val repo = ClawManiaApp.repo
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(ColFilters.owned)
    androidx.compose.runtime.SideEffect { if (owned.isNotEmpty()) ColFilters.owned = owned }
    val customs by ClawManiaApp.db.customPrizes().observeAll().collectAsState(emptyList())
    val ownedMap = remember(owned) { owned.associateBy { it.prizeId } }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var query by ColFilters::query
    var col by ColFilters::col          // "" = todas
    var sort by ColFilters::sort       // 0 coleccion, 1 nombre, 2 rareza, 3 reciente, 4 cantidad
    var onlyOwned by ColFilters::onlyOwned
    var onlyFav by ColFilters::onlyFav
    var sortMenu by remember { mutableStateOf(false) }
    var fuseDlg by remember { mutableStateOf(false) }
    var fused by remember { mutableStateOf<Prize?>(null) }

    val all: List<Prize> = remember(customs, Content.prizes) { Content.prizes + Content.customPrizes }
    val total = Content.prizes.size
    val have = owned.count { !it.prizeId.startsWith("c:") }
    val list = remember(all, ownedMap, query, col, sort, onlyOwned, onlyFav) {
        var l = all.asSequence()
        if (col.isNotEmpty()) l = l.filter { it.collection == col }
        if (onlyOwned) l = l.filter { it.id in ownedMap }
        if (onlyFav) l = l.filter { ownedMap[it.id]?.favorite == true }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            // los no conseguidos no se pueden buscar por nombre (siguen siendo una sorpresa)
            l = l.filter { it.id in ownedMap && it.name.lowercase().contains(q) }
        }
        when (sort) {
            1 -> l.sortedBy { it.name.lowercase() }
            2 -> l.sortedByDescending { it.rarity }
            3 -> l.sortedByDescending { ownedMap[it.id]?.lastAt ?: 0L }
            4 -> l.sortedByDescending { ownedMap[it.id]?.count ?: 0 }
            else -> l
        }.toList()
    }
    // al volver de una ficha: si el ultimo premio visto no esta a la vista, se lleva la rejilla hasta el
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val i = list.indexOfFirst { it.id == ColFilters.focus }
        ColFilters.focus = null
        if (i < 0) return@LaunchedEffect
        val info = androidx.compose.runtime.snapshotFlow { ColFilters.grid.layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
        val fits = info.visibleItemsInfo.any { it.index == i && it.offset.y >= 0 && it.offset.y + it.size.height <= info.viewportEndOffset }
        if (!fits) ColFilters.grid.scrollToItem(i, -info.viewportSize.height / 3)
    }
    fun open(p: Prize) {
        ColFilters.ids = list.filter { it.id == p.id || it.id in ownedMap }.map { it.id }
        ColFilters.focus = p.id
        nav.push(Screen.Detail(p.id))
    }
    val sortLabels = listOf(R.string.sort_default, R.string.sort_name, R.string.sort_rarity, R.string.sort_recent, R.string.sort_count)

    ScreenScaffold(stringResource(R.string.collection), onBack = { nav.pop() }, actions = {
        IconButton({ fuseDlg = true }) { Icon(Icons.Filled.SwapHoriz, stringResource(R.string.fusion)) }
    }) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.coll_progress, have, total), style = MaterialTheme.typography.titleSmall)
                    LinearProgressIndicator(progress = { have.toFloat() / total.coerceAtLeast(1) }, Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        query, { query = it }, Modifier.weight(1f), singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text(stringResource(R.string.search)) },
                    )
                    Box {
                        IconButton({ sortMenu = true }) { Icon(Icons.AutoMirrored.Filled.Sort, stringResource(R.string.sort)) }
                        DropdownMenu(sortMenu, { sortMenu = false }) {
                            sortLabels.forEachIndexed { i, r -> DropdownMenuItem({ Text(stringResource(r)) }, { sort = i; sortMenu = false }) }
                        }
                    }
                }
                LazyRow(state = ColFilters.tabs, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(onlyOwned, { onlyOwned = !onlyOwned }, { Text(stringResource(R.string.f_owned), maxLines = 1) }) }
                    item { FilterChip(onlyFav, { onlyFav = !onlyFav }, { Text(stringResource(R.string.f_fav), maxLines = 1) }) }
                    item { FilterChip(col.isEmpty(), { col = "" }, { Text(stringResource(R.string.f_all), maxLines = 1) }) }
                    items(Content.collections) { c ->
                        val n = Content.prizesOf(c.id)
                        val h = n.count { it.id in ownedMap }
                        FilterChip(col == c.id, { col = if (col == c.id) "" else c.id }, { Text("${c.name} $h/${n.size}", maxLines = 1) })
                    }
                    if (Content.customPrizes.isNotEmpty()) item { FilterChip(col == "custom", { col = if (col == "custom") "" else "custom" }, { Text(stringResource(R.string.custom_prizes), maxLines = 1) }) }
                }
            }
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Star, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.coll_empty), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else LazyVerticalGrid(GridCells.Adaptive(104.dp), Modifier.weight(1f), ColFilters.grid, contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { p -> PrizeCell(p, ownedMap[p.id]) { open(p) } }
            }
        }
    }

    if (fuseDlg) FusionDialog(onDismiss = { fuseDlg = false }, onFused = { fused = it; fuseDlg = false })
    fused?.let { p ->
        AlertDialog(
            onDismissRequest = { fused = null }, title = { Text(stringResource(R.string.fusion_done)) },
            text = { Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { PrizeThumb(p, 160.dp, animated = true); Text(p.name, style = MaterialTheme.typography.titleMedium); RarityBadge(p.rarity) } },
            confirmButton = { Button({ fused = null }) { Text(stringResource(R.string.ok)) } },
        )
    }
}

/** Premios de una maquina: los conseguidos y, en silueta, los que faltan. */
@Composable
fun MachinePrizesScreen(nav: Nav, screen: Screen.MachinePrizes) {
    // sin datos todavia no se pinta la rejilla: se quedaria anclada en "te faltan" al llegar los conseguidos
    val loaded by ClawManiaApp.db.owned().observeAll().collectAsState(ColFilters.owned.ifEmpty { null })
    val owned = loaded ?: run { ScreenScaffold(screen.machine.name, onBack = { nav.pop() }) {}; return }
    androidx.compose.runtime.SideEffect { if (owned.isNotEmpty()) ColFilters.owned = owned }
    val ownedMap = remember(owned) { owned.associateBy { it.prizeId } }
    val all = remember { Content.prizesIn(screen.machine).sortedBy { it.rarity } }
    val (got, missing) = all.partition { it.id in ownedMap }
    fun open(p: Prize) {
        ColFilters.ids = (got + missing).filter { it.id == p.id || it.id in ownedMap }.map { it.id }
        ColFilters.focus = p.id
        nav.push(Screen.Detail(p.id))
    }
    // al volver de una ficha deslizada, la rejilla (que conserva su posicion) va al ultimo premio visto si no se ve
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val id = ColFilters.focus ?: return@LaunchedEffect
        ColFilters.focus = null
        val info = androidx.compose.runtime.snapshotFlow { screen.grid.layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
        if (info.visibleItemsInfo.none { it.key == id }) {
            val g = got.indexOfFirst { it.id == id }
            val m = missing.indexOfFirst { it.id == id }
            val i = if (g >= 0) 1 + g else if (m >= 0) (if (got.isEmpty()) 0 else got.size + 1) + 1 + m else return@LaunchedEffect
            screen.grid.scrollToItem(i, -info.viewportSize.height / 3)
        }
    }
    ScreenScaffold(screen.machine.name, onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.coll_progress, got.size, all.size), style = MaterialTheme.typography.titleSmall)
                LinearProgressIndicator(progress = { got.size.toFloat() / all.size.coerceAtLeast(1) }, Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)))
                Text("${got.size * 100 / all.size.coerceAtLeast(1)}%", style = MaterialTheme.typography.titleSmall)
            }
            LazyVerticalGrid(GridCells.Adaptive(104.dp), Modifier.weight(1f), screen.grid, contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(R.string.prizes_got to got, R.string.prizes_missing to missing).forEach { (title, l) ->
                    if (l.isNotEmpty()) {
                        item(key = title, span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                            Text(stringResource(title, l.size), style = MaterialTheme.typography.titleSmall)
                        }
                        items(l, key = { it.id }) { p -> PrizeCell(p, ownedMap[p.id]) { open(p) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrizeCell(p: Prize, o: OwnedPrize?, onClick: () -> Unit) {
    val has = o != null
    val name = if (has) p.name else stringResource(R.string.unknown_prize)
    Column(
        Modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).clickable(onClick = onClick)
            .semantics { contentDescription = "$name, ${if (has) "x${o?.count}" else ""}" }.padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PrizeThumb(p, 88.dp, Modifier.sharedKey("prize-${p.id}"), shiny = (o?.shiny ?: 0) > 0, locked = !has)
            Box(Modifier.align(Alignment.TopStart).padding(2.dp)) { RarityIcon(p.rarity, 14.dp) }
            if (o?.favorite == true) Icon(Icons.Filled.Favorite, null, Modifier.align(Alignment.BottomEnd).size(16.dp), tint = Color(0xFFFF4081))
            if (has) Text("x${o?.count}", Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp)).padding(horizontal = 5.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
        Text(name, style = MaterialTheme.typography.labelSmall, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FusionDialog(onDismiss: () -> Unit, onFused: (Prize) -> Unit) {
    val repo = ClawManiaApp.repo
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(emptyList())
    val dups = remember(owned) { (0..2).map { r -> owned.sumOf { o -> Content.prize(o.prizeId)?.let { p -> if (!p.custom && p.rarity == r && o.count > 1) o.count - 1 else 0 } ?: 0 } } }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(stringResource(R.string.fusion)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.fusion_info, Econ.FUSE_COST), style = MaterialTheme.typography.bodyMedium)
                for (r in 0..2) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RarityIcon(r, 16.dp)
                        Text("${rarityName(r)}: ${dups[r]}/${Econ.FUSE_COST}", Modifier.weight(1f))
                        Icon(Icons.Filled.SwapHoriz, null, Modifier.size(18.dp))
                        RarityIcon(r + 1, 16.dp)
                        OutlinedButton({ scope.launch { val p = repo.fuse(r); if (p != null) { ClawManiaApp.audio.sfx("win${r + 1}"); onFused(p) } else Toaster.show(ctx.getString(R.string.fusion_fail)) } }, enabled = dups[r] >= Econ.FUSE_COST) { Text(stringResource(R.string.fuse), maxLines = 1) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

// ============================================================================ ficha del premio
@Composable
fun PrizeDetailScreen(nav: Nav, startId: String) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(ColFilters.owned)
    // desde el catalogo se desliza por todo lo conseguido del filtro activo; desde el resultado de una partida, solo esa ficha
    val fromCatalog = remember { nav.stack.any { it is Screen.Collection || it is Screen.MachinePrizes } }
    val ids = remember { (if (fromCatalog) ColFilters.ids else listOf(startId)).filter { Content.prize(it) != null } }
    if (ids.isEmpty()) { ScreenScaffold("", { nav.pop() }) {}; return }
    val pager = androidx.compose.foundation.pager.rememberPagerState(ids.indexOf(if (fromCatalog) ColFilters.focus else startId).coerceAtLeast(0)) { ids.size }
    val id = ids[pager.currentPage]
    androidx.compose.runtime.LaunchedEffect(id) { if (fromCatalog) ColFilters.focus = id }
    val p = Content.prize(id)
    val o = owned.firstOrNull { it.prizeId == id }
    var favDlg by remember { mutableStateOf(false) }
    var imgPrev by remember { mutableStateOf<PrizePreview?>(null) }
    if (p == null) { ScreenScaffold("", { nav.pop() }) {}; return }
    val has = o != null
    imgPrev?.let { PrizePreviewDialog(it) { imgPrev = null } }
    fun preview(share: Boolean) { imgPrev = PrizePreview(ShareImage.prizeBitmap(ctx, p, (o?.shiny ?: 0) > 0), share, p.name) }
    ScreenScaffold(if (has) p.name else stringResource(R.string.unknown_prize), onBack = { nav.pop() }, actions = {
        if (has) {
            IconButton({ if (o?.favorite == true) favDlg = true else scope.launch { ClawManiaApp.db.owned().setFavorite(id, true) } }) {
                Icon(if (o?.favorite == true) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, stringResource(R.string.favorite), tint = if (o?.favorite == true) Color(0xFFFF4081) else MaterialTheme.colorScheme.onSurface)
            }
            IconButton({ preview(true) }) { Icon(Icons.Filled.Share, stringResource(R.string.share)) }
        }
    }) {
        androidx.compose.foundation.pager.HorizontalPager(pager, Modifier.fillMaxSize(), key = { ids[it] }) { page ->
            PrizePage(nav, ids[page], owned.firstOrNull { it.prizeId == ids[page] }, ::preview) { dir ->
                scope.launch { pager.animateScrollToPage((page + dir).coerceIn(0, ids.lastIndex)) }
            }
        }
    }
    if (favDlg) ConfirmDialog(stringResource(R.string.unfav_title), stringResource(R.string.unfav_body), stringResource(R.string.remove), { favDlg = false; scope.launch { ClawManiaApp.db.owned().setFavorite(id, false) } }, { favDlg = false })
}

/** Contenido de una ficha. [onSwipe] recibe +1 / -1 al deslizar rapido sobre el visor (el resto de la ficha lo gestiona el pager). */
@Composable
private fun PrizePage(nav: Nav, id: String, o: OwnedPrize?, preview: (Boolean) -> Unit, onSwipe: (Int) -> Unit) {
    val repo = ClawManiaApp.repo
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val p = Content.prize(id) ?: return
    val has = o != null
    val swipe by androidx.compose.runtime.rememberUpdatedState(onSwipe)
    // giro limitado (no se puede ver por detras): vuelve solo al centro al soltar
    var yawT by remember { mutableFloatStateOf(0f) }
    var tiltT by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var touchAt by remember { mutableLongStateOf(0L) }
    val yawBase by androidx.compose.animation.core.animateFloatAsState(yawT, androidx.compose.animation.core.spring(0.55f, 220f), label = "vy")
    val tilt by androidx.compose.animation.core.animateFloatAsState(tiltT, androidx.compose.animation.core.spring(0.55f, 220f), label = "vt")
    // reaccion al toque: animacion aleatoria
    val react = remember { androidx.compose.animation.core.Animatable(1f) }
    var reactKind by remember { mutableIntStateOf(0) }
    val dens = androidx.compose.ui.platform.LocalDensity.current.density
    androidx.compose.runtime.LaunchedEffect(touchAt) {
        if (touchAt == 0L) return@LaunchedEffect
        kotlinx.coroutines.delay(900)
        yawT = 0f; tiltT = 0f
    }
    val rt = react.value
    val fade = 1f - rt
    val extraYaw = if (reactKind == 3) 0.7f * kotlin.math.sin(rt * 6.2832f) * fade else 0f
    val yaw = yawBase + extraYaw
    var sellQty by remember { mutableIntStateOf(1) }
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // visor: arrastrar para girar, pellizcar para zoom
            Box(
                Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(32.dp)).background(Brush.radialGradient(listOf(rarityColor(p.rarity).copy(alpha = 0.38f), MaterialTheme.colorScheme.surfaceContainerHigh), radius = 700f)).border(3.dp, rarityColor(p.rarity).copy(alpha = 0.6f), RoundedCornerShape(32.dp)).clipToBounds()
                    .pointerInput(Unit) {
                        // solo observa (no consume): arrastrar despacio gira el muneco, un deslizamiento rapido cambia de ficha
                        awaitEachGesture {
                            val d = awaitFirstDown(false, PointerEventPass.Initial)
                            val vt = VelocityTracker().apply { addPosition(d.uptimeMillis, d.position) }
                            var end = d.position; var single = true
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                if (ev.changes.size > 1) single = false
                                val c = ev.changes.firstOrNull { it.id == d.id } ?: break
                                vt.addPosition(c.uptimeMillis, c.position); end = c.position
                                if (!c.pressed) break
                            }
                            val m = end - d.position; val vx = vt.calculateVelocity().x
                            if (single && abs(m.x) > 40.dp.toPx() && abs(m.x) > 1.5f * abs(m.y) && abs(vx) > 400.dp.toPx() && vx * m.x > 0f) swipe(if (m.x < 0f) 1 else -1)
                        }
                    }
                    .pointerInput(has) {
                        detectTransformGestures { _, pan, z, _ ->
                            yawT = (yawT + pan.x * 0.006f).coerceIn(-0.9f, 0.9f)
                            tiltT = (tiltT + pan.y * 0.004f).coerceIn(-0.3f, 0.3f)
                            zoom = (zoom * z).coerceIn(0.8f, 1.25f)
                            touchAt = System.nanoTime()
                        }
                    }
                    .pointerInput(has) {
                        detectTapGestures(onTap = {
                            if (has) {
                                reactKind = (0..4).random()
                                ClawManiaApp.audio.cry(p.id, p.size, p.rarity)
                                scope.launch { react.snapTo(0f); react.animateTo(1f, androidx.compose.animation.core.tween(700, easing = androidx.compose.animation.core.LinearEasing)) }
                            }
                        })
                    }
                    .semantics { contentDescription = p.name },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.graphicsLayer {
                        val s = kotlin.math.sin(rt * 6.2832f * 2f) * fade
                        when (reactKind) {
                            0 -> translationY = -kotlin.math.abs(kotlin.math.sin(rt * 6.2832f)) * 70f * dens * fade                 // salto
                            1 -> { scaleX = zoom * (1f + 0.2f * s); scaleY = zoom * (1f - 0.2f * s); return@graphicsLayer }          // aplastarse
                            2 -> rotationZ = 16f * kotlin.math.sin(rt * 6.2832f * 3f) * fade                                          // bamboleo
                            4 -> { translationX = 18f * dens * kotlin.math.sin(rt * 6.2832f * 5f) * fade; scaleX = zoom * (1f + 0.08f * kotlin.math.sin(rt * 3.1416f)); scaleY = scaleX; return@graphicsLayer } // tembleque
                        }
                        scaleX = zoom; scaleY = zoom
                    },
                ) {
                    PrizeThumb(p, 220.dp, Modifier.sharedKey("prize-${p.id}"), shiny = (o?.shiny ?: 0) > 0, locked = !has, animated = true, yaw = yaw, tilt = tilt)
                }
                Text(stringResource(R.string.viewer_hint), Modifier.align(Alignment.BottomCenter).padding(8.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (has) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilledTonalButton({ preview(false) }, Modifier.weight(1f)) {
                    Icon(Icons.Filled.SaveAlt, null); Text(stringResource(R.string.save_image), Modifier.padding(start = 6.dp), maxLines = 1)
                }
                Button({ preview(true) }, Modifier.weight(1f)) {
                    Icon(Icons.Filled.Share, null); Text(stringResource(R.string.share), Modifier.padding(start = 6.dp), maxLines = 1)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RarityBadge(p.rarity)
                Text(collectionName(p.collection), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if ((o?.shiny ?: 0) > 0) Text(stringResource(R.string.shiny), style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFB300))
            }
            if (has) {
                PanelCard {
                    Text(p.desc.ifBlank { "-" })
                    if (p.custom && p.message.isNotBlank()) Text("\"${p.message}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.AssistChip({}, { Text("x${o?.count ?: 0}", maxLines = 1) })
                        if (!p.custom) androidx.compose.material3.AssistChip({}, { Text("${Econ.sellValue[p.rarity.coerceIn(0, 4)]}", maxLines = 1) }, leadingIcon = { CoinIcon(16.dp) })
                        androidx.compose.material3.AssistChip({}, { Text(DateFormat.getDateInstance(DateFormat.SHORT).format(Date(o?.firstAt ?: 0L)), maxLines = 1) })
                    }
                }
                if (!p.custom && (o?.count ?: 0) > 1) {
                    val maxSell = (o?.count ?: 1) - 1
                    if (sellQty > maxSell) sellQty = maxSell
                    PanelCard {
                        Text(stringResource(R.string.sell_title), style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton({ if (sellQty > 1) sellQty-- }) { Text("-") }
                            Text("$sellQty / $maxSell", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton({ if (sellQty < maxSell) sellQty++ }) { Text("+") }
                            Button({ scope.launch { val g = repo.sellDuplicates(id, sellQty); if (g > 0) { ClawManiaApp.audio.sfx("coin"); Toaster.show(ctx.getString(R.string.sold_for, g)) } } }, Modifier.weight(1f)) {
                                CoinIcon(16.dp); Text(" ${Econ.sellValue[p.rarity.coerceIn(0, 4)] * sellQty}", maxLines = 1)
                            }
                        }
                    }
                }
                if (p.custom) OutlinedButton({ nav.push(Screen.PrizeCreator(p.id)) }) { Icon(Icons.Filled.Edit, null); Text(stringResource(R.string.edit), Modifier.padding(start = 6.dp)) }
            } else {
                PanelCard {
                    Text(stringResource(R.string.detail_locked), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val where = Content.machines.filter { m -> p.collection in m.cols }
                    if (where.isNotEmpty()) Text(stringResource(R.string.detail_where, where.joinToString(", ") { it.name }), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
}

private fun Modifier.androidxScale(z: Float): Modifier = this.graphicsLayer { scaleX = z; scaleY = z }
