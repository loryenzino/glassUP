package it.loren.didupglass.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Rarita
import it.loren.didupglass.core.Stats
import it.loren.didupglass.ui.Confetti
import it.loren.didupglass.ui.GradeArt
import it.loren.didupglass.ui.LocalHaptics
import it.loren.didupglass.ui.PackArt
import it.loren.didupglass.ui.RarityChip
import it.loren.didupglass.ui.appleLargeTitle
import it.loren.didupglass.ui.blend
import it.loren.didupglass.ui.coloreRarita
import it.loren.didupglass.ui.coloreRarita2
import it.loren.didupglass.ui.coloreSopra
import it.loren.didupglass.ui.formatData
import it.loren.didupglass.ui.formatVoto
import it.loren.didupglass.ui.pressable
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Schermata "Now Playing" dell'apertura busta: sfondo sfumato dalla rarità,
 * carta in 3D che si gira, coriandoli e dettagli del voto.
 */
@Composable
fun CardRevealScreen(
    carta: CartaVoto,
    giaAperta: Boolean,
    onReveal: (String) -> Unit,
    onClose: () -> Unit,
    onNext: (() -> Unit)? = null,
    indice: Int = 1,
    totale: Int = 1,
) {
    BackHandler { onClose() }
    val rarita = carta.rarita
    val c1 = coloreRarita(rarita)
    val c2 = coloreRarita2(rarita)
    val haptics = LocalHaptics.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var revealed by remember { mutableStateOf(giaAperta) }
    val eraAperta = remember { giaAperta }
    var confetti by remember { mutableIntStateOf(0) }
    val rotation = remember { Animatable(if (giaAperta) 180f else 0f) }
    val scale = remember { Animatable(1f) }

    // Alone pulsante dietro la carta
    val pulse = rememberInfiniteTransition(label = "revealGlow")
    val glow by pulse.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )

    fun apri() {
        if (revealed) return
        haptics(HapticFeedbackType.LongPress)
        revealed = true
        confetti++
        onReveal(carta.chiave)
        scope.launch {
            launch { rotation.animateTo(180f, tween(640, easing = FastOutSlowInEasing)) }
            scale.animateTo(0.90f, tween(90))
            scale.animateTo(1.07f, spring(dampingRatio = 0.36f, stiffness = 380f))
            scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        blend(c1, Color.Black, 0.55f),
                        blend(c2, Color.Black, 0.80f),
                        Color(0xFF050507),
                    )
                )
            )
    ) {
        // alone radiale dietro la carta
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.43f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.45f), c2.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.width * 0.86f * glow,
                ),
                radius = size.width * 0.86f * glow,
                center = Offset(cx, cy),
            )
        }

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            // Barra superiore
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .pressable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, "Chiudi", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    if (totale > 1) "Busta $indice di $totale" else "La tua busta",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.65f),
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        if (revealed) "+${rarita.xp} XP" else "? XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }

            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val lato = minOf(maxWidth * 0.72f, 330.dp)
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Spacer(Modifier.height(8.dp))

                    Box(
                        Modifier
                            .size(lato)
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val angle = rotation.value
                        if (angle <= 90f) {
                            PackArt(
                                rarita = rarita,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationY = angle
                                        cameraDistance = 14f * density.density
                                    },
                            )
                        } else {
                            GradeArt(
                                carta = carta,
                                mostraVoto = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationY = angle - 180f
                                        cameraDistance = 14f * density.density
                                    },
                            )
                        }
                    }

                    if (!revealed) {
                        Spacer(Modifier.height(18.dp))
                        val blink = rememberInfiniteTransition(label = "tapHint")
                        val alpha by blink.animateFloat(
                            initialValue = 0.55f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                            label = "hintAlpha",
                        )
                        Text(
                            "Tocca la busta per spacchettarla",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = alpha),
                            textAlign = TextAlign.Center,
                        )
                    }

                    AnimatedVisibility(
                        visible = revealed,
                        enter = fadeIn(tween(420, delayMillis = 180)) + scaleIn(
                            initialScale = 0.92f,
                            animationSpec = tween(420, delayMillis = 180, easing = FastOutSlowInEasing),
                        ),
                        exit = fadeOut(),
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            RarityChip(rarita)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                carta.materia,
                                style = appleLargeTitle().copy(fontSize = 27.sp, lineHeight = 31.sp),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                listOfNotNull(
                                    carta.prova.ifBlank { null },
                                    carta.voto.data.takeIf { it.isNotBlank() }?.let { formatData(it) },
                                    carta.voto.docente.ifBlank { null },
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.62f),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(12.dp))
                            val commento = Stats.rimprovero(carta.voto) ?: Stats.complimento(carta.voto)
                            if (commento != null) {
                                val colore = if ((carta.numero ?: 6.0) < 6.0) Color(0xFFFF6B6B) else Color(0xFF7BF1A8)
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        commento,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colore,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Voto ${formatVoto(carta.numero)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                if (eraAperta) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "già in raccolta",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f),
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Carta aggiunta alla raccolta · +${rarita.xp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.55f),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // Azioni
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                if (!revealed) {
                    RevealButton(
                        text = "Spacchetta la busta",
                        color = c1,
                        onClick = { apri() },
                    )
                } else {
                    RevealButton(
                        text = if (onNext != null) "Apri la prossima" else "Continua",
                        color = if (onNext != null) c1 else Color.White.copy(alpha = 0.16f),
                        testoChiaro = onNext == null,
                        onClick = {
                            haptics(HapticFeedbackType.TextHandleMove)
                            if (onNext != null) onNext() else onClose()
                        },
                    )
                    if (onNext != null) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .pressable { onClose() }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Chiudi",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(alpha = 0.75f),
                            )
                        }
                    }
                }
                if (eraAperta) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            null,
                            tint = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Riapri una carta della raccolta",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }

        // Coriandoli sopra tutto ma trasparenti ai tocchi
        Confetti(
            trigger = confetti,
            modifier = Modifier.fillMaxSize(),
            colors = listOf(c1, c2, Color.White, Color(0xFFFFD60A), Color(0xFFFF375F)),
        )
    }
}

@Composable
private fun RevealButton(
    text: String,
    color: Color,
    testoChiaro: Boolean = false,
    onClick: () -> Unit,
) {
    val haptics = LocalHaptics.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(if (testoChiaro) Color.White.copy(alpha = 0.14f) else color)
            .pressable(scaleDown = 0.97f) {
                haptics(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            fontWeight = FontWeight.Bold,
            color = if (testoChiaro) Color.White else coloreSopra(color),
        )
    }
}
