package com.example.profildeveloppeur.ui.profile

import com.example.profildeveloppeur.data.SampleProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires du ViewModel : on vérifie que chaque action
 * publie le bon nouvel état dans le StateFlow.
 */
class ProfileViewModelTest {

    private val allProjects = SampleProfiles.fullStack.projects

    @Test
    fun `etat initial - recherche vide, aucun favori, tous les projets`() {
        val state = ProfileViewModel().uiState.value

        assertEquals("", state.searchQuery)
        assertFalse(state.showOnlyFavorites)
        assertTrue(state.favoriteProjectIds.isEmpty())
        assertEquals(allProjects, state.visibleProjects)
    }

    @Test
    fun `la recherche filtre par titre sans tenir compte des accents ni de la casse`() {
        val viewModel = ProfileViewModel()

        viewModel.onSearchQueryChange("METEO")

        assertEquals(listOf("Météo Express"), viewModel.uiState.value.visibleProjects.map { it.title })
    }

    @Test
    fun `la recherche filtre par technologie`() {
        val viewModel = ProfileViewModel()

        viewModel.onSearchQueryChange("docker")

        assertEquals(listOf(3, 5), viewModel.uiState.value.visibleProjects.map { it.id })
    }

    @Test
    fun `ajouter puis retirer un favori`() {
        val viewModel = ProfileViewModel()

        viewModel.onFavoriteClick(2)
        assertEquals(setOf(2), viewModel.uiState.value.favoriteProjectIds)

        viewModel.onFavoriteClick(2)
        assertTrue(viewModel.uiState.value.favoriteProjectIds.isEmpty())
    }

    @Test
    fun `le filtre favoris n'affiche que les favoris et suit leurs changements`() {
        val viewModel = ProfileViewModel()
        viewModel.onFavoriteClick(1)
        viewModel.onFavoriteClick(4)

        viewModel.onToggleFavoriteFilter()
        assertEquals(listOf(1, 4), viewModel.uiState.value.visibleProjects.map { it.id })

        // Retirer un favori pendant que le filtre est actif met la liste à jour.
        viewModel.onFavoriteClick(1)
        assertEquals(listOf(4), viewModel.uiState.value.visibleProjects.map { it.id })
        assertEquals(1, viewModel.uiState.value.visibleProjectCount)
    }

    @Test
    fun `recherche et filtre se combinent puis se reinitialisent`() {
        val viewModel = ProfileViewModel()
        viewModel.onFavoriteClick(1)
        viewModel.onFavoriteClick(5)
        viewModel.onToggleFavoriteFilter()
        viewModel.onSearchQueryChange("kotlin")

        assertEquals(listOf(1), viewModel.uiState.value.visibleProjects.map { it.id })

        viewModel.onResetFilters()
        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertFalse(state.showOnlyFavorites)
        assertEquals(setOf(1, 5), state.favoriteProjectIds) // les favoris sont conservés
        assertEquals(allProjects.size, state.visibleProjectCount)
    }

    @Test
    fun `libelle du compteur au singulier et au pluriel`() {
        assertEquals("0 projet affiché", visibleProjectsLabel(0))
        assertEquals("1 projet affiché", visibleProjectsLabel(1))
        assertEquals("4 projets affichés", visibleProjectsLabel(4))
    }
}
