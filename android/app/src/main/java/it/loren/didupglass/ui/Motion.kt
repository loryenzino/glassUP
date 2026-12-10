package it.loren.didupglass.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Numero che "conta" fino al valore: usato per medie, XP e statistiche.
 */
@Composable
fun AnimatedNumber(
    value: Float,
    modifier: Modifier = Modifier,
    decimals: Int = 2,
    durationMillis: Int = 850,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    fontWeight: FontWeight? = null,
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(value) {
        anim.animateTo(value, tween(durationMillis, easing = FastOutSlowInEasing))
    }
    Text(
        text = String.format(Locale.ITALIAN, "%.${decimals}f", anim.value),
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
    )
}

/** Come AnimatedNumber ma con formattazione libera (es. "7" senza decimali). */
@Composable
fun AnimatedText(
    value: Float,
    formatter: (Float) -> String,
    modifier: Modifier = Modifier,
    durationMillis: Int = 800,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    fontWeight: FontWeight? = null,
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(value) {
        anim.animateTo(value, tween(durationMillis, easing = FastOutSlowInEasing))
    }
    Text(
        text = formatter(anim.value),
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
    )
}

/** Click con scala elastica e ripple disattivato (più Apple). */
fun Modifier.pressable(
    enabled: Boolean = true,
    scaleDown: Float = 0.965f,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f),
        label = "pressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

/** Entrata morbida a comparsa, con ritardo per effetti "a cascata". */
@Composable
fun Appear(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var visibile by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visibile = true
    }
    val alpha by animateFloatAsState(if (visibile) 1f else 0f, tween(420), label = "appearAlpha")
    val ty by animateFloatAsState(
        if (visibile) 0f else 22f,
        tween(460, easing = FastOutSlowInEasing),
        label = "appearY",
    )
    Box(
        modifier.graphicsLayer {
            this.alpha = alpha
            translationY = ty
        },
        content = content,
    )
}

/** Scheletro shimmer per i caricamenti. */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
) {
    val dark = LocalGlassDark.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -1.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(1350, easing = LinearEasing)),
        label = "shimmerX",
    )
    val base = if (dark) Color.White.copy(alpha = 0.055f) else Color.White.copy(alpha = 0.55f)
    val shine = Color.White.copy(alpha = if (dark) 0.13f else 0.85f)
    Canvas(modifier.clip(shape)) {
        val w = size.width
        val h = size.height
        val startX = -w + x * w * 1.7f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(base, shine, base),
                start = Offset(startX, 0f),
                end = Offset(startX + w, h),
            )
        )
    }
}

/**
 * Coriandoli per l'apertura della carta. [trigger] incrementato = nuova esplosione.
 * Disegnati in fase di draw, quindi non fanno recompose.
 */
@Composable
fun Confetti(
    trigger: Int,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color(0xFFFFD60A), Color(0xFFFF375F), Color(0xFF0A84FF),
        Color(0xFF30D158), Color(0xFFBF5AF2), Color.White,
    ),
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1750, easing = LinearEasing))
        }
    }
    val particles = remember(trigger) {
        val r = Random(trigger * 31 + 7)
        List(110) { i ->
            Particle(
                angle = r.nextFloat() * 2f * PI.toFloat(),
                speed = 0.45f + r.nextFloat() * 0.85f,
                gravity = 0.35f + r.nextFloat() * 0.45f,
                size = 4f + r.nextFloat() * 8f,
                rotation = r.nextFloat() * 360f,
                spin = (r.nextFloat() - 0.5f) * 900f,
                color = colors[i % colors.size],
            )
        }
    }
    Canvas(modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        val unit = size.minDimension
        val fade = if (t > 0.75f) ((1f - t) / 0.25f).coerceIn(0f, 1f) else 1f
        particles.forEach { p ->
            val dist = p.speed * unit * t
            val x = cx + cos(p.angle) * dist
            val y = cy + sin(p.angle) * dist * 0.8f + p.gravity * unit * t * t * 1.35f
            rotate(p.rotation + p.spin * t, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = fade),
                    topLeft = Offset(x - p.size / 2f, y - p.size / 2f),
                    size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.55f),
                )
            }
        }
    }
}

private data class Particle(
    val angle: Float,
    val speed: Float,
    val gravity: Float,
    val size: Float,
    val rotation: Float,
    val spin: Float,
    val color: Color,
)

/** Piccolo impulso continuo per elementi "vivi" (badge, buste nuove). */
@Composable
fun Pulse(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (!active) {
        Box(modifier, content = content)
        return
    }
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    Box(
        modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        content = content,
    )
}

/** Arco di progresso animato (media, livello, completamento raccolta). */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = LocalAccent.current,
    track: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f),
    stroke: Float = 12f,
    startAngle: Float = -90f,
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    Canvas(modifier) {
        val diameter = size.minDimension
        val topLeft = Offset((size.width - diameter) / 2f + stroke / 2f, (size.height - diameter) / 2f + stroke / 2f)
        val arcSize = androidx.compose.ui.geometry.Size(diameter - stroke, diameter - stroke)
        drawArc(track, startAngle, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawArc(color, startAngle, 360f * p, useCenter = false, topLeft = topLeft, size = arcSize, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}
