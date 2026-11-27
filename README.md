# Profil développeur interactif

## 1. Description de l'application

Cette application Android (Jetpack Compose + Material 3) présente le profil d'un développeur
full-stack sous la forme d'un **petit portfolio interactif**. En plus du profil (avatar, rôle,
compétences, parcours, contact), l'utilisateur peut maintenant :

- **rechercher un projet** par titre, technologie, mot de la description ou année
  (sans tenir compte des majuscules ni des accents : « meteo » trouve « Météo Express ») ;
- **ajouter / retirer un projet des favoris** avec l'étoile de chaque carte
  (la carte change aussi de couleur quand elle est favorite) ;
- **afficher uniquement les favoris** grâce au filtre « Favoris uniquement (n) » ;
- voir le **nombre de projets affichés** (« 1 projet affiché », « 4 projets affichés »),
  qui suit la recherche et le filtre ;
- **réinitialiser la recherche** quand aucun projet ne correspond ;
- **afficher / masquer les informations de contact** (état local).

Les données restent **locales** (écrites en Kotlin dans `data/SampleProfiles.kt`).
Pas d'API, pas de Repository, pas de Navigation, pas de persistance.

## 2. États gérés par l'application

| État | Où | Type |
|---|---|---|
| texte de recherche | `ProfileUiState.searchQuery` (ViewModel) | `String` |
| filtre « favoris uniquement » | `ProfileUiState.showOnlyFavorites` (ViewModel) | `Boolean` |
| projets favoris | `ProfileUiState.favoriteProjectIds` (ViewModel) | `Set<Int>` |
| liste affichée | `ProfileUiState.visibleProjects` (ViewModel) | `List<Project>` |
| nombre de projets affichés | `ProfileUiState.visibleProjectCount` (dérivé de la liste) | `Int` |
| profil affiché | `ProfileUiState.profile` (ViewModel) | `DeveloperProfile` |
| infos de contact visibles ou non | `ContactCard` (état local, `rememberSaveable`) | `Boolean` |

```kotlin
data class ProfileUiState(
    val profile: DeveloperProfile,
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val visibleProjects: List<Project> = profile.projects
) {
    val visibleProjectCount: Int get() = visibleProjects.size
    val favoriteCount: Int get() = favoriteProjectIds.size
}
```

Chaque `Project` possède maintenant un **`id`** : il sert à mémoriser les favoris
(`Set<Int>`) et de **clé** dans la `LazyColumn` (`key = { "project-${it.id}" }`).

## 3. État local

> **Quel état avez-vous conservé directement dans un composable et pourquoi ?**

L'état **« afficher / masquer les informations de contact »** est conservé dans le composable
`ContactCard` :

```kotlin
var showDetails by rememberSaveable { mutableStateOf(initiallyExpanded) }
```

C'est un simple détail d'affichage : il ne concerne que cette carte, aucun autre composable n'en a
besoin et il n'a aucune importance pour la logique de l'écran (recherche, favoris…). Le mettre dans le
ViewModel alourdirait l'état principal sans rien apporter. J'utilise `rememberSaveable` plutôt que
`remember` pour que la zone reste ouverte après une recréation de l'activité (rotation, passage au thème
sombre). Le bouton change de texte et d'icône (« Afficher… » / « Masquer… ») et les champs apparaissent
avec `AnimatedVisibility`.

## 4. State Hoisting

> **Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?**

`ProfileScreen` ne contient **aucun** `remember`, `mutableStateOf` ni ViewModel. Tout ce qu'il affiche
arrive en **paramètres** et toutes les actions de l'utilisateur ressortent par des **callbacks** :

```kotlin
fun ProfileScreen(
    profile: DeveloperProfile,
    searchQuery: String,              onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,       onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: Set<Int>,     onFavoriteClick: (projectId: Int) -> Unit,
    visibleProjects: List<Project>,   onResetFilters: () -> Unit,
    onContactClick: () -> Unit, onPortfolioClick: () -> Unit, onDownloadCvClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

L'état est donc « remonté » (hoisted) : l'écran ne décide pas comment ni où il est stocké, il se contente
d'afficher ce qu'on lui donne et de signaler les événements. C'est pour cela qu'on peut l'appeler dans les
previews avec n'importe quel état, sans ViewModel. Les sous-composables suivent le même principe :
`ProjectCard(isFavorite, onFavoriteClick)`, `ProjectSearchField(query, onQueryChange)`,
`ProjectFilterBar(…, onToggleFavoriteFilter)`.

## 5. ViewModel

> **Quel est le rôle de votre ViewModel dans cette application ?**

`ProfileViewModel` est la **source de vérité** de l'état principal de l'écran. Il :

- détient l'état (`ProfileUiState`) dans un `MutableStateFlow` **privé** ;
- expose cet état en **lecture seule** (`StateFlow`) ;
- reçoit les événements de l'interface (`onSearchQueryChange`, `onToggleFavoriteFilter`,
  `onFavoriteClick`, `onResetFilters`) et calcule le nouvel état ;
- recalcule à chaque fois la **liste affichée** (`visibleProjects`) avec la fonction pure
  `filterProjects(...)`, pour qu'elle soit toujours cohérente avec la recherche, le filtre et les favoris
  (par exemple, retirer un favori alors que le filtre est actif le fait disparaître immédiatement) ;
- survit aux changements de configuration : les favoris et la recherche ne sont pas perdus en passant
  du thème clair au thème sombre.

Il n'importe **aucun composant Compose** : uniquement `ViewModel`, les `Flow` de Kotlin et les données.

## 6. StateFlow

> **Comment l'interface est-elle informée lorsqu'un état change ?**

```kotlin
private val _uiState = MutableStateFlow(ProfileUiState(profile = profile)) // modifiable, privé
val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()             // lecture seule, public
```

Le `StateFlow` contient toujours **la valeur actuelle** de l'état. Quand l'utilisateur agit, le ViewModel
remplace cette valeur par une **nouvelle copie** (`_uiState.update { it.copy(...) }`). Le `StateFlow`
émet alors cette nouvelle valeur à tous ceux qui l'observent.

Côté Compose, le container l'observe avec `collectAsState()` :

```kotlin
val uiState by viewModel.uiState.collectAsState()
```

`collectAsState()` transforme le flux en un `State` Compose. Dès qu'une nouvelle valeur est émise, ce
`State` change, Compose **recompose** les composables qui le lisent, et l'écran affiche la nouvelle liste,
le nouveau compteur, l'étoile pleine, etc.

Le cycle complet :

```
Utilisateur tape « kotlin »
  → ProfileScreen appelle onSearchQueryChange("kotlin")
  → ProfileViewModel.onSearchQueryChange : _uiState.update { … } (nouvelle liste filtrée)
  → le StateFlow émet le nouvel état
  → collectAsState() dans ProfileContainer reçoit la valeur → recomposition
  → ProfileScreen affiche « 2 projets affichés » et les 2 cartes
```

## 7. Organisation du code

```
app/src/main/java/com/example/profildeveloppeur/
├── MainActivity.kt                    // applique le thème et affiche ProfileContainer
├── data/
│   ├── DeveloperProfile.kt            // modèles : DeveloperProfile, Skill, Project (avec id), Experience
│   └── SampleProfiles.kt              // données locales (6 projets)
└── ui/
    ├── profile/
    │   ├── ProfileUiState.kt          // état UI + filterProjects() + libellé du compteur
    │   ├── ProfileViewModel.kt        // état principal, StateFlow, actions
    │   ├── ProfileContainer.kt        // relie le ViewModel à Compose
    │   └── ProfileScreen.kt           // écran STATELESS + previews
    ├── components/
    │   ├── ProfileHeader.kt           // en-tête, avatar + badge, SectionTitle
    │   ├── ProfileCards.kt            // ProjectCard, FavoriteButton, SkillCard, TechnologyChip, ExperienceItem
    │   ├── ProjectFilters.kt          // ProjectSearchField, ProjectFilterBar, EmptyProjectsMessage
    │   └── ContactCard.kt             // zone contact avec l'ÉTAT LOCAL afficher / masquer
    └── theme/                         // Color, Type, Shape, Theme (clair / sombre)
app/src/test/.../ProfileViewModelTest.kt // tests unitaires du ViewModel
```

| Élément | Rôle |
|---|---|
| `ProfileViewModel` | gère l'état principal et les actions (recherche, filtre, favoris, réinitialisation) |
| `ProfileUiState` | regroupe en une seule classe immuable tout ce que l'écran doit afficher |
| `filterProjects()` | fonction pure qui calcule la liste visible (réutilisée par les previews et les tests) |
| `ProfileContainer` | récupère le ViewModel (`viewModel()`), collecte le `StateFlow`, passe valeurs et callbacks à l'écran |
| `ProfileScreen` | écran stateless : affiche l'état reçu et remonte les événements |
| `ProjectCard` | carte d'un projet + bouton favori (`IconToggleButton`, étoile pleine / vide) |
| `ProjectSearchField` | champ de recherche contrôlé (valeur + `onQueryChange`), bouton « effacer » |
| `ProjectFilterBar` | compteur de projets affichés + `FilterChip` « Favoris uniquement (n) » |
| `EmptyProjectsMessage` | message quand aucun projet ne correspond, avec un bouton de réinitialisation |
| `ContactCard` | zone de contact ; garde localement l'état afficher / masquer |

Flux de l'état :

```
ProfileViewModel ──(publie ProfileUiState via StateFlow)──▶ ProfileContainer ──(collectAsState)──▶ ProfileScreen
ProfileScreen ──(événement : onFavoriteClick(id), onSearchQueryChange(…))──▶ ProfileViewModel
```

## Previews

Les previews de l'écran appellent **directement `ProfileScreen`** (stateless), sans ViewModel :
l'état est construit à la main et la liste visible est calculée avec `filterProjects(...)`.

| Preview | État présenté |
|---|---|
| **1 – Recherche vide, aucun favori** | recherche vide, tous les projets (6), aucun favori |
| **2 – Recherche « kotlin » + favoris uniquement** | recherche active, filtre favoris activé, 3 favoris → 2 projets affichés |
| 3 – Filtré, thème sombre | même état que la preview 2 en thème sombre |
| 4 – Aucun résultat | recherche « swift » → message « aucun projet » |

D'autres previews de composants existent aussi : `ProjectCard` (favori), `ProjectFilters`
(recherche + filtre), `EmptyProjectsMessage`, `ContactCard` (informations affichées), `SkillCard`,
`ExperienceItem`, en-tête.

## Tests

`ProfileViewModelTest` (JUnit) vérifie l'état initial, la recherche (titre sans accents, technologie),
l'ajout / le retrait d'un favori, le filtre favoris (y compris le retrait d'un favori quand le filtre est
actif), la combinaison recherche + filtre, la réinitialisation et le libellé singulier / pluriel du compteur.

```
./gradlew :app:testDebugUnitTest
```

Vérifié aussi à la main sur émulateur : recherche, ajout / retrait de favori, filtre, compteur,
message « aucun résultat », réinitialisation, affichage / masquage du contact, et conservation de l'état
(favoris, recherche, contact ouvert) lors du passage clair → sombre (recréation de l'activité).

## 8. Captures d'écran

| Profil | Projets + favoris | Recherche « kotlin » + favoris uniquement |
|:---:|:---:|:---:|
| ![Profil](docs/screenshots/01-profil.png) | ![Projets favoris](docs/screenshots/02-projets-favoris.png) | ![Recherche et filtre](docs/screenshots/03-recherche-filtre-favoris.png) |

| Même état en thème sombre | Aucun résultat | Contact affiché (état local) |
|:---:|:---:|:---:|
| ![Sombre](docs/screenshots/04-recherche-filtre-sombre.png) | ![Aucun résultat](docs/screenshots/05-aucun-resultat.png) | ![Contact](docs/screenshots/06-contact-affiche.png) |

## Lancer le projet

1. Ouvrir le dossier dans **Android Studio** et laisser Gradle se synchroniser.
2. Lancer l'application sur un émulateur ou un appareil (minSdk 24).
3. En ligne de commande : `./gradlew :app:assembleDebug` (build) et `./gradlew :app:testDebugUnitTest` (tests).
