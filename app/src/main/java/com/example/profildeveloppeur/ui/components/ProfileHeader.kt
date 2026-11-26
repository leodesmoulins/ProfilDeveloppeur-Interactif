package com.example.profildeveloppeur.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.R
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/**
 * En-tête du profil : avatar avec badge, nom, rôle et localisation.
 * La Surface utilise la forme extraLarge et la couleur primaryContainer du thème.
 */
@Composable
fun ProfileHeader(
    name: String,
    role: String,
    location: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarWithBadge(
                contentDescription = "Photo de profil de $name",
                isAvailable = isAvailable
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = role,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null, // décoratif : le texte suffit
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = location, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/**
 * Avatar circulaire avec un badge de disponibilité superposé.
 * Le Box permet d'empiler l'Image et le badge, aligné en bas à droite.
 */
@Composable
fun AvatarWithBadge(
    contentDescription: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp
) {
    Box(modifier = modifier.size(size)) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(4.dp, MaterialTheme.colorScheme.surface)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_avatar_placeholder),
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .clip(CircleShape)
            )
        }
        AvailabilityBadge(
            isAvailable = isAvailable,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
        )
    }
}

/** Petit badge rond : vert (tertiary) si disponible, orange (secondary) sinon. */
@Composable
fun AvailabilityBadge(
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (isAvailable) MaterialTheme.colorScheme.tertiary
    else MaterialTheme.colorScheme.secondary
    val contentColor = if (isAvailable) MaterialTheme.colorScheme.onTertiary
    else MaterialTheme.colorScheme.onSecondary

    Surface(
        modifier = modifier.size(28.dp),
        shape = CircleShape,
        color = color,
        contentColor = contentColor,
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isAvailable) Icons.Filled.Check else Icons.Filled.Schedule,
                contentDescription = if (isAvailable) "Disponible" else "Non disponible",
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/** Titre de section avec une icône, réutilisé pour chaque bloc de l'écran. */
@Composable
fun SectionTitle(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Preview(name = "En-tête – disponible", showBackground = true)
@Composable
private fun ProfileHeaderPreview() {
    ProfilDeveloppeurTheme {
        ProfileHeader(
            name = "Léo D.",
            role = "Développeur full-stack",
            location = "Paris, France",
            isAvailable = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}
