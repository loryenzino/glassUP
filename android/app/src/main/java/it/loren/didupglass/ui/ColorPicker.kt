package it.loren.didupglass.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * Color picker "iOS": quadrato saturazione/luminosità + barra tonalità,
 * esattamente come quello di Convx ma senza dipendenze esterne.
 */
@Composable
fun HsvColorPicker(
    colore: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hsv = remember(colore) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colore.toArgb(), hsv)
        hsv
    }
    var hue by remember(colore) { mutableFloatStateOf(hsv[0]) }
    var sat by remember(colore) { mutableFloatStateOf(hsv[1]) }
    var value by remember(colore) { mutableFloatStateOf(hsv[2]) }

    fun emetti(h: Float = hue, s: Float = sat, v: Float = value) {
        hue = h
        sat = s
        value = v
        val hh = if (h >= 360f) 359.99f else h.coerceIn(0f, 360f)
        onColorChange(Color.hsv(hh, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
    }

    Column(modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            val w = maxWidth
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            fun applica(p: Offset) {
                                emetti(
                                    s = (p.x / size.width).coerceIn(0f, 1f),
                                    v = (1f - p.y / size.height).coerceIn(0f, 1f),
                                )
                            }
                            applica(down.position)
                            down.consume()
                            while (true) {
                                val e = awaitPointerEvent()
                                val c = e.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                applica(c.position)
                                c.consume()
                            }
                        }
                    }
            ) {
                drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                val cx = sat * size.width
                val cy = (1f - value) * size.height
                drawCircle(Color.White, radius = 10.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
                drawCircle(Color.Black.copy(alpha = 0.28f), radius = 12.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
            }
        }

        // Barra tonalità
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .height(30.dp)
                .clip(CircleShape)
        ) {
            val colori = (0..12).map { Color.hsv((it * 30f).coerceAtMost(359.99f), 1f, 1f) }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            fun applica(p: Offset) {
                                emetti(h = (p.x / size.width) * 360f)
                            }
                            applica(down.position)
                            down.consume()
                            while (true) {
                                val e = awaitPointerEvent()
                                val c = e.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                applica(c.position)
                                c.consume()
                            }
                        }
                    }
            ) {
                drawRect(Brush.horizontalGradient(colori))
                val x = (hue / 360f) * size.width
                drawCircle(Color.White, radius = 12.dp.toPx(), center = Offset(x, size.height / 2), style = Stroke(width = 3.dp.toPx()))
                drawCircle(Color.Black.copy(alpha = 0.25f), radius = 14.dp.toPx(), center = Offset(x, size.height / 2), style = Stroke(width = 1.dp.toPx()))
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "#%06X".format(0xFFFFFF and colore.toArgb()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0xFF0A84FF, 0xFFBF5AF2, 0xFFFF375F, 0xFFFF9F0A, 0xFF30D158, 0xFF64D2FF).forEach {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(it))
                    )
                }
            }
        }
    }
}

