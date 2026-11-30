package com.openclassrooms.eventorias.domain.model

/**
 * Événement à créer, avant que Firestore lui attribue un identifiant.
 *
 * @property dateTimeMillis date et heure de l'événement, en millisecondes depuis l'epoch (UTC).
 * @property imageUrl adresse de la photo hébergée, chaîne vide si l'événement n'en a pas.
 */
data class NewEvent(
    val title: String,
    val description: String,
    val category: EventCategory,
    val dateTimeMillis: Long,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String,
    val authorId: String,
    val authorName: String,
    val authorPhotoUrl: String
)
