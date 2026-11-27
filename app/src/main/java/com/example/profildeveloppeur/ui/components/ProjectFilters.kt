package com.example.profildeveloppeur.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.ui.profile.visibleProjectsLabel
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/**
 * Champ de recherche des projets (stateless).
 * La valeur affichée vient du parent (query) et chaque frappe est remontée
 * via onQueryChange : c'est le ViewModel qui décide du nouvel état.
 */
@Composable
fun ProjectSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        placeholder = { Text("Titre, technologie, année…") },
        label = { Text("Rechercher un projet") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Effacer la recherche")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}

/**
 * Ligne sous la recherche : compteur de projets visibles + filtre « favoris ».
 * Le compteur est une « live region » : TalkBack annonce son changement.
 */
@Composable
fun ProjectFilterBar(
    visibleCount: Int,
    favoriteCount: Int,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = visibleProjectsLabel(visibleCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        FilterChip(
            selected = showOnlyFavorites,
            onClick = onToggleFavoriteFilter,
            label = { Text("Favoris uniquement ($favoriteCount)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.secondary
            )
        )
    }
}

/** Message affiché quand la recherche et / ou le filtre ne renvoient aucun projet. */
@Composable
fun EmptyProjectsMessage(
    showOnlyFavorites: Boolean,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (showOnlyFavorites) "Aucun projet favori ne correspond."
                else "Aucun projet ne correspond à la recherche.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onResetFilters) {
                Text("Réinitialiser la recherche")
            }
        }
    }
}

@Preview(name = "Recherche + filtre", showBackground = true, widthDp = 380)
@Composable
private fun ProjectFiltersPreview() {
    ProfilDeveloppeurTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ProjectSearchField(query = "kotlin", onQueryChange = {})
            Spacer(modifier = Modifier.height(8.dp))
            ProjectFilterBar(
                visibleCount = 2,
                favoriteCount = 3,
                showOnlyFavorites = true,
                onToggleFavoriteFilter = {}
            )
        }
    }
}

@Preview(name = "Aucun résultat", showBackground = true, widthDp = 380)
@Composable
private fun EmptyProjectsMessagePreview() {
    ProfilDeveloppeurTheme {
        EmptyProjectsMessage(
            showOnlyFavorites = false,
            onResetFilters = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
