package com.example.profildeveloppeur.ui.profile

import androidx.lifecycle.ViewModel
import com.example.profildeveloppeur.data.DeveloperProfile
import com.example.profildeveloppeur.data.SampleProfiles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel de l'écran principal.
 *
 * Rôle :
 * - détenir l'état principal de l'écran (recherche, filtre, favoris, liste affichée) ;
 * - exposer cet état en lecture seule via un StateFlow ;
 * - recevoir les événements de l'interface et calculer le nouvel état.
 *
 * Il ne dépend d'aucun composant Compose : il ne manipule que des données Kotlin.
 * Il survit aux changements de configuration (rotation, passage clair / sombre).
 */
class ProfileViewModel(
    profile: DeveloperProfile = SampleProfiles.fullStack
) : ViewModel() {

    // État MODIFIABLE : privé, seul le ViewModel peut le changer.
    private val _uiState = MutableStateFlow(ProfileUiState(profile = profile))

    // État PUBLIC : lecture seule, observé par l'interface.
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** L'utilisateur tape dans le champ de recherche. */
    fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
    }

    /** L'utilisateur active / désactive le filtre « favoris uniquement ». */
    fun onToggleFavoriteFilter() {
        updateState { it.copy(showOnlyFavorites = !it.showOnlyFavorites) }
    }

    /** L'utilisateur ajoute ou retire un projet des favoris. */
    fun onFavoriteClick(projectId: Int) {
        updateState { state ->
            val favorites = state.favoriteProjectIds
            val newFavorites = if (projectId in favorites) favorites - projectId
            else favorites + projectId
            state.copy(favoriteProjectIds = newFavorites)
        }
    }

    /** Remet la recherche et le filtre à zéro (bouton de l'état « aucun résultat »). */
    fun onResetFilters() {
        updateState { it.copy(searchQuery = "", showOnlyFavorites = false) }
    }

    /**
     * Applique une modification puis recalcule la liste visible,
     * pour que visibleProjects soit toujours cohérente avec les autres valeurs.
     */
    private fun updateState(transform: (ProfileUiState) -> ProfileUiState) {
        _uiState.update { current ->
            val next = transform(current)
            next.copy(
                visibleProjects = filterProjects(
                    projects = next.profile.projects,
                    query = next.searchQuery,
                    showOnlyFavorites = next.showOnlyFavorites,
                    favoriteProjectIds = next.favoriteProjectIds
                )
            )
        }
    }
}
