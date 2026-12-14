package it.loren.didupglass.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import it.loren.didupglass.core.AppState
import it.loren.didupglass.core.AppViewModel
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Carte
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.ui.screens.AttendanceScreen
import it.loren.didupglass.ui.screens.BoardScreen
import it.loren.didupglass.ui.screens.CalendarScreen
import it.loren.didupglass.ui.screens.CardRevealScreen
import it.loren.didupglass.ui.screens.FocusScreen
import it.loren.didupglass.ui.screens.GradesScreen
import it.loren.didupglass.ui.screens.HomeScreen
import it.loren.didupglass.ui.screens.HomeworkScreen
import it.loren.didupglass.ui.screens.LoginScreen
import it.loren.didupglass.ui.screens.PacksScreen
import it.loren.didupglass.ui.screens.SearchScreen
import it.loren.didupglass.ui.screens.SettingsScreen
import it.loren.didupglass.ui.screens.TimelineScreen
import it.loren.didupglass.ui.screens.ToolsScreen
import it.loren.didupglass.ui.screens.WebLoginScreen
import it.loren.didupglass.ui.liquidglass.backdrops.layerBackdrop
import it.loren.didupglass.ui.liquidglass.backdrops.rememberLayerBackdrop
import androidx.compose.foundation.shape.CircleShape

@Composable
fun AppRoot(vm: AppViewModel, systemDark: Boolean) {
    val state = vm.state
    DidUpTheme(state.settings, systemDark) {
        val dark = isDarkMode(state.settings.themeMode, systemDark)
        SystemBars(dark)
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, state.settings.fontScale)
        ) {
            GlassBackdrop(state.settings, dark) {
                Box(Modifier.fillMaxSize()) {
                    val sessione = state.sessione
                    if (sessione == null) {
                        LoginScreen(
                            state = state,
                            onLogin = { scuola, utente, password, ricorda ->
                                vm.login(scuola, utente, password, ricorda)
                            },
                            onWebLogin = vm::apriLoginWeb,
                            onDemo = vm::avviaDemo,
                            onDismissError = vm::pulisciErrore,
                        )
                    } else {
                        MainContent(sessione, state, vm)
                    }

                    val link = state.loginWebLink
                    if (state.loginWebVisibile && link != null) {
                        WebLoginScreen(
                            link = link,
                            onCode = vm::completaLoginWeb,
                            onError = { vm.pulisciErrore() },
                            onClose = vm::chiudiLoginWeb,
                        )
                    }

                    if (state.loginWebVisibile) {
                        state.errore?.let { errore ->
                            Box(
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(top = 8.dp)
                            ) {
                                ErrorBanner(errore, onDismiss = vm::pulisciErrore)
                            }
                        }
                    }

                    if (state.loading && sessione == null) {
                        LoadingOverlay(state.messaggio.ifBlank { "Connessione ad Argo…" })
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemBars(dark: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
}

/** Una carta o una coda di buste da aprire a schermo intero. */
private data class Reveal(val carte: List<CartaVoto>, val index: Int)

@Composable
private fun MainContent(sessione: Sessione, state: AppState, vm: AppViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var overlay by rememberSaveable { mutableStateOf("") }
    var reveal by remember { mutableStateOf<Reveal?>(null) }
    val dark = LocalGlassDark.current
    // Contenuto registrato come "backdrop": la barra in vetro lo rifrange.
    val barBackdrop = rememberLayerBackdrop()

    val carte = remember(sessione.dashboard.voti) { Carte.daVoti(sessione.dashboard.voti) }
    val chiuse = remember(carte, state.progresso.carteAperte) {
        carte.filter { it.chiave !in state.progresso.carteAperte }
    }

    fun apriCarta(carta: CartaVoto) {
        if (carta.chiave in state.progresso.carteAperte) {
            reveal = Reveal(listOf(carta), 0)
        } else {
            val coda = if (chiuse.any { it.chiave == carta.chiave }) chiuse else listOf(carta)
            val i = coda.indexOfFirst { it.chiave == carta.chiave }.coerceAtLeast(0)
            reveal = Reveal(coda, i)
        }
    }

    BackHandler(enabled = overlay.isNotEmpty()) { overlay = "" }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().layerBackdrop(barBackdrop)) {
            AnimatedContent(
                targetState = tab,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (
                        fadeIn(tween(190)) + slideInHorizontally(tween(240)) { it / 14 }
                        ) togetherWith (
                        fadeOut(tween(120)) + slideOutHorizontally(tween(190)) { -it / 14 }
                        )
                },
                label = "tab",
            ) { t ->
                when (t) {
                    0 -> HomeScreen(
                        sessione = sessione,
                        settings = state.settings,
                        progresso = state.progresso,
                        onRefresh = vm::aggiorna,
                        onSettings = { overlay = "settings" },
                        onOpenTab = { tab = it },
                        onOpenTools = { overlay = "tools" },
                        onOpenAttendance = { overlay = "presenze" },
                        onOpenHomework = { overlay = "compiti" },
                        onOpenCalendar = { overlay = "eventi" },
                        onOpenBoard = { overlay = "bacheca" },
                        onOpenPacks = { lista, i -> reveal = Reveal(lista, i) },
                        onOpenCard = { apriCarta(it) },
                    )
                    1 -> GradesScreen(
                        sessione = sessione,
                        settings = state.settings,
                        onOpenTools = { overlay = "tools" },
                        onSettingsChange = vm::aggiornaImpostazioni,
                        onOpenCarta = { apriCarta(it) },
                    )
                    2 -> PacksScreen(
                        sessione = sessione,
                        settings = state.settings,
                        progresso = state.progresso,
                        onOpenCard = { apriCarta(it) },
                        onOpenPacks = { lista, i -> reveal = Reveal(lista, i) },
                        onOpenFocus = { overlay = "focus" },
                        onOpenSettings = { overlay = "settings" },
                    )
                    3 -> TimelineScreen(sessione, state.settings)
                    else -> SearchScreen(
                        sessione = sessione,
                        settings = state.settings,
                        onOpenCarta = { apriCarta(it) },
                    )
                }
            }
        }

        AppleTabBar(
            selected = tab,
            onSelect = { tab = it },
            backdrop = barBackdrop,
            badgeBuste = chiuse.size,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // Schermate sovrapposte a tutto schermo
        AnimatedVisibility(
            visible = overlay.isNotEmpty(),
            enter = fadeIn(tween(170)) + slideInVertically(tween(260)) { it / 12 },
            exit = fadeOut(tween(140)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(if (dark) Color(0xFF050507) else Color(0xFFF2F2F7))
            ) {
                when (overlay) {
                    "settings" -> SettingsScreen(
                        sessione = sessione,
                        settings = state.settings,
                        onSettingsChange = vm::aggiornaImpostazioni,
                        onSelectProfile = { vm.selezionaProfilo(it) },
                        onLogout = {
                            overlay = ""
                            vm.logout()
                        },
                        onClose = { overlay = "" },
                    )
                    "tools" -> ToolsScreen(
                        sessione = sessione,
                        settings = state.settings,
                        onClose = { overlay = "" },
                    )
                    "compiti" -> HomeworkScreen(
                        sessione = sessione,
                        onClose = { overlay = "" },
                    )
                    "focus" -> FocusScreen(
                        progresso = state.progresso,
                        onComplete = vm::registraFocus,
                        onClose = { overlay = "" },
                    )
                    "presenze" -> OverlayWithClose(onClose = { overlay = "" }) {
                        AttendanceScreen(sessione)
                    }
                    "eventi" -> OverlayWithClose(onClose = { overlay = "" }) {
                        CalendarScreen(
                            sessione = sessione,
                            settings = state.settings,
                            onOpenAttendance = { overlay = "presenze" },
                        )
                    }
                    "bacheca" -> OverlayWithClose(onClose = { overlay = "" }) {
                        BoardScreen(sessione)
                    }
                }
            }
        }

        // Apertura busta
        reveal?.let { r ->
            val carta = r.carte.getOrNull(r.index)
            if (carta != null) {
                key(carta.chiave) {
                    CardRevealScreen(
                        carta = carta,
                        giaAperta = carta.chiave in state.progresso.carteAperte,
                        onReveal = vm::apriCarta,
                        onClose = { reveal = null },
                        onNext = if (r.index + 1 < r.carte.size) {
                            { reveal = r.copy(index = r.index + 1) }
                        } else null,
                        indice = r.index + 1,
                        totale = r.carte.size,
                    )
                }
            }
        }

        state.errore?.let { errore ->
            Box(Modifier.align(Alignment.TopCenter).statusBarsPadding()) {
                ErrorBanner(errore, onDismiss = vm::pulisciErrore)
            }
        }
    }
}

/** Contenitore per le schermate senza pulsante di chiusura proprio. */
@Composable
private fun OverlayWithClose(onClose: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        content()
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 12.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .pressable(scaleDown = 0.9f, onClick = onClose)
                .padding(7.dp),
        ) {
            Icon(
                Icons.Rounded.Close,
                "Chiudi",
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
