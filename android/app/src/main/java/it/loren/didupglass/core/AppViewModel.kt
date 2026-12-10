package it.loren.didupglass.core

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class Sessione(
    val token: ArgoToken,
    val profilo: Profilo,
    val profili: List<Profilo>,
    val dashboard: Dashboard,
    val scuola: String,
    val utente: String,
    val aggiornato: Long,
)

data class AppState(
    val settings: UiSettings = UiSettings(),
    val sessione: Sessione? = null,
    val progresso: ProgressoState = ProgressoState(),
    val loading: Boolean = true,
    val messaggio: String = "",
    val errore: String? = null,
    val pronto: Boolean = false,
    /** Link OAuth da aprire nella WebView con il sito ufficiale. */
    val loginWebLink: LoginLink? = null,
    val loginWebVisibile: Boolean = false,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PrefsStore(app)
    private val auth = ArgoAuth()
    private val api = DidUpApi()
    private val appContext = app.applicationContext

    var state by mutableStateOf(AppState())
        private set

    init {
        viewModelScope.launch {
            prefs.settings.collect { s ->
                val precedente = state.settings
                state = state.copy(settings = s)
                // Riprogramma il worker solo se cambiano davvero opzioni o orario:
                // muovere uno slider non deve accodare decine di job.
                if (s.notifiche != precedente.notifiche || s.notificheOra != precedente.notificheOra) {
                    if (s.notifiche) Notifiche.programma(appContext, s.notificheOra)
                    else Notifiche.annulla(appContext)
                }
            }
        }
        viewModelScope.launch {
            prefs.progresso.collect { p -> state = state.copy(progresso = p) }
        }
        viewModelScope.launch { riprendiSessione() }
    }

    // ------------------------------------------------------------------ //
    // Impostazioni                                                        //
    // ------------------------------------------------------------------ //
    fun aggiornaImpostazioni(transform: (UiSettings) -> UiSettings) {
        val nuove = transform(state.settings)
        state = state.copy(settings = nuove)
        viewModelScope.launch { prefs.save(nuove) }
    }

    // ------------------------------------------------------------------ //
    // Carte dei voti, XP e focus                                          //
    // ------------------------------------------------------------------ //

    /** Segna una carta come aperta. L'interfaccia si aggiorna subito. */
    fun apriCarta(chiave: String) {
        if (chiave.isBlank() || chiave in state.progresso.carteAperte) return
        val nuovo = state.progresso.copy(carteAperte = state.progresso.carteAperte + chiave)
        state = state.copy(progresso = nuovo)
        viewModelScope.launch(Dispatchers.IO) { prefs.salvaProgresso(nuovo) }
    }

    fun registraFocus(minuti: Int) {
        if (minuti <= 0) return
        val oggi = LocalDate.now().toString()
        val p = state.progresso
        val nuovo = p.copy(
            xpFocus = p.xpFocus + minuti * Progresso.XP_PER_MINUTO_FOCUS,
            minutiFocus = p.minutiFocus + minuti,
            ultimoFocus = oggi,
            streakFocus = Progresso.nuovaStreak(p.streakFocus, p.ultimoFocus),
        )
        state = state.copy(progresso = nuovo)
        viewModelScope.launch(Dispatchers.IO) { prefs.salvaProgresso(nuovo) }
    }

    // ------------------------------------------------------------------ //
    // Login                                                               //
    // ------------------------------------------------------------------ //
    fun login(scuola: String, utente: String, password: String, ricorda: Boolean) {
        if (scuola.isBlank() || utente.isBlank() || password.isBlank()) {
            state = state.copy(errore = "Compila codice scuola, utente e password.")
            return
        }
        state = state.copy(loading = true, errore = null, messaggio = "Accesso al portale Argo…")
        viewModelScope.launch {
            val esito = runCatching {
                withContext(Dispatchers.IO) { eseguiLogin(scuola.trim(), utente.trim(), password) }
            }
            esito.onSuccess { sessione ->
                if (ricorda) prefs.saveCredentials(scuola.trim(), utente.trim(), password)
                else prefs.clearAll()
                salvaSessione(sessione)
                state = state.copy(sessione = sessione, loading = false, errore = null, pronto = true, messaggio = "")
            }.onFailure { e ->
                state = state.copy(loading = false, errore = messaggioErrore(e), messaggio = "", pronto = true)
            }
        }
    }

    /**
     * Apre il login ufficiale di Argo dentro l'app (WebView): funzionano codice
     * scuola + password e, quando il provider lo consente, anche SPID/CIE.
     */
    fun apriLoginWeb() {
        state = state.copy(
            loginWebLink = auth.creaLinkLogin(),
            loginWebVisibile = true,
            errore = null,
        )
    }

    fun chiudiLoginWeb() {
        state = state.copy(loginWebVisibile = false, loginWebLink = null)
    }

    /** Chiamato dalla WebView quando il sito torna sul redirect dell'app con il `code`. */
    fun completaLoginWeb(code: String) {
        val link = state.loginWebLink
        if (link == null) {
            state = state.copy(
                loginWebVisibile = false,
                errore = "Sessione di accesso scaduta, riprova.",
            )
            return
        }
        state = state.copy(
            loginWebVisibile = false,
            loginWebLink = null,
            loading = true,
            errore = null,
            messaggio = "Accesso riuscito, scarico i dati…",
        )
        viewModelScope.launch {
            val esito = runCatching {
                withContext(Dispatchers.IO) {
                    val token = auth.scambiaCode(code, link.verifier)
                    eseguiSessione(token, "", "")
                }
            }
            esito.onSuccess { sessione ->
                salvaSessione(sessione)
                state = state.copy(sessione = sessione, loading = false, errore = null, pronto = true, messaggio = "")
            }.onFailure { e ->
                state = state.copy(loading = false, errore = messaggioErrore(e), messaggio = "", pronto = true)
            }
        }
    }

    private fun eseguiLogin(scuola: String, utente: String, password: String): Sessione {
        val token = auth.login(scuola, utente, password)
        return eseguiSessione(token, scuola, utente)
    }

    private fun eseguiSessione(token: ArgoToken, scuola: String, utente: String): Sessione {
        val appLogin = api.appLogin(token.accessToken)
        val profili = appLogin.profili.map { p ->
            val nome = api.nomeProfilo(token.accessToken, p)
            p.copy(nome = nome?.first.orEmpty(), cognome = nome?.second.orEmpty())
        }.ifEmpty { appLogin.profili }
        val profilo = profili.firstOrNull { it.indice == appLogin.scelto.indice } ?: profili.first()
        val dashboard = api.dashboard(token.accessToken, profilo)
        return Sessione(token, profilo, profili, dashboard, scuola, utente, System.currentTimeMillis())
    }

    private fun salvaSessione(sessione: Sessione) {
        // Cifratura e serializzazione possono essere lente: mai sul thread UI.
        viewModelScope.launch(Dispatchers.IO) {
            prefs.saveSessione(
                sessione.token.accessToken,
                sessione.token.refreshToken,
                sessione.token.expiresAt,
                sessione.profilo.indice,
                sessione.scuola,
                sessione.utente,
            )
            runCatching { EventiCache.salva(appContext, sessione.dashboard.timeline()) }
        }
    }

    private fun riprendiSessione() {
        viewModelScope.launch {
            val credenziali = prefs.loadCredentials()
            val salvata = prefs.loadSessione()
            if (credenziali == null && salvata == null) {
                state = state.copy(loading = false, pronto = true)
                return@launch
            }
            state = state.copy(loading = true, messaggio = "Ripristino sessione…", pronto = true)
            val esito = runCatching {
                withContext(Dispatchers.IO) {
                    var token = salvata?.let {
                        ArgoToken(it.accessToken, it.refreshToken, it.expiresAt)
                    }
                    val scaduto = token == null ||
                        token.accessToken.isBlank() ||
                        token.expiresAt - System.currentTimeMillis() < 60_000
                    if (scaduto) {
                        val rinnovato = salvata?.refreshToken?.let { rt ->
                            runCatching { auth.refresh(rt) }.getOrNull()
                        }
                        token = rinnovato ?: credenziali?.let {
                            auth.login(it.first, it.second, it.third)
                        } ?: throw ArgoAuthException("Sessione scaduta: accedi di nuovo.")
                    }
                    val valido = token ?: throw ArgoAuthException("Sessione scaduta: accedi di nuovo.")

                    val appLogin = api.appLogin(valido.accessToken)
                    val profili = appLogin.profili.map { p ->
                        val nome = api.nomeProfilo(valido.accessToken, p)
                        p.copy(nome = nome?.first.orEmpty(), cognome = nome?.second.orEmpty())
                    }.ifEmpty { appLogin.profili }
                    val indice = salvata?.profiloIndice ?: 0
                    val profilo = profili.firstOrNull { it.indice == indice } ?: profili.first()
                    val dashboard = api.dashboard(valido.accessToken, profilo)
                    Sessione(
                        token = valido,
                        profilo = profilo,
                        profili = profili,
                        dashboard = dashboard,
                        scuola = salvata?.scuola.orEmpty().ifBlank { credenziali?.first.orEmpty() },
                        utente = salvata?.utente.orEmpty().ifBlank { credenziali?.second.orEmpty() },
                        aggiornato = System.currentTimeMillis(),
                    )
                }
            }
            esito.onSuccess { sessione ->
                salvaSessione(sessione)
                state = state.copy(sessione = sessione, loading = false, errore = null, messaggio = "")
            }.onFailure {
                state = state.copy(loading = false, errore = null, messaggio = "")
            }
        }
    }

    // ------------------------------------------------------------------ //
    // Aggiornamento dati                                                  //
    // ------------------------------------------------------------------ //
    fun aggiorna() {
        val corrente = state.sessione ?: return
        if (corrente.token.accessToken.isBlank()) return
        state = state.copy(loading = true, messaggio = "Aggiorno i dati…", errore = null)
        viewModelScope.launch {
            val esito = runCatching {
                withContext(Dispatchers.IO) {
                    val dashboard = api.dashboard(corrente.token.accessToken, corrente.profilo)
                    corrente.copy(dashboard = dashboard, aggiornato = System.currentTimeMillis())
                }
            }
            esito.onSuccess { s ->
                salvaSessione(s)
                state = state.copy(sessione = s, loading = false, messaggio = "")
            }.onFailure { e ->
                // token scaduto: provo il refresh, poi un login completo se ho le credenziali
                val recuperata = runCatching {
                    withContext(Dispatchers.IO) {
                        val rinnovato = corrente.token.refreshToken?.let { rt ->
                            runCatching { auth.refresh(rt) }.getOrNull()
                        }
                        val token = rinnovato ?: prefs.loadCredentials()?.let {
                            auth.login(it.first, it.second, it.third)
                        } ?: throw e
                        val dashboard = api.dashboard(token.accessToken, corrente.profilo)
                        corrente.copy(
                            token = token,
                            dashboard = dashboard,
                            aggiornato = System.currentTimeMillis(),
                        )
                    }
                }
                recuperata.onSuccess { s ->
                    salvaSessione(s)
                    state = state.copy(sessione = s, loading = false, messaggio = "", errore = null)
                }.onFailure {
                    state = state.copy(loading = false, messaggio = "", errore = messaggioErrore(e))
                }
            }
        }
    }

    fun selezionaProfilo(indice: Int) {
        val corrente = state.sessione ?: return
        val profilo = corrente.profili.firstOrNull { it.indice == indice } ?: return
        if (corrente.token.accessToken.isBlank()) {
            state = state.copy(sessione = corrente.copy(profilo = profilo))
            return
        }
        state = state.copy(loading = true, messaggio = "Cambio profilo…")
        viewModelScope.launch {
            val esito = runCatching {
                withContext(Dispatchers.IO) {
                    val dashboard = api.dashboard(corrente.token.accessToken, profilo)
                    corrente.copy(profilo = profilo, dashboard = dashboard, aggiornato = System.currentTimeMillis())
                }
            }
            esito.onSuccess { s ->
                salvaSessione(s)
                state = state.copy(sessione = s, loading = false, messaggio = "")
            }.onFailure { e ->
                state = state.copy(loading = false, messaggio = "", errore = messaggioErrore(e))
            }
        }
    }

    fun logout() {
        prefs.clearAll()
        state = state.copy(sessione = null, errore = null, loading = false, pronto = true)
    }

    /** Apre l'app con dati di esempio, senza credenziali né rete. */
    fun avviaDemo() {
        val profili = DemoData.profili()
        val dashboard = DemoData.dashboard()
        state = state.copy(
            sessione = Sessione(
                token = ArgoToken("", null, Long.MAX_VALUE / 2),
                profilo = profili.first(),
                profili = profili,
                dashboard = dashboard,
                scuola = "SC12345",
                utente = "demo",
                aggiornato = System.currentTimeMillis(),
            ),
            loading = false,
            errore = null,
            messaggio = "",
            pronto = true,
        )
        runCatching { EventiCache.salva(appContext, dashboard.timeline()) }
    }

    fun pulisciErrore() {
        state = state.copy(errore = null)
    }

    // ------------------------------------------------------------------ //
    private fun messaggioErrore(e: Throwable): String = when (e) {
        is ArgoAuthException -> when {
            e.message?.contains("credenziali", true) == true -> "Credenziali errate o scuola non valida."
            else -> e.message ?: "Errore di autenticazione."
        }
        is DidUpApiException -> "Il server DiDUP ha risposto: ${e.message}"
        else -> e.message ?: "Errore di rete. Controlla la connessione."
    }
}
