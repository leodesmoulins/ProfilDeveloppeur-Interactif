package com.example.profildeveloppeur.ui.profile

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContactMail
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.data.DeveloperProfile
import com.example.profildeveloppeur.data.SampleProfiles
import com.example.profildeveloppeur.ui.components.ContactCard
import com.example.profildeveloppeur.ui.components.ExperienceItem
import com.example.profildeveloppeur.ui.components.ProfileHeader
import com.example.profildeveloppeur.ui.components.ProjectCard
import com.example.profildeveloppeur.ui.components.SectionTitle
import com.example.profildeveloppeur.ui.components.SkillCard
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/** Marge horizontale commune à toutes les sections de l'écran. */
private val ScreenPadding = 16.dp

/**
 * Écran principal du profil.
 * Il ne contient aucune logique : il reçoit les données (profile)
 * et signale les actions de l'utilisateur au parent via des callbacks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    onDownloadCvClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Profil développeur") },
                actions = {
                    IconButton(onClick = onDownloadCvClick) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = "Télécharger le CV"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        ProfileContent(
            profile = profile,
            onContactClick = onContactClick,
            onPortfolioClick = onPortfolioClick,
            contentPadding = innerPadding
        )
    }
}

/**
 * Contenu défilant de l'écran.
 *
 * La LazyColumn est le conteneur principal : chaque section est un item,
 * et les projets / expériences sont affichés avec items(...) — un élément
 * de liste par donnée, rendu par un composable réutilisable.
 * Les compétences sont affichées dans une LazyRow horizontale imbriquée.
 */
@Composable
fun ProfileContent(
    profile: DeveloperProfile,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- En-tête : avatar, nom, rôle ---
        item(key = "header") {
            ProfileHeader(
                name = profile.name,
                role = profile.role,
                location = profile.location,
                isAvailable = profile.isAvailable,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding)
            )
        }

        // --- À propos ---
        item(key = "about-title") {
            SectionHeader(title = "À propos", icon = Icons.Outlined.AccountCircle)
        }
        item(key = "about") {
            Text(
                text = profile.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding)
            )
        }

        // --- Compétences : LazyRow horizontale ---
        item(key = "skills-title") {
            SectionHeader(title = "Compétences", icon = Icons.Outlined.Code)
        }
        item(key = "skills") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = profile.skills, key = { it.name }) { skill ->
                    SkillCard(skill = skill)
                }
            }
        }

        // --- Projets : un ProjectCard par projet ---
        item(key = "projects-title") {
            SectionHeader(title = "Projets", icon = Icons.Outlined.FolderOpen)
        }
        items(items = profile.projects, key = { "project-${it.title}" }) { project ->
            ProjectCard(
                project = project,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding)
            )
        }

        // --- Expériences : un ExperienceItem par expérience ---
        item(key = "experiences-title") {
            SectionHeader(title = "Parcours", icon = Icons.Outlined.WorkHistory)
        }
        items(items = profile.experiences, key = { "xp-${it.title}" }) { experience ->
            ExperienceItem(
                experience = experience,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding)
            )
        }

        // --- Contact + actions ---
        item(key = "contact-title") {
            SectionHeader(title = "Contact", icon = Icons.Outlined.ContactMail)
        }
        item(key = "contact") {
            ContactCard(
                email = profile.email,
                location = profile.location,
                availability = profile.availability,
                onContactClick = onContactClick,
                onPortfolioClick = onPortfolioClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding)
            )
        }

        item(key = "bottom-space") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Titre de section avec un espace au-dessus pour séparer les blocs. */
@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector
) {
    SectionTitle(
        title = title,
        icon = icon,
        modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp)
    )
}

// ---------------------------------------------------------------------------
// Previews de l'écran complet
// ---------------------------------------------------------------------------

@Preview(
    name = "Profil – thème clair",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun ProfileScreenLightPreview() {
    ProfilDeveloppeurTheme {
        ProfileScreen(
            profile = SampleProfiles.fullStack,
            onContactClick = {},
            onPortfolioClick = {},
            onDownloadCvClick = {}
        )
    }
}

@Preview(
    name = "Profil – thème sombre",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun ProfileScreenDarkPreview() {
    ProfilDeveloppeurTheme {
        ProfileScreen(
            profile = SampleProfiles.fullStack,
            onContactClick = {},
            onPortfolioClick = {},
            onDownloadCvClick = {}
        )
    }
}

@Preview(
    name = "Autre profil – Android junior (non disponible)",
    showBackground = true,
    heightDp = 1400
)
@Composable
private fun ProfileContentJuniorPreview() {
    ProfilDeveloppeurTheme {
        ProfileContent(
            profile = SampleProfiles.androidJunior,
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}
