package it.loren.didupglass.core

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/*
 * Modelli della dashboard di DiDUP / Argo Famiglia.
 *
 * Argo restituisce quasi tutto in un'unica risposta (POST dashboard/dashboard):
 * voti, assenze, registro, bacheca, note, promemoria, materie, periodi.
 * Il parsing è volutamente tollerante: campi mancanti, null e chiavi in
 * camelCase o snake_case non devono far saltare nulla.
 */

private fun snake(key: String): String = buildString {
    key.forEach { c ->
        if (c.isUpperCase()) { append('_'); append(c.lowercaseChar()) } else append(c)
    }
}

private fun JSONObject.raw(key: String): Any? {
    val k = when {
        has(key) && !isNull(key) -> key
        has(snake(key)) && !isNull(snake(key)) -> snake(key)
        else -> return null
    }
    return opt(k)
}

fun JSONObject.str(key: String, def: String = ""): String {
    val v = raw(key) ?: return def
    if (v == JSONObject.NULL) return def
    val s = v.toString()
    return if (s == "null") def else s
}

fun JSONObject.dbl(key: String): Double? = when (val v = raw(key)) {
    is Number -> v.toDouble()
    is String -> v.replace(",", ".").trim().toDoubleOrNull()
    else -> null
}

fun JSONObject.int(key: String): Int? = when (val v = raw(key)) {
    is Number -> v.toInt()
    is String -> v.trim().toIntOrNull()
    else -> null
}

fun JSONObject.bool(key: String): Boolean = when (val v = raw(key)) {
    is Boolean -> v
    is Number -> v.toInt() != 0
    is String -> v.trim().uppercase() in setOf("S", "SI", "TRUE", "1", "Y", "YES")
    else -> false
}

fun JSONObject.arr(key: String): JSONArray = when (val v = raw(key)) {
    is JSONArray -> v
    is JSONObject -> v.optJSONArray("dati") ?: v.optJSONArray("data") ?: JSONArray()
    else -> JSONArray()
}

fun JSONObject.obj(key: String): JSONObject? = raw(key) as? JSONObject

private inline fun <T> JSONArray.mapObjects(block: (JSONObject) -> T): List<T> {
    val out = ArrayList<T>(length())
    for (i in 0 until length()) {
        optJSONObject(i)?.let { out.add(block(it)) }
    }
    return out
}

// ---------------------------------------------------------------------------

data class Compito(
    val compito: String = "",
    val dataConsegna: String = "",
)

data class Voto(
    val datEvento: String = "",
    val datGiorno: String = "",
    val valore: Double? = null,
    val codCodice: String = "",
    val codVotoPratico: String = "",
    val docente: String = "",
    val pkMateria: String = "",
    val desMateria: String = "",
    val descrizioneProva: String = "",
    val descrizioneVoto: String = "",
    val numMedia: Double? = null,
    val pkPeriodo: String = "",
    val faMenoMedia: Boolean = false,
    val codTipo: String = "",
) {
    val isScritto: Boolean get() = codVotoPratico.equals("S", true)
    val isOrale: Boolean get() = codVotoPratico.equals("N", true)

    /** Voto numerico ricavato da `valore` o dal codice tipo "8--", "7.5". */
    val numero: Double?
        get() = valore ?: codCodice.trim().replace("-", "").replace(",", ".").toDoubleOrNull()

    val testo: String
        get() = numero?.let {
            if (it == it.roundToInt().toDouble()) it.roundToInt().toString() else it.toString()
        } ?: codCodice.ifBlank { "—" }

    val data: String get() = datEvento.ifBlank { datGiorno }
}

data class EventoAppello(
    val codEvento: String = "",
    val data: String = "",
    val datEvento: String = "",
    val giustificata: String = "",
    val daGiustificare: Boolean = false,
    val dataGiustificazione: String? = null,
    val commentoGiustificazione: String? = null,
    val docente: String = "",
    val descrizione: String = "",
    val nota: String? = null,
) {
    val isAssenza: Boolean get() = codEvento.equals("A", true)
    val isRitardo: Boolean get() = codEvento.equals("I", true)
    val isUscita: Boolean get() = codEvento.equals("U", true)
    val isGiustificata: Boolean get() = giustificata.equals("S", true)
    val tipo: String
        get() = when {
            isAssenza -> "Assenza"
            isRitardo -> "Ritardo"
            isUscita -> "Uscita"
            else -> "Evento"
        }
    val dataEvento: String get() = datEvento.ifBlank { data }
}

data class RegistroLezione(
    val datGiorno: String = "",
    val datEvento: String = "",
    val docente: String = "",
    val materia: String = "",
    val pkMateria: String = "",
    val ora: Int? = null,
    val isFirmato: Boolean = false,
    val attivita: String? = null,
    val desUrl: String? = null,
    val compiti: List<Compito> = emptyList(),
)

data class NotaDisciplinare(
    val data: String = "",
    val datGiorno: String = "",
    val datEvento: String = "",
    val datNota: String = "",
    val oraNota: String = "",
    val docente: String = "",
    val desDescrizione: String = "",
    val desNota: String = "",
    val descrizione: String = "",
) {
    val testo: String get() = desDescrizione.ifBlank { desNota.ifBlank { descrizione } }
    val dataNota: String get() = datNota.ifBlank { datGiorno.ifBlank { data.ifBlank { datEvento } } }
}

data class Promemoria(
    val datEvento: String = "",
    val datGiorno: String = "",
    val desAnnotazioni: String = "",
    val docente: String = "",
    val oraInizio: String = "",
    val oraFine: String = "",
)

data class Allegato(
    val nomeFile: String = "",
    val url: String = "",
    val descrizioneFile: String? = null,
    val pk: String = "",
)

data class ComunicazioneBacheca(
    val pk: String = "",
    val datEvento: String = "",
    val data: String = "",
    val messaggio: String = "",
    val autore: String = "",
    val categoria: String = "",
    val pvRichiesta: Boolean = false,
    val isPresaVisione: Boolean = false,
    val dataScadenza: String? = null,
    val listaAllegati: List<Allegato> = emptyList(),
) {
    val daLeggere: Boolean get() = pvRichiesta && !isPresaVisione
    val dataEvento: String get() = datEvento.ifBlank { data }
}

data class FileBachecaAlunno(
    val datEvento: String = "",
    val data: String = "",
    val nomeFile: String = "",
    val messaggio: String = "",
    val isPresaVisione: Boolean = false,
)

data class FuoriClasse(
    val datEvento: String = "",
    val data: String = "",
    val descrizione: String = "",
    val docente: String = "",
)

data class Materia(
    val pk: String = "",
    val materia: String = "",
    val abbreviazione: String = "",
    val faMedia: Boolean = false,
    val scrut: Boolean = true,
    val codTipo: String = "",
)

data class Docente(
    val pk: String = "",
    val desNome: String = "",
    val desCognome: String = "",
    val desEmail: String = "",
) {
    val nomeCompleto: String get() = "$desNome $desCognome".trim()
}

data class Periodo(
    val pkPeriodo: String = "",
    val codPeriodo: String = "",
    val descrizione: String = "",
    val dataInizio: String = "",
    val dataFine: String = "",
    val mediaScrutinio: Double? = null,
)

data class Dashboard(
    val mediaGenerale: Double? = null,
    val dataAggiornamento: String = "",
    val voti: List<Voto> = emptyList(),
    val appello: List<EventoAppello> = emptyList(),
    val registro: List<RegistroLezione> = emptyList(),
    val noteDisciplinari: List<NotaDisciplinare> = emptyList(),
    val promemoria: List<Promemoria> = emptyList(),
    val bacheca: List<ComunicazioneBacheca> = emptyList(),
    val bachecaAlunno: List<FileBachecaAlunno> = emptyList(),
    val fuoriClasse: List<FuoriClasse> = emptyList(),
    val listaMaterie: List<Materia> = emptyList(),
    val listaDocentiClasse: List<Docente> = emptyList(),
    val listaPeriodi: List<Periodo> = emptyList(),
    val pagamenti: List<Pagamento> = emptyList(),
) {
    val assenze: List<EventoAppello> get() = appello.filter { it.isAssenza }
    val ritardi: List<EventoAppello> get() = appello.filter { it.isRitardo }
    val uscite: List<EventoAppello> get() = appello.filter { it.isUscita }
    val daGiustificare: List<EventoAppello> get() = appello.filter { !it.isGiustificata && it.isAssenza }
    val bachecaDaLeggere: List<ComunicazioneBacheca> get() = bacheca.filter { it.daLeggere }

    val compiti: List<Pair<RegistroLezione, Compito>>
        get() = registro.flatMap { lezione -> lezione.compiti.map { lezione to it } }
            .sortedByDescending { it.first.datGiorno }

    fun mediaPerMateria(): Map<String, Double> {
        return voti.filter { !it.faMenoMedia }
            .mapNotNull { v -> v.numero?.let { (v.desMateria.ifBlank { "Altro" }) to it } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, valori) -> valori.average() }
            .toSortedMap()
    }

    fun votiDellaMateria(materia: String): List<Voto> =
        voti.filter { it.desMateria == materia }.sortedByDescending { it.data }

    fun mediaPeriodo(pkPeriodo: String): Double? {
        val valori = voti.filter { it.pkPeriodo == pkPeriodo && !it.faMenoMedia }
            .mapNotNull { it.numero }
        return if (valori.isEmpty()) null else valori.average()
    }
}

// ---------------------------------------------------------------------------
// Parsing
// ---------------------------------------------------------------------------

fun parseVoto(o: JSONObject) = Voto(
    datEvento = o.str("datEvento"),
    datGiorno = o.str("datGiorno"),
    valore = o.dbl("valore"),
    codCodice = o.str("codCodice"),
    codVotoPratico = o.str("codVotoPratico"),
    docente = o.str("docente"),
    pkMateria = o.str("pkMateria"),
    desMateria = o.str("desMateria"),
    descrizioneProva = o.str("descrizioneProva"),
    descrizioneVoto = o.str("descrizioneVoto"),
    numMedia = o.dbl("numMedia"),
    pkPeriodo = o.str("pkPeriodo"),
    faMenoMedia = o.bool("faMenoMedia"),
    codTipo = o.str("codTipo"),
)

fun parseEvento(o: JSONObject) = EventoAppello(
    codEvento = o.str("codEvento"),
    data = o.str("data"),
    datEvento = o.str("datEvento"),
    giustificata = o.str("giustificata"),
    daGiustificare = o.bool("daGiustificare"),
    dataGiustificazione = o.raw("dataGiustificazione")?.toString(),
    commentoGiustificazione = o.raw("commentoGiustificazione")?.toString(),
    docente = o.str("docente"),
    descrizione = o.str("descrizione"),
    nota = o.raw("nota")?.toString(),
)

fun parseCompito(o: JSONObject) = Compito(
    compito = o.str("compito"),
    dataConsegna = o.str("dataConsegna"),
)

fun parseLezione(o: JSONObject) = RegistroLezione(
    datGiorno = o.str("datGiorno"),
    datEvento = o.str("datEvento"),
    docente = o.str("docente"),
    materia = o.str("materia"),
    pkMateria = o.str("pkMateria"),
    ora = o.int("ora"),
    isFirmato = o.bool("isFirmato"),
    attivita = o.raw("attivita")?.toString(),
    desUrl = o.raw("desUrl")?.toString(),
    compiti = o.arr("compiti").mapObjects(::parseCompito),
)

fun parseNota(o: JSONObject) = NotaDisciplinare(
    data = o.str("data"),
    datGiorno = o.str("datGiorno"),
    datEvento = o.str("datEvento"),
    datNota = o.str("datNota"),
    oraNota = o.str("oraNota"),
    docente = o.str("docente"),
    desDescrizione = o.str("desDescrizione"),
    desNota = o.str("desNota"),
    descrizione = o.str("descrizione"),
)

fun parsePromemoria(o: JSONObject) = Promemoria(
    datEvento = o.str("datEvento"),
    datGiorno = o.str("datGiorno"),
    desAnnotazioni = o.str("desAnnotazioni"),
    docente = o.str("docente"),
    oraInizio = o.str("oraInizio"),
    oraFine = o.str("oraFine"),
)

fun parseAllegato(o: JSONObject) = Allegato(
    nomeFile = o.str("nomeFile"),
    url = o.str("url"),
    descrizioneFile = o.raw("descrizioneFile")?.toString(),
    pk = o.str("pk"),
)

fun parseBacheca(o: JSONObject) = ComunicazioneBacheca(
    pk = o.str("pk"),
    datEvento = o.str("datEvento"),
    data = o.str("data"),
    messaggio = o.str("messaggio"),
    autore = o.str("autore"),
    categoria = o.str("categoria"),
    pvRichiesta = o.bool("pvRichiesta"),
    isPresaVisione = o.bool("isPresaVisione"),
    dataScadenza = o.raw("dataScadenza")?.toString(),
    listaAllegati = o.arr("listaAllegati").mapObjects(::parseAllegato),
)

fun parseFileAlunno(o: JSONObject) = FileBachecaAlunno(
    datEvento = o.str("datEvento"),
    data = o.str("data"),
    nomeFile = o.str("nomeFile"),
    messaggio = o.str("messaggio"),
    isPresaVisione = o.bool("isPresaVisione"),
)

fun parseFuoriClasse(o: JSONObject) = FuoriClasse(
    datEvento = o.str("datEvento"),
    data = o.str("data"),
    descrizione = o.str("descrizione"),
    docente = o.str("docente"),
)

fun parseMateria(o: JSONObject) = Materia(
    pk = o.str("pk"),
    materia = o.str("materia"),
    abbreviazione = o.str("abbreviazione"),
    faMedia = o.bool("faMedia"),
    scrut = o.bool("scrut"),
    codTipo = o.str("codTipo"),
)

fun parseDocente(o: JSONObject) = Docente(
    pk = o.str("pk"),
    desNome = o.str("desNome"),
    desCognome = o.str("desCognome"),
    desEmail = o.str("desEmail"),
)

fun parsePeriodo(o: JSONObject) = Periodo(
    pkPeriodo = o.str("pkPeriodo"),
    codPeriodo = o.str("codPeriodo"),
    descrizione = o.str("descrizione"),
    dataInizio = o.str("dataInizio"),
    dataFine = o.str("dataFine"),
    mediaScrutinio = o.dbl("mediaScrutinio"),
)

fun parseDashboard(o: JSONObject) = Dashboard(
    mediaGenerale = o.dbl("mediaGenerale"),
    dataAggiornamento = o.str("dataAggiornamento"),
    voti = o.arr("voti").mapObjects(::parseVoto),
    appello = o.arr("appello").mapObjects(::parseEvento),
    registro = o.arr("registro").mapObjects(::parseLezione),
    noteDisciplinari = o.arr("noteDisciplinari").mapObjects(::parseNota),
    promemoria = o.arr("promemoria").mapObjects(::parsePromemoria),
    bacheca = o.arr("bacheca").mapObjects(::parseBacheca),
    bachecaAlunno = o.arr("bachecaAlunno").mapObjects(::parseFileAlunno),
    fuoriClasse = o.arr("fuoriClasse").mapObjects(::parseFuoriClasse),
    listaMaterie = o.arr("listaMaterie").mapObjects(::parseMateria),
    listaDocentiClasse = o.arr("listaDocentiClasse").mapObjects(::parseDocente),
    listaPeriodi = o.arr("listaPeriodi").mapObjects(::parsePeriodo),
    pagamenti = o.arr("pagamenti").mapObjects(::parsePagamento)
        .ifEmpty { o.arr("listaPagamenti").mapObjects(::parsePagamento) },
)
