package com.example.profildeveloppeur.data

/**
 * Modèle de données du profil.
 * Toutes les données restent locales : elles sont écrites directement
 * dans le code Kotlin (voir SampleProfiles.kt). Aucune API, aucun stockage.
 */
data class DeveloperProfile(
    val name: String,
    val role: String,
    val description: String,
    val isAvailable: Boolean,
    val availability: String,
    val email: String,
    val location: String,
    val skills: List<Skill>,
    val projects: List<Project>,
    val experiences: List<Experience>
)

/** Une compétence et son niveau, de 1 (notions) à 5 (expert). */
data class Skill(
    val name: String,
    val level: Int
)

/**
 * Un projet personnel ou professionnel.
 * L'id permet de distinguer les projets (clé de liste, favoris).
 */
data class Project(
    val id: Int,
    val title: String,
    val description: String,
    val technologies: List<String>,
    val year: String
)

/** Une expérience (alternance, stage, formation…). */
data class Experience(
    val title: String,
    val company: String,
    val period: String,
    val isEducation: Boolean = false
)
