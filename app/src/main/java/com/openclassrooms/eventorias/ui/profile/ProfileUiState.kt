package com.openclassrooms.eventorias.ui.profile

import com.openclassrooms.eventorias.domain.model.UserProfile

/** État de l'écran de profil. */
sealed interface ProfileUiState {

    data object Loading : ProfileUiState

    /** Le profil n'a pas pu être chargé. */
    data object Error : ProfileUiState

    data class Success(val profile: UserProfile) : ProfileUiState
}
