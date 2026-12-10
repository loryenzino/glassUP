package it.loren.didupglass.core

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Profilo(
    val indice: Int,
    val token: String,
    val codMin: String?,
    val nome: String = "",
    val cognome: String = "",
    val disabilitato: Boolean = false,
    val opzioni: String = "{}",
) {
    val nomeCompleto: String get() = "$nome $cognome".trim()
}

data class AppLogin(
    val profili: List<Profilo>,
    val scelto: Profilo,
)

class DidUpApiException(message: String, val statusCode: Int? = null) : Exception(message)

/**
 * Chiamate all'API di didUP Famiglia (stessi endpoint usati dal wrapper Python
 * MIT `didupwrapper`). Dopo il token OAuth serve un secondo login applicativo,
 * che restituisce `x-auth-token`, `codMin` e le opzioni del profilo.
 */
class DidUpApi {

    companion object {
        private val JSON = "application/json; charset=utf-8".toMediaType()
        private const val LOGIN_PATH = "login"
        private const val PROFILO_PATH = "profilo"
        private const val DASHBOARD_PATH = "dashboard/dashboard"
        private const val DATA_INIZIO = "2000-01-01 00:00:00.000"
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun baseHeaders(accessToken: String): MutableMap<String, String> = mutableMapOf(
        "accept" to "application/json",
        "argo-client-version" to ArgoAuth.CLIENT_VERSION,
        "content-type" to "application/json; charset=utf-8",
        "os-type" to "WEB",
        "authorization" to "Bearer $accessToken",
    )

    private fun post(
        path: String,
        headers: Map<String, String>,
        body: JSONObject,
    ): JSONObject {
        val request = Request.Builder()
            .url(ArgoAuth.API_BASE + path)
            .post(body.toString().toRequestBody(JSON))
            .apply { headers.forEach { (k, v) -> addHeader(k, v) } }
            .build()
        val response = http.newCall(request).execute()
        val text = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            throw DidUpApiException("HTTP ${response.code} su $path: ${text.take(180)}", response.code)
        }
        val json = runCatching { JSONObject(text) }.getOrNull()
            ?: throw DidUpApiException("Risposta non JSON da $path")
        if (!json.optBoolean("success", true)) {
            throw DidUpApiException(json.optString("msg").ifBlank { "Richiesta rifiutata" })
        }
        return json
    }

    private fun get(path: String, headers: Map<String, String>): JSONObject {
        val request = Request.Builder()
            .url(ArgoAuth.API_BASE + path)
            .get()
            .apply { headers.forEach { (k, v) -> addHeader(k, v) } }
            .build()
        val response = http.newCall(request).execute()
        val text = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            throw DidUpApiException("HTTP ${response.code} su $path: ${text.take(180)}", response.code)
        }
        return runCatching { JSONObject(text) }.getOrNull()
            ?: throw DidUpApiException("Risposta non JSON da $path")
    }

    // ------------------------------------------------------------------ //
    // Login applicativo: profili (uno per figlio)                        //
    // ------------------------------------------------------------------ //
    fun appLogin(accessToken: String): AppLogin {
        val body = JSONObject()
            .put("lista-opzioni-notifiche", "{}")
            .put("lista-x-auth-token", "[]")
            .put("clientID", ArgoAuth.randomString(163))

        val json = post(LOGIN_PATH, baseHeaders(accessToken), body)
        val lista = json.optJSONArray("data") ?: JSONArray()
        if (lista.length() == 0) throw DidUpApiException("Login applicativo: nessun profilo restituito")

        val profili = ArrayList<Profilo>(lista.length())
        for (i in 0 until lista.length()) {
            val o = lista.optJSONObject(i) ?: continue
            profili.add(
                Profilo(
                    indice = i,
                    token = o.optString("token"),
                    codMin = o.optString("codMin").ifBlank { null },
                    disabilitato = o.optBoolean("profiloDisabilitato", false),
                    opzioni = serializeOpzioni(o.optJSONArray("opzioni")),
                )
            )
        }
        if (profili.isEmpty()) throw DidUpApiException("Login applicativo: profili illeggibili")
        return AppLogin(profili, profili.first())
    }

    private fun serializeOpzioni(array: JSONArray?): String {
        val map = JSONObject()
        if (array != null) {
            for (i in 0 until array.length()) {
                val o = array.optJSONObject(i) ?: continue
                val chiave = o.optString("chiave")
                if (chiave.isNotEmpty()) map.put(chiave, o.opt("valore"))
            }
        }
        return map.toString()
    }

    /** Nome e cognome dell'alunno del profilo (GET profilo). */
    fun nomeProfilo(accessToken: String, profilo: Profilo): Pair<String, String>? {
        val headers = baseHeaders(accessToken).apply {
            if (profilo.token.isNotBlank()) put("x-auth-token", profilo.token)
            profilo.codMin?.let { put("x-cod-min", it) }
        }
        return runCatching {
            val json = get(PROFILO_PATH, headers)
            val alunno = json.optJSONObject("data")?.optJSONObject("alunno") ?: return@runCatching null
            val nome = alunno.optString("nome")
            val cognome = alunno.optString("cognome")
            val nominativo = alunno.optString("nominativo")
            if (nome.isBlank() && cognome.isBlank()) {
                nominativo.trim().split(" ").let { parti ->
                    if (parti.size >= 2) parti[0] to parti.drop(1).joinToString(" ") else nominativo to ""
                }
            } else {
                nome to cognome
            }
        }.getOrNull()
    }

    // ------------------------------------------------------------------ //
    // Dashboard                                                          //
    // ------------------------------------------------------------------ //
    fun dashboard(accessToken: String, profilo: Profilo): Dashboard {
        val headers = baseHeaders(accessToken).apply {
            if (profilo.token.isNotBlank()) put("x-auth-token", profilo.token)
            profilo.codMin?.let { put("x-cod-min", it) }
        }
        val body = JSONObject()
            .put("dataultimoaggiornamento", DATA_INIZIO)
            .put("opzioni", profilo.opzioni.ifBlank { "{}" })

        val json = post(DASHBOARD_PATH, headers, body)
        val data = json.optJSONObject("data")
            ?: throw DidUpApiException("Dashboard: blocco data mancante")
        val dati = data.optJSONArray("dati")
            ?: throw DidUpApiException("Dashboard: blocco dati mancante")
        val primo = if (dati.length() > 0) dati.optJSONObject(0) else null
        if (primo == null) throw DidUpApiException("Dashboard vuota")
        return parseDashboard(primo)
    }
}
