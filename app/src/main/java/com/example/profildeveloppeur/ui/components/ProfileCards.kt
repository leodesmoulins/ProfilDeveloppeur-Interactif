package com.example.profildeveloppeur.ui.components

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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.data.Experience
import com.example.profildeveloppeur.data.Project
import com.example.profildeveloppeur.data.SampleProfiles
import com.example.profildeveloppeur.data.Skill
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/** Nombre maximum de points affichés pour le niveau d'une compétence. */
private const val MAX_SKILL_LEVEL = 5

/**
 * Carte de compétence affichée dans la LazyRow.
 * Le niveau est représenté par 5 points (Row de petites Surface rondes).
 * Pour l'accessibilité, on remplace le contenu par une phrase lisible.
 */
@Composable
fun SkillCard(
    skill: Skill,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .width(136.dp)
            .clearAndSetSemantics {
                contentDescription = "${skill.name}, niveau ${skill.level} sur $MAX_SKILL_LEVEL"
            },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = skill.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            SkillLevel(level = skill.level)
        }
    }
}

/** Niveau de compétence : points pleins (primary) et vides (surfaceVariant). */
@Composable
fun SkillLevel(
    level: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(MAX_SKILL_LEVEL) { index ->
            Surface(
                modifier = Modifier.size(8.dp),
                shape = CircleShape,
                color = if (index < level) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            ) {}
        }
    }
}

/** Petite étiquette de technologie, réutilisée dans les ProjectCard. */
@Composable
fun TechnologyChip(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Carte de projet : titre, année, description, technologies et bouton favori.
 *
 * Composable STATELESS : il ne sait pas où est stocké l'état favori.
 * Il reçoit isFavorite en paramètre et signale le clic avec onFavoriteClick.
 */
@Composable
fun ProjectCard(
    project: Project,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isFavorite) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = project.year,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                FavoriteButton(isFavorite = isFavorite, onClick = onFavoriteClick)
            }
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                project.technologies.forEach { technology ->
                    TechnologyChip(label = technology)
                }
            }
        }
    }
}

/**
 * Bouton étoile pleine / vide. IconToggleButton expose l'état « coché »
 * aux lecteurs d'écran ; la description change selon l'action possible.
 */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onClick() },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
            contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
            tint = if (isFavorite) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Ligne d'expérience : icône (travail ou formation), intitulé, entreprise et période.
 * Utilise une OutlinedCard pour se distinguer visuellement des projets.
 */
@Composable
fun ExperienceItem(
    experience: Experience,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (experience.isEducation) Icons.Outlined.School
                        else Icons.Outlined.WorkOutline,
                        contentDescription = if (experience.isEducation) "Formation"
                        else "Expérience professionnelle"
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = experience.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = experience.company,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = experience.period,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(name = "SkillCard", showBackground = true)
@Composable
private fun SkillCardPreview() {
    ProfilDeveloppeurTheme {
        SkillCard(skill = Skill("Kotlin", 4), modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "ProjectCard", showBackground = true, widthDp = 360)
@Composable
private fun ProjectCardPreview() {
    ProfilDeveloppeurTheme {
        ProjectCard(
            project = SampleProfiles.fullStack.projects.first(),
            isFavorite = true,
            onFavoriteClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(name = "ExperienceItem", showBackground = true, widthDp = 360)
@Composable
private fun ExperienceItemPreview() {
    ProfilDeveloppeurTheme {
        ExperienceItem(
            experience = SampleProfiles.fullStack.experiences[1],
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}
