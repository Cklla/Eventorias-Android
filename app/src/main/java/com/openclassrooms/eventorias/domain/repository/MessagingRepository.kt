package com.openclassrooms.eventorias.domain.repository

interface MessagingRepository {

    /** Demande à Firebase d'envoyer l'identifiant d'installation de l'appareil. */
    suspend fun register(): Result<Unit>

    /** Abonne l'appareil aux annonces envoyées à tous les participants (topic `events`). */
    suspend fun subscribeToEvents(): Result<Unit>

    /** Désabonne l'appareil des annonces. */
    suspend fun unsubscribeFromEvents(): Result<Unit>
}
