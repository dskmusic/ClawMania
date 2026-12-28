package com.dskmusic.clawmania

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.dskmusic.clawmania.audio.MusicService
import android.os.Bundle
import android.os.LocaleList
import android.view.WindowManager
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import kotlinx.coroutines.launch
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.Lang
import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.game.GameViewModel
import com.dskmusic.clawmania.game.Mode
import com.dskmusic.clawmania.ui.AboutScreen
import com.dskmusic.clawmania.ui.AudioButton
import com.dskmusic.clawmania.ui.ClawTheme
import com.dskmusic.clawmania.ui.CollectionScreen
import com.dskmusic.clawmania.ui.ConfirmDialog
import com.dskmusic.clawmania.ui.CustomHubScreen
import com.dskmusic.clawmania.ui.GameScreen
import com.dskmusic.clawmania.ui.HelpScreen
import com.dskmusic.clawmania.ui.HomeScreen
import com.dskmusic.clawmania.ui.LocalAnimScope
import com.dskmusic.clawmania.ui.LocalSharedScope
import com.dskmusic.clawmania.ui.MachineEditorScreen
import com.dskmusic.clawmania.ui.MachineSelectScreen
import com.dskmusic.clawmania.ui.MissionsScreen
import com.dskmusic.clawmania.ui.PrizeCreatorScreen
import com.dskmusic.clawmania.ui.PrizeDetailScreen
import com.dskmusic.clawmania.ui.ResultScreen
import com.dskmusic.clawmania.ui.SettingsScreen
import com.dskmusic.clawmania.ui.ShopScreen
import com.dskmusic.clawmania.ui.ShowcaseScreen
import com.dskmusic.clawmania.ui.SplashScreen
import com.dskmusic.clawmania.ui.StatsScreen
import com.dskmusic.clawmania.ui.ToastHost
import com.dskmusic.clawmania.util.Reminder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

sealed interface Screen {
    data object Splash : Screen
    data object Home : Screen
    data object Select : Screen
    data object Game : Screen
    data object Result : Screen
    data object Collection : Screen
    data class Detail(val id: String) : Screen
    class MachinePrizes(val machine: MachineDef) : Screen {
        val grid = androidx.compose.foundation.lazy.grid.LazyGridState()   // conserva la posicion al volver de una ficha
    }
    data object Showcase : Screen
    data object Shop : Screen
    data object Missions : Screen
    data object Stats : Screen
    data object Settings : Screen
    data object Help : Screen
    data object About : Screen
    data object CustomHub : Screen
    data class MachineEditor(val id: String?) : Screen
    data class PrizeCreator(val id: String?) : Screen
}

class Nav(initial: Screen) {
    val stack = mutableStateListOf(initial)
    var forward by mutableStateOf(true)
    val current get() = stack.last()
    fun push(s: Screen) { forward = true; stack.add(s) }
    fun pop() { if (stack.size > 1) { forward = false; stack.removeAt(stack.lastIndex) } }
    fun replace(s: Screen) { forward = true; stack[stack.lastIndex] = s }
    fun home() { forward = false; while (stack.size > 1) stack.removeAt(stack.lastIndex); stack[0] = Screen.Home }
}

class MainActivity : ComponentActivity() {

    /** Aplica el idioma elegido (Android 12 o anterior; en 13+ lo gestiona el sistema con LocaleManager). */
    override fun attachBaseContext(base: Context) {
        val lang = runCatching { ClawManiaApp.settings.lang }.getOrDefault(0)
        if (Build.VERSION.SDK_INT >= 33 || lang == 0) {
            super.attachBaseContext(base)
        } else {
            val loc = java.util.Locale(if (lang == 1) "es" else "en")
            java.util.Locale.setDefault(loc)
            val cfg = Configuration(base.resources.configuration)
            cfg.setLocale(loc)
            super.attachBaseContext(base.createConfigurationContext(cfg))
        }
        Lang.es = resources.configuration.locales[0].language == "es"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        current = this
        enableEdgeToEdge()
        syncLanguageFromSystem()
        applyRefreshRate()
        Reminder.schedule(this)
        handleViewIntent(intent)
        setContent { ClawTheme { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Root() } } }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleViewIntent(intent)
    }

    /** Un .claw abierto desde fuera: se recoge y la pantalla de creaciones ofrece importarlo. */
    private fun handleViewIntent(i: android.content.Intent?) {
        val u = if (i?.action == android.content.Intent.ACTION_VIEW) i.data else null
        if (u != null) kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            // se lee al momento (el permiso del archivo es temporal) y la ventana de importar se abre sola
            val pk = com.dskmusic.clawmania.data.ClawPack.read(this@MainActivity, u)
            if (pk == null) com.dskmusic.clawmania.ui.Toaster.show(getString(R.string.import_invalid)) else com.dskmusic.clawmania.data.PendingImport.pack = pk
        }
    }

    private fun syncLanguageFromSystem() {
        if (Build.VERSION.SDK_INT < 33) return
        val l = getSystemService(LocaleManager::class.java).applicationLocales
        val s = ClawManiaApp.settings
        val v = if (l.isEmpty) 0 else if (l[0].language == "es") 1 else 2
        if (s.lang != v) s.lang = v
    }

    override fun onDestroy() { if (current === this) current = null; super.onDestroy() }

    override fun onStart() { super.onStart(); ClawManiaApp.visible = true; ClawManiaApp.audio.resume(); MusicService.sync(this) }

    override fun onStop() {
        super.onStop()
        ClawManiaApp.visible = false
        if (!ClawManiaApp.settings.bgMusic) ClawManiaApp.audio.pause()   // modo musica de fondo: sigue sonando con la pantalla bloqueada
    }

    /** Pide a la pantalla la mayor frecuencia posible (o la del limite elegido). */
    @Suppress("DEPRECATION")
    fun applyRefreshRate() {
        runCatching {
            val s = ClawManiaApp.settings
            val d = windowManager.defaultDisplay
            val cur = d.mode
            val limit = if (s.batterySaver) 30 else s.fpsLimit
            val modes = d.supportedModes.filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
            val best = if (limit == 0) modes.maxByOrNull { it.refreshRate }
            else modes.filter { it.refreshRate <= limit + 1f }.maxByOrNull { it.refreshRate } ?: modes.minByOrNull { it.refreshRate }
            if (best != null) {
                val lp: WindowManager.LayoutParams = window.attributes
                lp.preferredDisplayModeId = best.modeId
                window.attributes = lp
            }
        }
    }

    companion object {
        /** Actividad viva (la usa la notificacion de musica para cerrar la app). */
        var current: MainActivity? = null
        /** Cambia el idioma de la app (sistema/ES/EN): en Android 13+ usa el idioma por app del sistema. */
        fun applyLanguage(activity: Context, v: Int) {
            ClawManiaApp.settings.lang = v
            if (Build.VERSION.SDK_INT >= 33) {
                val lm = activity.getSystemService(LocaleManager::class.java)
                lm.applicationLocales = if (v == 0) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(if (v == 1) "es" else "en")
            } else (activity as? android.app.Activity)?.recreate()
        }
    }
}

@Composable
private fun Root() {
    val activity = androidx.compose.ui.platform.LocalContext.current as MainActivity
    val gvm: GameViewModel = viewModel()
    // Sin pantalla de carga propia: solo la del sistema (icono) y directo al juego
    val nav = remember { Nav(Screen.Home) }
    // primer arranque: tutorial guiado (la app arranca directa en Inicio, sin pantalla de carga propia)
    androidx.compose.runtime.LaunchedEffect(Unit) { if (!ClawManiaApp.settings.tutorialDone) com.dskmusic.clawmania.ui.Tour.step = 0 }
    androidx.compose.runtime.LaunchedEffect(com.dskmusic.clawmania.data.PendingImport.pack) {
        if (com.dskmusic.clawmania.data.PendingImport.pack != null && nav.current != Screen.CustomHub && nav.current != Screen.Game) { nav.home(); nav.push(Screen.CustomHub) }
    }
    var exitDlg by remember { mutableStateOf(false) }
    var backP by remember { mutableFloatStateOf(0f) }

    val doBack: () -> Unit = {
        if (com.dskmusic.clawmania.ui.BackGuard.handler?.invoke() != true) when (nav.current) {
            Screen.Splash -> {}
            Screen.Home -> exitDlg = true
            Screen.Result -> nav.home()
            else -> nav.pop()
        }
    }
    // En la pantalla de juego manda su propio gesto de atras (menu de pausa).
    PredictiveBackHandler(nav.current != Screen.Game && nav.current != Screen.Splash) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { backP = it.progress }
            backP = 0f
            doBack()
        } catch (e: CancellationException) {
            backP = 0f
            throw e
        }
    }

    if (exitDlg) {
        ConfirmDialog(stringResource(R.string.exit_title), stringResource(R.string.exit_body), stringResource(R.string.exit_btn), { exitDlg = false; activity.finish() }, { exitDlg = false })
    }

    Box(Modifier.fillMaxSize()) {
        ScreenHost(nav, gvm, activity, Modifier.graphicsLayer { val s = 1f - 0.08f * backP; scaleX = s; scaleY = s; alpha = 1f - 0.25f * backP })
        Row(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 6.dp, end = 8.dp)) {
            AudioButton()
            com.dskmusic.clawmania.ui.SkipButton()
        }
        com.dskmusic.clawmania.ui.TourOverlay(nav)
        ToastHost()
        com.dskmusic.clawmania.ui.ImportHost()
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ScreenHost(nav: Nav, gvm: GameViewModel, activity: MainActivity, modifier: Modifier) {
    SharedTransitionLayout(modifier) {
        AnimatedContent(
            targetState = nav.current,
            transitionSpec = {
                val spec = spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                if (nav.forward) (slideInHorizontally(spec) { it / 5 } + fadeIn(tween(220))) togetherWith (fadeOut(tween(160)) + slideOutHorizontally(spec) { -it / 10 })
                else (slideInHorizontally(spec) { -it / 10 } + fadeIn(tween(220))) togetherWith (fadeOut(tween(160)) + slideOutHorizontally(spec) { it / 5 })
            },
            label = "screens",
        ) { screen ->
            CompositionLocalProvider(LocalSharedScope provides this@SharedTransitionLayout, LocalAnimScope provides this@AnimatedContent) {
                when (screen) {
                    Screen.Splash -> SplashScreen {
                        nav.replace(Screen.Home)
                        if (!ClawManiaApp.settings.tutorialDone) com.dskmusic.clawmania.ui.Tour.step = 0   // primer arranque: tutorial guiado
                    }
                    Screen.Home -> HomeScreen(nav, gvm)
                    Screen.Select -> MachineSelectScreen(nav, gvm)
                    Screen.Game -> GameScreen(nav, gvm)
                    Screen.Result -> ResultScreen(nav, gvm)
                    Screen.Collection -> CollectionScreen(nav)
                    is Screen.Detail -> PrizeDetailScreen(nav, screen.id)
                    is Screen.MachinePrizes -> com.dskmusic.clawmania.ui.MachinePrizesScreen(nav, screen)
                    Screen.Showcase -> ShowcaseScreen(nav)
                    Screen.Shop -> ShopScreen(nav)
                    Screen.Missions -> MissionsScreen(nav)
                    Screen.Stats -> StatsScreen(nav)
                    Screen.Settings -> SettingsScreen(nav, gvm)
                    Screen.Help -> HelpScreen(nav)
                    Screen.About -> AboutScreen(nav)
                    Screen.CustomHub -> CustomHubScreen(nav, gvm)
                    is Screen.MachineEditor -> MachineEditorScreen(nav, screen.id)
                    is Screen.PrizeCreator -> PrizeCreatorScreen(nav, screen.id)
                }
            }
        }
    }
}

/** Atajo: empezar una partida y abrir la pantalla de juego. */
fun startGame(nav: Nav, gvm: GameViewModel, m: MachineDef, mode: Mode, claw: Int, tutorial: Boolean = false) {
    ClawManiaApp.settings.lastMachine = m.id
    ClawManiaApp.settings.lastMode = mode.ordinal
    ClawManiaApp.settings.lastClaw = claw
    gvm.start(m, mode, claw, tutorial)
    nav.push(Screen.Game)
}
