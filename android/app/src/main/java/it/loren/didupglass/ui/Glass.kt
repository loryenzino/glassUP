package it.loren.didupglass.ui

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.loren.didupglass.core.UiSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val LocalGlassDark = staticCompositionLocalOf { true }
val LocalGlassSettings = staticCompositionLocalOf { UiSettings() }
val LocalAccent = staticCompositionLocalOf { Color(0xFFFA2D48) }

/** Esegue un feedback aptico rispettando l'impostazione utente. */
val LocalHaptics = staticCompositionLocalOf<(HapticFeedbackType) -> Unit> { {} }

fun coloreSopra(c: Color): Color = if (c.luminance() > 0.58f) Color(0xFF08090C) else Color.White

// ---------------------------------------------------------------------------
// Palette iOS (system colors)
// ---------------------------------------------------------------------------
object Ios {
    val Blue = Color(0xFF0A84FF)
    val Green = Color(0xFF30D158)
    val Mint = Color(0xFF63E6BE)
    val Teal = Color(0xFF40C8E0)
    val Cyan = Color(0xFF64D2FF)
    val Yellow = Color(0xFFFFD60A)
    val Orange = Color(0xFFFF9F0A)
    val Red = Color(0xFFFF453A)
    val Pink = Color(0xFFFF375F)
    val Purple = Color(0xFFBF5AF2)
    val Indigo = Color(0xFF5E5CE6)
    val Gray = Color(0xFF8E8E93)

    fun lightBackground() = Color(0xFFF2F2F7)
    fun darkBackground() = Color(0xFF000000)
    fun lightCard() = Color(0xFFFFFFFF)
    fun darkCard() = Color(0xFF1C1C1E)
}

private fun schemeDark(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = coloreSopra(accent),
    primaryContainer = accent.copy(alpha = 0.24f),
    onPrimaryContainer = Color.White,
    secondary = Ios.Purple,
    onSecondary = Color.White,
    tertiary = Ios.Cyan,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF9A9AA0),
    outline = Color(0xFF3A3A3C),
    error = Ios.Red,
)

private fun schemeLight(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = coloreSopra(accent),
    primaryContainer = accent.copy(alpha = 0.14f),
    onPrimaryContainer = Color(0xFF0B0B0F),
    secondary = Ios.Purple,
    onSecondary = Color.White,
    tertiary = Color(0xFF007AFF),
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF0A0A0C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFC7C7CC),
    error = Color(0xFFD70015),
)

@Composable
fun DidUpTheme(settings: UiSettings, systemDark: Boolean, content: @Composable () -> Unit) {
    val dark = isDarkMode(settings.themeMode, systemDark)
    val accent = Color(settings.accent)
    val scheme = if (dark) schemeDark(accent) else schemeLight(accent)
    val haptic = LocalHapticFeedback.current
    CompositionLocalProvider(
        LocalGlassDark provides dark,
        LocalGlassSettings provides settings,
        LocalAccent provides accent,
        LocalHaptics provides { tipo -> if (settings.haptics) haptic.performHapticFeedback(tipo) },
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = appTypography(),
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Sfondo: mesh iOS molto morbida
// ---------------------------------------------------------------------------

fun paletteFor(style: Int, accent: Color): List<Color> = when (style) {
    1 -> listOf(Color(0xFFFF9F0A), Color(0xFFFF375F), Color(0xFFBF5AF2))
    2 -> listOf(Color(0xFF8E8E93), Color(0xFF48484A), Color(0xFF2C2C2E))
    3 -> listOf(Color(0xFF00E5FF), Color(0xFFFF2BD6), Color(0xFF7C4DFF))
    4 -> listOf(Color(0xFF64D2FF), Color(0xFF5E5CE6), Color(0xFFD1E9FF))
    else -> listOf(accent, Color(0xFF5E5CE6), Color(0xFFFF375F))
}

/**
 * Sfondo Apple Music: nere profonde con aloni colorati che si muovono lentamente.
 *
 * Ogni alone è un livello già sfocato e viene solo TRASLATO via graphicsLayer:
 * la sfocatura viene rasterizzata una volta e riusata, quindi non costa frame
 * per frame come faceva la Canvas sfocata precedente.
 */
@Composable
fun GlassBackdrop(settings: UiSettings, dark: Boolean, content: @Composable BoxScope.() -> Unit) {
    val accent = Color(settings.accent)
    val palette = remember(settings.backdrop, settings.accent) { paletteFor(settings.backdrop, accent) }
    val base = if (dark) Color(0xFF000000) else Ios.lightBackground()

    val transition = rememberInfiniteTransition(label = "backdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (settings.animate) 46000 else 1_000_000,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    val c0 = palette.getOrElse(0) { accent }
    val c1 = palette.getOrElse(1) { Ios.Indigo }
    val c2 = palette.getOrElse(2) { Ios.Pink }
    val intensity = if (dark) 0.44f else 0.26f
    val blur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.blurDp > 0f) {
        (settings.blurDp * 1.8f).dp
    } else 0.dp

    BoxWithConstraints(Modifier.fillMaxSize().background(base)) {
        val w = maxWidth
        val h = maxHeight

        Alone(c0, intensity, w * 1.05f, -w * 0.30f, -h * 0.16f, w * 0.10f, h * 0.05f, phase, 0.0f, blur)
        Alone(c1, intensity * 0.85f, w * 0.92f, w * 0.42f, h * 0.10f, w * 0.08f, h * 0.06f, phase, 1.4f, blur)
        Alone(c2, intensity * 0.78f, w * 1.10f, -w * 0.35f, h * 0.68f, w * 0.11f, h * 0.04f, phase, 2.6f, blur)
        Alone(c0, intensity * 0.55f, w * 0.85f, w * 0.45f, h * 0.86f, w * 0.07f, h * 0.05f, phase, 4.0f, blur)

        if (settings.noise) {
            Canvas(Modifier.fillMaxSize()) {
                val random = Random(7)
                repeat(160) {
                    val x = random.nextFloat() * size.width
                    val y = random.nextFloat() * size.height
                    drawCircle(
                        color = Color.White.copy(alpha = if (dark) 0.018f else 0.05f),
                        radius = 0.5f + random.nextFloat() * 1.2f,
                        center = Offset(x, y),
                    )
                }
            }
        }

        // Alone luminoso in alto: profondità da vetro, in stile iOS.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (dark) 0.03f else 0.45f),
                        0.30f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1f to (if (dark) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.30f)),
                    )
                )
        )

        content()
    }
}

@Composable
private fun Alone(
    color: Color,
    alpha: Float,
    size: Dp,
    x: Dp,
    y: Dp,
    ampX: Dp,
    ampY: Dp,
    phase: Float,
    seed: Float,
    blur: Dp,
) {
    Box(
        Modifier
            .offset(x, y)
            .size(size)
            .then(if (blur > 0.dp) Modifier.blur(blur) else Modifier)
            .graphicsLayer {
                translationX = ampX.toPx() * cos(phase * 2f * PI.toFloat() + seed)
                translationY = ampY.toPx() * sin(phase * 2f * PI.toFloat() + seed)
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha),
                        color.copy(alpha = alpha * 0.45f),
                        Color.Transparent,
                    ),
                ),
                CircleShape,
            )
    )
}

// ---------------------------------------------------------------------------
// Superfici
// ---------------------------------------------------------------------------

fun Modifier.glass(
    settings: UiSettings,
    dark: Boolean,
    accent: Color,
    shape: Shape = RoundedCornerShape(settings.cornerDp.dp),
    tint: Float = 1f,
): Modifier {
    val cardAlpha = if (dark) {
        (settings.glassOpacity * 2.4f).coerceIn(0.06f, 0.62f) * tint
    } else {
        (0.52f + settings.glassOpacity * 1.1f).coerceIn(0.30f, 0.86f) * tint
    }
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = if (dark) {
                    listOf(
                        Color(0xFF2C2C2E).copy(alpha = cardAlpha),
                        Color(0xFF141416).copy(alpha = cardAlpha * 0.92f),
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = cardAlpha),
                        Color.White.copy(alpha = (cardAlpha * 0.88f).coerceAtLeast(0.24f)),
                    )
                }
            )
        )
        .then(
            if (settings.border) {
                Modifier.border(
                    width = 0.8.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (dark) 0.22f else 0.95f),
                            Color.White.copy(alpha = if (dark) 0.05f else 0.35f),
                            accent.copy(alpha = if (dark) 0.16f else 0.18f),
                        )
                    ),
                    shape = shape,
                )
            } else Modifier
        )
}

fun Modifier.softShadow(shape: Shape, dark: Boolean, strong: Boolean = false): Modifier =
    this.shadow(
        elevation = if (strong) 22.dp else 12.dp,
        shape = shape,
        clip = false,
        ambientColor = Color.Black.copy(alpha = if (dark) 0.55f else 0.10f),
        spotColor = Color.Black.copy(alpha = if (dark) 0.55f else 0.10f),
    )

fun Modifier.glassInnerHighlight(shape: Shape, radius: Dp = 18.dp): Modifier =
    this.border(0.7.dp, Color.White.copy(alpha = 0.10f), shape)

fun Color.overlayOn(base: Color): Color = this.compositeOver(base)

fun blend(a: Color, b: Color, t: Float): Color = lerp(a, b, t.coerceIn(0f, 1f))
