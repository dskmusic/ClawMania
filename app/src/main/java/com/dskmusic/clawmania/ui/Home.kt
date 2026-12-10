package com.dskmusic.clawmania.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.Screen
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Season
import com.dskmusic.clawmania.data.Econ
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.startGame
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun seasonName(s: Season): String = stringResource(
    when (s) { Season.HALLOWEEN -> R.string.season_halloween; Season.XMAS -> R.string.season_xmas; Season.VALENTINE -> R.string.season_valentine; Season.SPRING -> R.string.season_spring; Season.SUMMER -> R.string.season_summer },
)

/** Nombre del mes (1..12) en el idioma actual, para el rango de fechas del evento. */
@Composable
private fun monthName(m: Int): String = stringResource(
    when (m) {
        1 -> R.string.season_month_1; 2 -> R.string.season_month_2; 3 -> R.string.season_month_3
        4 -> R.string.season_month_4; 5 -> R.string.season_month_5; 6 -> R.string.season_month_6
        7 -> R.string.season_month_7; 8 -> R.string.season_month_8; 9 -> R.string.season_month_9
        10 -> R.string.season_month_10; 11 -> R.string.season_month_11; else -> R.string.season_month_12
    },
)

/**
 * Ventana del evento de temporada, con el mismo estilo claro del tutorial: fechas, en que cambia el sorteo y las
 * miniaturas de los premios de ese evento. Todo centrado horizontalmente.
 */
@Composable
fun SeasonDialog(season: Season, onDismiss: () -> Unit) {
    val prizes = remember(season) { Content.prizes.filter { it.season == season.id } }
    val ink = Color(0xFF2A1F44)
    val accent = Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF7043)))
    androidx.compose.ui.window.Dialog(onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = true)) {
        Card(
            Modifier.fillMaxWidth().border(2.5.dp, accent, RoundedCornerShape(26.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F0)), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(18.dp),
        ) {
            Column {
                // cabecera con el nombre del evento y las fechas
                Column(Modifier.fillMaxWidth().background(accent).padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, null, Modifier.size(20.dp), tint = Color.White)
                        Text(seasonName(season).uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 1.2.sp)
                    }
                    Text(
                        stringResource(R.string.season_dialog_dates, "${season.from.second} ${monthName(season.from.first)}", "${season.to.second} ${monthName(season.to.first)}"),
                        style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.season_dialog_body), style = MaterialTheme.typography.bodyMedium, color = ink, textAlign = TextAlign.Center)
                    if (prizes.isEmpty()) {
                        Text(stringResource(R.string.season_dialog_noprizes), style = MaterialTheme.typography.bodySmall, color = ink.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                    } else {
                        Text(stringResource(R.string.season_dialog_prizes, prizes.size), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = ink)
                        // miniaturas grandes y centradas, en filas de como mucho 3, con el nombre debajo
                        Column(Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (chunk in prizes.chunked(3)) {
                                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Top) {
                                    for (p in chunk) {
                                        Column(Modifier.width(88.dp).padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            PrizeThumb(p, 74.dp, animated = true)
                                            Text(p.name, style = MaterialTheme.typography.labelMedium, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Button(onDismiss, Modifier.align(Alignment.CenterHorizontally).height(40.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4081), contentColor = Color.White)) {
                        Text(stringResource(R.string.season_dialog_close), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    var go by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (go) 1f else 0.3f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow), label = "logo")
    LaunchedEffect(Unit) {
        ClawManiaApp.audio.playMusic("menu", Content.MENU_MUSIC)
        go = true
        delay(1500)
        onDone()
    }
    Box(Modifier.fillMaxSize().funBackground(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.scale(sc)) {
            AppLogo(120.dp)
            ClawTitle(44.sp)
        }
    }
}

@Composable
fun HomeScreen(nav: Nav, gvm: GameViewModel) {
    val repo = ClawManiaApp.repo
    val s = ClawManiaApp.settings
    val scope = rememberCoroutineScope()
    val coins by repo.coins.collectAsState(0L)
    val xp by repo.xp.collectAsState(0L)
    val stats by repo.observeStats().collectAsState(emptyMap())
    var daily by remember { mutableStateOf(false) }
    var claimable by remember { mutableIntStateOf(0) }
    LaunchedEffect(stats) { daily = repo.dailyAvailable(); claimable = repo.claimableCount() }
    LaunchedEffect(Unit) { ClawManiaApp.audio.playMusic("menu", Content.MENU_MUSIC) }

    val level = Econ.levelFor(xp)
    val cur = Econ.xpFor(level)
    val next = Econ.xpFor(level + 1)
    val progress = ((xp - cur).toFloat() / (next - cur).toFloat()).coerceIn(0f, 1f)
    val season = Season.current()
    val streak = stats["streak"] ?: 0L
    val ctx = androidx.compose.ui.platform.LocalContext.current

    Box(Modifier.fillMaxSize().funBackground()) {
        var cheat by remember { mutableStateOf(false) }
        var showSeason by remember { mutableStateOf(false) }
        if (cheat) CheatGate { cheat = false }
        if (showSeason && season != null) SeasonDialog(season) { showSeason = false }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Column(Modifier.holdToUnlock(2000) { cheat = true }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AppLogo(76.dp)
                ClawTitle(34.sp)
            }
            Text(stringResource(R.string.tagline), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            // nivel y monedas
            Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                            Text("$level", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.level_n, level), style = MaterialTheme.typography.titleSmall)
                            LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                            Text("${xp - cur} / ${next - cur} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        CoinBadge(coins)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalFireDepartment, null, tint = Color(0xFFFF7043))
                        Text(stringResource(R.string.streak_n, streak.toInt()), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (season != null) {
                            Spacer(Modifier.weight(1f))
                            // solo el nombre del evento, siempre entero y pegado a la derecha (sin pisar la racha);
                            // toda la pastilla es tocable y abre la ventana con las caracteristicas del evento
                            Row(
                                Modifier.clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f))
                                    .clickable { showSeason = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    seasonName(season),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1, softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            if (daily) {
                Card(
                    Modifier.fillMaxWidth().clickable {
                        scope.launch {
                            val r = repo.claimDaily()
                            if (r != null) {
                                ClawManiaApp.audio.sfx("coin")
                                Toaster.show(ctx.getString(R.string.daily_claimed, r.coins, r.streak), Icons.Filled.Redeem)
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Redeem, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.daily_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(stringResource(R.string.daily_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }

            Box(
                Modifier.fillMaxWidth().height(66.dp).tourPulse(Tour.step == 4)
                    .shadow(12.dp, RoundedCornerShape(33.dp), ambientColor = Color(0xFFFF4081), spotColor = Color(0xFFFF4081))
                    .clip(RoundedCornerShape(33.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFFFF7043))))
                    .clickable { nav.push(Screen.Select); ClawManiaApp.audio.sfx("button") },
                contentAlignment = Alignment.Center,
            ) {
                PrizeRain(Modifier.matchParentSize())
                // brillo suave en la mitad superior
                Box(Modifier.fillMaxWidth().fillMaxHeight(0.5f).align(Alignment.TopCenter).background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent))))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, null, Modifier.size(28.dp), tint = Color.White)
                    }
                    Text(stringResource(R.string.play).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 2.sp,
                        style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(0f, 3f), 8f)))
                }
            }

            val items = listOf(
                HomeItem(Icons.Filled.Collections, R.string.collection, Screen.Collection, 0),
                HomeItem(Icons.Filled.Style, R.string.showcase, Screen.Showcase, 0),
                HomeItem(Icons.Filled.Storefront, R.string.shop, Screen.Shop, 0),
                HomeItem(Icons.Filled.EmojiEvents, R.string.missions, Screen.Missions, claimable),
                HomeItem(Icons.Filled.Timeline, R.string.stats, Screen.Stats, 0),
                HomeItem(Icons.Filled.Inventory2, R.string.custom_hub, Screen.CustomHub, 0),
            )
            items.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { it2 -> HomeCard(it2, Modifier.weight(1f).height(86.dp)) { nav.push(it2.screen); ClawManiaApp.audio.sfx("button") } }
                }
            }
            AttributionFooter(Modifier.padding(top = 14.dp))
        }
        // menu de tres lineas arriba a la izquierda (ayuda y ajustes); el audio, discreto, arriba a la derecha
        var menu by remember { mutableStateOf(false) }
        var musicDlg by remember { mutableStateOf(false) }
        if (musicDlg) MusicModeDialog { musicDlg = false }
        Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 6.dp, top = 6.dp)) {
            IconButton({ menu = true }) { Icon(Icons.Filled.Menu, stringResource(R.string.menu), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)) }
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem({ Text(stringResource(R.string.tutorial)) }, { menu = false; Tour.start(nav) }, leadingIcon = { Icon(Icons.Filled.School, null) })
                DropdownMenuItem({ Text(stringResource(R.string.help)) }, { menu = false; nav.push(Screen.Help) }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, null) })
                DropdownMenuItem({ Text(stringResource(R.string.music_mode)) }, { menu = false; musicDlg = true }, leadingIcon = { Icon(Icons.Filled.MusicNote, null) })
                DropdownMenuItem({ Text(stringResource(R.string.settings)) }, { menu = false; nav.push(Screen.Settings) }, leadingIcon = { Icon(Icons.Filled.Settings, null) })
            }
        }
    }
}

private class HomeItem(val icon: ImageVector, val title: Int, val screen: Screen, val badge: Int)

@Composable
private fun HomeCard(item: HomeItem, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier.clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(item.icon, null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(item.title), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            if (item.badge > 0) Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary),
                contentAlignment = Alignment.Center,
            ) { Text("${item.badge}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary) }
        }
    }
}
