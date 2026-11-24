package com.openclassrooms.eventorias.ui.eventdetail

import com.openclassrooms.eventorias.domain.model.Event

/** État de l'écran de détail d'un événement. */
sealed interface EventDetailUiState {

    data object Loading : EventDetailUiState

    /** Lecture en échec, ou événement introuvable (identifiant inconnu ou événement supprimé). */
    data object Error : EventDetailUiState

    data class Success(val event: Event) : EventDetailUiState
}
