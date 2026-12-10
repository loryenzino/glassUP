package it.loren.didupglass.core

import java.time.LocalDate

/** Progressi persistenti: carte aperte, XP da focus, streak di studio. */
data class ProgressoState(
    val carteAperte: Set<String> = emptySet(),
    val xpFocus: Int = 0,
    val minutiFocus: Int = 0,
    val ultimoFocus: String = "",
    val streakFocus: Int = 0,
)

object Progresso {

    const val XP_PER_LIVELLO = 300
    const val XP_PER_MINUTO_FOCUS = 2

    fun xpTotale(carte: List<CartaVoto>, progresso: ProgressoState): Int =
        Carte.xp(carte, progresso.carteAperte) + progresso.xpFocus

    fun livello(xp: Int): Int = (xp.coerceAtLeast(0) / XP_PER_LIVELLO) + 1

    fun progressoLivello(xp: Int): Float =
        (xp.coerceAtLeast(0) % XP_PER_LIVELLO).toFloat() / XP_PER_LIVELLO

    fun xpAlProssimoLivello(xp: Int): Int =
        XP_PER_LIVELLO - (xp.coerceAtLeast(0) % XP_PER_LIVELLO)

    fun titolo(livello: Int): String = when {
        livello >= 12 -> "Leggenda"
        livello >= 9 -> "Mito"
        livello >= 7 -> "Genio"
        livello >= 5 -> "Secchione"
        livello >= 3 -> "Studioso"
        livello >= 2 -> "Curioso"
        else -> "Novizio"
    }

    /** Aggiorna la streak di studio in base al giorno in cui si completa un focus. */
    fun nuovaStreak(streak: Int, ultimoFocus: String, oggi: LocalDate = LocalDate.now()): Int {
        val ultimo = runCatching { LocalDate.parse(ultimoFocus) }.getOrNull()
        return when {
            ultimo == null -> 1
            ultimo == oggi -> streak.coerceAtLeast(1)
            ultimo == oggi.minusDays(1) -> streak.coerceAtLeast(0) + 1
            else -> 1
        }
    }

    // ------------------------------------------------------------------ //
    // Obiettivi                                                           //
    // ------------------------------------------------------------------ //

    data class Achievement(
        val id: String,
        val titolo: String,
        val descrizione: String,
        val emoji: String,
        val colore: Long,
        val sbloccato: Boolean,
        val progresso: Float,
        val valore: String,
    )

    fun achievements(
        voti: List<Voto>,
        carte: List<CartaVoto>,
        progresso: ProgressoState,
        xp: Int,
        mediaDelleMedie: Boolean = true,
        materie: List<Materia> = emptyList(),
        mediaUfficiale: Double? = null,
    ): List<Achievement> {
        val aperte = carte.count { it.chiave in progresso.carteAperte }
        val leggendarie = carte.count { it.chiave in progresso.carteAperte && it.rarita == Rarita.LEGGENDA }
        val media = Stats.media(
            voti,
            delleMedie = mediaDelleMedie,
            materie = materie,
            ufficiale = if (mediaDelleMedie) mediaUfficiale else null,
        )
        val insufficienze = Stats.contaInsufficienze(voti)
        val dieci = voti.count { (it.numero ?: 0.0) >= 10.0 }
        val obiettivi = listOf(
            Achievement(
                "prima", "Prima carta", "Apri la tua prima busta",
                "🎁", 0xFF0A84FFL, aperte >= 1, (aperte / 1f).coerceAtMost(1f), "$aperte/1",
            ),
            Achievement(
                "cinque", "Collezionista", "Apri 5 buste",
                "🗂️", 0xFF30D158L, aperte >= 5, (aperte / 5f).coerceAtMost(1f), "$aperte/5",
            ),
            Achievement(
                "venticinque", "Archivista", "Apri 25 buste",
                "📚", 0xFFBF5AF2L, aperte >= 25, (aperte / 25f).coerceAtMost(1f), "$aperte/25",
            ),
            Achievement(
                "leggenda", "Mano d'oro", "Trova una carta leggendaria (10)",
                "👑", 0xFFFFD60AL, leggendarie >= 1, (leggendarie / 1f).coerceAtMost(1f), "$leggendarie/1",
            ),
            Achievement(
                "dieci", "Dieci e lode", "Prendi almeno un 10",
                "💯", 0xFFFF9F0AL, dieci >= 1, (dieci / 1f).coerceAtMost(1f), "$dieci/1",
            ),
            Achievement(
                "media7", "Sopra la media", "Media generale ≥ 7",
                "📈", 0xFF64D2FFL, (media ?: 0.0) >= 7.0,
                (((media ?: 0.0) - 4.0) / 3.0).toFloat().coerceIn(0f, 1f),
                media?.let { String.format(java.util.Locale.ITALIAN, "%.2f", it) } ?: "—",
            ),
            Achievement(
                "media8", "Zona eccellenza", "Media generale ≥ 8",
                "🏆", 0xFFFFD60AL, (media ?: 0.0) >= 8.0,
                (((media ?: 0.0) - 5.0) / 3.0).toFloat().coerceIn(0f, 1f),
                media?.let { String.format(java.util.Locale.ITALIAN, "%.2f", it) } ?: "—",
            ),
            Achievement(
                "zero", "Pulizia perfetta", "Nessuna insufficienza",
                "🧼", 0xFF30D158L, voti.isNotEmpty() && insufficienze == 0,
                if (voti.isEmpty()) 0f else (1f - insufficienze / voti.size.toFloat()).coerceIn(0f, 1f),
                if (voti.isEmpty()) "—" else "$insufficienze",
            ),
            Achievement(
                "streak3", "In ritmo", "3 giorni di studio di fila",
                "🔥", 0xFFFF9F0AL, progresso.streakFocus >= 3,
                (progresso.streakFocus / 3f).coerceAtMost(1f), "${progresso.streakFocus}/3",
            ),
            Achievement(
                "streak7", "Costanza", "7 giorni di studio di fila",
                "⚡", 0xFFBF5AF2L, progresso.streakFocus >= 7,
                (progresso.streakFocus / 7f).coerceAtMost(1f), "${progresso.streakFocus}/7",
            ),
            Achievement(
                "xp500", "Veterano", "Accumula 500 XP",
                "🎖️", 0xFF5E5CE6L, xp >= 500, (xp / 500f).coerceAtMost(1f), "$xp/500",
            ),
            Achievement(
                "focus120", "Testa bassa", "120 minuti di focus",
                "🎧", 0xFF64D2FFL, progresso.minutiFocus >= 120,
                (progresso.minutiFocus / 120f).coerceAtMost(1f), "${progresso.minutiFocus}/120",
            ),
        )
        return obiettivi.sortedWith(compareByDescending<Achievement> { it.sbloccato }.thenByDescending { it.progresso })
    }

    // ------------------------------------------------------------------ //
    // Riepilogo settimanale (stile "Replay")                              //
    // ------------------------------------------------------------------ //

    data class Riepilogo(
        val quanti: Int,
        val media: Double?,
        val migliore: Voto?,
        val peggiore: Voto?,
        val materiaTop: String?,
        val xp: Int,
        val serie: List<Float>,
    )

    fun riepilogoSettimana(
        voti: List<Voto>,
        carte: List<CartaVoto>,
        progresso: ProgressoState,
    ): Riepilogo {
        val oggi = LocalDate.now()
        val inizio = oggi.minusDays(6)
        val recenti = voti.filter { v ->
            val d = runCatching { LocalDate.parse(v.data.take(10)) }.getOrNull()
            d != null && !d.isBefore(inizio) && !d.isAfter(oggi)
        }
        val numeric = recenti.filter { !it.faMenoMedia }.mapNotNull { v -> v.numero?.let { v to it } }
        val chiavi = recenti.map { Carte.chiave(it) }.toSet()
        return Riepilogo(
            quanti = recenti.size,
            media = if (numeric.isEmpty()) null else numeric.map { it.second }.average(),
            migliore = numeric.maxByOrNull { it.second }?.first,
            peggiore = numeric.minByOrNull { it.second }?.first,
            materiaTop = numeric.groupBy { it.first.desMateria }
                .mapValues { (_, l) -> l.map { it.second }.average() }
                .maxByOrNull { it.value }?.key,
            xp = carte.filter { it.chiave in chiavi && it.chiave in progresso.carteAperte }
                .sumOf { it.rarita.xp } + progresso.xpFocus,
            serie = numeric.sortedBy { it.first.data }.map { it.second.toFloat() },
        )
    }
}
