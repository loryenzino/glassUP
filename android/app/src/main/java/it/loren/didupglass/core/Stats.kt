package it.loren.didupglass.core

import kotlin.math.ceil
import kotlin.math.floor

/**
 * Tutta la matematica "da studente": sufficienze, pagella, medie finte
 * e i messaggi che l'app usa per commentare i voti.
 */
object Stats {

    /**
     * Media generale dei voti che fanno media.
     *
     * Con [delleMedie] = true (default, come DiDiUP) usa prima il valore
     * ufficiale [ufficiale] fornito dal registro (`mediaGenerale`), che è
     * calcolato da Argo come media delle medie di materia. Se non è
     * disponibile, ricalcola la media delle medie scartando le materie che
     * DiDiUP esclude dal calcolo ([materie]).
     * Con false calcola la media aritmetica di tutti i singoli voti.
     */
    fun media(
        voti: List<Voto>,
        delleMedie: Boolean = true,
        materie: List<Materia> = emptyList(),
        ufficiale: Double? = null,
    ): Double? {
        if (delleMedie && ufficiale != null) return ufficiale

        val valori = voti.filter { !it.faMenoMedia }.mapNotNull { it.numero }
        if (valori.isEmpty()) return null
        if (!delleMedie) return valori.average()

        val medie = mediaGeneralePerMateria(voti, materie).values
        return if (medie.isEmpty()) null else medie.average()
    }

    /**
     * Medie per materia usate per la media generale, con le stesse regole di
     * DiDiUP: niente voti "che non fanno media", niente materie impostate
     * come "NON inclusa in calcolo media" e niente "Comportamento".
     * Se [materie] è vuoto (dati vecchi) non applica filtri.
     */
    fun mediaGeneralePerMateria(
        voti: List<Voto>,
        materie: List<Materia> = emptyList(),
    ): Map<String, Double> {
        val validi = voti.filter { !it.faMenoMedia }
        val filtrati = if (materie.isEmpty() || materie.none { it.faMedia }) {
            validi
        } else {
            validi.filter { materiaConcorreAllaMedia(it, materie) }
        }
        return filtrati
            .mapNotNull { v -> v.numero?.let { (v.desMateria.ifBlank { "Altro" }) to it } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, valori) -> valori.average() }
            .toSortedMap()
    }

    private fun materiaConcorreAllaMedia(voto: Voto, materie: List<Materia>): Boolean {
        val materia = materie.firstOrNull { it.pk.isNotBlank() && it.pk == voto.pkMateria }
            ?: materie.firstOrNull { it.materia.equals(voto.desMateria, ignoreCase = true) }
            ?: return true
        if (!materia.faMedia) return false
        val tipo = materia.codTipo.trim().lowercase()
        return !(tipo.contains("comp") || tipo == "c")
    }

    fun mediaPerMateria(voti: List<Voto>): Map<String, Double> =
        voti.filter { !it.faMenoMedia }
            .mapNotNull { v -> v.numero?.let { (v.desMateria.ifBlank { "Altro" }) to it } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, valori) -> valori.average() }
            .toSortedMap()

    /**
     * Quanti voti servono per arrivare a [obiettivo].
     * Restituisce, per ogni voto da 6 a 10, il numero minimo di voti di quel
     * tipo necessari. `null` = non basta nessuna quantità di quel voto.
     */
    fun quantiServono(
        somma: Double,
        quanti: Int,
        obiettivo: Double = 6.0,
    ): Map<Int, Int?> {
        val out = LinkedHashMap<Int, Int?>()
        for (voto in 6..10) {
            out[voto] = when {
                quanti == 0 -> if (voto >= obiettivo) 1 else null
                somma / quanti >= obiettivo -> 0
                voto <= obiettivo -> null
                else -> {
                    val mancante = obiettivo * quanti - somma
                    val k = ceil(mancante / (voto - obiettivo)).toInt().coerceAtLeast(0)
                    k
                }
            }
        }
        return out
    }

    /** Numero di voti sufficienti (>= 6) e insufficienti. */
    fun contaInsufficienze(voti: List<Voto>): Int =
        voti.count { (it.numero ?: 6.0) < 6.0 }

    /**
     * Arrotondamento da pagella: sotto ,50 si scende, da ,50 in su si sale.
     * (Equivale a floor(x + 0.5), ma scritto esplicitamente per chiarezza.)
     */
    fun arrotondaPagella(valore: Double): Int {
        val intero = floor(valore).toInt()
        val decimali = valore - intero
        return if (decimali < 0.5) intero else intero + 1
    }

    /** Media dei voti per materia, arrotondata come in pagella. */
    fun mediaPagella(voti: List<Voto>): Double? {
        val medie = mediaPerMateria(voti).values
        return if (medie.isEmpty()) null else medie.average()
    }

    fun votoPagella(voti: List<Voto>): Int? =
        mediaPagella(voti)?.let { arrotondaPagella(it) }

    // ------------------------------------------------------------------ //
    // Messaggi                                                            //
    // ------------------------------------------------------------------ //

    private val MOTIVAZIONALI = listOf(
        "Un passo alla volta: anche i voti alti sono partiti da un 6.",
        "Oggi conta più di ieri: apri il libro e regalati una soddisfazione.",
        "La media non ti definisce. Quello che impari, sì.",
        "Non è un brutto voto, è un'indicazione su dove spingere.",
        "Piccoli ripassi quotidiani battono una notte intera di caos.",
        "Respira. Organizza. Studia. Ripeti. Funziona.",
        "Anche i prof hanno sbagliato un compito, una volta.",
        "Il 10 di oggi era un 5 di ieri che non si è arreso.",
        "Non rimandare a domani: il compito di domani non aspetta.",
        "Sei più avanti di quanto pensi. Guarda tutto il percorso.",
        "La costanza è la scorciatoia più sottovalutata.",
        "Un'insufficienza è un promemoria, non una condanna.",
    )

    private val RIMPROVERI = listOf(
        "Un 4? Il libro l'hai aperto o solo annusato?",
        "Questo voto ha più coraggio di te: almeno lui si è presentato.",
        "Ahia. La sufficienza ti guarda da lontano con il binocolo.",
        "Il foglio era bianco o eri tu a essere in bianco?",
        "Un 5: ci sei quasi. Peccato che 'quasi' non faccia media.",
        "La prossima volta porta il cervello, non solo la penna.",
        "Questo voto chiede asilo politico nella media.",
        "Hai fatto del tuo meglio? Allora il tuo meglio ha bisogno di ripetizioni.",
        "Il libro di testo ha sporto denuncia per abbandono.",
        "Un voto così basso che anche la calcolatrice si è messa a ridere.",
        "Ti sei impegnato? Perché il voto non se n'è accorto.",
        "La sufficienza è a 6. Tu sei al piano di sotto, in cantina.",
    )

    private val BUONI = listOf(
        "Ecco, così si fa. Continua a spingere.",
        "Bel voto. Il libro ti manda un bacio.",
        "Questa è la strada giusta: non fermarti.",
        "Ottimo. Ora il prossimo obiettivo è ancora più in alto.",
        "Il prof si è quasi commosso. Quasi.",
        "Voto da incorniciare. Letteralmente.",
    )

    fun motivazionale(indice: Int = 0): String =
        MOTIVAZIONALI[Math.floorMod(indice, MOTIVAZIONALI.size)]

    fun rimprovero(voto: Voto): String? {
        val n = voto.numero ?: return null
        if (n >= 6.0) return null
        val idx = ((10 - n) * 3).toInt() + Math.floorMod(voto.desMateria.hashCode(), 3)
        return RIMPROVERI[Math.floorMod(idx, RIMPROVERI.size)]
    }

    fun complimento(voto: Voto): String? {
        val n = voto.numero ?: return null
        if (n < 8.0) return null
        val idx = (n * 3).toInt() + Math.floorMod(voto.desMateria.hashCode(), 3)
        return BUONI[Math.floorMod(idx, BUONI.size)]
    }

    fun salutoMedia(media: Double?): String = when {
        media == null -> "Aggiungi qualche voto per vedere la media."
        media >= 8.5 -> "Sei in zona eccellenza. Non rallentare adesso."
        media >= 7.5 -> "Ottima media: il lavoro paga."
        media >= 6.5 -> "Sei sopra la sufficienza con margine. Continua così."
        media >= 6.0 -> "Sei sul filo. Un passo falso e si scende."
        media >= 5.0 -> "Zona recupero: hai tutto il tempo per risalire."
        else -> "Momento difficile, ma si recupera. Un voto alla volta."
    }
}
