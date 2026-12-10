package it.loren.didupglass.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.loren.didupglass.core.CartaVoto
import it.loren.didupglass.core.Rarita
import it.loren.didupglass.core.Voto

fun coloreRarita(rarita: Rarita): Color = Color(rarita.primario.toInt())
fun coloreRarita2(rarita: Rarita): Color = Color(rarita.secondario.toInt())

/** Artwork della carta: gradiente della rarità, voto gigante, materia in basso. */
@Composable
fun GradeArt(
    carta: CartaVoto,
    mostraVoto: Boolean,
    modifier: Modifier = Modifier,
) {
    val c1 = coloreRarita(carta.rarita)
    val c2 = coloreRarita2(carta.rarita)
    val scuro = blend(c1, Color.Black, 0.58f)
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(c1, scuro)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.16f),
                    radius = size.width * 0.75f,
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.82f, size.height * 0.16f),
            )
            // riflesso diagonale, come la copertina di un album
            rotate(-24f, pivot = Offset(size.width / 2f, size.height / 2f)) {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0f),
                        )
                    ),
                    topLeft = Offset(size.width * 0.15f, -size.height * 0.2f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height * 1.6f),
                )
            }
        }

        Column(Modifier.fillMaxSize().padding(9.dp)) {
            Text(
                carta.rarita.label.uppercase(),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (mostraVoto) formatVoto(carta.numero) else "•••",
                fontSize = 46.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                carta.materia,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            carta.rarita.emoji,
            fontSize = 17.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
    }
}

/** Busta chiusa: voto nascosto, "?" gigante e riflesso animato dallo ShimmerBox esterno. */
@Composable
fun PackArt(
    rarita: Rarita,
    modifier: Modifier = Modifier,
    accent: Color = LocalAccent.current,
) {
    val c1 = coloreRarita(rarita)
    val c2 = Color(0xFF1B1B21)
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(blend(c1, Color.Black, 0.12f), c2)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.18f),
                    radius = size.width * 0.85f,
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.25f, size.height * 0.18f),
            )
            rotate(-26f, pivot = Offset(size.width / 2f, size.height / 2f)) {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0f),
                        )
                    ),
                    topLeft = Offset(size.width * 0.30f, -size.height * 0.2f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.20f, size.height * 1.6f),
                )
            }
        }
        Text(
            "GLASSUP",
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.align(Alignment.TopStart).padding(9.dp),
        )
        Text(
            "?",
            fontSize = 54.sp,
            lineHeight = 56.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.align(Alignment.Center),
        )
        Text(
            "TOCCA PER APRIRE",
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 9.dp),
        )
        Text(
            rarita.emoji,
            fontSize = 15.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
    }
}

/** Quadratino con il voto: usato nelle righe e nelle statistiche. */
@Composable
fun GradeBadge(
    voto: Voto?,
    modifier: Modifier = Modifier,
    mostraVoto: Boolean = true,
    size: Int = 48,
) {
    val numero = voto?.numero
    val rarita = Rarita.di(numero)
    val c1 = coloreRarita(rarita)
    val c2 = blend(c1, Color.Black, 0.45f)
    Box(
        modifier
            .clip(RoundedCornerShape((size / 4).dp))
            .background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (mostraVoto) formatVoto(numero) else "•••",
            fontSize = (size * 0.36f).sp,
            lineHeight = (size * 0.40f).sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
fun RarityChip(rarita: Rarita, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(coloreRarita(rarita).copy(alpha = 0.18f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rarita.emoji, fontSize = 12.sp)
        Text(
            " ${rarita.label}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = coloreRarita(rarita),
        )
        Text(
            " · +${rarita.xp} XP",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
        )
    }
}
