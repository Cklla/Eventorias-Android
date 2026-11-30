package com.openclassrooms.eventorias.ui.eventdetail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import com.openclassrooms.eventorias.ui.navigation.EventDetailDestination
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EventDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeEventRepository()
    private val authRepository = FakeAuthRepository(USER)

    // Même nom que le paramètre eventId de la destination de navigation.
    private val savedStateHandle =
        SavedStateHandle(mapOf(EventDetailDestination::eventId.name to "2"))

    // Créé seulement à la première utilisation, une fois la règle de test en place.
    private val viewModel by lazy { EventDetailViewModel(savedStateHandle, repository, authRepository) }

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

    @Test
    fun `shows that the user is not participating when the id is not in the list`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            repository.emit(Result.success(EVENTS))

            assertFalse((awaitItem() as EventDetailUiState.Success).isParticipating)
        }
    }

    @Test
    fun `shows that the user is participating when the id is in the list`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            repository.emit(Result.success(listOf(event("2", "Morning run", listOf("someone", USER.uid)))))

            assertTrue((awaitItem() as EventDetailUiState.Success).isParticipating)
        }
    }

    @Test
    fun `clicking join adds the user to the participants`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            repository.emit(Result.success(EVENTS))
            awaitItem()

            viewModel.onParticipationClick()

            assertEquals(listOf(Triple("2", USER.uid, true)), repository.participationChanges)
            assertFalse(viewModel.participationFailed.value)
        }
    }

    @Test
    fun `clicking again removes the user when already participating`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            repository.emit(Result.success(listOf(event("2", "Morning run", listOf(USER.uid)))))
            awaitItem()

            viewModel.onParticipationClick()

            assertEquals(listOf(Triple("2", USER.uid, false)), repository.participationChanges)
        }
    }

    @Test
    fun `shows an error when the participation cannot be saved, then clears it`() = runTest {
        repository.participationResult = Result.failure(IllegalStateException("boom"))
        viewModel.uiState.test {
            awaitItem()
            repository.emit(Result.success(EVENTS))
            awaitItem()

            viewModel.onParticipationClick()
            assertTrue(viewModel.participationFailed.value)

            viewModel.onParticipationErrorShown()
            assertFalse(viewModel.participationFailed.value)
        }
    }

    @Test
    fun `clicking participate does nothing while the event is not loaded`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventDetailUiState.Loading, awaitItem())

            viewModel.onParticipationClick()

            assertTrue(repository.participationChanges.isEmpty())
        }
    }

    private companion object {
        val USER = AuthUser(uid = "me", email = null, displayName = "Me", photoUrl = null)

        val EVENTS = listOf(
            event("1", "Jazz night"),
            event("2", "Morning run"),
            event("3", "Street food market")
        )

        fun event(id: String, title: String, participantIds: List<String> = emptyList()) = Event(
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
            authorPhotoUrl = "",
            participantIds = participantIds
        )
    }
}
