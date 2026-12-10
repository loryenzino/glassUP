package it.loren.didupglass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Carte
import it.loren.didupglass.core.Compito
import it.loren.didupglass.core.EventoAgenda
import it.loren.didupglass.core.ProgressoState
import it.loren.didupglass.core.RegistroLezione
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.Stats
import it.loren.didupglass.core.TipoEvento
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.timeline
import it.loren.didupglass.ui.AnimatedNumber
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleIconButton
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.ArtCard
import it.loren.didupglass.ui.CategoryTile
import it.loren.didupglass.ui.GradeArt
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.MusicRow
import it.loren.didupglass.ui.PackArt
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.Shelf
import it.loren.didupglass.ui.appleCardTitle
import it.loren.didupglass.ui.blend
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.formatMedia
import it.loren.didupglass.ui.pressable
import it.loren.didupglass.ui.saluto
import java.time.LocalDate

/**
 * "Scopri": la home in stile Apple Music.
 *
 * Grande media in evidenza, scaffali di carte da aprire e ultimi voti,
 * scorciatoie a quadretti, agenda dei prossimi giorni e compiti.
 */
@Composable
fun HomeScreen(
    sessione: Sessione,
    settings: UiSettings,
    progresso: ProgressoState,
    onRefresh: () -> Unit,
    onSettings: () -> Unit,
    onOpenTab: (Int) -> Unit,
    onOpenTools: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenHomework: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenBoard: () -> Unit,
    onOpenPacks: (List<CartaVoto>, Int) -> Unit,
    onOpenCard: (CartaVoto) -> Unit,
) {
    val dash = sessione.dashboard
    val accent = LocalAccent.current
    val oggi = LocalDate.now()

    val carte = remember(dash.voti) { Carte.daVoti(dash.voti) }
    val aperte = remember(carte, progresso.carteAperte) {
        carte.count { it.chiave in progresso.carteAperte }
    }
    val chiuse = remember(carte, progresso.carteAperte) {
        carte.filter { it.chiave !in progresso.carteAperte }
    }
    val mediaVera = remember(dash, settings.mediaDelleMedie) {
        Stats.media(
            dash.voti,
            delleMedie = settings.mediaDelleMedie,
            materie = dash.listaMaterie,
            ufficiale = if (settings.mediaDelleMedie) dash.mediaGenerale else null,
        )
    }
    val media = if (settings.mediaFinta) settings.mediaFintaValore.toDouble() else mediaVera
    val insufficienze = remember(dash.voti) { Stats.contaInsufficienze(dash.voti) }
    val materie = remember(dash.voti) { dash.voti.map { it.desMateria }.filter { it.isNotBlank() }.distinct().size }
    val prossimi = remember(dash) {
        dash.timeline()
            .filter { it.giorno != null && !it.giorno!!.isBefore(oggi) && it.giorno!!.isBefore(oggi.plusDays(3)) }
            .sortedBy { it.giorno ?: LocalDate.MAX }
            .take(6)
    }
    val compiti = remember(dash) { dash.compiti.take(5) }
    val note = remember(dash) { dash.noteDisciplinari.take(2) }

    AppleScreen(
        title = saluto(),
        subtitle = settings.soprannome.ifBlank { sessione.profilo.nomeCompleto.ifBlank { "Studente" } },
        actions = {
            AppleIconButton(Icons.Rounded.Refresh, "Aggiorna", onClick = onRefresh)
            AppleIconButton(Icons.Rounded.Settings, "Impostazioni", onClick = onSettings)
        },
    ) {
        item(key = "hero") {
            HeroMedia(
                media = media,
                mediaVera = mediaVera,
                finta = settings.mediaFinta,
                nascosta = settings.nascondiMedia,
                voti = dash.voti.size,
                materie = materie,
                insufficienze = insufficienze,
                aperte = aperte,
                totali = carte.size,
                metodo = if (settings.mediaDelleMedie) "Media ufficiale DiDiUP" else "Media di tutti i voti",
                messaggio = Stats.salutoMedia(mediaVera),
                onClick = { onOpenTab(1) },
            )
        }

        if (chiuse.isNotEmpty()) {
            item(key = "pack_header") {
                SectionHeader(
                    title = "Buste da aprire",
                    action = "Apri tutte",
                    onAction = { onOpenPacks(chiuse, 0) },
                )
            }
            item(key = "packs") {
                Shelf(items = chiuse, key = { it.chiave }) { carta ->
                    val i = chiuse.indexOf(carta).coerceAtLeast(0)
                    ArtCard(
                        title = carta.materia,
                        subtitle = "Busta sigillata · ${carta.rarita.label}",
                        badgeColor = Color(carta.rarita.primario.toInt()),
                        onClick = { onOpenPacks(chiuse, i) },
                    ) {
                        PackArt(carta.rarita, Modifier.fillMaxSize())
                    }
                }
            }
        }

        if (carte.isNotEmpty()) {
            item(key = "voti_header") {
                SectionHeader(
                    title = "Ultimi voti",
                    action = "Tutti",
                    onAction = { onOpenTab(1) },
                )
            }
            item(key = "voti_shelf") {
                Shelf(items = carte.take(10), key = { it.chiave }) { carta ->
                    val aperta = carta.chiave in progresso.carteAperte
                    ArtCard(
                        title = carta.materia,
                        subtitle = if (aperta) formatData(carta.voto.data) else "Da spacchettare",
                        badgeColor = Color(carta.rarita.primario.toInt()),
                        onClick = {
                            if (aperta) onOpenCard(carta)
                            else onOpenPacks(chiuse, chiuse.indexOf(carta).coerceAtLeast(0))
                        },
                    ) {
                        if (aperta) GradeArt(carta, !settings.nascondiVoti, Modifier.fillMaxSize())
                        else PackArt(carta.rarita, Modifier.fillMaxSize())
                    }
                }
            }
        }

        item(key = "motiv") {
            MotivationalBanner(
                testo = Stats.motivazionale(oggi.dayOfYear),
                onClick = { onOpenTab(2) },
            )
        }

        item(key = "scorciatoie") { SectionHeader(title = "Scorciatoie") }
        val tiles = listOf(
            Triple("Compiti", "📚", Ios.Orange) to onOpenHomework,
            Triple("Presenze", "🕐", Ios.Red) to onOpenAttendance,
            Triple("Eventi", "📅", Ios.Blue) to onOpenCalendar,
            Triple("Bacheca", "📣", Ios.Purple) to onOpenBoard,
            Triple("Strumenti", "🧮", Ios.Indigo) to onOpenTools,
            Triple("Tutto", "🧭", Ios.Green) to { onOpenTab(3) },
        )
        items(tiles.chunked(2), key = { row -> row.joinToString("|") { it.first.first } }) { riga ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                riga.forEach { (dati, azione) ->
                    CategoryTile(
                        title = dati.first,
                        emoji = dati.second,
                        color = dati.third,
                        modifier = Modifier.weight(1f),
                        onClick = azione,
                    )
                }
                if (riga.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (prossimi.isNotEmpty()) {
            item(key = "oggi_header") { SectionHeader(title = "Oggi e domani", action = "Calendario", onAction = onOpenCalendar) }
            item(key = "oggi") {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    EventoRows(prossimi, accent)
                }
            }
        }

        if (compiti.isNotEmpty()) {
            item(key = "compiti_header") { SectionHeader(title = "Compiti", action = "Apri", onAction = onOpenHomework) }
            item(key = "compiti") {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    compiti.forEach { (lezione, compito) ->
                        MusicRow(
                            title = compito.compito.ifBlank { "Compito" },
                            subtitle = listOfNotNull(
                                lezione.materia.ifBlank { null },
                                compito.dataConsegna.takeIf { it.isNotBlank() }?.let { "consegna ${formatData(it)}" },
                            ).joinToString(" · "),
                            onClick = onOpenHomework,
                            leading = {
                                Box(
                                    Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                        .background(Ios.Orange.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) { Text("📚", fontSize = 20.sp) }
                            },
                        )
                    }
                }
            }
        }

        if (note.isNotEmpty()) {
            item(key = "note_header") { SectionHeader(title = "Note disciplinari") }
            items(note, key = { it.dataNota + it.testo.take(12) }) { nota ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ios.Red.copy(alpha = 0.10f))
                        .padding(13.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text("📝", fontSize = 17.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            nota.testo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            listOfNotNull(
                                formatData(nota.dataNota).ifBlank { null },
                                nota.docente.ifBlank { null },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }

        if (dash.voti.isEmpty()) {
            item(key = "empty") {
                AppleEmpty("Nessun voto ancora: quando ne arriva uno diventa una busta da aprire.", Icons.Rounded.MenuBook)
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(6.dp)) }
    }
}

@Composable
private fun EventoRows(eventi: List<EventoAgenda>, accent: Color) {
    eventi.forEachIndexed { index, e ->
        MusicRow(
            title = e.titolo,
            subtitle = e.dettaglio.take(90).ifBlank { e.tipo.label },
            leading = {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                        .background((if (e.importante) Ios.Red else accent).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) { Text(e.tipo.emoji, fontSize = 19.sp) }
            },
            trailing = {
                Text(
                    formatData(e.data),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                )
            },
        )
        if (index != eventi.lastIndex) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp)
                    .height(0.6.dp)
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.07f))
            )
        }
    }
}

@Composable
private fun HeroMedia(
    media: Double?,
    mediaVera: Double?,
    finta: Boolean,
    nascosta: Boolean,
    voti: Int,
    materie: Int,
    insufficienze: Int,
    aperte: Int,
    totali: Int,
    metodo: String,
    messaggio: String,
    onClick: () -> Unit,
) {
    val accent = LocalAccent.current
    val c1 = if (finta) Ios.Purple else accent
    val c2 = if (finta) Color(0xFF3A2B6B) else Color(0xFF3B0E4F)
    val forma = RoundedCornerShape(24.dp)

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(forma)
            .background(Brush.linearGradient(listOf(c1, c2)))
            .pressable(scaleDown = 0.985f, onClick = onClick)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.05f),
                    radius = size.width * 0.7f,
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.88f, size.height * 0.05f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.height * 0.62f,
                center = Offset(size.width * 0.96f, size.height * 0.88f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.045f),
                radius = size.height * 0.34f,
                center = Offset(size.width * 0.78f, size.height * 0.98f),
            )
        }

        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (finta) "MEDIA FINTA" else metodo.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 1.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.70f),
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (nascosta) {
                Text(
                    "•••",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 54.sp, lineHeight = 58.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f),
                )
            } else {
                AnimatedNumber(
                    value = (media ?: 0.0).toFloat(),
                    decimals = 2,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 54.sp, lineHeight = 58.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                messaggio,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
            )
            if (finta && !nascosta) {
                Text(
                    "La media reale è ${formatMedia(mediaVera)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroStat("$voti", "voti", Modifier.weight(1f))
                HeroStat("$materie", "materie", Modifier.weight(1f))
                HeroStat("$insufficienze", "insuff.", Modifier.weight(1f))
                HeroStat("$aperte/$totali", "buste", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White.copy(alpha = 0.62f),
            maxLines = 1,
        )
    }
}

@Composable
private fun MotivationalBanner(testo: String, onClick: () -> Unit) {
    val accent = LocalAccent.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.16f), blend(accent, Color.Black, 0.55f).copy(alpha = 0.10f))
                )
            )
            .pressable(scaleDown = 0.98f, onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("✨", fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Un pensiero per oggi",
                style = appleCardTitle(),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                testo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.60f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            Icons.Rounded.NotificationsActive,
            null,
            tint = accent,
            modifier = Modifier.size(19.dp),
        )
    }
}

/** Riga compito condivisa con diario e agenda (stile Apple Music). */
@Composable
fun HomeworkRow(lezione: RegistroLezione, compito: Compito) {
    val accent = LocalAccent.current
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Ios.Orange.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) { Text("📚", fontSize = 18.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    compito.compito.ifBlank { "Compito" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    listOfNotNull(
                        lezione.materia.ifBlank { null },
                        compito.dataConsegna.takeIf { it.isNotBlank() }?.let { "consegna ${formatData(it)}" },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                )
            }
            Box(
                Modifier
                    .width(4.dp)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}
