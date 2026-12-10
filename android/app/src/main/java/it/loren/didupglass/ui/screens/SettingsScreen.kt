package it.loren.didupglass.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import it.loren.didupglass.core.Esporta
import it.loren.didupglass.core.EventiCache
import it.loren.didupglass.core.Notifiche
import it.loren.didupglass.core.Sessione
import it.loren.didupglass.core.UiSettings
import it.loren.didupglass.core.eventiDiDomani
import it.loren.didupglass.ui.DividerLine
import it.loren.didupglass.ui.GlassCard
import it.loren.didupglass.ui.GlassChip
import it.loren.didupglass.ui.DetailHeader
import it.loren.didupglass.ui.HsvColorPicker
import it.loren.didupglass.ui.Ios
import it.loren.didupglass.ui.IosSegmented
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalGlassDark
import it.loren.didupglass.ui.SectionTitle
import it.loren.didupglass.ui.SliderRow
import it.loren.didupglass.ui.SwitchRow
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.formatDataCompleta
import java.time.LocalDate

private val ACCENTI = listOf(
    0xFF6C7BFF, 0xFF8B5CF6, 0xFFEC4899, 0xFFF43F5E,
    0xFFF97316, 0xFFFBBF24, 0xFF34D399, 0xFF22D3EE,
    0xFF3B82F6, 0xFFA3E635, 0xFFE879F9, 0xFFFFFFFF,
).map { it.toInt() }

private val SFONDI = listOf("Aurora", "Tramonto", "Mono", "Neon", "Ghiaccio")
private val TEMI = listOf("Sistema", "Chiaro", "Scuro")

@Composable
fun SettingsScreen(
    sessione: Sessione,
    settings: UiSettings,
    onSettingsChange: ((UiSettings) -> UiSettings) -> Unit,
    onSelectProfile: (Int) -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    var mostraPicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var jsonDaSalvare by remember { mutableStateOf<String?>(null) }
    val salvaJson = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val testo = jsonDaSalvare
        if (uri != null && testo != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(testo.toByteArray(Charsets.UTF_8))
                }
            }
        }
        jsonDaSalvare = null
    }

    Box(
        Modifier.fillMaxSize().background(
            if (dark) Color(0xFF05060A).copy(alpha = 0.82f)
            else Color(0xFFE9EDF6).copy(alpha = 0.88f)
        )
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            DetailHeader(title = "Personalizza", onBack = onClose)

            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Account
                item { SectionTitle("Account") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        Text(
                            settings.soprannome.ifBlank { sessione.profilo.nomeCompleto.ifBlank { "Studente" } },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            listOfNotNull(
                                sessione.scuola.takeIf { it.isNotBlank() }?.let { "Scuola $it" },
                                sessione.utente.takeIf { it.isNotBlank() },
                            ).joinToString(" · ").ifBlank { "Accesso tramite sito ufficiale Argo" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = settings.soprannome,
                            onValueChange = { v -> onSettingsChange { it.copy(soprannome = v.take(24)) } },
                            label = { Text("Soprannome mostrato in home") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.18f),
                                focusedLabelColor = accent,
                                cursorColor = accent,
                            ),
                        )

                        if (sessione.profili.size > 1) {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "PROFILI",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                sessione.profili.forEach { p ->
                                    GlassChip(
                                        text = p.nomeCompleto.ifBlank { "Profilo ${p.indice + 1}" },
                                        selected = p.indice == sessione.profilo.indice,
                                    ) { onSelectProfile(p.indice) }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Esci dall'account",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFF8A8A),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF8A8A).copy(alpha = 0.10f))
                                .fillMaxWidth()
                                .padding(14.dp)
                                .clickable(onClick = onLogout),
                        )
                    }
                }

                // Tema
                item { SectionTitle("Tema") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        Text("Modalità", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TEMI.forEachIndexed { index, label ->
                                GlassChip(label, settings.themeMode == index) {
                                    onSettingsChange { it.copy(themeMode = index) }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Colore accento", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text(
                                if (mostraPicker) "Chiudi" else "Personalizzato",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.clickable { mostraPicker = !mostraPicker },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ACCENTI.forEach { colore ->
                                val c = Color(colore)
                                val selected = settings.accent == colore
                                Box(
                                    Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .then(
                                            if (selected) Modifier.border(
                                                3.dp,
                                                Color.White.copy(alpha = 0.9f),
                                                CircleShape,
                                            ) else Modifier
                                        )
                                        .clickable { onSettingsChange { it.copy(accent = colore) } },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            null,
                                            tint = coloreSopra(c),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (mostraPicker) {
                            Spacer(Modifier.height(14.dp))
                            HsvColorPicker(
                                colore = accent,
                                onColorChange = { c ->
                                    onSettingsChange { it.copy(accent = c.toArgbInt()) }
                                },
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("Sfondo", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SFONDI.forEachIndexed { index, label ->
                                GlassChip(label, settings.backdrop == index) {
                                    onSettingsChange { it.copy(backdrop = index) }
                                }
                            }
                        }
                    }
                }

                // Vetro
                item { SectionTitle("Effetto vetro") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        SliderRow(
                            title = "Trasparenza",
                            value = settings.glassOpacity,
                            range = 0.04f..0.42f,
                            valueLabel = "${(settings.glassOpacity * 100).toInt()}%",
                        ) { v -> onSettingsChange { it.copy(glassOpacity = v) } }

                        SliderRow(
                            title = "Angoli",
                            value = settings.cornerDp.toFloat(),
                            range = 8f..40f,
                            valueLabel = "${settings.cornerDp} dp",
                        ) { v -> onSettingsChange { it.copy(cornerDp = v.toInt()) } }

                        SliderRow(
                            title = "Sfocatura sfondo",
                            value = settings.blurDp,
                            range = 0f..30f,
                            valueLabel = "${settings.blurDp.toInt()} dp",
                        ) { v -> onSettingsChange { it.copy(blurDp = v) } }

                        SliderRow(
                            title = "Dimensione testo",
                            value = settings.fontScale,
                            range = 0.85f..1.30f,
                            valueLabel = "${(settings.fontScale * 100).toInt()}%",
                        ) { v -> onSettingsChange { it.copy(fontScale = v) } }

                        Spacer(Modifier.height(6.dp))
                        DividerLine()
                        SwitchRow(
                            "Bordi luminosi",
                            "Riflesso sul vetro",
                            settings.border,
                        ) { v -> onSettingsChange { it.copy(border = v) } }
                        SwitchRow(
                            "Granulosità",
                            "Texture sottile di sfondo",
                            settings.noise,
                        ) { v -> onSettingsChange { it.copy(noise = v) } }
                        SwitchRow(
                            "Animazioni",
                            "Sfondo in movimento",
                            settings.animate,
                        ) { v -> onSettingsChange { it.copy(animate = v) } }
                    }
                }

                // Privacy e media
                item { SectionTitle("Privacy e media") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        SwitchRow(
                            "Nascondi i voti",
                            "I numeri diventano ••• (perfetto in classe)",
                            settings.nascondiVoti,
                        ) { v -> onSettingsChange { it.copy(nascondiVoti = v) } }
                        SwitchRow(
                            "Nascondi la media",
                            "La media generale non viene mostrata",
                            settings.nascondiMedia,
                        ) { v -> onSettingsChange { it.copy(nascondiMedia = v) } }
                        DividerLine()
                        SwitchRow(
                            "Media finta",
                            "Mostra una media inventata al posto di quella vera",
                            settings.mediaFinta,
                        ) { v -> onSettingsChange { it.copy(mediaFinta = v) } }
                        if (settings.mediaFinta) {
                            SliderRow(
                                title = "Media da mostrare",
                                value = settings.mediaFintaValore,
                                range = 5f..10f,
                                valueLabel = String.format(java.util.Locale.ITALIAN, "%.1f", settings.mediaFintaValore),
                            ) { v -> onSettingsChange { it.copy(mediaFintaValore = v) } }
                        }
                        DividerLine()
                        Column(Modifier.padding(vertical = 4.dp)) {
                            Text(
                                "Metodo della media",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "DiDiUP calcola la media delle medie di materia e la fornisce già pronta: l'app usa lo stesso valore ufficiale, escludendo le materie che il registro non conteggia. In alternativa puoi contare tutti i singoli voti allo stesso modo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(10.dp))
                            IosSegmented(
                                options = listOf("Media DiDiUP", "Tutti i voti"),
                                selected = if (settings.mediaDelleMedie) 0 else 1,
                            ) { i ->
                                onSettingsChange { it.copy(mediaDelleMedie = i == 0) }
                            }
                        }
                    }
                }

                // Notifiche
                item { SectionTitle("Notifiche") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        SwitchRow(
                            "Promemoria del giorno prima",
                            "Una notifica la sera prima con gli impegni di domani",
                            settings.notifiche,
                        ) { v -> onSettingsChange { it.copy(notifiche = v) } }
                        if (settings.notifiche) {
                            SliderRow(
                                title = "Ora del promemoria",
                                value = settings.notificheOra.toFloat(),
                                range = 6f..23f,
                                valueLabel = "${settings.notificheOra}:00",
                            ) { v -> onSettingsChange { it.copy(notificheOra = v.toInt()) } }

                            val ctx = LocalContext.current
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Invia una notifica di prova",
                                style = MaterialTheme.typography.bodyMedium,
                                color = accent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.10f))
                                    .padding(14.dp)
                                    .clickable {
                                        val domani = eventiDiDomani(EventiCache.carica(ctx))
                                        val evento = domani.firstOrNull() ?: it.loren.didupglass.core.EventoAgenda(
                                            data = LocalDate.now().plusDays(1).toString(),
                                            titolo = "Notifica di prova",
                                            dettaglio = "Se vedi questo messaggio, i promemoria funzionano.",
                                            tipo = it.loren.didupglass.core.TipoEvento.PROMEMORIA,
                                        )
                                        Notifiche.mostra(ctx, listOf(evento))
                                    },
                            )
                        }
                    }
                }

                // Dati e backup
                item { SectionTitle("Dati e backup") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        Text(
                            "Esporta i tuoi dati",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            "Crea un file JSON con voti, compiti, presenze e bacheca. Aprilo dal sito glassUP per avere gli stessi dati anche da Safari, senza fare di nuovo login.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Esporta dati (.json)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.10f))
                                .padding(14.dp)
                                .clickable {
                                    jsonDaSalvare = Esporta.json(sessione)
                                    salvaJson.launch("glassUP-dati.json")
                                },
                        )
                    }
                }

                // Info
                item { SectionTitle("Informazioni") }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
                        Text(
                            "glassUP 1.7",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            "Dati aggiornati: ${formatDataCompleta(LocalDate.now().toString())} · ${sessione.dashboard.voti.size} voti",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Client non ufficiale per DiDUP / Argo Famiglia. I dati arrivano dal portale portaleargo.it con le tue credenziali. " +
                                "Nessun dato viene inviato a terzi: le credenziali restano cifrate sul dispositivo (Android Keystore).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                            lineHeight = 17.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Progetto non affiliato ad Argo Software S.r.l. Le API non sono pubbliche e possono cambiare senza preavviso.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                        )
                    }
                }
            }
        }
    }
}

private fun Color.toArgbInt(): Int = toArgb()
