package it.loren.didupglass.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.TipoEvento
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.timeline
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.IosDivider
import it.loren.didupglass.ui.IosGroup
import it.loren.didupglass.ui.IosRow
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.plurale
import it.loren.didupglass.ui.formatDataConGiorno
import it.loren.didupglass.ui.parseDataOrNull
import java.time.LocalDate

/**
 * "Tutto": l'unica pagina in cui scorri la vita scolastica dall'alto in basso.
 * Voti, compiti, assenze, uscite, circolari, note e pagamenti, con filtri.
 */
@Composable
fun TimelineScreen(
    sessione: Sessione,
    settings: UiSettings,
) {
    var filtro by remember { mutableStateOf<TipoEvento?>(null) }
    val eventi = remember(sessione.dashboard, settings.nascondiVoti) {
        sessione.dashboard.timeline().filter { e ->
            !(settings.nascondiVoti && e.tipo == TipoEvento.VOTO)
        }
    }
    val filtrati = remember(eventi, filtro) {
        if (filtro == null) eventi else eventi.filter { it.tipo == filtro }
    }

    val oggi = LocalDate.now()
    val futuri = filtrati.filter { it.giorno != null && !it.giorno!!.isBefore(oggi) }
        .sortedBy { it.giorno }
    val passati = filtrati.filter { it.giorno == null || it.giorno!!.isBefore(oggi) }

    AppleScreen(
        title = "Tutto",
        subtitle = "${plurale(eventi.size, "evento", "eventi")} · voti, compiti, presenze, pagamenti",
    ) {
        item(key = "filtri") {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassChip("Tutti", filtro == null) { filtro = null }
                TipoEvento.values().forEach { tipo ->
                    GlassChip("${tipo.emoji} ${tipo.label}", filtro == tipo) {
                        filtro = if (filtro == tipo) null else tipo
                    }
                }
            }
        }

        if (filtrati.isEmpty()) {
            item(key = "vuoto") { AppleEmpty("Niente da mostrare con questo filtro.", Icons.Rounded.Timeline) }
        }

        if (futuri.isNotEmpty()) {
            item(key = "futuri_header") { SectionHeader(title = "In arrivo") }
            items(raggruppa(futuri), key = { "f_" + it.first }) { (titolo, lista) ->
                GruppoEventi(titolo, lista)
            }
        }

        if (passati.isNotEmpty()) {
            item(key = "passati_header") { SectionHeader(title = "Recenti") }
            items(raggruppa(passati), key = { "p_" + it.first }) { (titolo, lista) ->
                GruppoEventi(titolo, lista)
            }
        }
    }
}

@Composable
private fun GruppoEventi(titolo: String, eventi: List<it.loren.didupglass.core.EventoAgenda>) {
    IosGroup(title = titolo, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        eventi.forEachIndexed { index, e ->
            IosRow(
                title = e.titolo,
                subtitle = e.dettaglio.take(140).ifBlank { e.tipo.label },
                emoji = e.tipo.emoji,
                iconTint = if (e.importante) it.loren.didupglass.ui.Ios.Red else it.loren.didupglass.ui.LocalAccent.current,
            )
            if (index != eventi.lastIndex) IosDivider()
        }
    }
}

private fun raggruppa(eventi: List<it.loren.didupglass.core.EventoAgenda>):
    List<Pair<String, List<it.loren.didupglass.core.EventoAgenda>>> {
    val oggi = LocalDate.now()
    return eventi.groupBy { e ->
        val d = e.giorno
        when {
            d == null -> "Senza data"
            d == oggi -> "Oggi"
            d == oggi.plusDays(1) -> "Domani"
            d == oggi.minusDays(1) -> "Ieri"
            else -> formatDataConGiorno(e.data)
        }
    }.toList()
}
