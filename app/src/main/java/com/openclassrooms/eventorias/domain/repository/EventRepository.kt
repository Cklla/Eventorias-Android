package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.NewEvent
import kotlinx.coroutines.flow.Flow

interface EventRepository {

    /**
     * Événements, émis dès la collecte puis à chaque modification côté serveur.
     *
     * Une lecture en échec (droits insuffisants, par exemple) est émise sous forme
     * d'échec, le flux n'est pas interrompu.
     */
    val events: Flow<Result<List<Event>>>

    /** Relance l'écoute des événements après un échec. */
    fun retry()

    // Enregistre un nouvel événement dans Firestore.
    suspend fun createEvent(event: NewEvent): Result<Unit>
}

