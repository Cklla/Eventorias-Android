package com.openclassrooms.eventorias.ui.eventlist

import app.cash.turbine.test
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeEventRepository()

    // Créé à la première utilisation, donc après la mise en place du dispatcher de test
    // par la règle : sinon viewModelScope tourne sur un vrai thread.
    private val viewModel by lazy { EventListViewModel(repository) }

    @Test
    fun `shows loading until the repository answers, then the events`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventListUiState.Loading, awaitItem())

            repository.emit(Result.success(EVENTS))

            assertEquals(
                EventListUiState.Success(
                    events = EVENTS.sortedBy { it.dateTimeMillis },
                    query = "",
                    sortOrder = EventSortOrder.DATE_ASCENDING,
                    category = null
                ),
                awaitItem()
            )
        }
    }

    @Test
    fun `shows an error when the repository fails`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventListUiState.Loading, awaitItem())

            repository.emit(Result.failure(IllegalStateException("boom")))

            assertEquals(EventListUiState.Error, awaitItem())
        }
    }

    @Test
    fun `retry asks the repository to reload and the list recovers`() = runTest {
        viewModel.uiState.test {
            assertEquals(EventListUiState.Loading, awaitItem())
            repository.emit(Result.failure(IllegalStateException("boom")))
            assertEquals(EventListUiState.Error, awaitItem())

            viewModel.onRetry()
            assertEquals(1, repository.retryCount)

            repository.emit(Result.success(EVENTS))
            assertTrue(awaitItem() is EventListUiState.Success)
        }
    }

    @Test
    fun `events are sorted by ascending date by default`() = runTest {
        showEvents()

        assertEquals(listOf("2", "3", "1", "4"), displayedIds())
    }

    @Test
    fun `descending sort reverses the order`() = runTest {
        showEvents()

        viewModel.onSortOrderSelected(EventSortOrder.DATE_DESCENDING)

        assertEquals(listOf("4", "1", "3", "2"), displayedIds())
        assertEquals(EventSortOrder.DATE_DESCENDING, successState().sortOrder)
    }

    @Test
    fun `search ignores case and surrounding spaces`() = runTest {
        showEvents()

        viewModel.onQueryChange("  JAZZ ")

        assertEquals(listOf("1", "4"), displayedIds())
    }

    @Test
    fun `search without match gives an empty success, not an error`() = runTest {
        showEvents()

        viewModel.onQueryChange("xyz")

        val state = successState()
        assertTrue(state.events.isEmpty())
        assertEquals("xyz", state.query)
    }

    @Test
    fun `category filter keeps only that category`() = runTest {
        showEvents()

        viewModel.onCategorySelected(EventCategory.FOOD)

        assertEquals(listOf("3", "4"), displayedIds())
        assertEquals(EventCategory.FOOD, successState().category)
    }

    @Test
    fun `selecting no category shows every event again`() = runTest {
        showEvents()
        viewModel.onCategorySelected(EventCategory.FOOD)

        viewModel.onCategorySelected(null)

        assertEquals(listOf("2", "3", "1", "4"), displayedIds())
    }

    @Test
    fun `search and category filter combine`() = runTest {
        showEvents()

        viewModel.onQueryChange("jazz")
        viewModel.onCategorySelected(EventCategory.FOOD)

        assertEquals(listOf("4"), displayedIds())
    }

    @Test
    fun `new events from the repository keep the current search and sort`() = runTest {
        showEvents()
        viewModel.onQueryChange("jazz")
        viewModel.onSortOrderSelected(EventSortOrder.DATE_DESCENDING)

        repository.emit(Result.success(EVENTS + event("5", "Jazz concert", EventCategory.MUSIC, 5_000)))

        assertEquals(listOf("5", "4", "1"), displayedIds())
    }

    // Le StateFlow n'est actif que s'il a un abonné : on en garde un en arrière-plan
    // pour pouvoir lire directement sa valeur courante.
    private suspend fun TestScope.showEvents() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        repository.emit(Result.success(EVENTS))
    }

    private fun successState() = viewModel.uiState.value as EventListUiState.Success

    private fun displayedIds() = successState().events.map { it.id }

    private companion object {
        // Ordre chronologique : 2, 3, 1, 4
        val EVENTS = listOf(
            event("1", "Jazz night", EventCategory.MUSIC, 3_000),
            event("2", "Morning run", EventCategory.SPORT, 1_000),
            event("3", "Street food market", EventCategory.FOOD, 2_000),
            event("4", "Jazz brunch", EventCategory.FOOD, 4_000)
        )

        fun event(id: String, title: String, category: EventCategory, dateTimeMillis: Long) = Event(
            id = id,
            title = title,
            description = "",
            category = category,
            dateTimeMillis = dateTimeMillis,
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

// Rejoue la dernière valeur, comme le listener Firestore partagé du vrai repository.
private class FakeEventRepository : EventRepository {
    private val results = MutableSharedFlow<Result<List<Event>>>(replay = 1)

    var retryCount = 0
        private set

    override val events: Flow<Result<List<Event>>> = results

    override fun retry() {
        retryCount++
    }

    suspend fun emit(result: Result<List<Event>>) = results.emit(result)
}
