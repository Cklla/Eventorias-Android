package com.openclassrooms.eventorias.domain.model

/**
 * Événement affiché dans la liste et le détail.
 *
 * @property id identifiant du document Firestore.
 * @property dateTimeMillis date et heure de l'événement, en millisecondes depuis l'epoch (UTC).
 * @property authorName nom de l'auteur, recopié dans l'événement pour ne pas lire son profil.
 * @property authorPhotoUrl avatar de l'auteur, chaîne vide s'il n'en a pas.
 */
data class Event(
    val id: String,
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
