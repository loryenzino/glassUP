package it.loren.didupglass.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.EventoAgenda
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.TipoEvento
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.timeline
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.IosDivider
import it.loren.didupglass.ui.IosGroup
import it.loren.didupglass.ui.IosRow
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.plurale
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.formatDataConGiorno
import it.loren.didupglass.ui.softShadow
import it.loren.didupglass.ui.glass
import androidx.compose.ui.platform.LocalDensity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Calendario: tutto quello che è in programma, ordinato dal più vicino. */
@Composable
fun CalendarScreen(
    sessione: Sessione,
    settings: UiSettings,
    onOpenAttendance: () -> Unit,
) {
    val eventi = remember(sessione.dashboard) {
        sessione.dashboard.timeline()
    }
    val oggi = LocalDate.now()
    val futuri = remember(eventi) {
        eventi.filter { it.giorno != null && !it.giorno!!.isBefore(oggi) }
            .sortedBy { it.giorno }
    }
    val oggiCount = futuri.count { it.giorno == oggi }
    val settimana = futuri.count { e -> e.giorno!!.isBefore(oggi.plusDays(7)) }
    val compiti = futuri.count { it.tipo == TipoEvento.COMPITO }
    val daGiustificare = sessione.dashboard.daGiustificare.size
    val prossimo = futuri.firstOrNull()

    AppleScreen(
        title = "Eventi",
        subtitle = "Il tuo calendario scolastico",
    ) {
        item(key = "stat") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStat("Oggi", "$oggiCount", Ios.Orange, Modifier.weight(1f))
                MiniStat("7 giorni", "$settimana", Ios.Blue, Modifier.weight(1f))
                MiniStat("Compiti", "$compiti", Ios.Purple, Modifier.weight(1f))
                MiniStat("Da giust.", "$daGiustificare", Ios.Red, Modifier.weight(1f))
            }
        }

        if (prossimo != null) {
            item(key = "prossimo") {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    ProssimoImpegno(prossimo)
                }
            }
        }

        item(key = "gruppo_prossimi") {
            IosGroup(title = "Prossimi impegni", modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                if (futuri.isEmpty()) {
                    IosRow("Nessun impegno in programma", subtitle = "Goditi un po' di calma")
                } else {
                    futuri.groupBy { e ->
                        val g = e.giorno
                        when {
                            g == oggi -> "Oggi"
                            g == oggi.plusDays(1) -> "Domani"
                            else -> formatDataConGiorno(e.data)
                        }
                    }.toList().forEachIndexed { gruppoIndex, (giorno, lista) ->
                        if (gruppoIndex > 0) {
                            Text(
                                giorno,
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalAccent.current,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 4.dp),
                            )
                        } else {
                            Text(
                                giorno,
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalAccent.current,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 4.dp),
                            )
                        }
                        lista.forEachIndexed { i, e ->
                            IosRow(
                                title = e.titolo,
                                subtitle = e.dettaglio.take(120).ifBlank { e.tipo.label },
                                emoji = e.tipo.emoji,
                            )
                            if (i != lista.lastIndex) IosDivider()
                        }
                    }
                }
            }
        }

        item(key = "presenze_header") { SectionHeader(title = "Presenze") }
        item(key = "presenze_card") {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                GlassCard(Modifier.fillMaxWidth(), padding = 16.dp, onClick = onOpenAttendance) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Assenze, ritardi e uscite",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            "${plurale(sessione.dashboard.assenze.size, "assenza", "assenze")} · ${plurale(sessione.dashboard.ritardi.size, "ritardo", "ritardi")} · ${plurale(sessione.dashboard.uscite.size, "uscita", "uscite")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        )
                    }
                    if (daGiustificare > 0) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = Ios.Red, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = LocalAccent.current, modifier = Modifier.size(22.dp))
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, valore: String, colore: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    val settings = it.loren.didupglass.ui.LocalGlassSettings.current
    Column(
        modifier
            .glass(settings, LocalGlassDark.current, LocalAccent.current, shape)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            valore,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colore,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        )
    }
}

@Composable
private fun ProssimoImpegno(e: EventoAgenda) {    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .softShadow(shape, dark, strong = true)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = if (dark) 0.65f else 0.92f), Color(0xFF5E5CE6)),
                )
            )
            .padding(18.dp),
    ) {
        Text(
            "PROSSIMO IMPEGNO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = coloreSopra(accent).copy(alpha = 0.75f),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            e.titolo,
            style = MaterialTheme.typography.titleLarge,
            color = coloreSopra(accent),
        )
        Text(
            listOfNotNull(
                e.giorno?.let { formatDataConGiorno(e.data) },
                e.dettaglio.take(90).ifBlank { null },
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = coloreSopra(accent).copy(alpha = 0.8f),
        )
    }
}

