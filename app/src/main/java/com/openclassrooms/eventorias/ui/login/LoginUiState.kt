package com.openclassrooms.eventorias.ui.login

// État de la session tel que l'écran de connexion doit le refléter.
sealed interface LoginUiState {
    // La session n'est pas encore connue : on n'affiche ni connexion ni application.
    data object Loading : LoginUiState

    // Aucun utilisateur connecté : on affiche les choix de connexion.
    data object SignedOut : LoginUiState

    // Un utilisateur est déjà connecté : on passe directement à l'application.
    data object SignedIn : LoginUiState
}