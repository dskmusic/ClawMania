package com.dskmusic.clawmania.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.art.ShareImage
import com.dskmusic.clawmania.art.drawPrize
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.data.ShowcaseSlot
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val ROWS = 5
private const val COLS = 3
private val BG_LEVELS = listOf(1, 3, 6, 10, 15, 20)
private val SHELF_LEVELS = listOf(1, 4, 8, 14)

private val BG_COLORS = listOf(
    listOf(Color(0xFFFFD6E8), Color(0xFFC8B6FF)),
    listOf(Color(0xFF2A0F4D), Color(0xFF0F1B4A)),
    listOf(Color(0xFF29B6F6), Color(0xFF01579B)),
    listOf(Color(0xFFFFB74D), Color(0xFF7B1FA2)),
    listOf(Color(0xFFA5D6A7), Color(0xFF1B5E20)),
    listOf(Color(0xFF070712), Color(0xFF2B1B6B)),
)

private fun shelfBrush(i: Int): Brush = when (i) {
    1 -> Brush.verticalGradient(listOf(Color(0x88FFFFFF), Color(0x33B3E5FC)))
    2 -> Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0097A7)))
    3 -> Brush.verticalGradient(listOf(Color(0xFFCFD8DC), Color(0xFF607D8B)))
    else -> Brush.verticalGradient(listOf(Color(0xFFB07A4A), Color(0xFF6D4524)))
}

private fun frameBrush(i: Int): Brush = when (i) {
    1 -> Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFF4FC3F7)))
    2 -> Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF006064)))
    3 -> Brush.verticalGradient(listOf(Color(0xFFECEFF1), Color(0xFF455A64)))
    else -> Brush.verticalGradient(listOf(Color(0xFF8D5A32), Color(0xFF4E2F17)))
}

/** Balda con cara superior clara, canto frontal y una sombra suave que cae sobre la fila de abajo. */
private fun DrawScope.drawShelf(shelf: Int, x: Float, y: Float, w: Float, h: Float) {
    drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.32f), Color.Transparent), y + h, y + h + h * 0.9f), Offset(x, y + h), androidx.compose.ui.geometry.Size(w, h * 0.9f))
    drawRoundRect(shelfBrush(shelf), Offset(x, y), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(h * 0.3f))
    drawRoundRect(Color.White.copy(alpha = 0.28f), Offset(x, y), androidx.compose.ui.geometry.Size(w, h * 0.35f), androidx.compose.ui.geometry.CornerRadius(h * 0.3f))
    drawRect(Color.Black.copy(alpha = 0.18f), Offset(x, y + h * 0.78f), androidx.compose.ui.geometry.Size(w, h * 0.22f))
}

private fun DrawScope.starsFor(bg: Int) {
    if (bg != 1 && bg != 5) return
    val r = Random(bg)
    repeat(if (bg == 5) 70 else 35) {
        drawCircle(Color.White.copy(alpha = 0.3f + r.nextFloat() * 0.6f), 1f + r.nextFloat() * 2.2f, Offset(r.nextFloat() * size.width, r.nextFloat() * size.height))
    }
}

@Composable
fun ShowcaseScreen(nav: Nav) {
    val s = ClawManiaApp.settings
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val slots by ClawManiaApp.db.showcase().observeAll().collectAsState(emptyList())
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(emptyList())
    val xp by ClawManiaApp.repo.xp.collectAsState(0L)
    val level = Econ.levelFor(xp)
    var pickSlot by remember { mutableStateOf(-1) }
    var styleDlg by remember { mutableStateOf(false) }
    var clearDlg by remember { mutableStateOf(false) }
    val bg = s.showcaseBg.coerceIn(0, 5)
    val shelf = s.showcaseShelf.coerceIn(0, 3)
    val bySlot = remember(slots) { slots.associate { it.slot to it.prizeId } }
    val title = stringResource(R.string.showcase)

    var imgPrev by remember { mutableStateOf<PrizePreview?>(null) }
    imgPrev?.let { PrizePreviewDialog(it) { imgPrev = null } }
    if (clearDlg) ConfirmDialog(stringResource(R.string.showcase_clear), stringResource(R.string.showcase_clear_ask), stringResource(R.string.remove), { clearDlg = false; scope.launch { ClawManiaApp.db.showcase().clear() } }, { clearDlg = false })

    ScreenScaffold(title, onBack = { nav.pop() }, actions = {
        IconButton({ clearDlg = true }, enabled = slots.isNotEmpty()) { Icon(Icons.Filled.Delete, stringResource(R.string.showcase_clear)) }
        IconButton({ styleDlg = true }) { Icon(Icons.Filled.Palette, stringResource(R.string.showcase_style)) }
        IconButton({
            val prizes = bySlot.mapValues { Content.prize(it.value) }
            val bmp = ShareImage.renderBitmap(1080, 1500) { drawShowcase(prizes, bg, shelf) }
            ShareImage.text(bmp, ctx.getString(R.string.showcase_share_title), 540f, 90f, 64f, android.graphics.Color.WHITE)
            ShareImage.footer(ctx, bmp, 1395f)
            imgPrev = PrizePreview(bmp, true, "showcase")
        }) { Icon(Icons.Filled.Share, stringResource(R.string.share)) }
    }) {
        Box(
            Modifier.fillMaxSize().padding(horizontal = 10.dp).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Brush.verticalGradient(BG_COLORS[bg]))
                .border(6.dp, frameBrush(shelf), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                starsFor(bg)
                // vineta y un foco suave sobre cada balda
                drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)), center, size.maxDimension * 0.75f))
                val rowH = size.height / ROWS
                for (r in 0 until ROWS) for (c in 0 until COLS) {
                    val cx = size.width * (c + 0.5f) / COLS; val cy = rowH * r
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.13f), Color.Transparent), Offset(cx, cy), rowH * 0.95f), rowH * 0.95f, Offset(cx, cy))
                }
            }
            Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                for (row in 0 until ROWS) {
                    Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Bottom) {
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                            for (c in 0 until COLS) {
                                val slot = row * COLS + c
                                val p = bySlot[slot]?.let { Content.prize(it) }
                                Box(Modifier.weight(1f).fillMaxSize().clickable { pickSlot = slot }.semantics { contentDescription = p?.name ?: ctx.getString(R.string.showcase_empty) }, contentAlignment = Alignment.BottomCenter) {
                                    if (p != null) Canvas(Modifier.fillMaxSize()) { drawOval(Color.Black.copy(alpha = 0.3f), Offset(size.width * 0.22f, size.height - 9.dp.toPx()), androidx.compose.ui.geometry.Size(size.width * 0.56f, 9.dp.toPx())) }
                                    if (p != null) PrizeThumb(p, 96.dp, shiny = (owned.firstOrNull { it.prizeId == p.id }?.shiny ?: 0) > 0)
                                    else Icon(Icons.Filled.Add, null, Modifier.size(28.dp).padding(bottom = 6.dp), tint = Color.White.copy(alpha = 0.45f))
                                }
                            }
                        }
                        Canvas(Modifier.fillMaxWidth().height(22.dp)) { drawShelf(shelf, 0f, 0f, size.width, size.height * 0.62f) }
                    }
                }
            }
            // reflejo del cristal
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height
                val path = androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.1f, 0f); lineTo(w * 0.32f, 0f); lineTo(w * 0.05f, h); lineTo(0f, h); lineTo(0f, h * 0.6f); close() }
                drawPath(path, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.02f)), Offset(0f, 0f), Offset(w * 0.4f, h * 0.3f)))
            }
        }
    }

    if (pickSlot >= 0) {
        val ownedPrizes = owned.mapNotNull { Content.prize(it.prizeId) }.sortedWith(compareByDescending<Prize> { it.rarity }.thenBy { it.name })
        AlertDialog(
            onDismissRequest = { pickSlot = -1 }, title = { Text(stringResource(R.string.showcase_pick)) },
            text = {
                if (ownedPrizes.isEmpty()) Text(stringResource(R.string.showcase_none))
                else LazyVerticalGrid(GridCells.Adaptive(74.dp), Modifier.height(320.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ownedPrizes, key = { it.id }) { p ->
                        Box(Modifier.clip(RoundedCornerShape(12.dp)).clickable { val sl = pickSlot; pickSlot = -1; scope.launch { ClawManiaApp.db.showcase().put(ShowcaseSlot(sl, p.id)) } }, contentAlignment = Alignment.Center) { PrizeThumb(p, 70.dp) }
                    }
                }
            },
            confirmButton = { TextButton({ pickSlot = -1 }) { Text(stringResource(R.string.close)) } },
            dismissButton = { if (bySlot.containsKey(pickSlot)) TextButton({ val sl = pickSlot; pickSlot = -1; scope.launch { ClawManiaApp.db.showcase().delete(sl) } }) { Text(stringResource(R.string.remove)) } },
        )
    }

    if (styleDlg) {
        AlertDialog(
            onDismissRequest = { styleDlg = false }, title = { Text(stringResource(R.string.showcase_style)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.showcase_bg), style = MaterialTheme.typography.labelLarge)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0..5) {
                            val ok = level >= BG_LEVELS[i]
                            FilterChip(bg == i, { if (ok) s.showcaseBg = i else Toaster.show(ctx.getString(R.string.unlock_req, BG_LEVELS[i]), Icons.Filled.Lock) },
                                { Text(stringResource(listOf(R.string.bg_0, R.string.bg_1, R.string.bg_2, R.string.bg_3, R.string.bg_4, R.string.bg_5)[i]), maxLines = 1) },
                                leadingIcon = if (!ok) ({ Icon(Icons.Filled.Lock, null, Modifier.size(14.dp)) }) else null)
                        }
                    }
                    Text(stringResource(R.string.showcase_shelf), style = MaterialTheme.typography.labelLarge)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0..3) {
                            val ok = level >= SHELF_LEVELS[i]
                            FilterChip(shelf == i, { if (ok) s.showcaseShelf = i else Toaster.show(ctx.getString(R.string.unlock_req, SHELF_LEVELS[i]), Icons.Filled.Lock) },
                                { Text(stringResource(listOf(R.string.shelf_0, R.string.shelf_1, R.string.shelf_2, R.string.shelf_3)[i]), maxLines = 1) },
                                leadingIcon = if (!ok) ({ Icon(Icons.Filled.Lock, null, Modifier.size(14.dp)) }) else null)
                        }
                    }
                }
            },
            confirmButton = { Button({ styleDlg = false }) { Text(stringResource(R.string.ok)) } },
        )
    }
}

/** Dibuja la vitrina completa (para la imagen de compartir). */
private fun DrawScope.drawShowcase(prizes: Map<Int, Prize?>, bg: Int, shelf: Int) {
    drawRect(Brush.verticalGradient(BG_COLORS[bg]))
    starsFor(bg)
    val top = 150f; val bottom = size.height - 90f
    val rowH = (bottom - top) / ROWS
    val colW = size.width / COLS
    for (r in 0 until ROWS) {
        val shelfY = top + rowH * (r + 1) - 14f
        drawShelf(shelf, 40f, shelfY, size.width - 80f, 24f)
        for (c in 0 until COLS) {
            val p = prizes[r * COLS + c] ?: continue
            drawOval(Color.Black.copy(alpha = 0.3f), Offset(colW * (c + 0.5f) - rowH * 0.2f, shelfY - 8f), androidx.compose.ui.geometry.Size(rowH * 0.4f, 14f))
            drawPrize(p, colW * (c + 0.5f), shelfY - rowH * 0.36f, rowH * 0.34f, 0f, false, com.dskmusic.clawmania.art.STILL_T, 0f, 0f, true, false)
        }
    }
}
