package it.loren.didupglass.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Card e gruppi in stile iOS (inset grouped)
// ---------------------------------------------------------------------------

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    padding: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(padding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val settings = LocalGlassSettings.current
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val finalShape = shape ?: RoundedCornerShape(settings.cornerDp.dp)
    val base = modifier
        .softShadow(finalShape, dark)
        .glass(settings, dark, accent, finalShape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    Column(modifier = base) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

/** Gruppo iOS: header in sentence case sopra una card con angoli continui. */
@Composable
fun IosGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val settings = LocalGlassSettings.current
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(settings.cornerDp.dp)
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 7.dp),
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .softShadow(shape, dark)
                .glass(settings, dark, accent, shape),
            content = content,
        )
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.42f),
                lineHeight = 15.sp,
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 7.dp),
            )
        }
    }
}

@Composable
fun IosDivider(startIndent: Dp = 16.dp) {
    Box(
        Modifier
            .padding(start = startIndent)
            .fillMaxWidth()
            .height(0.7.dp)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.09f))
    )
}

@Composable
fun IosRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    emoji: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = LocalAccent.current,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji != null) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 17.sp)
            }
            Spacer(Modifier.width(12.dp))
        } else if (icon != null) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(12.dp))
        }

        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        } else if (showChevron) {
            Icon(
                Icons.Rounded.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.28f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 18.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
            modifier = Modifier.weight(1f),
        )
        action?.invoke()
    }
}

// ---------------------------------------------------------------------------
// Controlli
// ---------------------------------------------------------------------------

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    val bg by animateColorAsState(
        if (selected) accent else if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.62f),
        label = "chipBg",
    )
    val fg = if (selected) coloreSopra(accent) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 9.dp),
    ) {
        Text(text, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

/** Segmented control iOS: capsula con pillola che scorre. */
@Composable
fun IosSegmented(
    options: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    val track = if (dark) Color.White.copy(alpha = 0.09f) else Color(0xFF767680).copy(alpha = 0.14f)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(track)
            .padding(3.dp)
    ) {
        val itemWidth = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(itemWidth * selected, spring(stiffness = Spring.StiffnessMediumLow), label = "seg")
        Box(
            Modifier
                .offset(x = offset)
                .width(itemWidth)
                .height(34.dp)
                .softShadow(CircleShape, dark)
                .clip(CircleShape)
                .background(accent)
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            options.forEachIndexed { index, label ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable { onChange(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (index == selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (index == selected) coloreSopra(accent)
                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun AccentButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit,
) {
    val accent = LocalAccent.current
    val dark = LocalGlassDark.current
    val alpha = if (enabled && !loading) 1f else 0.45f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .softShadow(RoundedCornerShape(17.dp), dark, strong = true)
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = alpha), blend(accent, Color.Black, 0.20f).copy(alpha = alpha))
                )
            )
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = coloreSopra(accent), strokeWidth = 2.4.dp)
        } else {
            Text(
                text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = coloreSopra(accent),
            )
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onBackground,
) {
    val settings = LocalGlassSettings.current
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    Box(
        modifier = modifier
            .size(44.dp)
            .softShadow(CircleShape, dark)
            .glass(settings, dark, accent, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = LocalAccent.current,
    onClick: (() -> Unit)? = null,
) {
    val settings = LocalGlassSettings.current
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .softShadow(shape, dark)
            .glass(settings, dark, accent, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(13.dp),
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(tint.copy(alpha = 0.17f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(9.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
            maxLines = 1,
        )
    }
}

@Composable
fun EmptyState(text: String, icon: ImageVector) {
    GlassCard(Modifier.fillMaxWidth(), padding = 22.dp) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                icon,
                null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val accent = LocalAccent.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onChange(!checked) }
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.46f),
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { if (enabled) onChange(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.16f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
fun SliderRow(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
            )
        }
        Spacer(Modifier.height(8.dp))
        IosSlider(value = value, onValueChange = onChange, range = range)
    }
}

/** Slider iOS: binario sottile, pollice grande con ombra, tap e trascinamento ovunque. */
@Composable
fun IosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    accent: Color = LocalAccent.current,
) {
    val span = (range.endInclusive - range.start).takeIf { it != 0f } ?: 1f
    val fraction = ((value - range.start) / span).coerceIn(0f, 1f)
    val anim by animateFloatAsState(fraction, spring(stiffness = Spring.StiffnessMediumLow), label = "slider")
    val thumb = 26.dp
    val trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.13f)

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(range) {
                val widthPx = size.width.toFloat()
                fun update(x: Float) {
                    val f = (x / widthPx).coerceIn(0f, 1f)
                    onValueChange(range.start + f * (range.endInclusive - range.start))
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    update(down.position.x)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        update(change.position.x)
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val offset = (maxWidth - thumb) * anim
        Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(trackColor))
        Box(Modifier.fillMaxWidth(anim).height(9.dp).clip(CircleShape).background(accent))
        Box(
            Modifier
                .offset(x = offset)
                .size(thumb)
                .softShadow(CircleShape, LocalGlassDark.current)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(accent.copy(alpha = 0.0f)))
        }
    }
}

// ---------------------------------------------------------------------------
// Overlay
// ---------------------------------------------------------------------------

@Composable
fun LoadingOverlay(text: String) {
    val dark = LocalGlassDark.current
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (dark) 0.45f else 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(Modifier.width(230.dp), padding = 22.dp) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    Modifier.size(30.dp),
                    color = LocalAccent.current,
                    strokeWidth = 3.dp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(text: String, onDismiss: () -> Unit) {
    val settings = LocalGlassSettings.current
    val dark = LocalGlassDark.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .softShadow(shape, dark)
            .clip(shape)
            .background(Ios.Red.copy(alpha = if (dark) 0.28f else 0.16f))
            .clickable(onClick = onDismiss)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = if (dark) Color(0xFFFFB4B0) else Color(0xFF9B0000),
        )
        Text(
            "OK",
            style = MaterialTheme.typography.labelLarge,
            color = LocalAccent.current,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

@Composable
fun DividerLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(0.7.dp)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.09f))
    )
}

@Composable
fun Badge(text: String, color: Color = LocalAccent.current) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.48f),
                )
            }
        }
        if (actions != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
        }
    }
}

@Composable
fun BoxScope.OverlayScrim(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.30f))
            .clickable(onClick = onClick)
    )
}

fun Modifier.rotateIf(condition: Boolean, degrees: Float): Modifier =
    if (condition) this.graphicsLayer(rotationZ = degrees) else this
