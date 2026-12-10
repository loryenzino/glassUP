package it.loren.didupglass.core

import it.loren.didupglass.ui.formatData

enum class TipoRicerca(val label: String, val emoji: String, val colore: Long) {
    VOTO("Voti", "📊", 0xFF0A84FFL),
    COMPITO("Compiti", "📚", 0xFFFF9F0AL),
    LEZIONE("Diario", "📖", 0xFF30D158L),
    BACHECA("Bacheca", "📣", 0xFFFF375FL),
    PRESENZA("Presenze", "🕐", 0xFFFF453AL),
    PAGAMENTO("Pagamenti", "💳", 0xFF5E5CE6L),
    PROMEMORIA("Promemoria", "🔔", 0xFFBF5AF2L),
    NOTA("Note", "📝", 0xFF8E8E93L),
    FUORI_CLASSE("Fuori classe", "🏃", 0xFF64D2FFL),
    DOCENTE("Docenti", "👩‍🏫", 0xFF63E6BEL),
}

data class RisultatoRicerca(
    val tipo: TipoRicerca,
    val titolo: String,
    val sottotitolo: String,
    val data: String,
    val chiave: String,
)

object Ricerca {

    /** Tutto quello che si può cercare, già pronto per la lista. */
    fun tutti(dash: Dashboard): List<RisultatoRicerca> {
        val out = ArrayList<RisultatoRicerca>()

        dash.voti.forEach { v ->
            val materia = v.desMateria.ifBlank { "Materia" }
            val prova = v.descrizioneProva.ifBlank { v.descrizioneVoto }
            out += RisultatoRicerca(
                TipoRicerca.VOTO,
                "Voto ${v.testo} · $materia",
                listOfNotNull(prova.ifBlank { null }, v.docente.ifBlank { null }).joinToString(" · "),
                formatData(v.data),
                Carte.chiave(v),
            )
        }

        dash.compiti.forEach { (lezione, compito) ->
            out += RisultatoRicerca(
                TipoRicerca.COMPITO,
                compito.compito.ifBlank { "Compito" },
                listOfNotNull(
                    lezione.materia.ifBlank { null },
                    compito.dataConsegna.takeIf { it.isNotBlank() }?.let { "consegna ${formatData(it)}" },
                ).joinToString(" · "),
                formatData(compito.dataConsegna),
                lezione.datGiorno + compito.compito,
            )
        }

        dash.registro.forEach { l ->
            out += RisultatoRicerca(
                TipoRicerca.LEZIONE,
                "Lezione di ${l.materia.ifBlank { "materia" }}",
                listOfNotNull(l.attivita?.take(120)?.ifBlank { null }, l.docente.ifBlank { null }).joinToString(" · "),
                formatData(l.datGiorno),
                l.datGiorno + l.materia,
            )
        }

        dash.bacheca.forEach { b ->
            out += RisultatoRicerca(
                TipoRicerca.BACHECA,
                b.categoria.ifBlank { "Comunicazione" } + if (b.daLeggere) " · da leggere" else "",
                b.messaggio.take(160),
                formatData(b.dataEvento),
                b.pk.ifBlank { b.messaggio.take(40) },
            )
        }

        dash.appello.forEach { e ->
            out += RisultatoRicerca(
                TipoRicerca.PRESENZA,
                e.tipo + if (e.isGiustificata) " giustificata" else "",
                e.descrizione.ifBlank { e.docente },
                formatData(e.dataEvento),
                e.codEvento + e.dataEvento,
            )
        }

        dash.pagamenti.forEach { p ->
            out += RisultatoRicerca(
                TipoRicerca.PAGAMENTO,
                p.descrizione.ifBlank { "Pagamento" },
                listOfNotNull(
                    p.importo?.let { "€ ${String.format(java.util.Locale.ITALIAN, "%.2f", it)}" },
                    p.stato.ifBlank { null },
                ).joinToString(" · "),
                formatData(p.data),
                p.data + p.descrizione,
            )
        }

        dash.promemoria.forEach { p ->
            out += RisultatoRicerca(
                TipoRicerca.PROMEMORIA,
                p.desAnnotazioni.ifBlank { "Promemoria" },
                p.docente,
                formatData(p.datEvento.ifBlank { p.datGiorno }),
                p.datGiorno + p.desAnnotazioni,
            )
        }

        dash.noteDisciplinari.forEach { n ->
            out += RisultatoRicerca(
                TipoRicerca.NOTA,
                "Nota disciplinare",
                n.testo.take(160),
                formatData(n.dataNota),
                n.dataNota + n.testo,
            )
        }

        dash.fuoriClasse.forEach { f ->
            out += RisultatoRicerca(
                TipoRicerca.FUORI_CLASSE,
                "Uscita fuori classe",
                f.descrizione.ifBlank { f.docente },
                formatData(f.datEvento.ifBlank { f.data }),
                f.datEvento + f.descrizione,
            )
        }

        dash.listaDocentiClasse.forEach { d ->
            out += RisultatoRicerca(
                TipoRicerca.DOCENTE,
                d.nomeCompleto.ifBlank { "Docente" },
                d.desEmail,
                "",
                d.pk + d.nomeCompleto,
            )
        }

        return out.distinctBy { it.tipo to it.chiave }
    }

    fun cerca(dash: Dashboard, query: String): List<RisultatoRicerca> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        return tutti(dash)
            .filter { r ->
                r.titolo.contains(q, ignoreCase = true) ||
                    r.sottotitolo.contains(q, ignoreCase = true) ||
                    r.data.contains(q, ignoreCase = true) ||
                    r.tipo.label.contains(q, ignoreCase = true)
            }
            .sortedWith(
                compareByDescending<RisultatoRicerca> { it.tipo == TipoRicerca.VOTO }
                    .thenBy { it.tipo.ordinal }
            )
    }
}
