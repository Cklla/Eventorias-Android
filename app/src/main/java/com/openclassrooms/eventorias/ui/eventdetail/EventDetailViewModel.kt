package com.openclassrooms.eventorias.ui.eventdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.ui.navigation.EventDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // Identifiant de l'événement transmis par la navigation.
    private val eventId: String = checkNotNull(
        savedStateHandle[EventDetailDestination::eventId.name]
    )

    /** Événement affiché, pris dans la liste déjà chargée : aucune nouvelle lecture. */
    val uiState: StateFlow<EventDetailUiState> = combine(
        eventRepository.events,
        authRepository.currentUser
    ) { result, user ->
        result.fold(
            onSuccess = { events ->
                events.firstOrNull { it.id == eventId }
                    ?.let { event ->
                        EventDetailUiState.Success(
                            event = event,
                            isParticipating = user != null && user.uid in event.participantIds
                        )
                    }
                    ?: EventDetailUiState.Error
            },
            onFailure = { EventDetailUiState.Error }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = EventDetailUiState.Loading
    )

    private val _participationFailed = MutableStateFlow(false)

    /** Vaut `true` quand le changement de participation n'a pas pu être enregistré. */
    val participationFailed: StateFlow<Boolean> = _participationFailed.asStateFlow()

    fun onRetry() {
        eventRepository.retry()
    }

    /** Ajoute l'utilisateur aux participants, ou l'en retire s'il participe déjà. */
    fun onParticipationClick() {
        val state = uiState.value as? EventDetailUiState.Success ?: return
        viewModelScope.launch {
            val user = authRepository.currentUser.first() ?: return@launch
            val result = eventRepository.setParticipation(
                eventId = eventId,
                userId = user.uid,
                isParticipating = !state.isParticipating
            )
            if (result.isFailure) _participationFailed.value = true
        }
    }

    fun onParticipationErrorShown() {
        _participationFailed.value = false
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
