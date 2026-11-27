package com.example.profildeveloppeur.ui.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Container : fait le lien entre le ViewModel et Compose.
 *
 * 1. récupère le ViewModel (viewModel() le crée ou réutilise celui existant) ;
 * 2. collecte le StateFlow avec collectAsState() ;
 * 3. transmet les valeurs de l'état à l'écran ;
 * 4. transmet les fonctions du ViewModel comme callbacks.
 *
 * ProfileScreen, lui, ne connaît pas le ViewModel.
 */
@Composable
fun ProfileContainer(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    // Chaque nouvelle valeur publiée par le StateFlow provoque une recomposition.
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        profile = uiState.profile,
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        visibleProjects = uiState.visibleProjects,
        onResetFilters = viewModel::onResetFilters,
        onContactClick = {
            // Pas de vraie action : on pourrait ouvrir l'application mail ici.
        },
        onPortfolioClick = {
            // Pas de vraie action : on pourrait ouvrir le portfolio dans le navigateur.
        },
        onDownloadCvClick = {
            // Pas de vraie action : on pourrait télécharger le CV en PDF.
        },
        modifier = modifier
    )
}
