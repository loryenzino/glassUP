package it.loren.didupglass.core

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jsoup.Jsoup
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Flusso OAuth2/PKCE di Argo.
 *
 * Due modi per arrivare al `code`:
 *  - [login] compila il form SSO da codice (accesso "silenzioso" con credenziali);
 *  - [creaLinkLogin] + [scambiaCode] lasciano fare il login al sito ufficiale dentro
 *    una WebView, così funzionano anche SPID/CIE e qualunque metodo aggiungano.
 */
class ArgoAuthException(message: String, val statusCode: Int? = null) : Exception(message)

data class ArgoToken(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Long,
)

data class LoginLink(
    val url: String,
    val verifier: String,
    val state: String,
    val nonce: String,
)

private class MemoryCookieJar : CookieJar {
    private val store = mutableListOf<Cookie>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(store) {
            cookies.forEach { c ->
                store.removeAll { it.name == c.name && it.domain == c.domain && it.path == c.path }
                store.add(c)
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> =
        synchronized(store) { store.filter { it.matches(url) } }
}

class ArgoAuth {

    companion object {
        const val API_BASE = "https://didattica.portaleargo.it/famiglia/api/"
        const val OAUTH_AUTH = "https://auth.portaleargo.it/oauth2/auth"
        const val OAUTH_TOKEN = "https://auth.portaleargo.it/oauth2/token"
        const val SSO_LOGIN = "https://www.portaleargo.it/auth/sso/login"
        const val CLIENT_ID = "72fd6dea-d0ab-4bb9-8eaa-3ac24c84886c"
        const val REDIRECT_URI = "it.argosoft.didup.famiglia.new://login-callback"
        const val CLIENT_VERSION = "4.1.0"
        val SCOPES = listOf("openid", "offline", "profile", "user.roles", "argo")

        private const val ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

        fun randomString(length: Int): String =
            (0 until length).map { ALPHABET[Random.nextInt(ALPHABET.length)] }.joinToString("")

        fun pkceChallenge(verifier: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray())
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
        }

        fun formEncode(value: String): String = URLEncoder.encode(value, "UTF-8")
    }

    private val http = OkHttpClient.Builder()
        .cookieJar(MemoryCookieJar())
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // ------------------------------------------------------------------ //
    // 1. Costruzione del link OAuth (PKCE)                                //
    // ------------------------------------------------------------------ //
    fun creaLinkLogin(): LoginLink {
        val verifier = randomString(43)
        val state = randomString(22)
        val nonce = randomString(22)
        val challenge = pkceChallenge(verifier)

        val url = buildString {
            append(OAUTH_AUTH)
            append("?redirect_uri=").append(formEncode(REDIRECT_URI))
            append("&client_id=").append(CLIENT_ID)
            append("&response_type=code")
            append("&prompt=login")
            append("&state=").append(state)
            append("&nonce=").append(nonce)
            append("&scope=").append(formEncode(SCOPES.joinToString(" ")))
            append("&code_challenge=").append(challenge)
            append("&code_challenge_method=S256")
        }
        return LoginLink(url, verifier, state, nonce)
    }

    // ------------------------------------------------------------------ //
    // 2. Scambio del `code` con l'access token                            //
    // ------------------------------------------------------------------ //
    fun scambiaCode(code: String, verifier: String): ArgoToken {
        val tokenForm = FormBody.Builder()
            .add("code", code)
            .add("grant_type", "authorization_code")
            .add("redirect_uri", REDIRECT_URI)
            .add("code_verifier", verifier)
            .add("client_id", CLIENT_ID)
            .build()
        val tr = execute(Request.Builder().url(OAUTH_TOKEN).post(tokenForm).build())
        if (!tr.isSuccessful) {
            throw ArgoAuthException(
                "Scambio token fallito (HTTP ${tr.code}): ${tr.body?.string()?.take(200)}",
                tr.code,
            )
        }
        val json = runCatching { org.json.JSONObject(tr.body?.string().orEmpty()) }.getOrNull()
            ?: throw ArgoAuthException("Risposta token non leggibile")
        val access = json.optString("access_token").ifBlank {
            throw ArgoAuthException(
                json.optString("error_description").ifBlank { "Token non presente nella risposta OAuth" }
            )
        }
        val expiresIn = json.optLong("expires_in", 3600)
        return ArgoToken(
            accessToken = access,
            refreshToken = json.optString("refresh_token").ifBlank { null },
            expiresAt = System.currentTimeMillis() + expiresIn * 1000,
        )
    }

    // ------------------------------------------------------------------ //
    // 3. Login automatico con credenziali (form SSO)                      //
    // ------------------------------------------------------------------ //
    fun login(codiceScuola: String, username: String, password: String): ArgoToken {
        val link = creaLinkLogin()
        val code = ottieniCodeConCredenziali(link, codiceScuola, username, password)
        return scambiaCode(code, link.verifier)
    }

    private fun ottieniCodeConCredenziali(
        link: LoginLink,
        codiceScuola: String,
        username: String,
        password: String,
    ): String {
        // 1) apertura OAuth -> redirect con login_challenge
        val r0 = execute(Request.Builder().url(link.url).get().build())
        val loc0 = r0.header("Location")
            ?: throw ArgoAuthException("Avvio OAuth: redirect mancante", r0.code)
        val loginChallenge = queryParam(loc0, "login_challenge")
            ?: throw ArgoAuthException("Avvio OAuth: login_challenge non trovato")

        // 2) credenziali sul form SSO
        val form = FormBody.Builder()
            .add("challenge", loginChallenge)
            .add("client_id", CLIENT_ID)
            .add("prefill", "false")
            .add("famiglia_customer_code", codiceScuola)
            .add("username", username)
            .add("password", password)
            .add("login", "true")
            .build()
        val r1 = execute(Request.Builder().url(SSO_LOGIN).post(form).build())
        var url = r1.header("Location")
            ?: throw ArgoAuthException(
                if (r1.code in 200..299) "Credenziali errate o flusso cambiato"
                else "Login SSO fallito (HTTP ${r1.code})",
                r1.code,
            )

        // 3) inseguiamo redirect e pagine intermedie
        var method = "GET"
        var body: RequestBody? = null
        var reached = url.startsWith(REDIRECT_URI)

        var step = 0
        while (step < 15 && !reached) {
            val builder = Request.Builder().url(url)
            if (method == "POST") builder.post(body ?: FormBody.Builder().build()) else builder.get()
            val resp = execute(builder.build())
            val next = resp.header("Location")

            if (resp.code in 300..399 && !next.isNullOrBlank()) {
                url = absolute(url, next)
                method = "GET"
                body = null
                reached = url.startsWith(REDIRECT_URI)
                step++
                continue
            }
            if (resp.code in 200..299) {
                val html = resp.body?.string().orEmpty()
                val nextStep = parseHtmlStep(html, url)
                    ?: throw ArgoAuthException(
                        "Catena OAuth interrotta al passo $step (HTTP ${resp.code}): pagina non riconosciuta"
                    )
                url = nextStep.first
                method = nextStep.second
                body = nextStep.third
                reached = url.startsWith(REDIRECT_URI)
                step++
                continue
            }
            throw ArgoAuthException("Catena OAuth interrotta (HTTP ${resp.code})", resp.code)
        }
        if (!reached) throw ArgoAuthException("Catena OAuth interrotta: troppi passaggi")

        return queryParam(url, "code")
            ?: throw ArgoAuthException(
                queryParam(url, "error")?.let { "Accesso rifiutato: $it" } ?: "Code non presente"
            )
    }

    // ------------------------------------------------------------------ //
    // Refresh token                                                       //
    // ------------------------------------------------------------------ //
    fun refresh(refreshToken: String): ArgoToken {
        val form = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("refresh_token", refreshToken)
            .add("client_id", CLIENT_ID)
            .build()
        val resp = execute(Request.Builder().url(OAUTH_TOKEN).post(form).build())
        if (!resp.isSuccessful) throw ArgoAuthException("Refresh token fallito (HTTP ${resp.code})", resp.code)
        val json = org.json.JSONObject(resp.body?.string().orEmpty())
        val access = json.optString("access_token").ifBlank { throw ArgoAuthException("Refresh senza token") }
        val expiresIn = json.optLong("expires_in", 3600)
        return ArgoToken(
            accessToken = access,
            refreshToken = json.optString("refresh_token").ifBlank { refreshToken },
            expiresAt = System.currentTimeMillis() + expiresIn * 1000,
        )
    }

    // ------------------------------------------------------------------ //
    // Pagine HTML intermedie (login / consenso OAuth)                     //
    // ------------------------------------------------------------------ //
    private fun parseHtmlStep(html: String, currentUrl: String): Triple<String, String, RequestBody?>? {
        val appRedirect = Regex(Regex.escape(REDIRECT_URI) + "\\?[^\\s\"'<>`]+", RegexOption.IGNORE_CASE)
        appRedirect.find(html)?.let { return Triple(it.value, "GET", null) }

        val doc = Jsoup.parse(html)

        doc.selectFirst("meta[http-equiv=refresh]")?.attr("content")?.let { content ->
            Regex("url\\s*=\\s*['\"]?([^'\";]+)", RegexOption.IGNORE_CASE)
                .find(content)?.let { return Triple(absolute(currentUrl, it.groupValues[1].trim()), "GET", null) }
        }

        val js = Regex(
            """location(?:\.href)?\s*=\s*["'`]([^"'`]+)["'`]|location\.(?:replace|assign)\(\s*["'`]([^"'`]+)["'`]""",
            RegexOption.IGNORE_CASE,
        )
        js.find(html)?.let { m ->
            val dest = m.groupValues[1].ifEmpty { m.groupValues[2] }
            if (dest.isNotEmpty() && !dest.startsWith("#") && !dest.startsWith("javascript:")) {
                return Triple(absolute(currentUrl, dest), "GET", null)
            }
        }

        val negative = Regex("rifiut|nega|deny|reject|annull|cancel|indietro", RegexOption.IGNORE_CASE)

        doc.select("form").forEach { form ->
            if (form.select("input[type=password]").isNotEmpty()) return@forEach

            val fields = mutableListOf<Pair<String, String>>()
            form.select("input").forEach { input ->
                val type = input.attr("type").ifBlank { "text" }.lowercase()
                val name = input.attr("name")
                when {
                    type == "submit" || type == "image" -> if (name.isNotEmpty())
                        fields.add(name to input.attr("value"))
                    type == "checkbox" || type == "radio" ->
                        if (name.isNotEmpty() && (input.hasAttr("checked") || name.contains("scope", true)))
                            fields.add(name to input.attr("value").ifBlank { "on" })
                    type == "button" || type == "reset" || type == "file" -> Unit
                    name.isNotEmpty() -> fields.add(name to input.attr("value"))
                }
            }

            val button = form.select("button").firstOrNull { btn ->
                val t = btn.attr("type").ifBlank { "submit" }.lowercase()
                t == "submit" && !negative.containsMatchIn(btn.text() + " " + btn.attr("name") + " " + btn.attr("value"))
            }
            if (button != null && button.attr("name").isNotEmpty()) {
                fields.add(button.attr("name") to button.attr("value"))
            }

            val action = form.attr("action")
            if (fields.isEmpty() && action.isBlank()) return@forEach
            val target = absolute(currentUrl, action.ifBlank { currentUrl })
            val method = form.attr("method").ifBlank { "get" }.uppercase()
            return if (method == "POST") Triple(target, "POST", urlEncoded(fields))
            else Triple(appendQuery(target, fields), "GET", null)
        }

        val positive = Regex("continu|prosegui|avanti|accedi all|apri", RegexOption.IGNORE_CASE)
        doc.select("a[href]").firstOrNull { positive.containsMatchIn(it.text()) }?.let { a ->
            return Triple(absolute(currentUrl, a.attr("href")), "GET", null)
        }

        val consent = queryParam(currentUrl, "consent_challenge")
        if (consent != null) {
            val params = mutableListOf("challenge" to consent)
            SCOPES.forEach { params.add("grant_scope" to it) }
            params.add("consent" to "Accetta")
            return Triple(currentUrl.substringBefore("?"), "POST", urlEncoded(params))
        }

        return null
    }

    // ------------------------------------------------------------------ //
    // Utilità                                                            //
    // ------------------------------------------------------------------ //
    private fun execute(request: Request) = http.newCall(request).execute()

    private fun urlEncoded(fields: List<Pair<String, String>>): RequestBody {
        val builder = FormBody.Builder()
        fields.forEach { (k, v) -> builder.add(k, v) }
        return builder.build()
    }

    private fun absolute(base: String, target: String): String =
        runCatching { base.toHttpUrl().resolve(target)?.toString() }.getOrNull() ?: target

    private fun appendQuery(base: String, fields: List<Pair<String, String>>): String {
        if (fields.isEmpty()) return base
        val url = base.toHttpUrl().newBuilder()
        fields.forEach { (k, v) -> url.addQueryParameter(k, v) }
        return url.build().toString()
    }

    /** Estrae un parametro dalla query anche da URL con schema custom (non HTTP). */
    private fun queryParam(url: String, name: String): String? {
        val query = url.substringAfter('?', "")
        if (query.isEmpty()) return null
        return query.split('&').firstNotNullOfOrNull { part ->
            val key = part.substringBefore('=')
            if (key == name) {
                runCatching { URLDecoder.decode(part.substringAfter('=', ""), "UTF-8") }
                    .getOrDefault(part.substringAfter('=', ""))
            } else null
        }
    }
}
