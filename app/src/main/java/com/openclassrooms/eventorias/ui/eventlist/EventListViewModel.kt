package com.openclassrooms.eventorias.ui.eventlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class EventListViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(EventSortOrder.DATE_ASCENDING)
    private val category = MutableStateFlow<EventCategory?>(null)

    val uiState: StateFlow<EventListUiState> = combine(
        eventRepository.events,
        query,
        sortOrder,
        category
    ) { result, query, sortOrder, category ->
        result.fold(
            onSuccess = { events ->
                EventListUiState.Success(
                    events = events.filterAndSort(query, category, sortOrder),
                    query = query,
                    sortOrder = sortOrder,
                    category = category
                )
            },
            onFailure = { EventListUiState.Error }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = EventListUiState.Loading
    )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onSortOrderSelected(newOrder: EventSortOrder) {
        sortOrder.value = newOrder
    }

    /** Filtre par catégorie ; `null` affiche toutes les catégories. */
    fun onCategorySelected(newCategory: EventCategory?) {
        category.value = newCategory
    }

    fun onRetry() {
        eventRepository.retry()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun List<Event>.filterAndSort(
    query: String,
    category: EventCategory?,
    sortOrder: EventSortOrder
): List<Event> {
    val text = query.trim()
    val filtered = filter { event ->
        (category == null || event.category == category) &&
                (text.isEmpty() || event.title.contains(text, ignoreCase = true))
    }
    return when (sortOrder) {
        EventSortOrder.DATE_ASCENDING -> filtered.sortedBy { it.dateTimeMillis }
        EventSortOrder.DATE_DESCENDING -> filtered.sortedByDescending { it.dateTimeMillis }
    }
}
