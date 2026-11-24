package com.openclassrooms.eventorias.ui.eventdetail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import com.openclassrooms.eventorias.ui.navigation.EventDetailDestination
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EventDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeEventRepository()

    // Même clé que le paramètre de EventDetailDestination, lu par toRoute().
    private val savedStateHandle =
        SavedStateHandle(mapOf(EventDetailDestination::eventId.name to "2"))

    // Créé à la première utilisation, donc après la mise en place du dispatcher de test.
    private val viewModel by lazy { EventDetailViewModel(savedStateHandle, repository) }

    @Test
    fun `shows loading until the repository answers, then the requested event`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            repository.emit(Result.success(EVENTS))

            assertEquals(EventDetailUiState.Success(EVENTS[1]), awaitItem())
        }
    }

    @Test
    fun `shows an error when the event is not in the list`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            repository.emit(Result.success(listOf(event("1", "Jazz night"))))

            assertEquals(EventDetailUiState.Error, awaitItem())
        }
    }

    @Test
    fun `shows an error when the repository fails`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            repository.emit(Result.failure(IllegalStateException("boom")))

            assertEquals(EventDetailUiState.Error, awaitItem())
        }
    }

    @Test
    fun `retry asks the repository to reload and the event shows up again`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())
            repository.emit(Result.failure(IllegalStateException("boom")))
            assertEquals(EventDetailUiState.Error, awaitItem())

            viewModel.onRetry()
            assertEquals(1, repository.retryCount)

            repository.emit(Result.success(EVENTS))
            assertEquals(EventDetailUiState.Success(EVENTS[1]), awaitItem())
        }
    }

    @Test
    fun `a server-side update of the event is reflected on screen`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())
            repository.emit(Result.success(EVENTS))
            assertEquals(EventDetailUiState.Success(EVENTS[1]), awaitItem())

            val updated = event("2", "Morning run (moved)")
            repository.emit(Result.success(listOf(EVENTS[0], updated)))

            assertEquals(EventDetailUiState.Success(updated), awaitItem())
        }
    }

    private companion object {
        val EVENTS = listOf(
            event("1", "Jazz night"),
            event("2", "Morning run"),
            event("3", "Street food market")
        )

        fun event(id: String, title: String) = Event(
            id = id,
            title = title,
            description = "",
            category = EventCategory.OTHER,
            dateTimeMillis = 0,
            address = "",
            latitude = 0.0,
            longitude = 0.0,
            imageUrl = "",
            authorId = "uid",
            authorName = "Author",
            authorPhotoUrl = ""
        )
    }
}
