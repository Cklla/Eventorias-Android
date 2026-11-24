package com.openclassrooms.eventorias.ui.eventdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.ui.navigation.EventDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository
) : ViewModel() {

    // Navigation range chaque argument de la route dans le SavedStateHandle, sous le nom
    // de sa propriété. On lit la valeur directement plutôt que via toRoute(), qui exige
    // un Bundle Android et empêche de tester le ViewModel en JVM pur.
    private val eventId: String = checkNotNull(
        savedStateHandle[EventDetailDestination::eventId.name]
    )

    /**
     * Événement affiché, extrait du flux déjà partagé par le repository :
     * ouvrir le détail ne déclenche aucune nouvelle lecture.
     */
    val uiState: StateFlow<EventDetailUiState> = eventRepository.events
        .map { result ->
            result.fold(
                onSuccess = { events ->
                    events.firstOrNull { it.id == eventId }
                        ?.let { EventDetailUiState.Success(it) }
                        ?: EventDetailUiState.Error
                },
                onFailure = { EventDetailUiState.Error }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = EventDetailUiState.Loading
        )

    fun onRetry() {
        eventRepository.retry()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
