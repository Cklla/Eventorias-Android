package com.openclassrooms.eventorias.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // Compte les « Try again » : chaque nouvelle valeur relance la lecture du profil.
    private val attempt = MutableStateFlow(0)

    /** Profil de l'utilisateur connecté. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProfileUiState> = authRepository.currentUser
        .distinctUntilChanged()
        .combine(attempt) { user, _ -> user }
        .flatMapLatest { user ->
            if (user == null) {
                // Déconnecté : l'écran de connexion prend la place, rien à afficher ici
                flowOf(ProfileUiState.Loading)
            } else {
                userRepository.observeProfile(user).map { result ->
                    result.fold(
                        onSuccess = { ProfileUiState.Success(it) },
                        onFailure = { ProfileUiState.Error }
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProfileUiState.Loading
        )

    private val _actionFailed = MutableStateFlow(false)

    /** Vaut `true` quand le changement de notifications ou la déconnexion a échoué. */
    val actionFailed: StateFlow<Boolean> = _actionFailed.asStateFlow()

    fun onRetry() {
        attempt.value += 1
    }

    /** Enregistre le choix du switch. L'écran se met à jour tout seul via le profil. */
    fun onNotificationsChange(enabled: Boolean) {
        viewModelScope.launch {
            val user = authRepository.currentUser.first() ?: return@launch
            if (userRepository.setNotificationsEnabled(user.uid, enabled).isFailure) {
                _actionFailed.value = true
            }
        }
    }

    fun onSignOutClick() {
        viewModelScope.launch {
            if (authRepository.signOut().isFailure) _actionFailed.value = true
        }
    }

    fun onActionErrorShown() {
        _actionFailed.value = false
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
