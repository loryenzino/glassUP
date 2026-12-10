package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.ComunicazioneBacheca
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.Badge
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.formatData

@Composable
fun BoardScreen(sessione: Sessione) {
    val accent = LocalAccent.current
    val comunicazioni = sessione.dashboard.bacheca
        .sortedWith(compareByDescending<ComunicazioneBacheca> { it.daLeggere }.thenByDescending { it.dataEvento })

    AppleScreen(
        title = "Bacheca",
        subtitle = "Comunicazioni e circolari",
        actions = {
            val daLeggere = sessione.dashboard.bachecaDaLeggere.size
            if (daLeggere > 0) Badge("$daLeggere da leggere", accent)
        },
    ) {
        if (comunicazioni.isEmpty()) {
            item(key = "vuoto") { AppleEmpty("Nessuna comunicazione in bacheca.", Icons.Rounded.Campaign) }
        }

        items(comunicazioni, key = { it.pk.ifBlank { it.dataEvento + it.messaggio.take(24) } }) { com ->
            Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                ComunicazioneCard(com)
            }
        }
    }
}

@Composable
private fun ComunicazioneCard(com: ComunicazioneBacheca) {
    val accent = LocalAccent.current
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Campaign, null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    com.autore.ifBlank { "Scuola" },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    listOfNotNull(
                        formatData(com.dataEvento),
                        com.categoria.ifBlank { null },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                )
            }
            if (com.daLeggere) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFFBBF24).copy(alpha = 0.18f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        "da leggere",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFBBF24),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            com.messaggio,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
        )

        if (com.listaAllegati.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            com.listaAllegati.forEach { a ->
                Row(
                    Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.AttachFile,
                        null,
                        tint = accent.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        a.nomeFile.ifBlank { "Allegato" },
                        style = MaterialTheme.typography.labelMedium,
                        color = accent.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}
