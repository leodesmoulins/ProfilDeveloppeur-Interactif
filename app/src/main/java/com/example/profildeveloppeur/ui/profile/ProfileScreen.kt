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
import com.example.profildeveloppeur.data.Project
import com.example.profildeveloppeur.data.SampleProfiles
import com.example.profildeveloppeur.ui.components.ContactCard
import com.example.profildeveloppeur.ui.components.EmptyProjectsMessage
import com.example.profildeveloppeur.ui.components.ExperienceItem
import com.example.profildeveloppeur.ui.components.ProfileHeader
import com.example.profildeveloppeur.ui.components.ProjectCard
import com.example.profildeveloppeur.ui.components.ProjectFilterBar
import com.example.profildeveloppeur.ui.components.ProjectSearchField
import com.example.profildeveloppeur.ui.components.SectionTitle
import com.example.profildeveloppeur.ui.components.SkillCard
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/** Marge horizontale commune à toutes les sections de l'écran. */
private val ScreenPadding = 16.dp

/**
 * Écran principal du profil — composable STATELESS.
 *
 * - Il reçoit toutes les valeurs à afficher en paramètres
 *   (searchQuery, showOnlyFavorites, favoriteProjectIds, visibleProjects…).
 * - Il reçoit toutes les actions sous forme de callbacks
 *   (onSearchQueryChange, onToggleFavoriteFilter, onFavoriteClick…).
 * - Il ne sait pas où ni comment l'état est stocké : il ne connaît pas le ViewModel.
 *
 * C'est ce qui permet de l'afficher dans les previews avec n'importe quel état.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: Set<Int>,
    onFavoriteClick: (projectId: Int) -> Unit,
    visibleProjects: List<Project>,
    onResetFilters: () -> Unit,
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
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

            // --- Projets : recherche, filtre, compteur et liste ---
            item(key = "projects-title") {
                SectionHeader(title = "Projets", icon = Icons.Outlined.FolderOpen)
            }
            item(key = "projects-search") {
                ProjectSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
            }
            item(key = "projects-filter") {
                ProjectFilterBar(
                    visibleCount = visibleProjects.size,
                    favoriteCount = favoriteProjectIds.size,
                    showOnlyFavorites = showOnlyFavorites,
                    onToggleFavoriteFilter = onToggleFavoriteFilter,
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
            }
            if (visibleProjects.isEmpty()) {
                item(key = "projects-empty") {
                    EmptyProjectsMessage(
                        showOnlyFavorites = showOnlyFavorites,
                        onResetFilters = onResetFilters,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ScreenPadding)
                    )
                }
            }
            // La clé = id du projet : Compose suit chaque carte quand la liste change.
            items(items = visibleProjects, key = { "project-${it.id}" }) { project ->
                ProjectCard(
                    project = project,
                    isFavorite = project.id in favoriteProjectIds,
                    onFavoriteClick = { onFavoriteClick(project.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding)
                        .animateItem()
                )
            }

            // --- Expériences ---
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

            // --- Contact (contient l'état local afficher / masquer) ---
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
// Previews : elles appellent directement ProfileScreen (stateless),
// sans ViewModel. L'état est construit à la main pour chaque cas.
// ---------------------------------------------------------------------------

/** Affiche ProfileScreen pour un état donné (sans ViewModel). */
@Composable
private fun ProfileScreenPreviewContent(
    searchQuery: String,
    showOnlyFavorites: Boolean,
    favoriteProjectIds: Set<Int>
) {
    val profile = SampleProfiles.fullStack
    ProfilDeveloppeurTheme {
        ProfileScreen(
            profile = profile,
            searchQuery = searchQuery,
            onSearchQueryChange = {},
            showOnlyFavorites = showOnlyFavorites,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = favoriteProjectIds,
            onFavoriteClick = {},
            visibleProjects = filterProjects(
                projects = profile.projects,
                query = searchQuery,
                showOnlyFavorites = showOnlyFavorites,
                favoriteProjectIds = favoriteProjectIds
            ),
            onResetFilters = {},
            onContactClick = {},
            onPortfolioClick = {},
            onDownloadCvClick = {}
        )
    }
}

/** Preview 1 : recherche vide, tous les projets affichés, aucun favori. */
@Preview(name = "1 – Recherche vide, aucun favori", showBackground = true, heightDp = 2600)
@Composable
private fun ProfileScreenDefaultPreview() {
    ProfileScreenPreviewContent(
        searchQuery = "",
        showOnlyFavorites = false,
        favoriteProjectIds = emptySet()
    )
}

/** Preview 2 : recherche active, filtre favoris activé, plusieurs favoris. */
@Preview(name = "2 – Recherche « kotlin » + favoris uniquement", showBackground = true, heightDp = 2000)
@Composable
private fun ProfileScreenFilteredPreview() {
    ProfileScreenPreviewContent(
        searchQuery = "kotlin",
        showOnlyFavorites = true,
        favoriteProjectIds = setOf(1, 4, 5)
    )
}

/** Preview 3 : même état que la preview 2, en thème sombre. */
@Preview(
    name = "3 – Filtré, thème sombre",
    showBackground = true,
    heightDp = 2000,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun ProfileScreenFilteredDarkPreview() {
    ProfileScreenPreviewContent(
        searchQuery = "kotlin",
        showOnlyFavorites = true,
        favoriteProjectIds = setOf(1, 4, 5)
    )
}

/** Preview 4 : aucun résultat (recherche sans correspondance). */
@Preview(name = "4 – Aucun résultat", showBackground = true, heightDp = 2000)
@Composable
private fun ProfileScreenEmptyPreview() {
    ProfileScreenPreviewContent(
        searchQuery = "swift",
        showOnlyFavorites = false,
        favoriteProjectIds = setOf(2)
    )
}
