package it.loren.didupglass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Carte
import it.loren.didupglass.core.Progresso
import it.loren.didupglass.core.ProgressoState
import it.loren.didupglass.core.Rarita
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.ui.AppleEmpty
import it.loren.didupglass.ui.AppleScreen
import it.loren.didupglass.ui.AnimatedNumber
import it.loren.didupglass.ui.ArtCard
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassIconButton
import it.loren.didupglass.ui.GradeArt
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.PackArt
import it.loren.didupglass.ui.ProgressRing
import it.loren.didupglass.ui.RarityChip
import it.loren.didupglass.ui.SectionHeader
import it.loren.didupglass.ui.plurale
import it.loren.didupglass.ui.Shelf
import it.loren.didupglass.ui.appleCardSubtitle
import it.loren.didupglass.ui.appleCardTitle
import it.loren.didupglass.ui.blend
import it.loren.didupglass.ui.coloreRarita
import it.loren.didupglass.ui.formatVoto
import it.loren.didupglass.ui.pressable
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PacksScreen(
    sessione: Sessione,
    settings: UiSettings,
    progresso: ProgressoState,
    onOpenCard: (CartaVoto) -> Unit,
    onOpenPacks: (List<CartaVoto>, Int) -> Unit,
    onOpenFocus: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val dash = sessione.dashboard
    val carte = remember(dash.voti) { Carte.daVoti(dash.voti) }
    val aperte = remember(carte, progresso.carteAperte) {
        carte.filter { it.chiave in progresso.carteAperte }
    }
    val chiuse = remember(carte, progresso.carteAperte) {
        carte.filter { it.chiave !in progresso.carteAperte }
    }
    val xp = remember(carte, progresso) { Progresso.xpTotale(carte, progresso) }
    val livello = Progresso.livello(xp)
    val progressoLivello = Progresso.progressoLivello(xp)
    val achievements = remember(dash.voti, carte, progresso, xp) {
        Progresso.achievements(
            dash.voti,
            carte,
            progresso,
            xp,
            settings.mediaDelleMedie,
            dash.listaMaterie,
            dash.mediaGenerale,
        )
    }
    val sbloccati = achievements.count { it.sbloccato }
    val settimana = remember(dash.voti, carte, progresso) {
        Progresso.riepilogoSettimana(dash.voti, carte, progresso)
    }
    val raritaTop = remember(carte, progresso.carteAperte) {
        Carte.raritaPiuAlta(carte, progresso.carteAperte)
    }
    val accent = LocalAccent.current
    val mostraVoto = !settings.nascondiVoti

    AppleScreen(
        title = "La tua raccolta",
        subtitle = if (chiuse.isEmpty()) "Tutto aperto · ${plurale(aperte.size, "carta", "carte")}"
        else "${plurale(chiuse.size, "busta", "buste")} da aprire · ${plurale(aperte.size, "carta", "carte")}",
        actions = {
            GlassIconButton(Icons.Rounded.Settings, "Personalizza", onClick = onOpenSettings)
        },
    ) {
        item(key = "level") {
            LevelCard(
                livello = livello,
                progresso = progressoLivello,
                xp = xp,
                xpMancante = Progresso.xpAlProssimoLivello(xp),
                titolo = Progresso.titolo(livello),
                aperte = aperte.size,
                totali = carte.size,
                raritaTop = raritaTop,
                streak = progresso.streakFocus,
                minuti = progresso.minutiFocus,
                onOpenFocus = onOpenFocus,
            )
        }

        if (chiuse.isNotEmpty()) {
            item(key = "pack_title") {
                SectionHeader(
                    title = "Buste da aprire",
                    action = "Apri tutte",
                    onAction = { onOpenPacks(chiuse, 0) },
                )
            }
            item(key = "packs") {
                Shelf(items = chiuse, key = { it.chiave }) { carta ->
                    ArtCard(
                        title = carta.materia,
                        subtitle = "Busta sigillata",
                        badgeColor = coloreRarita(carta.rarita),
                        onClick = { onOpenPacks(chiuse, chiuse.indexOf(carta).coerceAtLeast(0)) },
                    ) {
                        PackArt(rarita = carta.rarita, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        } else {
            item(key = "all_open") {
                GlassCard(Modifier.padding(horizontal = 20.dp), padding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            null,
                            tint = Ios.Green,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Hai aperto tutte le buste",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                "Le nuove carte arriveranno con i prossimi voti.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
            }
        }

        item(key = "cards_title") {
            SectionHeader(
                title = "Carte",
                action = "${aperte.size}/${carte.size}",
            )
        }

        if (carte.isEmpty()) {
            item(key = "cards_empty") {
                AppleEmpty("Nessun voto ancora: le carte arrivano con i voti.", Icons.Rounded.AutoAwesome)
            }
        } else {
            items(carte.chunked(2), key = { row -> row.joinToString("|") { it.chiave } }) { riga ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    riga.forEach { carta ->
                        CollectibleCard(
                            carta = carta,
                            aperta = carta.chiave in progresso.carteAperte,
                            mostraVoto = mostraVoto,
                            onClick = {
                                if (carta.chiave in progresso.carteAperte) onOpenCard(carta)
                                else onOpenPacks(chiuse, chiuse.indexOf(carta).coerceAtLeast(0))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (riga.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item(key = "ach_title") {
            SectionHeader(
                title = "Obiettivi",
                action = "$sbloccati/${achievements.size}",
            )
        }
        items(achievements.chunked(2), key = { row -> row.joinToString("|") { it.id } }) { riga ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                riga.forEach { a ->
                    AchievementTile(a, Modifier.weight(1f))
                }
                if (riga.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item(key = "recap_title") {
            SectionHeader(title = "La tua settimana", top = 26.dp)
        }
        item(key = "recap") {
            WeeklyCard(settimana, accent)
        }

        item(key = "spacer") { Spacer(Modifier.height(8.dp)) }
    }
}

// ---------------------------------------------------------------------------
// Live card
// ---------------------------------------------------------------------------

@Composable
private fun LevelCard(
    livello: Int,
    progresso: Float,
    xp: Int,
    xpMancante: Int,
    titolo: String,
    aperte: Int,
    totali: Int,
    raritaTop: Rarita?,
    streak: Int,
    minuti: Int,
    onOpenFocus: () -> Unit,
) {
    val accent = LocalAccent.current
    val forma = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(
                        blend(accent, Color.Black, 0.10f),
                        blend(Color(0xFF5E5CE6), Color.Black, 0.42f),
                    )
                )
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                ProgressRing(progresso, Modifier.fillMaxSize(), color = Color.White, track = Color.White.copy(alpha = 0.18f), stroke = 6f)
                Text(
                    "$livello",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "LIVELLO $livello · ${titolo.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f),
                )
                Text(
                    "$xp XP",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "Ancora $xpMancante XP per il livello ${livello + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
            if (streak > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        null,
                        tint = Color(0xFFFFB020),
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        "$streak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoPill("${aperte}/${totali} carte", Modifier.weight(1f))
            InfoPill("${raritaTop?.label ?: "—"}", Modifier.weight(1f))
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .pressable(onClick = onOpenFocus)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Focus",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }
        if (minuti > 0) {
            Spacer(Modifier.height(8.dp))
            Text(
                "$minuti minuti di studio accumulati",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CollectibleCard(
    carta: CartaVoto,
    aperta: Boolean,
    mostraVoto: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.pressable(scaleDown = 0.95f, onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            if (aperta) {
                GradeArt(carta, mostraVoto, Modifier.fillMaxSize())
            } else {
                PackArt(carta.rarita, Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            carta.materia,
            style = appleCardTitle(),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (aperta) {
                listOfNotNull(
                    carta.prova.ifBlank { null },
                    formatVoto(carta.numero).let { "voto $it" },
                ).joinToString(" · ")
            } else {
                "Busta da aprire"
            },
            style = appleCardSubtitle(),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---------------------------------------------------------------------------
// Obiettivi e riepilogo
// ---------------------------------------------------------------------------

@Composable
private fun AchievementTile(
    a: Progresso.Achievement,
    modifier: Modifier = Modifier,
) {
    val colore = Color(a.colore.toInt())
    val dark = it.loren.didupglass.ui.LocalGlassDark.current
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (a.sbloccato) colore.copy(alpha = if (dark) 0.20f else 0.14f)
                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.055f)
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(a.emoji, fontSize = 20.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                a.valore,
                style = MaterialTheme.typography.labelSmall,
                color = if (a.sbloccato) colore else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            if (a.sbloccato) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    null,
                    tint = colore,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            a.titolo,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            a.descrizione,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(7.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(a.progresso.coerceIn(0f, 1f))
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(if (a.sbloccato) colore else colore.copy(alpha = 0.55f))
            )
        }
    }
}

@Composable
private fun WeeklyCard(settimana: Progresso.Riepilogo, accent: Color) {
    GlassCard(Modifier.padding(horizontal = 20.dp), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.WorkspacePremium,
                null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "I tuoi ultimi 7 giorni",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                "+${settimana.xp} XP",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(12.dp))
        if (settimana.quanti == 0) {
            Text(
                "Nessun voto questa settimana. Il grafico si riempie con i prossimi voti.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
        } else {
            Row {
                Column(Modifier.weight(1f)) {
                    Text(
                        "VOTI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    )
                    Text(
                        "${settimana.quanti}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "MEDIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    )
                    AnimatedNumber(
                        value = (settimana.media ?: 0.0).toFloat(),
                        decimals = 2,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "MIGLIORE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    )
                    Text(
                        settimana.migliore?.let { formatVoto(it.numero) } ?: "—",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Ios.Green,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (settimana.serie.isNotEmpty()) {
                MiniBars(settimana.serie, accent)
            }
            if (!settimana.materiaTop.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Materia top: ${settimana.materiaTop}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                )
            }
        }
    }
}

@Composable
private fun MiniBars(serie: List<Float>, accent: Color) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        val n = serie.size
        if (n == 0) return@Canvas
        val gap = 4.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        serie.forEachIndexed { i, v ->
            val h = (v / 10f).coerceIn(0.06f, 1f) * size.height
            val col = when {
                v >= 9f -> Color(0xFF30D158)
                v >= 7f -> accent
                v >= 6f -> Color(0xFFFFD60A)
                else -> Color(0xFFFF453A)
            }
            drawRoundRect(
                color = col.copy(alpha = 0.9f),
                topLeft = Offset(i * (w + gap), size.height - h),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w / 3f),
            )
        }
    }
}
