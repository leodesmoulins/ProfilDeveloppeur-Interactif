package com.example.profildeveloppeur.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Formes de l'application, accessibles via MaterialTheme.shapes :
 * - small      : étiquettes de technologies, badges
 * - medium     : cartes de compétences
 * - large      : cartes de section (projets, contact…)
 * - extraLarge : bandeau d'en-tête du profil
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(32.dp)
)
