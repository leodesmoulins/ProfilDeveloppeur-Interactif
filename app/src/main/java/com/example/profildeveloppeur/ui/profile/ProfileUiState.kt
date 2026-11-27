package com.example.profildeveloppeur.ui.profile

import com.example.profildeveloppeur.data.DeveloperProfile
import com.example.profildeveloppeur.data.Project
import java.text.Normalizer

/**
 * État de l'interface de l'écran principal.
 *
 * C'est une photo IMMUABLE de tout ce que l'écran doit afficher.
 * Le ViewModel en publie une nouvelle copie (copy(...)) à chaque action de l'utilisateur.
 *
 * @property profile            profil affiché (données locales)
 * @property searchQuery        texte saisi dans le champ de recherche
 * @property showOnlyFavorites  filtre « favoris uniquement » activé ou non
 * @property favoriteProjectIds identifiants des projets marqués comme favoris
 * @property visibleProjects    liste des projets réellement affichés (après recherche + filtre)
 */
data class ProfileUiState(
    val profile: DeveloperProfile,
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val visibleProjects: List<Project> = profile.projects
) {
    /** Nombre de projets affichés, dérivé de la liste visible. */
    val visibleProjectCount: Int get() = visibleProjects.size

    /** Nombre total de favoris (affiché sur le filtre). */
    val favoriteCount: Int get() = favoriteProjectIds.size
}

/**
 * Calcule la liste des projets à afficher.
 *
 * Fonction pure (aucun état, aucune dépendance Android ou Compose) :
 * utilisée par le ViewModel, par les previews et par les tests unitaires.
 *
 * La recherche porte sur le titre, les technologies, la description et l'année.
 * Elle ignore la casse et les accents (« meteo » trouve « Météo Express »).
 */
fun filterProjects(
    projects: List<Project>,
    query: String,
    showOnlyFavorites: Boolean,
    favoriteProjectIds: Set<Int>
): List<Project> {
    val normalizedQuery = query.trim().normalizeForSearch()

    return projects.filter { project ->
        val matchesFavorite = !showOnlyFavorites || project.id in favoriteProjectIds
        val matchesQuery = normalizedQuery.isEmpty() || project.searchableText()
            .normalizeForSearch()
            .contains(normalizedQuery)
        matchesFavorite && matchesQuery
    }
}

/** Texte dans lequel on cherche : titre, technologies, description et année. */
private fun Project.searchableText(): String =
    listOf(title, technologies.joinToString(" "), description, year).joinToString(" ")

/** Passe en minuscules et retire les accents (é → e, ç → c…). */
private fun String.normalizeForSearch(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

/** « 0 projet affiché », « 1 projet affiché », « 4 projets affichés ». */
fun visibleProjectsLabel(count: Int): String =
    if (count > 1) "$count projets affichés" else "$count projet affiché"
