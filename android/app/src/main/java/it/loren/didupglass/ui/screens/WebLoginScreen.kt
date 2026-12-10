package it.loren.didupglass.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import it.loren.didupglass.core.ArgoAuth
import it.loren.didupglass.core.LoginLink
import it.loren.didupglass.ui.GlassIconButton
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark

/**
 * Login dentro il sito ufficiale Argo.
 *
 * La WebView carica il link OAuth reale: l'utente vede la stessa pagina di
 * portaleargo.it (codice scuola + password, oppure SPID/CIE se il provider lo
 * permette in WebView). Quando il sito reindirizza su
 * `it.argosoft.didup.famiglia.new://login-callback`, intercettiamo il `code`
 * e lo passiamo al ViewModel, senza mai toccare le credenziali.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebLoginScreen(
    link: LoginLink,
    onCode: (String) -> Unit,
    onError: (String) -> Unit,
    onClose: () -> Unit,
) {
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current

    var progress by remember { mutableIntStateOf(0) }
    var errore by remember { mutableStateOf<String?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var redirectGestito by remember { mutableStateOf(false) }
    var codePronto by remember { mutableStateOf<String?>(null) }

    val currentOnCode by rememberUpdatedState(onCode)
    val currentOnError by rememberUpdatedState(onError)

    LaunchedEffect(codePronto) {
        codePronto?.let { currentOnCode(it) }
    }

    fun gestisci(url: String): Boolean {
        if (!url.startsWith(ArgoAuth.REDIRECT_URI, ignoreCase = true)) return false
        if (redirectGestito) return true
        redirectGestito = true
        val uri = runCatching { Uri.parse(url) }.getOrNull()
        val code = uri?.getQueryParameter("code").orEmpty()
        val rifiuto = uri?.getQueryParameter("error_description")
            ?: uri?.getQueryParameter("error")
        when {
            code.isNotBlank() -> codePronto = code
            !rifiuto.isNullOrBlank() -> {
                errore = "Accesso rifiutato: $rifiuto"
                currentOnError(errore!!)
            }
            else -> {
                errore = "Il sito non ha restituito il codice di accesso."
                currentOnError(errore!!)
            }
        }
        return true
    }

    val client = remember {
        object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean = gestisci(request.url.toString())

            @Deprecated("Compatibilità API < 24")
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean =
                gestisci(url)

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (url != null) gestisci(url)
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError,
            ) {
                if (request.isForMainFrame) {
                    val desc = runCatching { error.description?.toString() }.getOrNull()
                    if (!request.url.toString().startsWith("http")) return
                    errore = "Pagina non raggiungibile${if (desc.isNullOrBlank()) "" else ": $desc"}"
                }
            }
        }
    }

    BackHandler {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else onClose()
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(if (dark) Color(0xFF05060A).copy(alpha = 0.90f) else Color(0xFFE9EDF6).copy(alpha = 0.94f))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(Icons.Rounded.ArrowBack, "Chiudi", onClick = onClose)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Accedi ad Argo",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "Pagina ufficiale di portaleargo.it",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    )
                }
                GlassIconButton(Icons.Rounded.Refresh, "Ricarica", onClick = {
                    errore = null
                    redirectGestito = false
                    webView?.reload()
                })
            }

            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(3.dp),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.15f),
                )
            } else {
                Spacer(Modifier.height(3.dp))
            }

            errore?.let { messaggio ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFF8A8A).copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        messaggio,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFB0B0),
                    )
                    TextButton(onClick = {
                        errore = null
                        redirectGestito = false
                        webView?.loadUrl(link.url)
                    }) {
                        Text("Riprova", color = accent)
                    }
                }
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            setBackgroundColor(android.graphics.Color.WHITE)
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = true
                                displayZoomControls = false
                                setSupportZoom(true)
                                setSupportMultipleWindows(false)
                                javaScriptCanOpenWindowsAutomatically = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                cacheMode = WebSettings.LOAD_DEFAULT
                                userAgentString = "$userAgentString glassUP/1.2"
                            }
                            CookieManager.getInstance().let { cookies ->
                                cookies.setAcceptCookie(true)
                                cookies.setAcceptThirdPartyCookies(this, true)
                            }
                            webViewClient = client
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    super.onReceivedTitle(view, title)
                                }
                            }
                            webView = this
                            loadUrl(link.url)
                        }
                    },
                )
            }

            Text(
                "Se SPID o CIE non si aprono qui, il provider non permette il login dentro le app: " +
                    "in quel caso serve un browser (Chrome) sul telefono. Le credenziali non vengono mai salvate.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                lineHeight = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
    }
}
