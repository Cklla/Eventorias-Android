package com.openclassrooms.eventorias.ui.eventdetail

import com.openclassrooms.eventorias.domain.model.Event

/** État de l'écran de détail d'un événement. */
sealed interface EventDetailUiState {

    data object Loading : EventDetailUiState

    /** Chargement impossible, ou événement introuvable. */
    data object Error : EventDetailUiState

    /** [isParticipating] vaut `true` si l'utilisateur connecté participe à l'événement. */
    data class Success(
        val event: Event,
        val isParticipating: Boolean = false
    ) : EventDetailUiState
}
