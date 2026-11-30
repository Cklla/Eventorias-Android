package com.openclassrooms.eventorias.domain.model

/**
 * Rappel à afficher la veille d'un événement.
 *
 * @property userId utilisateur à qui le rappel est destiné.
 * @property eventDateTimeMillis date et heure de l'événement, affichées dans le rappel.
 * @property triggerAtMillis moment où le rappel doit s'afficher.
 */
data class Reminder(
    val userId: String,
    val eventId: String,
    val eventTitle: String,
    val eventDateTimeMillis: Long,
    val triggerAtMillis: Long
)
