package it.loren.didupglass.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Tipografia Apple Music
// ---------------------------------------------------------------------------

@Composable
fun appleLargeTitle(): TextStyle = MaterialTheme.typography.headlineLarge.copy(
    fontSize = 34.sp,
    lineHeight = 39.sp,
    letterSpacing = (-0.9).sp,
    fontWeight = FontWeight.Bold,
)

@Composable
fun appleSection(): TextStyle = MaterialTheme.typography.titleLarge.copy(
    fontSize = 22.sp,
    lineHeight = 27.sp,
    letterSpacing = (-0.5).sp,
    fontWeight = FontWeight.Bold,
)

@Composable
fun appleCardTitle(): TextStyle = MaterialTheme.typography.titleSmall.copy(
    fontSize = 14.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.SemiBold,
)

@Composable
fun appleCardSubtitle(): TextStyle = MaterialTheme.typography.bodySmall.copy(
    fontSize = 12.sp,
    lineHeight = 15.sp,
)

@Composable
private fun coloreSecondario(): Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.52f)

// ---------------------------------------------------------------------------
// Schermata con grande titolo che collassa
// ---------------------------------------------------------------------------

@Composable
fun AppleScreen(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    state: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 108.dp,
    content: LazyListScope.() -> Unit,
) {
    val dark = LocalGlassDark.current
    val collapsed by remember {
        derivedStateOf {
            state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > 76
        }
    }

    Box(modifier.fillMaxSize()) {
        androidx.compose.foundation.lazy.LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding),
        ) {
            item(key = "__apple_header") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                title,
                                style = appleLargeTitle(),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = coloreSecondario(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            content = actions,
                        )
                    }
                }
            }
            content()
        }

        AnimatedVisibility(
            visible = collapsed,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(130)),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            if (dark) Color(0xFF0A0A0C) else Color(0xFFF7F7FA)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 56.dp),
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.7.dp)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f))
                )
            }
        }
    }
}

/** Header compatto per le schermate sovrapposte (dettaglio Apple Music). */
@Composable
fun DetailHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val haptics = LocalHaptics.current
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .pressable {
                    haptics(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                "Indietro",
                tint = LocalAccent.current,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
        Spacer(Modifier.width(8.dp))
    }
}

// ---------------------------------------------------------------------------
// Barra inferiore in stile Apple Music
// ---------------------------------------------------------------------------

private data class AppleTab(val icon: ImageVector, val label: String)

private val APPLE_TABS = listOf(
    AppleTab(Icons.Rounded.Home, "Scopri"),
    AppleTab(Icons.Rounded.Assessment, "Voti"),
    AppleTab(Icons.Rounded.AutoAwesome, "Buste"),
    AppleTab(Icons.Rounded.History, "Tutto"),
    AppleTab(Icons.Rounded.Search, "Cerca"),
)

@Composable
fun AppleTabBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badgeBuste: Int = 0,
) {
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val haptics = LocalHaptics.current
    val onBackground = MaterialTheme.colorScheme.onBackground
    val count = APPLE_TABS.size

    val selectedNow by rememberUpdatedState(selected)
    val onSelectNow by rememberUpdatedState(onSelect)

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 28.dp, bottom = 12.dp)
    ) {
        val itemWidth = maxWidth / count
        val barHeight = 66.dp
        val bubbleSize = 82.dp
        val shape = RoundedCornerShape(barHeight / 2)

        // La bolla scivola da un tab all'altro con una molla morbida.
        val bubbleX by animateDpAsState(
            targetValue = itemWidth * selected + (itemWidth - bubbleSize) / 2,
            animationSpec = spring(dampingRatio = 0.52f, stiffness = 300f),
            label = "bubbleX",
        )

        // Corpo "glass" flottante della barra.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
                .shadow(18.dp, shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (dark) Color(0xD9111113) else Color(0xEAFFFFFF),
                            if (dark) Color(0xF70A0A0C) else Color(0xF5F3F3F7),
                        )
                    )
                )
                .border(0.7.dp, onBackground.copy(alpha = 0.13f), shape)
        )

        // Alone del tab attivo, disegnato sopra al vetro e sotto alle icone.
        Box(
            Modifier
                .offset(x = bubbleX, y = (bubbleSize - barHeight) / 2)
                .size(bubbleSize)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (dark) 0.34f else 0.24f),
                            accent.copy(alpha = if (dark) 0.12f else 0.09f),
                            Color.Transparent,
                        )
                    ),
                    shape = CircleShape,
                )
        )

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
                // Slider: trascinando la barra si cambia tab, come in ConvX.
                .pointerInput(itemWidth, count) {
                    val widthPx = itemWidth.toPx()
                    var accum = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { accum = 0f },
                    ) { change, dragAmount ->
                        change.consume()
                        accum += dragAmount
                        val soglia = widthPx * 0.55f
                        val attuale = selectedNow
                        when {
                            accum > soglia && attuale < count - 1 -> {
                                accum -= widthPx
                                haptics(HapticFeedbackType.TextHandleMove)
                                onSelectNow(attuale + 1)
                            }
                            accum < -soglia && attuale > 0 -> {
                                accum += widthPx
                                haptics(HapticFeedbackType.TextHandleMove)
                                onSelectNow(attuale - 1)
                            }
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            APPLE_TABS.forEachIndexed { index, tab ->
                val selectedTab = index == selected
                val scale by animateFloatAsState(
                    targetValue = if (selectedTab) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.42f, stiffness = 520f),
                    label = "tabScale$index",
                )
                val tint by animateColorAsState(
                    targetValue = if (selectedTab) accent else onBackground.copy(alpha = 0.52f),
                    label = "tabTint$index",
                )
                Column(
                    Modifier
                        .weight(1f)
                        .height(barHeight)
                        .pressable(scaleDown = 0.92f) {
                            if (!selectedTab) haptics(HapticFeedbackType.TextHandleMove)
                            onSelect(index)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier
                                .size(23.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                },
                        )
                        if (index == 2 && badgeBuste > 0) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 7.dp, y = (-3).dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                                    .border(
                                        1.5.dp,
                                        if (dark) Color(0xFF0A0A0C) else Color.White,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (badgeBuste > 9) "9+" else "$badgeBuste",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = coloreSopra(accent),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp),
                        fontWeight = if (selectedTab) FontWeight.SemiBold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Bottone circolare piatto in stile Apple Music (non "glass"). */
@Composable
fun AppleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    tint: Color = MaterialTheme.colorScheme.onBackground,
    background: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
) {
    val haptics = LocalHaptics.current
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .pressable(scaleDown = 0.90f) {
                haptics(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(size * 0.47f))
    }
}

// ---------------------------------------------------------------------------
// Sezioni, scaffali e card
// ---------------------------------------------------------------------------

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    top: Dp = 24.dp,
) {
    val accent = LocalAccent.current
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = top, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = appleSection(),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (action != null && onAction != null) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .pressable(scaleDown = 0.92f, onClick = onAction)
                    .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    action,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = accent,
                )
                Icon(
                    Icons.Rounded.ChevronRight,
                    null,
                    tint = accent,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
fun <T> Shelf(
    items: List<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    itemSpacing: Dp = 14.dp,
    content: @Composable (T) -> Unit,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
    ) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            Appear(delayMillis = (index * 38).coerceAtMost(320)) {
                content(item)
            }
        }
    }
}

/**
 * Card "album" di Apple Music: artwork quadrato, titolo e sottotitolo.
 */
@Composable
fun ArtCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    badge: String? = null,
    badgeColor: Color = LocalAccent.current,
    onClick: (() -> Unit)? = null,
    art: @Composable BoxScope.() -> Unit,
) {
    val haptics = LocalHaptics.current
    Column(
        modifier
            .width(136.dp)
            .then(
                if (onClick != null) Modifier.pressable(scaleDown = 0.94f) {
                    haptics(HapticFeedbackType.TextHandleMove)
                    onClick()
                } else Modifier
            )
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            art()
            if (badge != null) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(badgeColor)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = coloreSopra(badgeColor),
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            title,
            style = appleCardTitle(),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                subtitle,
                style = appleCardSubtitle(),
                color = coloreSecondario(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Riga stile elenco Apple Music (brano / album). */
@Composable
fun MusicRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: @Composable () -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val haptics = LocalHaptics.current
    Row(
        modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.pressable(scaleDown = 0.985f) {
                    haptics(HapticFeedbackType.TextHandleMove)
                    onClick()
                } else Modifier
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = appleCardSubtitle(),
                    color = coloreSecondario(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing,
        )
    }
}

@Composable
fun AppleDivider(modifier: Modifier = Modifier, startIndent: Dp = 20.dp) {
    Box(
        modifier
            .padding(start = startIndent)
            .fillMaxWidth()
            .height(0.6.dp)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
    )
}

@Composable
fun AppleEmpty(text: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 34.dp, horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            null,
            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.20f),
            modifier = Modifier.size(38.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = coloreSecondario(),
            textAlign = TextAlign.Center,
        )
    }
}

// ---------------------------------------------------------------------------
// Ricerca
// ---------------------------------------------------------------------------

@Composable
fun AppleSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Artisti, brani, album…",
) {
    val dark = LocalGlassDark.current
    val accent = LocalAccent.current
    val keyboard = LocalSoftwareKeyboardController.current
    val background = if (dark) Color.White.copy(alpha = 0.09f) else Color(0xFF767680).copy(alpha = 0.12f)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
        ),
        cursorBrush = SolidColor(accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(background)
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Search,
                    null,
                    tint = coloreSecondario(),
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = coloreSecondario(),
                            maxLines = 1,
                        )
                    }
                    inner()
                }
                if (value.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        "Cancella",
                        tint = coloreSecondario(),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onValueChange("") },
                    )
                }
            }
        },
    )
}

@Composable
fun CategoryTile(
    title: String,
    emoji: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val haptics = LocalHaptics.current
    Box(
        modifier
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        color.copy(alpha = 0.95f),
                        blend(color, Color.Black, 0.35f).copy(alpha = 0.95f),
                    )
                )
            )
            .pressable(scaleDown = 0.96f) {
                haptics(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(12.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.TopStart),
        )
        Text(
            emoji,
            fontSize = 28.sp,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}
