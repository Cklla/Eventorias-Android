package com.openclassrooms.eventorias.domain.repository

interface MessagingRepository {

    /** Demande à Firebase d'envoyer l'identifiant d'installation de l'appareil. */
    suspend fun register(): Result<Unit>
}
