package com.openclassrooms.eventorias.domain.model

/**
 * Événement affiché dans la liste et le détail.
 *
 * @property dateTimeMillis date et heure, en millisecondes depuis le 1er janvier 1970.
 * @property authorName nom de l'auteur, copié dans l'événement pour ne pas relire son profil.
 * @property participantIds identifiants des utilisateurs qui participent à l'événement.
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
    val authorPhotoUrl: String,
    val participantIds: List<String> = emptyList()
)
