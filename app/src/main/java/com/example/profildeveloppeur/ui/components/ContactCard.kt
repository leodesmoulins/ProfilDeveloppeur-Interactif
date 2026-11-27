package com.example.profildeveloppeur.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.data.SampleProfiles
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

/**
 * Zone de contact : informations en lecture seule + deux actions.
 *
 * ÉTAT LOCAL : l'affichage / masquage des informations de contact est un
 * simple détail d'interface. Il ne concerne que cette carte, n'intéresse ni
 * le ViewModel ni les autres composables : il reste donc ici, dans un
 * rememberSaveable (conservé lors d'une rotation de l'écran).
 */
@Composable
fun ContactCard(
    email: String,
    location: String,
    availability: String,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var showDetails by rememberSaveable { mutableStateOf(initiallyExpanded) }

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            FilledTonalButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (showDetails) Icons.Outlined.VisibilityOff
                    else Icons.Outlined.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = if (showDetails) "Masquer les informations de contact"
                    else "Afficher les informations de contact"
                )
            }

            AnimatedVisibility(visible = showDetails) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    InfoField(label = "E-mail", value = email, icon = Icons.Outlined.Email)
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoField(
                        label = "Localisation",
                        value = location,
                        icon = Icons.Outlined.LocationOn
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoField(
                        label = "Disponibilité",
                        value = availability,
                        icon = Icons.Outlined.EventAvailable
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onContactClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text(text = "Contacter")
                }
                OutlinedButton(
                    onClick = onPortfolioClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text(text = "Portfolio")
                }
            }
        }
    }
}

/**
 * Champ d'information en LECTURE SEULE : on réutilise le style d'un
 * OutlinedTextField (libellé + icône + contour) sans permettre la saisie.
 * onValueChange est vide car la valeur ne change jamais.
 */
@Composable
fun InfoField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(text = label) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        shape = MaterialTheme.shapes.medium,
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(name = "ContactCard", showBackground = true, widthDp = 360)
@Composable
private fun ContactCardPreview() {
    val profile = SampleProfiles.fullStack
    ProfilDeveloppeurTheme {
        ContactCard(
            email = profile.email,
            location = profile.location,
            availability = profile.availability,
            onContactClick = {},
            onPortfolioClick = {},
            modifier = Modifier.padding(16.dp),
            initiallyExpanded = true
        )
    }
}
