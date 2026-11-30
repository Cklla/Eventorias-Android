package com.openclassrooms.eventorias.domain.model

/** Événement en cours de création : il n'a pas encore d'identifiant. */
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
