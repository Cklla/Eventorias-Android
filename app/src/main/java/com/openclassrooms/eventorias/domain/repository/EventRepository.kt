package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.Event
import kotlinx.coroutines.flow.Flow

interface EventRepository {

    /**
     * Événements, émis dès la collecte puis à chaque modification côté serveur.
     *
     * Le flux se termine par une exception si la lecture échoue (droits insuffisants, par exemple).
     */
    val events: Flow<List<Event>>
}
