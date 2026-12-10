package it.loren.didupglass.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.Stats
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.Voto
import it.loren.didupglass.ui.AnimatedNumber
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleIconButton
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.DetailHeader
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.GradeBadge
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark
import it.loren.didupglass.ui.MusicRow
import it.loren.didupglass.ui.ProgressRing
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.appleCardSubtitle
import it.loren.didupglass.ui.appleCardTitle
import it.loren.didupglass.ui.appleSection
import it.loren.didupglass.ui.blend
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.coloreVoto
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.formatMedia
import it.loren.didupglass.ui.formatVoto
import it.loren.didupglass.ui.plurale
import it.loren.didupglass.ui.pressable

/**
 * "Voti": libreria in stile Apple Music.
 * Media in evidenza, materie come copertine, elenco completo dei voti.
 */
@Composable
fun GradesScreen(
    sessione: Sessione,
    settings: UiSettings,
    onOpenTools: () -> Unit,
    onSettingsChange: ((UiSettings) -> UiSettings) -> Unit,
    onOpenCarta: (CartaVoto) -> Unit,
) {
    val dash = sessione.dashboard
    val accent = LocalAccent.current
    var periodo by remember { mutableStateOf("TUTTI") }
    var materiaAperta by remember { mutableStateOf<String?>(null) }

    val voti = remember(dash, periodo) {
        if (periodo == "TUTTI") dash.voti else dash.voti.filter { it.pkPeriodo == periodo }
    }
    val mediaUfficiale = if (periodo == "TUTTI" && settings.mediaDelleMedie) dash.mediaGenerale else null
    val mediaVera = remember(voti, settings.mediaDelleMedie, mediaUfficiale, dash.listaMaterie) {
        Stats.media(
            voti,
            delleMedie = settings.mediaDelleMedie,
            materie = dash.listaMaterie,
            ufficiale = mediaUfficiale,
        )
    }
    val media = if (settings.mediaFinta) settings.mediaFintaValore.toDouble() else mediaVera
    val gruppi = remember(voti) {
        voti.groupBy { it.desMateria.ifBlank { "Altro" } }.toList()
            .sortedBy { it.first.lowercase() }
    }
    val medie = remember(voti) { Stats.mediaPerMateria(voti) }
    val insufficienze = remember(voti) { Stats.contaInsufficienze(voti) }
    val ordinati = remember(voti) { voti.sortedByDescending { it.data } }

    Box(Modifier.fillMaxSize()) {
        AppleScreen(
            title = "Voti",
            subtitle = "${plurale(voti.size, "voto", "voti")} · ${plurale(gruppi.size, "materia", "materie")} · ${plurale(insufficienze, "insufficienza", "insufficienze")}",
            actions = {
                AppleIconButton(Icons.Rounded.Calculate, "Strumenti", onClick = onOpenTools)
            },
        ) {
            item(key = "media") {
                MediaHero(
                    media = media,
                    mediaVera = mediaVera,
                    finta = settings.mediaFinta,
                    nascosta = settings.nascondiMedia,
                    voti = voti.size,
                    insufficienze = insufficienze,
                    metodo = if (settings.mediaDelleMedie) "Media ufficiale DiDiUP" else "Media di tutti i voti",
                    messaggio = Stats.salutoMedia(mediaVera),
                )
            }

            item(key = "privacy") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlassChip("Media finta", settings.mediaFinta) {
                        onSettingsChange { it.copy(mediaFinta = !it.mediaFinta) }
                    }
                    GlassChip("Nascondi voti", settings.nascondiVoti) {
                        onSettingsChange { it.copy(nascondiVoti = !it.nascondiVoti) }
                    }
                    GlassChip("Nascondi media", settings.nascondiMedia) {
                        onSettingsChange { it.copy(nascondiMedia = !it.nascondiMedia) }
                    }
                    GlassChip("Strumenti", false) { onOpenTools() }
                }
            }

            if (dash.listaPeriodi.isNotEmpty()) {
                item(key = "periodi") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassChip("Tutti", periodo == "TUTTI") { periodo = "TUTTI" }
                        dash.listaPeriodi.forEach { p ->
                            val label = p.descrizione.ifBlank { p.codPeriodo }
                            GlassChip(label, periodo == p.pkPeriodo) { periodo = p.pkPeriodo }
                        }
                    }
                }
            }

            if (voti.isEmpty()) {
                item(key = "empty") {
                    AppleEmpty("Nessun voto in questo periodo.", Icons.Rounded.Assessment)
                }
            } else {
                item(key = "materie_header") {
                    SectionHeader(title = "Materie", action = "Strumenti", onAction = onOpenTools)
                }
                items(gruppi.chunked(2), key = { row -> row.joinToString("|") { it.first } }) { riga ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        riga.forEach { (materia, lista) ->
                            MateriaCover(
                                materia = materia,
                                voti = lista,
                                media = medie[materia],
                                nascondi = settings.nascondiVoti,
                                modifier = Modifier.weight(1f),
                                onClick = { materiaAperta = materia },
                            )
                        }
                        if (riga.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item(key = "tutti_header") {
                    SectionHeader(title = "Tutti i voti", action = "${ordinati.size}")
                }
                items(ordinati, key = { it.data + it.desMateria + it.descrizioneProva + (it.numero ?: 0.0) }) { voto ->
                    VotoMusicRow(voto, settings.nascondiVoti, onOpenCarta)
                }
            }

            item(key = "spazio") { Spacer(Modifier.height(10.dp)) }
        }

        AnimatedVisibility(
            visible = materiaAperta != null,
            enter = fadeIn() + slideInVertically { it / 10 } + scaleIn(initialScale = 0.98f),
            exit = fadeOut(),
        ) {
            val materia = materiaAperta
            if (materia != null) {
                MateriaDetail(
                    materia = materia,
                    voti = gruppi.firstOrNull { it.first == materia }?.second ?: emptyList(),
                    media = medie[materia],
                    nascondi = settings.nascondiVoti,
                    mostraCommenti = !settings.nascondiVoti,
                    onOpenCarta = onOpenCarta,
                    onClose = { materiaAperta = null },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Media in evidenza
// ---------------------------------------------------------------------------

@Composable
private fun MediaHero(
    media: Double?,
    mediaVera: Double?,
    finta: Boolean,
    nascosta: Boolean,
    voti: Int,
    insufficienze: Int,
    metodo: String,
    messaggio: String,
) {
    val accent = LocalAccent.current
    val c1 = if (finta) Ios.Purple else accent
    val c2 = if (finta) Color(0xFF2A1B52) else Color(0xFF2B0716)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(c1, c2)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.0f),
                    radius = size.width * 0.8f,
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.85f, 0f),
            )
        }
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (finta) "MEDIA FINTA" else metodo.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 1.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.68f),
                )
                if (nascosta) {
                    Text(
                        "•••",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                } else {
                    AnimatedNumber(
                        value = (media ?: 0.0).toFloat(),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    messaggio,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f),
                )
                if (finta && !nascosta) {
                    Text(
                        "Reale: ${formatMedia(mediaVera)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    ProgressRing(
                        progress = ((media ?: 0.0) / 10.0).toFloat().coerceIn(0f, 1f),
                        modifier = Modifier.fillMaxSize(),
                        color = Color.White,
                        track = Color.White.copy(alpha = 0.18f),
                        stroke = 6f,
                    )
                    Text(
                        if (nascosta) "•••" else formatMedia(media),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "$voti voti · $insufficienze insuff.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color.White.copy(alpha = 0.62f),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Copertina materia
// ---------------------------------------------------------------------------

@Composable
private fun MateriaCover(
    materia: String,
    voti: List<Voto>,
    media: Double?,
    nascondi: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val accent = LocalAccent.current
    val base = coloreVoto(media, accent)
    val c2 = blend(base, Color(0xFF14141A), 0.66f)
    Column(modifier.pressable(scaleDown = 0.95f, onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(base, c2)))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.12f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.8f, size.height * 0.12f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.88f, size.height * 0.94f),
                )
            }
            Column(Modifier.fillMaxSize().padding(11.dp)) {
                Text(
                    plurale(voti.size, "VOTO", "VOTI"),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.7.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (nascondi) "•••" else formatMedia(media),
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp, lineHeight = 36.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    materia,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            materia,
            style = appleCardTitle(),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (nascondi) "media •••" else "media ${formatMedia(media)} · ${voti.size} prove",
            style = appleCardSubtitle(),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VotoMusicRow(voto: Voto, nascondi: Boolean, onOpenCarta: (CartaVoto) -> Unit) {
    val accent = LocalAccent.current
    val haptics = it.loren.didupglass.ui.LocalHaptics.current
    val commento = if (nascondi) null else (Stats.rimprovero(voto) ?: Stats.complimento(voto))
    MusicRow(
        title = voto.desMateria.ifBlank { "Materia" },
        subtitle = listOfNotNull(
            voto.descrizioneProva.ifBlank { voto.descrizioneVoto }.ifBlank { null },
            formatData(voto.data).ifBlank { null },
            commento,
        ).joinToString(" · "),
        onClick = {
            haptics(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            onOpenCarta(it.loren.didupglass.core.Carte.di(voto))
        },
        leading = {
            GradeBadge(voto, Modifier.size(44.dp), mostraVoto = !nascondi, size = 44)
        },
        trailing = {
            if (voto.faMenoMedia) {
                Text(
                    "no media",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
                )
            }
        },
    )
}

// ---------------------------------------------------------------------------
// Dettaglio materia
// ---------------------------------------------------------------------------

@Composable
private fun MateriaDetail(
    materia: String,
    voti: List<Voto>,
    media: Double?,
    nascondi: Boolean,
    mostraCommenti: Boolean,
    onOpenCarta: (CartaVoto) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val base = coloreVoto(media, accent)

    Box(
        Modifier
            .fillMaxSize()
            .background(if (dark) Color(0xFF050507) else Color(0xFFF2F2F7))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(blend(base, Color.Black, 0.45f), Color.Transparent)
                    )
                )
        )
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            DetailHeader(title = materia, onBack = onClose)
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 40.dp),
            ) {
                item(key = "head") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                materia,
                                style = appleSection(),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                if (nascondi) "media ••• · ${voti.size} voti"
                                else "media ${formatMedia(media)} · ${voti.size} voti",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                            )
                        }
                        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            ProgressRing(
                                progress = ((media ?: 0.0) / 10.0).toFloat().coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxSize(),
                                color = base,
                                track = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f),
                                stroke = 7f,
                            )
                            Text(
                                if (nascondi) "•••" else formatMedia(media),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
                items(
                    voti.sortedByDescending { it.data },
                    key = { it.data + it.descrizioneProva + (it.numero ?: 0.0) },
                ) { voto ->
                    Column {
                        MusicRow(
                            title = voto.descrizioneProva.ifBlank {
                                voto.descrizioneVoto.ifBlank {
                                    if (voto.isOrale) "Interrogazione orale" else "Prova"
                                }
                            },
                            subtitle = listOfNotNull(
                                formatData(voto.data).ifBlank { null },
                                voto.descrizioneVoto.ifBlank { null },
                                if (mostraCommenti) Stats.rimprovero(voto) ?: Stats.complimento(voto) else null,
                            ).joinToString(" · "),
                            onClick = { onOpenCarta(it.loren.didupglass.core.Carte.di(voto)) },
                            leading = {
                                GradeBadge(voto, Modifier.size(48.dp), mostraVoto = !nascondi, size = 48)
                            },
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 72.dp, end = 20.dp)
                                .height(0.6.dp)
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.07f))
                        )
                    }
                }
                item(key = "foot") {
                    Text(
                        "${voti.count { (it.numero ?: 0.0) < 6.0 }} insufficienze · ${voti.count { (it.numero ?: 0.0) >= 9.0 }} eccellenze",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    )
                }
            }
        }
    }
}
