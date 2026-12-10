package it.loren.didupglass.core

/**
 * Sistema "carte" dei voti: ogni voto preso diventa una carta da spacchettare.
 * La rarità dipende dal voto, l'XP accumulato fa salire di livello.
 */
enum class Rarita(
    val label: String,
    /** ARGB */
    val primario: Long,
    val secondario: Long,
    val xp: Int,
    val emoji: String,
) {
    LEGGENDA("Leggendaria", 0xFFFFD60AL, 0xFFFF9F0AL, 120, "👑"),
    EPICA("Epica", 0xFFBF5AF2L, 0xFF7C4DFFL, 80, "💎"),
    RARA("Rara", 0xFF0A84FFL, 0xFF64D2FFL, 50, "⭐"),
    NON_COMUNE("Non comune", 0xFF30D158L, 0xFF63E6BEL, 30, "🍀"),
    COMUNE("Comune", 0xFF8E8E93L, 0xFFAEAEB2L, 15, "📘"),
    RECUPERO("Da recuperare", 0xFFFF453AL, 0xFFFF375FL, 10, "🔥");

    companion object {
        fun di(voto: Double?): Rarita = when {
            voto == null -> COMUNE
            voto >= 10.0 -> LEGGENDA
            voto >= 9.0 -> EPICA
            voto >= 8.0 -> RARA
            voto >= 7.0 -> NON_COMUNE
            voto >= 6.0 -> COMUNE
            else -> RECUPERO
        }
    }
}

data class CartaVoto(
    val voto: Voto,
    val chiave: String,
    val rarita: Rarita,
) {
    val numero: Double? get() = voto.numero
    val materia: String get() = voto.desMateria.ifBlank { "Materia" }
    val prova: String get() = voto.descrizioneProva.ifBlank { voto.descrizioneVoto }
}

object Carte {

    /** Chiave stabile: uguale per lo stesso voto anche dopo un refresh della dashboard. */
    fun chiave(v: Voto): String = buildString {
        append(v.data)
        append('|').append(v.desMateria)
        append('|').append(v.descrizioneProva)
        append('|').append(v.descrizioneVoto)
        append('|').append(v.numero ?: v.testo)
        append('|').append(v.docente)
    }

    fun di(v: Voto): CartaVoto = CartaVoto(v, chiave(v), Rarita.di(v.numero))

    /** Tutte le carte, dalla più recente. Deduplicate per chiave. */
    fun daVoti(voti: List<Voto>): List<CartaVoto> {
        val viste = HashSet<String>(voti.size)
        val out = ArrayList<CartaVoto>(voti.size)
        voti.sortedByDescending { it.data }.forEach { v ->
            val c = di(v)
            if (viste.add(c.chiave)) out += c
        }
        return out
    }

    fun xp(carte: List<CartaVoto>, aperte: Set<String>): Int =
        carte.filter { it.chiave in aperte }.sumOf { it.rarita.xp }

    fun raritaPiuAlta(carte: List<CartaVoto>, aperte: Set<String>): Rarita? =
        carte.filter { it.chiave in aperte }
            .maxByOrNull { it.rarita.xp }
            ?.rarita

    fun nonAperte(carte: List<CartaVoto>, aperte: Set<String>): List<CartaVoto> =
        carte.filter { it.chiave !in aperte }

    fun aperte(carte: List<CartaVoto>, aperte: Set<String>): List<CartaVoto> =
        carte.filter { it.chiave in aperte }

    fun percentualeCompletamento(carte: List<CartaVoto>, aperte: Set<String>): Float =
        if (carte.isEmpty()) 1f else carte.count { it.chiave in aperte }.toFloat() / carte.size
}
