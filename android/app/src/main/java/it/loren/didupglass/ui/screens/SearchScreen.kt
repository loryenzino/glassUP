package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Carte
import it.loren.didupglass.core.Ricerca
import it.loren.didupglass.core.RisultatoRicerca
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.TipoRicerca
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.AppleSearchField
import it.loren.didupglass.ui.ArtCard
import it.loren.didupglass.ui.CategoryTile
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.GradeArt
import it.loren.didupglass.ui.PackArt
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.plurale
import it.loren.didupglass.ui.Shelf
import it.loren.didupglass.ui.appleCardSubtitle
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.pressable

/**
 * "Cerca": ricerca globale in stile Apple Music con riquadri categoria,
 * suggerimenti per materia e risultati divisi per tipo.
 */
@Composable
fun SearchScreen(
    sessione: Sessione,
    settings: UiSettings,
    onOpenCarta: (CartaVoto) -> Unit,
) {
    val dash = sessione.dashboard
    var query by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }

    val tutti = remember(dash) { Ricerca.tutti(dash) }
    val conteggi = remember(tutti) { tutti.groupingBy { it.tipo }.eachCount() }
    val materie = remember(dash) {
        dash.voti.map { it.desMateria }.filter { it.isNotBlank() }.distinct().take(12)
    }
    val carte = remember(dash.voti) { Carte.daVoti(dash.voti) }
    val mappaCarte = remember(carte) { carte.associateBy { it.chiave } }
    val tipoFiltro = filtro?.let { name -> runCatching { TipoRicerca.valueOf(name) }.getOrNull() }

    val risultati: List<RisultatoRicerca> = remember(tutti, query, tipoFiltro) {
        when {
            query.trim().length >= 2 -> {
                val base = if (query.trim().equals(tipoFiltro?.label, true)) tutti else tutti.filter { r ->
                    r.titolo.contains(query.trim(), true) ||
                        r.sottotitolo.contains(query.trim(), true) ||
                        r.data.contains(query.trim(), true)
                }
                if (tipoFiltro == null) base.sortedWith(
                    compareByDescending<RisultatoRicerca> { it.tipo == TipoRicerca.VOTO }
                        .thenBy { it.tipo.ordinal }
                ) else base.filter { it.tipo == tipoFiltro }
            }
            tipoFiltro != null -> tutti.filter { it.tipo == tipoFiltro }
            else -> emptyList()
        }
    }

    AppleScreen(
        title = "Cerca",
        subtitle = "${plurale(tutti.size, "elemento", "elementi")} tra voti, compiti, bacheca e diario",
    ) {
        item(key = "search") {
            AppleSearchField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.isNotBlank()) filtro = null
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                placeholder = "Voti, materie, compiti, docenti…",
            )
        }

        if (query.isNotBlank() && query.trim().length < 2) {
            item(key = "short") {
                Text(
                    "Scrivi almeno 2 caratteri",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                )
            }
        }

        if (query.isBlank() && tipoFiltro == null) {
            item(key = "categorie_header") { SectionHeader(title = "Esplora") }
            val categorie = listOf(
                TipoRicerca.VOTO, TipoRicerca.COMPITO, TipoRicerca.BACHECA,
                TipoRicerca.LEZIONE, TipoRicerca.PRESENZA, TipoRicerca.DOCENTE,
            ).filter { (conteggi[it] ?: 0) > 0 }
            items(categorie.chunked(2), key = { row -> row.joinToString("|") { it.name } }) { riga ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    riga.forEach { tipo ->
                        CategoryTile(
                            title = "${tipo.label} · ${conteggi[tipo] ?: 0}",
                            emoji = tipo.emoji,
                            color = Color(tipo.colore.toInt()),
                            modifier = Modifier.weight(1f),
                            onClick = { filtro = tipo.name },
                        )
                    }
                    if (riga.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            if (materie.isNotEmpty()) {
                item(key = "materie_header") { SectionHeader(title = "Cerca per materia") }
                item(key = "materie") {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        materie.forEach { materia ->
                            GlassChip(materia, query.equals(materia, true)) { query = materia }
                        }
                    }
                }
            }

            if (carte.isNotEmpty()) {
                item(key = "recenti_header") { SectionHeader(title = "In evidenza") }
                item(key = "recenti") {
                    Shelf(items = carte.take(8), key = { it.chiave }) { carta ->
                        ArtCard(
                            title = carta.materia,
                            subtitle = formatData(carta.voto.data),
                            badge = if (carta.rarita == it.loren.didupglass.core.Rarita.LEGGENDA) "TOP" else null,
                            badgeColor = Color(carta.rarita.primario.toInt()),
                            onClick = { onOpenCarta(carta) },
                        ) {
                            GradeArt(carta, !settings.nascondiVoti, Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }

        if (tipoFiltro != null) {
            item(key = "filtro_header") {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${tipoFiltro.label} · ${risultati.size}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "Mostra tutto",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = it.loren.didupglass.ui.LocalAccent.current,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .pressable(scaleDown = 0.92f) {
                                filtro = null
                                query = ""
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        if (risultati.isNotEmpty()) {
            item(key = "risultati_header") {
                SectionHeader(
                    title = when {
                        query.isNotBlank() -> "Risultati"
                        tipoFiltro != null -> tipoFiltro.label
                        else -> "Risultati"
                    },
                )
            }
            items(risultati, key = { it.tipo.name + it.chiave }) { r ->
                RisultatoRow(r) {
                    if (r.tipo == TipoRicerca.VOTO) {
                        mappaCarte[r.chiave]?.let(onOpenCarta)
                    }
                }
            }
        } else if (query.trim().length >= 2 || tipoFiltro != null) {
            item(key = "empty") {
                AppleEmpty("Nessun risultato per “${query.ifBlank { tipoFiltro?.label.orEmpty() }}”.", Icons.Rounded.Search)
            }
        }

        item(key = "spazio") { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun RisultatoRow(r: RisultatoRicerca, onClick: () -> Unit) {
    val colore = Color(r.tipo.colore.toInt())
    Row(
        Modifier
            .fillMaxWidth()
            .pressable(scaleDown = 0.99f, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colore.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(r.tipo.emoji, fontSize = 19.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                r.titolo,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (r.sottotitolo.isNotBlank() || r.data.isNotBlank()) {
                Text(
                    listOfNotNull(
                        r.sottotitolo.ifBlank { null },
                        r.data.ifBlank { null },
                    ).joinToString(" · "),
                    style = appleCardSubtitle(),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            r.tipo.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = colore,
            maxLines = 1,
        )
    }
}
