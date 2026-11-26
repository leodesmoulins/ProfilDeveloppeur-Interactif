# Profil développeur – Amélioration UI (Jetpack Compose)

## Description

Cette application Android présente le profil d'un développeur full-stack en alternance.
Elle reprend la fiche simple du premier devoir et la transforme en un écran de profil complet,
construit avec **Jetpack Compose** et **Material Design 3** :

- un en-tête avec avatar, badge de disponibilité, nom, rôle et localisation ;
- une section « À propos » ;
- les **compétences** dans une liste horizontale de cartes (avec niveau de 1 à 5) ;
- les **projets** dans des cartes réutilisables (description + technologies) ;
- le **parcours** (expériences et formation) ;
- une zone de **contact** (champs en lecture seule) avec les actions « Contacter », « Portfolio »
  et « Télécharger le CV » (icône de la barre du haut).

Les données sont **locales** : elles sont écrites en Kotlin dans
[`data/SampleProfiles.kt`](app/src/main/java/com/example/profildeveloppeur/data/SampleProfiles.kt).
Les clics appellent des callbacks qui ne contiennent qu'un commentaire (pas de vraie action).
Conformément aux consignes, il n'y a ni API, ni ViewModel, ni Navigation, ni stockage.

## Captures d'écran

| Thème clair – haut | Thème clair – bas | Thème sombre – haut | Thème sombre – bas |
|:---:|:---:|:---:|:---:|
| ![Clair haut](docs/screenshots/light-top.png) | ![Clair bas](docs/screenshots/light-bottom.png) | ![Sombre haut](docs/screenshots/dark-top.png) | ![Sombre bas](docs/screenshots/dark-bottom.png) |

## Organisation du code

```
app/src/main/java/com/example/profildeveloppeur/
├── MainActivity.kt                 // point d'entrée : thème + ProfileScreen
├── data/
│   ├── DeveloperProfile.kt         // modèles : DeveloperProfile, Skill, Project, Experience
│   └── SampleProfiles.kt           // données locales (2 profils)
└── ui/
    ├── profile/ProfileScreen.kt    // écran principal (Scaffold + LazyColumn) + previews écran
    ├── components/
    │   ├── ProfileHeader.kt        // ProfileHeader, AvatarWithBadge, AvailabilityBadge, SectionTitle
    │   ├── ProfileCards.kt         // SkillCard, SkillLevel, TechnologyChip, ProjectCard, ExperienceItem
    │   └── ContactCard.kt          // ContactCard, InfoField (OutlinedTextField en lecture seule)
    └── theme/
        ├── Color.kt                // palette claire et sombre
        ├── Type.kt                 // typographie personnalisée
        ├── Shape.kt                // formes (small → extraLarge)
        └── Theme.kt                // ProfilDeveloppeurTheme (colorScheme + typography + shapes)
```

## Composants Compose utilisés

| Composant | Où / pourquoi |
|---|---|
| `Text` | nom, rôle, titres de section, descriptions, années, périodes |
| `Button` | action principale « Contacter » (`ContactCard`) |
| `OutlinedButton` | action secondaire « Portfolio » |
| `IconButton` | « Télécharger le CV » dans la barre du haut |
| `Icon` | localisation, titres de section, badge, expériences, boutons, champs |
| `Image` | avatar placeholder (vector drawable teinté avec `ColorFilter.tint`) |
| `Card` | `ProjectCard`, `ContactCard` |
| `ElevatedCard` | `SkillCard` |
| `OutlinedCard` | `ExperienceItem` |
| `OutlinedTextField` (`readOnly = true`) | `InfoField` : e-mail, localisation, disponibilité |
| `Surface` | bandeau d'en-tête, avatar, badge, `TechnologyChip`, points de niveau |
| `Scaffold` + `CenterAlignedTopAppBar` | structure de l'écran et barre du haut |

## Layouts utilisés

| Layout | Utilisation |
|---|---|
| `Column` | structure verticale de l'en-tête, des cartes (projet, compétence, contact) |
| `Row` | localisation (icône + texte), titre de section, titre + année d'un projet, étiquettes de technologies, niveau de compétence, boutons d'action, ligne d'expérience |
| `Box` | **avatar + badge superposé** (`AvatarWithBadge`, badge aligné en `BottomEnd`), centrage des icônes dans leurs pastilles |
| `Spacer` | espacements verticaux (`height`) et horizontaux (`width`) entre les éléments |
| `Surface` | zone d'en-tête en `primaryContainer` avec la forme `extraLarge` du thème |
| `LazyColumn` | conteneur défilant de tout l'écran |
| `LazyRow` | liste horizontale des compétences |

Les espacements utilisent aussi `Arrangement.spacedBy(...)`, `Modifier.weight(1f)`,
`padding` et `fillMaxWidth`.

## Les listes : `LazyColumn` et `LazyRow`

**`LazyColumn` (écran principal – `ProfileContent`)**
Tout l'écran est une `LazyColumn` : seuls les éléments visibles sont composés, ce qui rend le défilement
fluide même si la liste de projets s'allonge. Chaque section est ajoutée avec `item { }`, et les
collections avec `items(...)` :

```kotlin
items(items = profile.projects, key = { "project-${it.title}" }) { project ->
    ProjectCard(project = project, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
}
items(items = profile.experiences, key = { "xp-${it.title}" }) { experience ->
    ExperienceItem(experience = experience, modifier = ...)
}
```

- chaque **projet** est affiché par le composable réutilisable `ProjectCard` ;
- chaque **expérience** par `ExperienceItem` ;
- une `key` stable est donnée à chaque élément ;
- `contentPadding = innerPadding` (fourni par le `Scaffold`) évite que le contenu passe sous la barre du haut,
  et `verticalArrangement = Arrangement.spacedBy(12.dp)` espace les éléments.

**`LazyRow` (compétences)**
Les compétences sont affichées dans une `LazyRow` imbriquée dans un `item` de la `LazyColumn`.
Chaque compétence est rendue par `SkillCard` (nom + niveau en 5 points). La liste défile
horizontalement ; `contentPadding` aligne la première carte sur la marge de l'écran.

## Choix du thème (Material Design 3)

- **Couleurs (`MaterialTheme.colorScheme`)** : une palette « Kotlin » personnalisée dans `Color.kt` :
  un violet profond en `primary` (identité principale : rôle, boutons, niveaux), un orange chaud en
  `secondary` (années, pastille des compétences) et un vert d'eau en `tertiary` (étiquettes de technologies,
  badge « disponible »). Les nouveaux rôles M3 `surfaceContainerLow / surfaceContainer / surfaceContainerHigh`
  différencient les cartes entre elles sans couleurs codées en dur dans les composants.
- **Clair / sombre** : deux `ColorScheme` complets (`LightColorScheme` et `DarkColorScheme`).
  Le thème suit le système via `isSystemInDarkTheme()`. Un `values-night/themes.xml` évite un flash blanc
  au lancement en mode sombre.
- **Couleurs dynamiques désactivées par défaut** (`dynamicColor = false`) : on garde l'identité visuelle
  du profil plutôt que les couleurs du fond d'écran (Android 12+). Le paramètre reste disponible.
- **Typographie (`MaterialTheme.typography`)** : `Type.kt` reprend l'échelle M3 et renforce les titres
  (gras / semi-gras), aère les textes (`lineHeight`) et utilise une police **monospace** en `labelSmall`
  pour les étiquettes de technologies (clin d'œil « code »).
- **Formes (`MaterialTheme.shapes`)** : `Shape.kt` définit une hiérarchie d'arrondis :
  `small` (étiquettes), `medium` (compétences, expériences, champs), `large` (projets, contact),
  `extraLarge` (en-tête). Les composants utilisent toujours `MaterialTheme.shapes.xxx`.

## Previews

Huit `@Preview` sont disponibles (ouvrir le fichier en vue *Split* dans Android Studio) :

| Fichier | Previews |
|---|---|
| `ProfileScreen.kt` | **Profil – thème clair**, **Profil – thème sombre** (`uiMode = UI_MODE_NIGHT_YES`), **Autre profil – Android junior (non disponible)** |
| `ProfileHeader.kt` | En-tête – disponible |
| `ProfileCards.kt` | `SkillCard`, `ProjectCard`, `ExperienceItem` |
| `ContactCard.kt` | `ContactCard` |

## Accessibilité

- `contentDescription` sur l'avatar, le badge (« Disponible » / « Non disponible »),
  l'icône de téléchargement du CV et les icônes d'expérience ;
- `contentDescription = null` sur les icônes purement décoratives (le texte voisin suffit) ;
- `SkillCard` remplace son contenu par une phrase lisible : « Kotlin, niveau 4 sur 5 »
  (`clearAndSetSemantics`), car les points seuls ne seraient pas compréhensibles par un lecteur d'écran.

## Quelles notions du chapitre Compose UI avez-vous réutilisées dans cette application ?

J'ai réutilisé les **composants fondamentaux** (`Text`, `Button`, `Icon`, `Image`, `Card`,
`OutlinedTextField` en lecture seule) et les **layouts** de base : `Column` pour la structure verticale,
`Row` pour aligner icône et texte, `Box` pour superposer le badge de disponibilité sur l'avatar,
`Spacer` pour les espacements et `Surface` pour l'en-tête coloré. Pour les **listes modernes**, l'écran
entier est une `LazyColumn` (projets et expériences avec `items(...)` et des clés), et les compétences
sont dans une `LazyRow`. Chaque élément est affiché par une **carte réutilisable** (`SkillCard`,
`ProjectCard`, `ExperienceItem`, `TechnologyChip`) qui reçoit ses données par paramètres et accepte un
`modifier`. Enfin, j'ai personnalisé **Material Design 3** (`colorScheme`, `typography`, `shapes`) avec un
**thème clair et un thème sombre** cohérents, vérifiés dans les previews et sur l'émulateur.

## Lancer le projet

1. Ouvrir le dossier dans **Android Studio** et laisser Gradle se synchroniser.
2. Lancer l'application sur un émulateur ou un appareil (minSdk 24).
3. Ou en ligne de commande : `./gradlew :app:assembleDebug`.

Pour tester le thème sombre : *Paramètres → Affichage → Thème sombre* sur l'appareil,
ou la preview « Profil – thème sombre ».
