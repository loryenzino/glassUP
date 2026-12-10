package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.RegistroLezione
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.ui.EmptyState
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.formatDataConGiorno

private val TAB_AGENDA = listOf("Compiti", "Lezioni", "Promemoria", "Note")

@Composable
fun AgendaScreen(sessione: Sessione) {
    val dash = sessione.dashboard
    var tab by rememberSaveable { mutableStateOf(0) }
    val accent = LocalAccent.current

    val compiti = dash.compiti
    val lezioni = dash.registro.sortedByDescending { it.datGiorno }
    val promemoria = dash.promemoria.sortedByDescending { it.datEvento.ifBlank { it.datGiorno } }
    val note = dash.noteDisciplinari.sortedByDescending { it.dataNota }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Agenda",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TAB_AGENDA.forEachIndexed { index, label ->
                    GlassChip(
                        text = when (index) {
                            0 -> "$label (${compiti.size})"
                            2 -> "$label (${promemoria.size})"
                            else -> label
                        },
                        selected = tab == index,
                    ) { tab = index }
                }
            }
        }

        when (tab) {
            0 -> {
                if (compiti.isEmpty()) item { EmptyState("Nessun compito assegnato.", Icons.Rounded.Assignment) }
                items(compiti) { (lezione, compito) -> HomeworkRow(lezione, compito) }
            }

            1 -> {
                if (lezioni.isEmpty()) item { EmptyState("Nessuna lezione nel registro.", Icons.Rounded.MenuBook) }
                items(lezioni) { lezione -> LezioneCard(lezione) }
            }

            2 -> {
                if (promemoria.isEmpty()) item { EmptyState("Nessun promemoria.", Icons.Rounded.Notifications) }
                items(promemoria) { p ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 15.dp) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .width(4.dp)
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    p.desAnnotazioni.ifBlank { "Promemoria" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    listOfNotNull(
                                        (p.datEvento.ifBlank { p.datGiorno }).takeIf { it.isNotBlank() }?.let { formatData(it) },
                                        p.docente.ifBlank { null },
                                        p.oraInizio.takeIf { it.isNotBlank() },
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                if (note.isEmpty()) item { EmptyState("Nessuna nota disciplinare.", Icons.Rounded.WarningAmber) }
                items(note) { n ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 15.dp) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    n.testo,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    listOfNotNull(
                                        formatData(n.dataNota),
                                        n.docente.ifBlank { null },
                                        n.oraNota.ifBlank { null },
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LezioneCard(lezione: RegistroLezione) {
    val accent = LocalAccent.current
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 15.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    lezione.materia.ifBlank { "Lezione" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    listOfNotNull(
                        formatDataConGiorno(lezione.datGiorno),
                        lezione.ora?.let { "${it}ª ora" },
                        lezione.docente.ifBlank { null },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                )
            }
            if (lezione.compiti.isNotEmpty()) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        "${lezione.compiti.size} compiti",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
        }
        if (!lezione.attivita.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                lezione.attivita!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
