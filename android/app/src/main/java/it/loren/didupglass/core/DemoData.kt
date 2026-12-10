package it.loren.didupglass.core

import java.time.LocalDate

/** Dati finti per provare l'interfaccia senza credenziali (modalità demo). */
object DemoData {

    private fun data(giorniFa: Long): String = LocalDate.now().minusDays(giorniFa).toString()

    private fun domani(): String = LocalDate.now().plusDays(1).toString()

    private fun voti(): List<Voto> = listOf(
        Voto(data(1), data(1), 8.0, "8", "S", "Prof. Bianchi", "m1", "Matematica", "Verifica", "Derivate", 8.0, "1Q"),
        Voto(data(2), data(2), 7.0, "7", "N", "Prof.ssa Verdi", "m2", "Italiano", "Interrogazione", "Leopardi", 7.0, "1Q"),
        Voto(data(3), data(3), 6.5, "6.5", "S", "Prof.ssa Verdi", "m2", "Italiano", "Tema", "Traccia argomento", 6.5, "1Q"),
        Voto(data(4), data(4), 9.0, "9", "N", "Prof. Russo", "m3", "Inglese", "Speaking", "Presentation", 9.0, "1Q"),
        Voto(data(7), data(7), 7.5, "7.5", "S", "Prof. Bianchi", "m1", "Matematica", "Compito", "Limiti", 7.5, "1Q"),
        Voto(data(9), data(9), 6.0, "6", "S", "Prof.ssa Neri", "m4", "Storia", "Verifica", "Risorgimento", 6.0, "1Q"),
        Voto(data(11), data(11), 8.0, "8", "N", "Prof. Gallo", "m5", "Scienze", "Interrogazione", "Genetica", 8.0, "1Q"),
        Voto(data(12), data(12), 8.5, "8.5", "S", "Prof. Russo", "m3", "Inglese", "Writing", "Essay", 8.5, "1Q"),
        Voto(data(15), data(15), 5.5, "5.5", "S", "Prof.ssa Neri", "m4", "Storia", "Verifica", "Prima guerra mondiale", 5.5, "1Q"),
        Voto(data(18), data(18), 9.0, "9", "N", "Prof.ssa Costa", "m6", "Educazione fisica", "Test", "Navetta", 9.0, "1Q", faMenoMedia = true),
        Voto(data(20), data(20), 7.0, "7", "S", "Prof. Gallo", "m5", "Scienze", "Relazione", "Laboratorio", 7.0, "1Q"),
    )

    private fun compiti(): List<RegistroLezione> = listOf(
        RegistroLezione(
            datGiorno = data(0),
            datEvento = data(0),
            docente = "Prof. Bianchi",
            materia = "Matematica",
            ora = 3,
            isFirmato = true,
            attivita = "Esercizi sulle derivate, correzione compiti.",
            compiti = listOf(
                Compito("Esercizi pag. 214 n. 12-18", data(2)),
                Compito("Studiare le derivate composte per la verifica", domani()),
            ),
        ),
        RegistroLezione(
            datGiorno = data(1),
            datEvento = data(1),
            docente = "Prof.ssa Verdi",
            materia = "Italiano",
            ora = 2,
            isFirmato = true,
            attivita = "Analisi del testo: La ginestra.",
            compiti = listOf(Compito("Leggere capitoli 3-4 e rispondere alle domande", data(3))),
        ),
        RegistroLezione(
            datGiorno = data(2),
            datEvento = data(2),
            docente = "Prof. Russo",
            materia = "Inglese",
            ora = 5,
            isFirmato = true,
            attivita = "Listening e debate.",
            compiti = listOf(Compito("Scrivere un essay di 200 parole", data(4))),
        ),
        RegistroLezione(
            datGiorno = data(4),
            datEvento = data(4),
            docente = "Prof. Gallo",
            materia = "Scienze",
            ora = 1,
            isFirmato = false,
            attivita = "Esperimento sulla fotosintesi.",
            compiti = emptyList(),
        ),
    )

    fun dashboard(): Dashboard = Dashboard(
        mediaGenerale = 7.35,
        dataAggiornamento = data(0),
        voti = voti(),
        appello = listOf(
            EventoAppello("A", data(3), data(3), "N", daGiustificare = true, descrizione = "Assenza intera giornata"),
            EventoAppello("A", data(10), data(10), "S", descrizione = "Assenza giustificata"),
            EventoAppello("I", data(6), data(6), "S", descrizione = "Ritardo di 10 minuti"),
            EventoAppello("U", data(8), data(8), "S", descrizione = "Uscita anticipata"),
        ),
        registro = compiti(),
        noteDisciplinari = listOf(
            NotaDisciplinare(
                datNota = data(5),
                datGiorno = data(5),
                docente = "Prof.ssa Neri",
                desDescrizione = "Disturbo durante la lezione.",
            )
        ),
        promemoria = listOf(
            Promemoria(data(1), data(1), "Portare il libro di storia", "Prof.ssa Neri", "8:00", "9:00"),
            Promemoria(data(2), data(2), "Consegna modulo gita entro venerdì", "Segreteria", "", ""),
            Promemoria(domani(), domani(), "Verifica di matematica", "Prof. Bianchi", "8:00", "10:00"),
        ),
        bacheca = listOf(
            ComunicazioneBacheca(
                pk = "1",
                datEvento = data(0),
                messaggio = "Si comunica che lunedì 15 la classe parteciperà all'assemblea d'istituto in aula magna.",
                autore = "Dirigenza",
                categoria = "Circolare",
                pvRichiesta = true,
                isPresaVisione = false,
            ),
            ComunicazioneBacheca(
                pk = "2",
                datEvento = data(2),
                messaggio = "Uscita didattica al museo: consegnare l'autorizzazione firmata entro giovedì.",
                autore = "Prof.ssa Verdi",
                categoria = "Gita",
                pvRichiesta = true,
                isPresaVisione = true,
            ),
            ComunicazioneBacheca(
                pk = "3",
                datEvento = data(6),
                messaggio = "Colloqui generali: prenotazioni aperte sul portale fino al 20 del mese.",
                autore = "Segreteria",
                categoria = "Colloqui",
            ),
        ),
        listaMaterie = listOf(
            Materia("m1", "Matematica", "MAT", true),
            Materia("m2", "Italiano", "ITA", true),
            Materia("m3", "Inglese", "ING", true),
            Materia("m4", "Storia", "STO", true),
            Materia("m5", "Scienze", "SCI", true),
            Materia("m6", "Educazione fisica", "EF", false),
        ),
        listaPeriodi = listOf(
            Periodo("1Q", "1Q", "Primo quadrimestre", mediaScrutinio = 7.35),
            Periodo("2Q", "2Q", "Secondo quadrimestre"),
        ),
        pagamenti = listOf(
            Pagamento(data(1), "Quota gita a Roma", 65.0, "Da pagare"),
            Pagamento(data(12), "Contributo laboratorio", 15.0, "Pagato"),
        ),
    )

    fun profili(): List<Profilo> = listOf(
        Profilo(0, "", null, "Lorenzo", "Rossi"),
        Profilo(1, "", null, "Giulia", "Rossi"),
    )
}
