package it.loren.didupglass.core

import android.content.Context
import it.loren.didupglass.ui.parseDataOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Un evento unificato che finisce nella timeline "Tutto" e nel calendario.
 * Voti, compiti, assenze, uscite, promemoria, circolari, note, pagamenti:
 * tutto nello stesso formato così l'interfaccia resta semplice.
 */
enum class TipoEvento(val label: String, val emoji: String) {
    VOTO("Voti", "📊"),
    COMPITO("Compiti", "📚"),
    LEZIONE("Diario", "📖"),
    ASSENZA("Assenze", "🕐"),
    USCITA("Uscite", "🚪"),
    PROMEMORIA("Promemoria", "🔔"),
    BACHECA("Bacheca", "📣"),
    NOTA("Note", "📝"),
    FUORI_CLASSE("Fuori classe", "🏃"),
    PAGAMENTO("Pagamenti", "💳"),
}

data class EventoAgenda(
    val data: String,
    val titolo: String,
    val dettaglio: String,
    val tipo: TipoEvento,
    val importante: Boolean = false,
) {
    val giorno: LocalDate? get() = parseDataOrNull(data)
}

data class Pagamento(
    val data: String = "",
    val descrizione: String = "",
    val importo: Double? = null,
    val stato: String = "",
)

fun parsePagamento(o: JSONObject) = Pagamento(
    data = o.str("data").ifBlank { o.str("datEvento") },
    descrizione = o.str("descrizione").ifBlank { o.str("desTipoPagamento") },
    importo = o.dbl("importo") ?: o.dbl("valore"),
    stato = o.str("stato").ifBlank { o.str("descrizioneStato") },
)

/** Tutto quello che è successo o succederà, in un'unica lista ordinata. */
fun Dashboard.timeline(): List<EventoAgenda> {
    val out = ArrayList<EventoAgenda>()

    voti.forEach { v ->
        out += EventoAgenda(
            data = v.data,
            titolo = "Voto ${v.testo} · ${v.desMateria.ifBlank { "Materia" }}",
            dettaglio = v.descrizioneProva.ifBlank { v.descrizioneVoto },
            tipo = TipoEvento.VOTO,
            importante = (v.numero ?: 0.0) < 6.0,
        )
    }

    compiti.forEach { (lezione, compito) ->
        out += EventoAgenda(
            data = compito.dataConsegna.ifBlank { lezione.datGiorno },
            titolo = compito.compito.ifBlank { "Compito" },
            dettaglio = "Consegna · ${lezione.materia.ifBlank { "Materia" }}",
            tipo = TipoEvento.COMPITO,
        )
    }

    registro.filter { !it.attivita.isNullOrBlank() }.forEach { lezione ->
        out += EventoAgenda(
            data = lezione.datGiorno.ifBlank { lezione.datEvento },
            titolo = "Lezione di ${lezione.materia.ifBlank { "materia" }}",
            dettaglio = lezione.attivita.orEmpty(),
            tipo = TipoEvento.LEZIONE,
        )
    }

    appello.forEach { e ->
        out += EventoAgenda(
            data = e.dataEvento,
            titolo = e.tipo + if (e.isGiustificata) " giustificata" else "",
            dettaglio = e.descrizione.ifBlank { e.docente },
            tipo = if (e.isUscita) TipoEvento.USCITA else TipoEvento.ASSENZA,
            importante = !e.isGiustificata,
        )
    }

    promemoria.forEach { p ->
        out += EventoAgenda(
            data = p.datEvento.ifBlank { p.datGiorno },
            titolo = p.desAnnotazioni.ifBlank { "Promemoria" },
            dettaglio = listOfNotNull(
                p.docente.ifBlank { null },
                p.oraInizio.takeIf { it.isNotBlank() }?.let { "ore $it" },
            ).joinToString(" · "),
            tipo = TipoEvento.PROMEMORIA,
        )
    }

    bacheca.forEach { b ->
        out += EventoAgenda(
            data = b.dataEvento,
            titolo = b.categoria.ifBlank { "Comunicazione" },
            dettaglio = b.messaggio,
            tipo = TipoEvento.BACHECA,
            importante = b.daLeggere,
        )
    }

    noteDisciplinari.forEach { n ->
        out += EventoAgenda(
            data = n.dataNota,
            titolo = "Nota disciplinare",
            dettaglio = n.testo,
            tipo = TipoEvento.NOTA,
            importante = true,
        )
    }

    fuoriClasse.forEach { f ->
        out += EventoAgenda(
            data = f.datEvento.ifBlank { f.data },
            titolo = "Uscita fuori classe",
            dettaglio = f.descrizione.ifBlank { f.docente },
            tipo = TipoEvento.FUORI_CLASSE,
        )
    }

    pagamenti.forEach { p ->
        out += EventoAgenda(
            data = p.data,
            titolo = p.descrizione.ifBlank { "Pagamento" },
            dettaglio = listOfNotNull(
                p.importo?.let { "€ ${"%.2f".format(it)}" },
                p.stato.ifBlank { null },
            ).joinToString(" · "),
            tipo = TipoEvento.PAGAMENTO,
        )
    }

    return out.sortedWith(
        compareByDescending<EventoAgenda> { it.giorno ?: LocalDate.MIN }
            .thenByDescending { it.importante }
    )
}

/** Eventi di domani, per la notifica serale. */
fun eventiDiDomani(eventi: List<EventoAgenda>, oggi: LocalDate = LocalDate.now()): List<EventoAgenda> {
    val domani = oggi.plusDays(1)
    return eventi.filter { it.giorno == domani }
}

fun giorniAllEvento(e: EventoAgenda, oggi: LocalDate = LocalDate.now()): Long? =
    e.giorno?.let { ChronoUnit.DAYS.between(oggi, it) }

// ---------------------------------------------------------------------------
// Cache per il worker delle notifiche
// ---------------------------------------------------------------------------

object EventiCache {

    fun encode(eventi: List<EventoAgenda>): String {
        val arr = JSONArray()
        eventi.forEach { e ->
            arr.put(
                JSONObject()
                    .put("data", e.data)
                    .put("titolo", e.titolo)
                    .put("dettaglio", e.dettaglio)
                    .put("tipo", e.tipo.name)
                    .put("importante", e.importante)
            )
        }
        return arr.toString()
    }

    fun decode(json: String?): List<EventoAgenda> {
        if (json.isNullOrBlank()) return emptyList()
        val out = ArrayList<EventoAgenda>()
        runCatching {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out += EventoAgenda(
                    data = o.optString("data"),
                    titolo = o.optString("titolo"),
                    dettaglio = o.optString("dettaglio"),
                    tipo = runCatching { TipoEvento.valueOf(o.optString("tipo")) }
                        .getOrDefault(TipoEvento.PROMEMORIA),
                    importante = o.optBoolean("importante"),
                )
            }
        }
        return out
    }

    fun salva(context: Context, eventi: List<EventoAgenda>) {
        PrefsStore(context).saveEventiCache(encode(eventi))
    }

    fun carica(context: Context): List<EventoAgenda> =
        decode(PrefsStore(context).loadEventiCache())
}
