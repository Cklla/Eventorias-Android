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

    // Vrai dès que le parcours de connexion est affiché, jusqu'à ce qu'il soit terminé.
    // Firebase signale l'utilisateur dès la création du compte, avant que FirebaseUI ait
    // fini d'enregistrer le nom et le mot de passe. On garde donc son écran affiché
    // jusqu'à onSignInSuccess.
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

