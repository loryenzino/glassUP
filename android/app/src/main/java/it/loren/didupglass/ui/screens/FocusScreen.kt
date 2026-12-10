package it.loren.didupglass.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.Progresso
import it.loren.didupglass.core.ProgressoState
import it.loren.didupglass.ui.Confetti
import it.loren.didupglass.ui.LocalAccent
import it.loren.didupglass.ui.LocalHaptics
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.pressable
import kotlinx.coroutines.delay
import java.util.Locale

private val DURATE = listOf(15, 25, 50)

/**
 * Focus / Pomodoro con XP: ogni minuto di studio regala XP e mantiene la streak.
 * Stile "Now Playing" scuro, con anello animato e coriandoli al termine.
 */
@Composable
fun FocusScreen(
    progresso: ProgressoState,
    onComplete: (Int) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }
    val accent = LocalAccent.current
    val haptics = LocalHaptics.current

    var durata by remember { mutableIntStateOf(25) }
    var secondi by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var completati by remember { mutableIntStateOf(0) }
    var confetti by remember { mutableIntStateOf(0) }

    val totale = durata * 60
    val frazione = 1f - (secondi.toFloat() / totale.coerceAtLeast(1))

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (secondi > 0) {
            delay(1000)
            secondi -= 1
        }
        running = false
        completati += 1
        confetti += 1
        haptics(HapticFeedbackType.LongPress)
        onComplete(durata)
    }

    fun cambiaDurata(minuti: Int) {
        durata = minuti
        secondi = minuti * 60
        running = false
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1A0510),
                        Color(0xFF0A0508),
                        Color(0xFF000000),
                    )
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.width * 0.95f,
                ),
                radius = size.width * 0.95f,
                center = Offset(size.width * 0.5f, size.height * 0.35f),
            )
        }

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .pressable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, "Chiudi", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "FOCUS",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f),
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        "+${durata * Progresso.XP_PER_MINUTO_FOCUS} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            Column(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Tempo di studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Ogni minuto vale ${Progresso.XP_PER_MINUTO_FOCUS} XP. Niente distrazioni.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(26.dp))

                Box(Modifier.size(250.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 14.dp.toPx()
                        val d = size.minDimension - stroke
                        val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                        drawArc(
                            color = Color.White.copy(alpha = 0.10f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = androidx.compose.ui.geometry.Size(d, d),
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, Color(0xFFFF9F0A), accent)),
                            startAngle = -90f,
                            sweepAngle = 360f * frazione.coerceIn(0f, 1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = androidx.compose.ui.geometry.Size(d, d),
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            String.format(Locale.ITALIAN, "%02d:%02d", secondi / 60, secondi % 60),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 54.sp, lineHeight = 58.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            when {
                                secondi == 0 -> "Fatto!"
                                running -> "In corso…"
                                secondi == totale -> "$durata minuti"
                                else -> "In pausa"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.55f),
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    DURATE.forEach { d ->
                        val attivo = d == durata
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(if (attivo) accent else Color.White.copy(alpha = 0.10f))
                                .pressable(scaleDown = 0.94f) { cambiaDurata(d) }
                                .padding(horizontal = 17.dp, vertical = 9.dp),
                        ) {
                            Text(
                                "$d min",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (attivo) FontWeight.Bold else FontWeight.Medium,
                                color = if (attivo) coloreSopra(accent) else Color.White.copy(alpha = 0.75f),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                if (secondi == 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BigButton(
                            text = "Ancora",
                            icon = Icons.Rounded.Refresh,
                            color = Color.White.copy(alpha = 0.16f),
                            textColor = Color.White,
                        ) { cambiaDurata(durata) }
                        BigButton(
                            text = "Chiudi",
                            icon = Icons.Rounded.Close,
                            color = accent,
                            textColor = coloreSopra(accent),
                        ) { onClose() }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BigButton(
                            text = if (running) "Pausa" else "Inizia",
                            icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            color = accent,
                            textColor = coloreSopra(accent),
                        ) {
                            haptics(HapticFeedbackType.TextHandleMove)
                            running = !running
                        }
                        if (secondi != totale) {
                            BigButton(
                                text = "Reset",
                                icon = Icons.Rounded.Refresh,
                                color = Color.White.copy(alpha = 0.16f),
                                textColor = Color.White,
                            ) { cambiaDurata(durata) }
                        }
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FocusStat("${progresso.minutiFocus}", "minuti totali", Modifier.weight(1f))
                FocusStat("${progresso.streakFocus}", "giorni di fila", Modifier.weight(1f))
                FocusStat("${progresso.xpFocus}", "XP da focus", Modifier.weight(1f))
            }
        }

        AnimatedVisibility(
            visible = completati > 0 && secondi == 0,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Column(
                Modifier
                    .padding(28.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .padding(horizontal = 26.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎉", fontSize = 38.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sessione completata",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "+${durata * Progresso.XP_PER_MINUTO_FOCUS} XP · $durata minuti",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
                if (progresso.streakFocus > 1) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            null,
                            tint = Color(0xFFFFB020),
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Streak di ${progresso.streakFocus} giorni",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFB020),
                        )
                    }
                }
            }
        }

        Confetti(
            trigger = confetti,
            modifier = Modifier.fillMaxSize(),
            colors = listOf(accent, Color(0xFFFFD60A), Color(0xFF30D158), Color.White),
        )
    }
}

@Composable
private fun BigButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    textColor: Color,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .height(50.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(color)
            .pressable(scaleDown = 0.96f, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = textColor, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            fontWeight = FontWeight.Bold,
            color = textColor,
        )
    }
}

@Composable
private fun FocusStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
        )
    }
}
