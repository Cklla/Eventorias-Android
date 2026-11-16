package com.openclassrooms.eventorias.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class LoginViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    /**
     * Vrai dès que le parcours de connexion a été affiché, jusqu'à ce qu'il signale sa fin.
     *
     * Le compte existe côté Firebase avant la fin du parcours (nom d'affichage, mot de passe
     * enregistré) : quitter l'écran dès l'apparition de l'utilisateur interromprait ces étapes.
     */
    private val signInInProgress = MutableStateFlow(false)

    val uiState: StateFlow<LoginUiState> = authRepository.currentUser
        .onEach { user -> if (user == null) signInInProgress.value = true }
        .combine(signInInProgress) { user, inProgress ->
            if (user != null && !inProgress) LoginUiState.SignedIn else LoginUiState.SignedOut
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LoginUiState.Loading
        )

    // À appeler quand le parcours de connexion est entièrement terminé.
    fun onSignInCompleted() {
        signInInProgress.value = false
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

