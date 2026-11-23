package com.openclassrooms.eventorias.ui.eventlist

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory

/** État de l'écran de la liste des événements. */
sealed interface EventListUiState {

    data object Loading : EventListUiState

    data object Error : EventListUiState

    /**
     * @property events événements à afficher, déjà filtrés et triés ; vide si rien ne correspond.
     * @property category catégorie retenue, ou `null` pour toutes.
     */
    data class Success(
        val events: List<Event>,
        val query: String,
        val sortOrder: EventSortOrder,
        val category: EventCategory?
    ) : EventListUiState
}
