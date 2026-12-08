package com.dskmusic.clawmania.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.data.AchTier
import com.dskmusic.clawmania.data.Mission
import kotlinx.coroutines.launch

@Composable
private fun missionText(m: Mission): String = stringResource(
    when (m.type) {
        "win" -> R.string.mis_win; "play" -> R.string.mis_play; "rare" -> R.string.mis_rare; "epic" -> R.string.mis_epic
        "power" -> R.string.mis_power; "coins" -> R.string.mis_coins; else -> R.string.mis_shiny
    }, m.target,
)

@Composable
private fun achText(metric: String, target: Int): String = stringResource(
    when (metric) {
        "wins" -> R.string.ach_wins; "plays" -> R.string.ach_plays; "rareplus" -> R.string.ach_rareplus; "epicplus" -> R.string.ach_epicplus
        "legend" -> R.string.ach_legend; "secret" -> R.string.ach_secret; "shiny" -> R.string.ach_shiny; "unique" -> R.string.ach_unique
        "colcomplete" -> R.string.ach_colcomplete; "level" -> R.string.ach_level; "streak" -> R.string.ach_streak; "fused" -> R.string.ach_fused
        "sold" -> R.string.ach_sold; "earned" -> R.string.ach_earned; "machines" -> R.string.ach_machines; else -> R.string.ach_power
    }, target,
)

@Composable
fun MissionsScreen(nav: Nav) {
    val repo = ClawManiaApp.repo
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val stats by repo.observeStats().collectAsState(emptyMap())
    var tab by remember { mutableIntStateOf(0) }
    var missions by remember { mutableStateOf(emptyList<Mission>()) }
    var achs by remember { mutableStateOf(emptyList<AchTier>()) }
    LaunchedEffect(stats) { missions = repo.loadMissions(); achs = repo.loadAchievements() }

    fun reward(coins: Int) { ClawManiaApp.audio.sfx("coin"); Toaster.show(ctx.getString(R.string.reward_coins, coins), Icons.Filled.EmojiEvents) }

    ScreenScaffold(stringResource(R.string.missions), onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize()) {
            TabRow(tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text(stringResource(R.string.tab_missions), maxLines = 1) })
                Tab(tab == 1, { tab = 1 }, text = { Text(stringResource(R.string.tab_achievements), maxLines = 1) })
            }
            Column(Modifier.weight(1f).hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // recoger todo lo pendiente de la pestana actual de una vez
                val pendM = missions.filter { it.done && !it.claimed }
                val pendA = achs.filter { it.done && !it.claimed }
                val total = if (tab == 0) pendM.sumOf { it.reward } else pendA.sumOf { it.reward }
                androidx.compose.material3.Button({
                    scope.launch {
                        var sum = 0
                        if (tab == 0) pendM.forEach { if (repo.claimMission(it)) sum += it.reward } else pendA.forEach { if (repo.claimAchievement(it)) sum += it.reward }
                        if (sum > 0) reward(sum)
                    }
                }, Modifier.fillMaxWidth(), enabled = total > 0) { Text(stringResource(R.string.claim_all, total)) }
                if (tab == 0) {
                    Section(R.string.daily)
                    missions.filter { it.period == 'd' }.forEach { m -> Row2(missionText(m), m.progress, m.target, m.reward, m.done, m.claimed) { scope.launch { if (repo.claimMission(m)) reward(m.reward) } } }
                    Section(R.string.weekly)
                    missions.filter { it.period == 'w' }.forEach { m -> Row2(missionText(m), m.progress, m.target, m.reward, m.done, m.claimed) { scope.launch { if (repo.claimMission(m)) reward(m.reward) } } }
                } else {
                    // primero lo cobrable, luego en curso, al final lo cobrado
                    achs.sortedBy { if (it.done && !it.claimed) 0 else if (!it.claimed) 1 else 2 }.forEach { a ->
                        Row2(achText(a.metric, a.target), a.value.coerceAtMost(a.target.toLong()).toInt(), a.target, a.reward, a.done, a.claimed) { scope.launch { if (repo.claimAchievement(a)) reward(a.reward) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun Row2(text: String, progress: Int, target: Int, reward: Int, done: Boolean, claimed: Boolean, onClaim: () -> Unit) {
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { (progress.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) }, Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                Text("$progress / $target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (claimed) Text(stringResource(R.string.claimed), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            else Button(onClaim, enabled = done) { CoinIcon(14.dp); Text(" $reward", maxLines = 1) }
        }
    }
}
