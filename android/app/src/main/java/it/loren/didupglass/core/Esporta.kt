package it.loren.didupglass.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Esporta i dati del registro in un file JSON leggibile dal sito glassUP.
 * Il file contiene solo dati scolastici (voti, compiti, presenze…), mai credenziali.
 */
object Esporta {

    fun json(sessione: Sessione): String {
        val d = sessione.dashboard
        val root = JSONObject()

        root.put("app", "glassUP")
        root.put("versione", "1.7")
        root.put("esportato", LocalDate.now().toString())
        root.put("nome", sessione.profilo.nomeCompleto)
        root.put("scuola", sessione.scuola)
        root.put("utente", sessione.utente)
        d.mediaGenerale?.let { root.put("mediaGenerale", it) }

        val materie = JSONArray()
        d.listaMaterie.forEach { m ->
            materie.put(JSONObject().apply {
                put("pk", m.pk)
                put("nome", m.materia)
                put("abbreviazione", m.abbreviazione)
                put("faMedia", m.faMedia)
            })
        }
        root.put("materie", materie)

        val voti = JSONArray()
        d.voti.forEach { v ->
            voti.put(JSONObject().apply {
                put("pkMateria", v.pkMateria)
                put("desMateria", v.desMateria)
                v.numero?.let { put("numero", it) }
                put("codice", v.codCodice)
                put("prova", v.descrizioneProva)
                put("argomento", v.descrizioneVoto)
                put("tipo", tipoVoto(v))
                put("data", v.data)
                put("docente", v.docente)
                put("periodo", v.pkPeriodo)
                put("faMenoMedia", v.faMenoMedia)
                put("numMedia", v.numMedia ?: JSONObject.NULL)
            })
        }
        root.put("voti", voti)

        val compiti = JSONArray()
        d.compiti.forEach { (lezione, compito) ->
            compiti.put(JSONObject().apply {
                put("materia", lezione.materia)
                put("testo", compito.compito)
                put("consegna", compito.dataConsegna.ifBlank { lezione.datGiorno })
            })
        }
        root.put("compiti", compiti)

        val diario = JSONArray()
        d.registro.forEach { r ->
            diario.put(JSONObject().apply {
                put("data", r.datGiorno.ifBlank { r.datEvento })
                put("materia", r.materia)
                put("attivita", r.attivita ?: "")
                put("compiti", r.compiti.joinToString(" · ") { it.compito })
            })
        }
        root.put("diario", diario)

        val presenze = JSONArray()
        d.appello.forEach { a ->
            presenze.put(JSONObject().apply {
                put("data", a.dataEvento)
                put("tipo", a.tipo)
                put("giustificata", a.isGiustificata)
                put("nota", a.nota ?: a.descrizione)
            })
        }
        root.put("presenze", presenze)

        val note = JSONArray()
        d.noteDisciplinari.forEach { n ->
            note.put(JSONObject().apply {
                put("data", n.dataNota)
                put("testo", n.testo)
                put("docente", n.docente)
            })
        }
        root.put("note", note)

        val bacheca = JSONArray()
        d.bacheca.forEach { b ->
            bacheca.put(JSONObject().apply {
                put("id", b.pk)
                put("data", b.dataEvento)
                put("autore", b.autore)
                put("categoria", b.categoria)
                put("messaggio", b.messaggio)
                put("letta", !b.daLeggere)
            })
        }
        root.put("bacheca", bacheca)

        val promemoria = JSONArray()
        val eventi = JSONArray()
        d.promemoria.forEach { p ->
            val data = p.datEvento.ifBlank { p.datGiorno }
            promemoria.put(JSONObject().apply {
                put("data", data)
                put("testo", p.desAnnotazioni)
            })
            eventi.put(JSONObject().apply {
                put("data", data)
                put("titolo", p.desAnnotazioni)
                put("tipo", "Promemoria")
                put("materia", "")
            })
        }
        root.put("promemoria", promemoria)
        root.put("eventi", eventi)

        val fuoriclasse = JSONArray()
        d.fuoriClasse.forEach { f ->
            fuoriclasse.put(JSONObject().apply {
                put("data", f.data.ifBlank { f.datEvento })
                put("descrizione", f.descrizione)
                put("docente", f.docente)
            })
        }
        root.put("fuoriclasse", fuoriclasse)

        return root.toString(2)
    }

    private fun tipoVoto(v: Voto): String = when {
        v.isScritto -> "Scritto"
        v.isOrale -> "Orale"
        v.codVotoPratico.equals("P", true) -> "Pratico"
        else -> "Voto"
    }
}
