package com.dskmusic.clawmania.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R
import com.dskmusic.clawmania.data.Econ
import kotlinx.coroutines.launch

@Composable
fun ShopScreen(nav: Nav) {
    val repo = ClawManiaApp.repo
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val stats by repo.observeStats().collectAsState(emptyMap())
    val coins = stats["coins"] ?: 0L

    fun buy(ok: Boolean) {
        if (ok) ClawManiaApp.audio.sfx("coin") else Toaster.show(ctx.getString(R.string.not_enough_coins), Icons.Filled.Lock)
    }

    ScreenScaffold(stringResource(R.string.shop), onBack = { nav.pop() }, actions = { CoinBadge(coins) }) {
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Section(R.string.shop_powers)
            for ((k, label, desc) in listOf(
                Triple("time", R.string.power_time, R.string.power_time_d), Triple("super", R.string.power_super, R.string.power_super_d),
                Triple("magnet", R.string.power_magnet, R.string.power_magnet_d), Triple("shake", R.string.power_shake, R.string.power_shake_d),
            )) {
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PowerIcon(k, 36.dp, MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(stringResource(R.string.owned_n, (stats["pu_$k"] ?: 0L).toInt()), style = MaterialTheme.typography.labelMedium)
                        }
                        Button({ scope.launch { buy(repo.buyPower(k)) } }, enabled = coins >= (Econ.powerCost[k] ?: 0)) {
                            CoinIcon(16.dp); Text(" ${Econ.powerCost[k]}", maxLines = 1)
                        }
                    }
                }
            }

            Section(R.string.shop_claws)
            for (t in 2..4) {
                val have = t == 3 || (stats["claw_have_$t"] ?: 0L) != 0L
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.claw_fingers, t), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        if (have) Text(stringResource(R.string.owned), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        else Button({ scope.launch { buy(repo.buyClaw(t)) } }, enabled = coins >= (Econ.clawCost[t] ?: 0)) { CoinIcon(16.dp); Text(" ${Econ.clawCost[t]}", maxLines = 1) }
                    }
                    Text(stringResource(when (t) { 2 -> R.string.claw2_d; 3 -> R.string.claw3_d; else -> R.string.claw4_d }), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (have) for ((what, label) in listOf("strength" to R.string.up_str, "speed" to R.string.up_spd, "precision" to R.string.up_prec)) {
                        val lv = (stats["up_${t}_$what"] ?: 0L).toInt()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${stringResource(label)}  $lv/5", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            if (lv >= 5) Text(stringResource(R.string.maxed), style = MaterialTheme.typography.labelMedium)
                            else OutlinedButton({ scope.launch { buy(repo.upgradeClaw(t, what)) } }, enabled = coins >= Econ.upgradeCost(t, lv)) { CoinIcon(14.dp); Text(" ${Econ.upgradeCost(t, lv)}", maxLines = 1) }
                        }
                    }
                }
            }
        }
    }
}
