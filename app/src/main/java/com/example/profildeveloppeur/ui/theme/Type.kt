package com.example.profildeveloppeur.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typographie personnalisée : on part de la typographie Material 3 par défaut
 * et on ajuste uniquement les styles utilisés par l'écran (titres plus marqués,
 * corps de texte plus aéré). Les tailles restent celles de l'échelle M3.
 */
private val Default = Typography()

val Typography = Typography(
    headlineMedium = Default.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = Default.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Default.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Default.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.copy(lineHeight = 24.sp),
    bodyMedium = Default.bodyMedium.copy(lineHeight = 21.sp),
    labelLarge = Default.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    // Style « code » utilisé pour les petites étiquettes de technologies.
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    )
)
