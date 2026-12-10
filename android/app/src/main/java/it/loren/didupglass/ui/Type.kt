package it.loren.didupglass.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import it.loren.didupglass.R

/**
 * Tipografia in stile iOS: Plus Jakarta Sans (geometrica, molto vicina a SF Pro)
 * con tracking negativo sui titoli grandi, come fa Convx.
 */
@OptIn(ExperimentalTextApi::class)
val AppFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(520)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(620)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(720)),
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(800)),
    ),
)

private fun appText(
    weight: FontWeight,
    size: Int,
    line: Int,
    spacing: Double,
) = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

fun appTypography(): Typography = Typography(
    displayLarge = appText(FontWeight.Bold, 56, 60, -1.6),
    displayMedium = appText(FontWeight.Bold, 46, 50, -1.2),
    displaySmall = appText(FontWeight.Bold, 38, 44, -1.0),
    headlineLarge = appText(FontWeight.Bold, 32, 38, -0.7),
    headlineMedium = appText(FontWeight.Bold, 28, 34, -0.5),
    headlineSmall = appText(FontWeight.SemiBold, 23, 29, -0.4),
    titleLarge = appText(FontWeight.SemiBold, 20, 26, -0.3),
    titleMedium = appText(FontWeight.SemiBold, 16, 22, -0.1),
    titleSmall = appText(FontWeight.SemiBold, 14, 19, 0.0),
    bodyLarge = appText(FontWeight.Normal, 16, 23, 0.1),
    bodyMedium = appText(FontWeight.Normal, 14, 20, 0.1),
    bodySmall = appText(FontWeight.Normal, 12, 17, 0.1),
    labelLarge = appText(FontWeight.Medium, 14, 19, 0.1),
    labelMedium = appText(FontWeight.Medium, 12, 16, 0.2),
    labelSmall = appText(FontWeight.Medium, 11, 14, 0.3),
)
