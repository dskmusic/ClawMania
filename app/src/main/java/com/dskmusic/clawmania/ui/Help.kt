package com.dskmusic.clawmania.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dskmusic.clawmania.BuildConfig
import com.dskmusic.clawmania.Nav
import com.dskmusic.clawmania.R

private val HELP = listOf(
    R.string.help_h1 to R.string.help_b1, R.string.help_h2 to R.string.help_b2, R.string.help_h3 to R.string.help_b3,
    R.string.help_h4 to R.string.help_b4, R.string.help_h5 to R.string.help_b5, R.string.help_h6 to R.string.help_b6,
    R.string.help_h7 to R.string.help_b7, R.string.help_h8 to R.string.help_b8,
)

@Composable
fun HelpScreen(nav: Nav) {
    ScreenScaffold(stringResource(R.string.help), onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HELP.forEachIndexed { i, (h, b) ->
                var open by remember { mutableStateOf(i == 0) }
                PanelCard(Modifier.clickable { open = !open }.animateContentSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(h), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                    }
                    if (open) Text(stringResource(b), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(nav: Nav) {
    val ctx = LocalContext.current
    var privacy by remember { mutableStateOf(false) }
    var licenses by remember { mutableStateOf(false) }
    ScreenScaffold(stringResource(R.string.about), onBack = { nav.pop() }) {
        Column(Modifier.fillMaxSize().hintedScroll().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppLogo(96.dp)
            ClawTitle(34.sp)
            Text(stringResource(R.string.version_n, BuildConfig.VERSION_NAME), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.about_text), textAlign = TextAlign.Center)
            AttributionFooter()
            IconButton({
                runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$DSK_MAIL")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }) { Icon(Icons.Filled.Email, stringResource(R.string.contact), Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary) }
            PanelCard(Modifier.fillMaxWidth().clickable { licenses = !licenses }.animateContentSize()) {
                Text(stringResource(R.string.licenses), style = MaterialTheme.typography.titleSmall)
                if (licenses) Text(stringResource(R.string.licenses_text), style = MaterialTheme.typography.bodySmall)
            }
            PanelCard(Modifier.fillMaxWidth().clickable { privacy = !privacy }.animateContentSize()) {
                Text(stringResource(R.string.privacy), style = MaterialTheme.typography.titleSmall)
                if (privacy) Text(stringResource(R.string.privacy_text), style = MaterialTheme.typography.bodySmall)
            }
            // extra poco visible: genera hojas A4 con todos los premios (miniatura + nombre) en Descargas
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            var busy by remember { mutableStateOf(false) }
            PanelCard(Modifier.fillMaxWidth().clickable(enabled = !busy) {
                busy = true
                scope.launch {
                    Toaster.show(ctx.getString(R.string.sheets_working))
                    val n = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { com.dskmusic.clawmania.art.ContactSheet.export(ctx) }.getOrDefault(-1) }
                    Toaster.show(if (n > 0) ctx.getString(R.string.sheets_done, n) else ctx.getString(R.string.sheets_error))
                    busy = false
                }
            }) {
                Text(stringResource(R.string.sheets_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.sheets_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
