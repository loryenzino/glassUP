package it.loren.didupglass.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MenuBook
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.Compito
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.ui.DetailHeader
import it.loren.didupglass.ui.EmptyState
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassIconButton
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.IosDivider
import it.loren.didupglass.ui.IosGroup
import it.loren.didupglass.ui.IosRow
import it.loren.didupglass.ui.IosSegmented
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.formatDataConGiorno
import java.time.LocalDate

/** Compiti: sia il diario della classe sia i compiti divisi per materia. */
@Composable
fun HomeworkScreen(
    sessione: Sessione,
    onClose: () -> Unit,
) {
    var sezione by rememberSaveable { mutableStateOf(0) }
    val dash = sessione.dashboard
    val oggi = LocalDate.now()

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        DetailHeader(title = "Compiti", onBack = onClose)

        Box(Modifier.padding(horizontal = 18.dp)) {
            IosSegmented(listOf("Per materia", "Diario"), sezione) { sezione = it }
        }
        Spacer(Modifier.height(10.dp))

        if (sezione == 0) {
            val perMateria = remember(dash) {
                dash.compiti.groupBy { it.first.materia.ifBlank { "Altro" } }.toList()
                    .sortedBy { it.first }
            }
            if (perMateria.isEmpty()) {
                Box(Modifier.padding(18.dp)) {
                    EmptyState("Nessun compito assegnato.", Icons.Rounded.MenuBook)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(perMateria) { (materia, lista) ->
                        IosGroup(title = materia.ifBlank { "Altro" }) {
                            lista.sortedBy { it.second.dataConsegna }.forEachIndexed { index, (lezione, compito) ->
                                val inRitardo = compito.dataConsegna.isNotBlank() &&
                                    (it.loren.didupglass.ui.parseDataOrNull(compito.dataConsegna)?.isBefore(oggi) == true)
                                IosRow(
                                    title = compito.compito.ifBlank { "Compito" },
                                    subtitle = if (compito.dataConsegna.isBlank()) "Senza scadenza"
                                    else "Consegna ${formatData(compito.dataConsegna)}",
                                    emoji = if (inRitardo) "⚠️" else "📚",
                                    iconTint = if (inRitardo) Ios.Red else LocalAccent.current,
                                )
                                if (index != lista.lastIndex) IosDivider()
                            }
                        }
                    }
                }
            }
        } else {
            val lezioni = remember(dash) { dash.registro.sortedByDescending { it.datGiorno } }
            if (lezioni.isEmpty()) {
                Box(Modifier.padding(18.dp)) {
                    EmptyState("Il diario è vuoto.", Icons.Rounded.MenuBook)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(lezioni) { lezione ->
                        GlassCard(Modifier.fillMaxWidth(), padding = 16.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        lezione.materia.ifBlank { "Lezione" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        listOfNotNull(
                                            formatDataConGiorno(lezione.datGiorno.takeIf { it.isNotBlank() } ?: lezione.datEvento),
                                            lezione.docente.ifBlank { null },
                                            lezione.ora?.let { "${it}ª ora" },
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                    )
                                }
                            }
                            if (!lezione.attivita.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    lezione.attivita,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                )
                            }
                            if (lezione.compiti.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                lezione.compiti.forEach { compito: Compito ->
                                    Text(
                                        "• ${compito.compito}" +
                                            if (compito.dataConsegna.isNotBlank()) " (${formatData(compito.dataConsegna)})" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LocalAccent.current,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
