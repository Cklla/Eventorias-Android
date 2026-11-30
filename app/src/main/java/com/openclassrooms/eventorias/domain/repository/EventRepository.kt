package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.NewEvent
import kotlinx.coroutines.flow.Flow

interface EventRepository {

    /** Liste des événements, mise à jour automatiquement quand elle change. */
    val events: Flow<Result<List<Event>>>

    /** Relance le chargement des événements après une erreur. */
    fun retry()

    /** Enregistre un nouvel événement dans Firestore. */
    suspend fun createEvent(event: NewEvent): Result<Unit>
}

