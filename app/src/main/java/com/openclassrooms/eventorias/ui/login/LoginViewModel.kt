package com.openclassrooms.eventorias.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class LoginViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<LoginUiState> = authRepository.currentUser
        .map { user ->
            if (user != null) LoginUiState.SignedIn else LoginUiState.SignedOut
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LoginUiState.Loading
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
