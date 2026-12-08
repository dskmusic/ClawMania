package com.dskmusic.clawmania.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.data.Econ
import java.text.DateFormat
import java.util.Date

@Composable
fun StatsScreen(nav: Nav) {
    val stats by ClawManiaApp.repo.observeStats().collectAsState(emptyMap())
    val history by ClawManiaApp.db.history().observeRecent(30).collectAsState(emptyList())
    val owned by ClawManiaApp.db.owned().observeAll().collectAsState(emptyList())
    fun s(k: String) = stats[k] ?: 0L
    val plays = s("plays"); val wins = s("wins")
    val rate = if (plays > 0) wins * 100 / plays else 0L
    val rows = listOf(
        R.string.st_plays to "$plays", R.string.st_wins to "$wins", R.string.st_rate to "$rate%",
        R.string.st_level to "${Econ.levelFor(s("xp"))}", R.string.st_earned to "${s("earned")}",
        R.string.st_unique to "${owned.count { !it.prizeId.startsWith("c:") }} / ${Content.prizes.size}",
        R.string.st_shiny to "${s("shiny")}", R.string.st_streak to "${s("streakMax")}",
        R.string.st_fused to "${s("fused")}", R.string.st_sold to "${s("sold")}",
    )
    ScreenScaffold(stringResource(R.string.stats), onBack = { nav.pop() }) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                PanelCard {
                    rows.forEach { (l, v) ->
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(l), Modifier.weight(1f)); Text(v, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            item { Section(R.string.st_history) }
            if (history.isEmpty()) item { Text(stringResource(R.string.empty_generic), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(history) { h ->
                val name = Content.machine(h.machineId)?.name ?: h.machineId
                PanelCard {
                    val pn = h.prizeId?.let { Content.prize(it)?.name } ?: stringResource(R.string.res_none)
                    Text(pn + if (h.shiny) "  *" else "", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "$name  -  ${modeLabel(com.dskmusic.clawmania.game.Mode.entries.firstOrNull { it.key == h.mode } ?: com.dskmusic.clawmania.game.Mode.CLASSIC)}  -  +${h.coins}  -  " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(h.ts)),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }            }
        }
    }
}
