package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Schedule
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
import it.loren.didupglass.core.Dashboard
import it.loren.didupglass.core.EventoAppello
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.StatTile
import it.loren.didupglass.ui.formatDataConGiorno

@Composable
fun AttendanceScreen(sessione: Sessione) {
    val dash = sessione.dashboard
    var filtro by rememberSaveable { mutableStateOf("TUTTI") }

    val eventi = when (filtro) {
        "ASSENZE" -> dash.assenze
        "RITARDI" -> dash.ritardi
        "USCITE" -> dash.uscite
        else -> dash.appello
    }.sortedByDescending { it.dataEvento }

    AppleScreen(
        title = "Presenze",
        subtitle = "Assenze, ritardi e uscite",
    ) {
        item(key = "stat") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatTile("Assenze", dash.assenze.size.toString(), Icons.Rounded.EventBusy, Modifier.weight(1f))
                StatTile("Ritardi", dash.ritardi.size.toString(), Icons.Rounded.Login, Modifier.weight(1f), Color(0xFFFBBF24))
                StatTile("Uscite", dash.uscite.size.toString(), Icons.Rounded.Logout, Modifier.weight(1f), Color(0xFF7DD3FC))
            }
        }

        item(key = "filtri") {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassChip("Tutti", filtro == "TUTTI") { filtro = "TUTTI" }
                GlassChip("Assenze", filtro == "ASSENZE") { filtro = "ASSENZE" }
                GlassChip("Ritardi", filtro == "RITARDI") { filtro = "RITARDI" }
                GlassChip("Uscite", filtro == "USCITE") { filtro = "USCITE" }
            }
        }

        if (eventi.isEmpty()) {
            item(key = "vuoto") { AppleEmpty("Nessun evento registrato.", Icons.Rounded.Schedule) }
        }

        items(eventi, key = { it.codEvento + it.dataEvento }) { evento ->
            Box(Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                EventoRow(evento, dash)
            }
        }
    }
}

@Composable
private fun EventoRow(evento: EventoAppello, dash: Dashboard) {
    val accent = LocalAccent.current
    val (colore, icona) = when {
        evento.isRitardo -> Color(0xFFFBBF24) to Icons.Rounded.Login
        evento.isUscita -> Color(0xFF7DD3FC) to Icons.Rounded.Logout
        else -> Color(0xFFFF8A8A) to Icons.Rounded.EventBusy
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(colore.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icona, null, tint = colore, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        evento.tipo,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (evento.isAssenza) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(
                                    if (evento.isGiustificata) Color(0xFF34D399).copy(alpha = 0.16f)
                                    else Color(0xFFFBBF24).copy(alpha = 0.18f)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                if (evento.isGiustificata) "giustificata" else "da giustificare",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (evento.isGiustificata) Color(0xFF34D399) else Color(0xFFFBBF24),
                            )
                        }
                    }
                }
                Text(
                    formatDataConGiorno(evento.dataEvento),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                )
                if (!evento.descrizione.isNullOrBlank()) {
                    Text(
                        evento.descrizione,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
