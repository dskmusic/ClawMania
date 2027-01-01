package com.dskmusic.clawmania.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxHeight
import kotlin.math.roundToInt
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.content.Prize
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.data.toDef
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.startGame
import kotlinx.coroutines.launch

@Composable
fun modeLabel(m: Mode): String = stringResource(when (m) { Mode.CLASSIC -> R.string.mode_classic; Mode.TIME -> R.string.mode_time; Mode.CHALLENGE -> R.string.mode_challenge; Mode.ZEN -> R.string.mode_zen })

@Composable
fun modeDesc(m: Mode): String = stringResource(when (m) { Mode.CLASSIC -> R.string.mode_classic_d; Mode.TIME -> R.string.mode_time_d; Mode.CHALLENGE -> R.string.mode_challenge_d; Mode.ZEN -> R.string.mode_zen_d })

fun samplePrizes(m: MachineDef): List<Prize> {
    if (m.items.isNotEmpty()) return m.items.mapNotNull { Content.prize(it.id) }.take(4)
    val pool = Content.prizes.filter { it.collection in m.cols }
    return (0..3).mapNotNull { r -> pool.firstOrNull { it.rarity == r } }
}

/** Estado de la seleccion mientras se mira el listado de premios de una maquina. */
private class SelectKeep(val selId: String, val mode: Int, val claw: Int, val index: Int, val offset: Int)
private var selectKeep: SelectKeep? = null

@Composable
fun MachineSelectScreen(nav: Nav, gvm: GameViewModel) {
    val repo = ClawManiaApp.repo
    val s = ClawManiaApp.settings
    val scope = rememberCoroutineScope()
    val stats by repo.observeStats().collectAsState(emptyMap())
    val customList by ClawManiaApp.db.customMachines().observeAll().collectAsState(emptyList())
    val customs = remember(customList) { customList.mapNotNull { it.toDef() } }
    val xp = stats["xp"] ?: 0L
    val coins = stats["coins"] ?: 0L
    val level = Econ.levelFor(xp)
    val keep = remember { selectKeep.also { selectKeep = null } }
    var mode by remember { mutableIntStateOf(keep?.mode ?: s.lastMode.coerceIn(0, 3)) }
    var selId by remember { mutableStateOf(keep?.selId ?: s.lastMachine) }
    var claw by remember { mutableIntStateOf(keep?.claw ?: s.lastClaw) }
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(null)
    val ownedIds = remember(owned) { owned?.mapTo(HashSet()) { it.prizeId } }
    val all = Content.machines.sortedBy { it.level } + customs   // las propias, al final
    val sel = all.firstOrNull { it.id == selId } ?: Content.machines.firstOrNull()
    val unlocked = sel != null && repo.machineUnlocked(sel, stats)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val clawOwned = { t: Int -> t == 3 || (stats["claw_have_$t"] ?: 0L) != 0L }
    if (stats.isNotEmpty() && !clawOwned(claw)) claw = 3

    // al entrar, la maquina seleccionada se centra en la lista con autoscroll (la primera y la ultima no pueden centrarse: quedan en su borde)
    val listState = androidx.compose.foundation.lazy.rememberLazyListState(keep?.index ?: 0, keep?.offset ?: 0)
    androidx.compose.runtime.LaunchedEffect(all.size) {
        if (keep != null) return@LaunchedEffect   // al volver del listado de premios se queda donde estaba
        val idx = all.indexOfFirst { it.id == selId }
        if (idx <= 0 || idx >= all.lastIndex) return@LaunchedEffect
        fun off(): Int? {
            val li = listState.layoutInfo
            val h = (li.visibleItemsInfo.firstOrNull { it.index == idx } ?: li.visibleItemsInfo.firstOrNull())?.size ?: return null
            return -((li.viewportEndOffset - li.viewportStartOffset - h) / 2)
        }
        listState.animateScrollToItem(idx, off() ?: 0)
        off()?.let { listState.scrollToItem(idx, it) }   // ajuste fino con el tamano real de la tarjeta
    }

    ScreenScaffold(stringResource(R.string.select_title), onBack = { nav.pop() }, actions = { CoinBadge(coins) }) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SegRow(Mode.entries.map { modeLabel(it) }, mode, { mode = it })
                Text(modeDesc(Mode.entries[mode]), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(Modifier.weight(1f), state = listState, contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(all, key = { it.id }) { m ->
                    MachineCard(m, selected = m.id == selId, locked = !repo.machineUnlocked(m, stats), level = level, coins = coins,
                        onClick = { selId = m.id },
                        percent = ownedIds?.let { ids -> Content.prizesIn(m).takeIf { it.isNotEmpty() }?.let { l -> l.count { it.id in ids } * 100 / l.size } },
                        onPrizes = {
                            ClawManiaApp.audio.sfx("button")
                            selectKeep = SelectKeep(selId, mode, claw, listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
                            nav.push(Screen.MachinePrizes(m))
                        },
                        onUnlock = {
                            scope.launch {
                                if (repo.unlockMachine(m)) { ClawManiaApp.audio.sfx("coin"); Toaster.show(ctx.getString(R.string.unlocked_machine, m.name), Icons.Filled.PlayArrow) }
                                else Toaster.show(ctx.getString(R.string.cant_unlock), Icons.Filled.Lock)
                            }
                        })
                }
            }
            // barra inferior: garra y jugar
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.claw_label), style = MaterialTheme.typography.labelLarge)
                    for (t in 2..4) {
                        FilterChip(selected = claw == t, onClick = { if (clawOwned(t)) claw = t else Toaster.show(ctx.getString(R.string.claw_locked), Icons.Filled.Lock) },
                            label = { Text(stringResource(R.string.claw_fingers, t), maxLines = 1) },
                            leadingIcon = if (!clawOwned(t)) ({ Icon(Icons.Filled.Lock, null, Modifier.size(16.dp)) }) else null)
                    }
                }
                val can = sel != null && unlocked
                Box(
                    Modifier.fillMaxWidth().height(66.dp).tourPulse(Tour.step == 7)
                        .shadow(if (can) 12.dp else 0.dp, RoundedCornerShape(33.dp), ambientColor = Color(0xFFFF4081), spotColor = Color(0xFFFF4081))
                        .clip(RoundedCornerShape(33.dp))
                        .background(if (can) Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF7043))) else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.surfaceContainerHighest)))
                        .clickable(enabled = can) { ClawManiaApp.audio.sfx("button"); startGame(nav, gvm, sel!!, Mode.entries[mode], claw) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (can) PrizeRain(Modifier.matchParentSize())
                    Box(Modifier.fillMaxWidth().fillMaxHeight(0.5f).align(Alignment.TopCenter).background(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (can) 0.28f else 0.06f), Color.Transparent))))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(38.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, null, Modifier.size(28.dp), tint = Color.White)
                        }
                        Text(stringResource(R.string.play).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 2.sp,
                        style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(0f, 3f), 8f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun MachineCard(m: MachineDef, selected: Boolean, locked: Boolean, level: Int, coins: Long, onClick: () -> Unit, percent: Int?, onPrizes: () -> Unit, onUnlock: () -> Unit) {
    val neon = com.dskmusic.clawmania.content.parseColor(m.neon)
    Card(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).clickable(onClick = onClick).border(if (selected) 3.dp else 2.dp, if (selected) neon else neon.copy(alpha = 0.3f), RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(14.dp).background(com.dskmusic.clawmania.content.parseColor(m.cab), androidx.compose.foundation.shape.CircleShape))
                Text(m.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1)
                if (m.custom) Text(stringResource(R.string.custom_tag), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                if (locked) Icon(Icons.Filled.Lock, stringResource(R.string.locked), Modifier.size(20.dp))
                if (percent != null) {
                    val desc = stringResource(R.string.machine_prizes, percent)
                    Row(
                        Modifier.clip(CircleShape).background(neon.copy(alpha = 0.2f)).border(1.5.dp, neon, CircleShape)
                            .clickable(onClick = onPrizes).semantics { contentDescription = desc }.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(if (percent == 100) Icons.Filled.Star else Icons.Filled.EmojiEvents, null, Modifier.size(16.dp))
                        Text("$percent%", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
            if (m.desc.isNotBlank()) Text(m.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { samplePrizes(m).forEach { PrizeThumb(it, 58.dp, locked = locked && false) } }
            if (!m.custom) {
                val tot = m.rw.take(5).sum().coerceAtLeast(1)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    for (r in 0..4) {
                        val p = (m.rw.getOrElse(r) { 0 } * 100f / tot)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            RarityIcon(r, 13.dp)
                            Text(if (p > 0f && p < 1f) "<1%" else "${p.roundToInt()}%", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
            val diff = when { m.grip >= 1f -> R.string.diff_easy; m.grip >= 0.88f -> R.string.diff_normal; else -> R.string.diff_hard }
            Text(
                stringResource(R.string.machine_stats, m.time, m.count, stringResource(diff)),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (locked) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.unlock_req, m.level), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    CoinBadge(m.cost.toLong())
                    Button(onUnlock, enabled = level >= m.level && coins >= m.cost) { Text(stringResource(R.string.unlock), maxLines = 1) }
                }
            }
        }
    }
}
