package com.example.profildeveloppeur.data

/**
 * Profils d'exemple écrits en dur.
 * Ils sont utilisés par MainActivity et par les previews.
 */
object SampleProfiles {

    val fullStack = DeveloperProfile(
        name = "Léo D.",
        role = "Développeur full-stack en alternance",
        description = "Étudiant à l'ESGI, je conçois des applications de bout en bout : " +
            "front Angular, API Spring Boot et, depuis peu, applications Android " +
            "avec Jetpack Compose.",
        isAvailable = true,
        availability = "Disponible pour une alternance",
        email = "leo.dev@example.com",
        location = "Paris, France",
        skills = listOf(
            Skill("Kotlin", 4),
            Skill("Compose", 3),
            Skill("Angular", 4),
            Skill("Spring Boot", 4),
            Skill("PostgreSQL", 3),
            Skill("Docker", 3),
            Skill("Git", 4)
        ),
        projects = listOf(
            Project(
                title = "Profil développeur",
                description = "Application Android de présentation de profil, " +
                    "construite entièrement avec Jetpack Compose et Material 3.",
                technologies = listOf("Kotlin", "Compose", "Material 3"),
                year = "2026"
            ),
            Project(
                title = "Gestion de stages",
                description = "Plateforme web de suivi des stages : dépôt des conventions, " +
                    "suivi des tuteurs et tableau de bord.",
                technologies = listOf("Angular", "Spring Boot", "PostgreSQL"),
                year = "2025"
            ),
            Project(
                title = "Pipeline CI/CD",
                description = "Automatisation des tests et du déploiement d'une API " +
                    "conteneurisée.",
                technologies = listOf("Docker", "GitHub Actions"),
                year = "2025"
            )
        ),
        experiences = listOf(
            Experience(
                title = "Développeur full-stack (alternance)",
                company = "Entreprise partenaire",
                period = "2024 – aujourd'hui"
            ),
            Experience(
                title = "Mastère Développement",
                company = "ESGI Paris",
                period = "2024 – 2026",
                isEducation = true
            ),
            Experience(
                title = "Stage développeur web",
                company = "Agence digitale",
                period = "Été 2023"
            )
        )
    )

    val androidJunior = DeveloperProfile(
        name = "Camille Martin",
        role = "Développeuse Android junior",
        description = "Passionnée par les interfaces mobiles, je construis des écrans " +
            "clairs et accessibles avec Jetpack Compose.",
        isAvailable = false,
        availability = "En poste, non disponible",
        email = "camille.martin@example.com",
        location = "Lyon, France",
        skills = listOf(
            Skill("Kotlin", 3),
            Skill("Compose", 3),
            Skill("Material 3", 2),
            Skill("Figma", 2)
        ),
        projects = listOf(
            Project(
                title = "Carnet de recettes",
                description = "Application de recettes avec liste filtrable et fiches détaillées.",
                technologies = listOf("Kotlin", "Compose"),
                year = "2026"
            )
        ),
        experiences = listOf(
            Experience(
                title = "Développeuse Android",
                company = "Start-up mobile",
                period = "2025 – aujourd'hui"
            )
        )
    )
}
