package it.loren.didupglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.Calc
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.Stats
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.Voto
import it.loren.didupglass.ui.AccentButton
import it.loren.didupglass.ui.DetailHeader
import it.loren.didupglass.ui.DividerLine
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.GlassIconButton
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.Ios.Red
import it.loren.didupglass.ui.IosSegmented
import it.loren.didupglass.ui.IosSlider
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark
import it.loren.didupglass.ui.SectionTitle
import it.loren.didupglass.ui.coloreVoto
import it.loren.didupglass.ui.formatMedia
import it.loren.didupglass.ui.formatVoto

private val STRUMENTI = listOf("Calcolatrice", "Sufficienza", "Pagella")

/**
 * Strumenti: calcolatrice, "quanti voti mi servono" e simulatore di pagella.
 */
@Composable
fun ToolsScreen(
    sessione: Sessione,
    settings: UiSettings,
    onClose: () -> Unit,
) {
    var sezione by rememberSaveable { mutableStateOf(0) }
    val voti = sessione.dashboard.voti

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            DetailHeader(title = "Strumenti", onBack = onClose)

            Box(Modifier.padding(horizontal = 18.dp)) {
                IosSegmented(STRUMENTI, sezione) { sezione = it }
            }

            Spacer(Modifier.height(10.dp))

            when (sezione) {
                0 -> Calcolatrice()
                1 -> Sufficienza(voti)
                else -> Pagella(voti)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Calcolatrice
// ---------------------------------------------------------------------------

private val TASTI = listOf(
    listOf("C", "⌫", "(", ")"),
    listOf("7", "8", "9", "÷"),
    listOf("4", "5", "6", "×"),
    listOf("1", "2", "3", "−"),
    listOf("%", "0", ".", "+"),
)

@Composable
private fun Calcolatrice() {
    var espressione by rememberSaveable { mutableStateOf("") }
    var risultato by rememberSaveable { mutableStateOf("") }
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current

    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp).navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlassCard(Modifier.fillMaxWidth(), padding = 20.dp) {
            Text(
                espressione.ifBlank { "0" },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                risultato.ifBlank { " " },
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
            )
        }

        TASTI.forEach { riga ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                riga.forEach { tasto ->
                    val isOperatore = tasto in setOf("÷", "×", "−", "+", "%", "(", ")")
                    val isSpeciale = tasto == "C" || tasto == "⌫"
                    Box(
                        Modifier
                            .weight(1f)
                            .height(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                when {
                                    isSpeciale -> Red.copy(alpha = if (dark) 0.22f else 0.12f)
                                    isOperatore -> accent.copy(alpha = if (dark) 0.26f else 0.14f)
                                    else -> if (dark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.72f)
                                }
                            )
                            .clickable {
                                when (tasto) {
                                    "C" -> { espressione = ""; risultato = "" }
                                    "⌫" -> espressione = espressione.dropLast(1)
                                    "=" -> Unit
                                    else -> {
                                        espressione += tasto
                                        Calc.valuta(espressione)?.let { risultato = Calc.formatta(it) }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            tasto,
                            style = MaterialTheme.typography.titleLarge,
                            color = when {
                                isSpeciale -> Red
                                isOperatore -> accent
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                        )
                    }
                }
            }
        }

        AccentButton("Calcola") {
            val v = Calc.valuta(espressione)
            risultato = if (v == null) "Errore" else Calc.formatta(v)
        }
        Spacer(Modifier.height(90.dp))
    }
}

// ---------------------------------------------------------------------------
// Sufficienza
// ---------------------------------------------------------------------------

@Composable
private fun Sufficienza(voti: List<Voto>) {
    val accent = LocalAccent.current
    val perMateria = remember(voti) { Stats.mediaPerMateria(voti) }
    val materie = remember(perMateria) { listOf("Generale") + perMateria.keys }
    var materia by remember { mutableStateOf(materie.firstOrNull() ?: "Generale") }
    var obiettivo by remember { mutableFloatStateOf(6f) }

    val votiMateria = remember(voti, materia) {
        if (materia == "Generale") voti.filter { !it.faMenoMedia }
        else voti.filter { (it.desMateria.ifBlank { "Altro" }) == materia && !it.faMenoMedia }
    }
    val valori = remember(votiMateria) { votiMateria.mapNotNull { it.numero } }
    val somma = valori.sum()
    val n = valori.size
    val media = if (n == 0) null else somma / n
    val servono = remember(somma, n, obiettivo) { Stats.quantiServono(somma, n, obiettivo.toDouble()) }

    LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp, end = 18.dp, top = 4.dp, bottom = 120.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 18.dp) {
                Text(
                    "Materia",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    materie.forEach { m ->
                        GlassChip(m, m == materia) { materia = m }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Media attuale",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        )
                        Text(
                            formatMedia(media),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = coloreVoto(media, accent),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "$n voti",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        )
                        Text(
                            if (media != null && media >= obiettivo) "Già sufficiente" else "Da recuperare",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (media != null && media >= obiettivo) Color(0xFF34D399) else Red,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Obiettivo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        formatVoto(obiettivo.toDouble()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
                IosSlider(obiettivo, { obiettivo = it }, 6f..9f)
            }
        }

        item { SectionTitle("Quanti voti servono") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 6.dp) {
                val ideale = servono.entries
                    .filter { it.value != null && it.value!! > 0 }
                    .minByOrNull { it.value!! }
                if (media != null && media >= obiettivo) {
                    Text(
                        "Sei già sopra l'obiettivo: mantieni la media e respira.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF34D399),
                        modifier = Modifier.padding(14.dp),
                    )
                } else {
                    listOf(6, 7, 8, 9, 10).forEachIndexed { index, voto ->
                        val quanti = servono[voto]
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(coloreVoto(voto.toDouble(), accent).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$voto",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = coloreVoto(voto.toDouble(), accent),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    when {
                                        quanti == null -> "Non basta"
                                        quanti == 0 -> "Già sufficiente"
                                        quanti == 1 -> "1 voto da $voto"
                                        else -> "$quanti voti da $voto"
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    when {
                                        quanti == null -> "Servirebbe un miracolo (o un 10)"
                                        voto == ideale?.key -> "La strada più corta"
                                        else -> "Per arrivare a ${formatVoto(obiettivo.toDouble())}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (voto == ideale?.key) accent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                )
                            }
                        }
                        if (index != 4) DividerLine()
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 16.dp) {
                Text(
                    "Come si calcola",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "La media è (somma voti + voti nuovi) / (numero voti + voti nuovi). " +
                        "L'app trova il numero minimo di voti di ogni tipo per raggiungere l'obiettivo. " +
                        "I voti che non fanno media vengono esclusi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Pagella
// ---------------------------------------------------------------------------

@Composable
private fun Pagella(voti: List<Voto>) {
    val accent = LocalAccent.current
    val perMateria = remember(voti) { Stats.mediaPerMateria(voti) }
    val media = Stats.mediaPagella(voti)
    val voto = Stats.votoPagella(voti)

    LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp, end = 18.dp, top = 4.dp, bottom = 120.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 20.dp) {
                Text(
                    "VOTO PROPOSTO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        voto?.toString() ?: "—",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = if ((voto ?: 0) >= 6) accent else Red,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "su 10",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Media",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        )
                        Text(
                            formatMedia(media),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Arrotondamento: sotto ,50 si scende, da ,50 in su si sale. " +
                        "La media di pagella è la media delle medie di materia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                )
            }
        }

        item { SectionTitle("Medie per materia") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 6.dp) {
                val voci = perMateria.toList()
                if (voci.isEmpty()) {
                    Text(
                        "Nessun voto disponibile.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    voci.forEachIndexed { index, (materia, m) ->
                        val arrotondato = Stats.arrotondaPagella(m)
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    materia,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    "media ${formatMedia(m)} → ${arrotondato}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                )
                            }
                            Text(
                                "$arrotondato",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = coloreVoto(arrotondato.toDouble(), accent),
                            )
                        }
                        if (index != voci.lastIndex) DividerLine()
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), padding = 16.dp) {
                Text(
                    "Nota",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "È una simulazione: la pagella vera dipende anche da condotta, " +
                        "crediti e decisioni del consiglio di classe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    lineHeight = 17.sp,
                )
            }
        }
    }
}
