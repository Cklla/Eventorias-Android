package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.NewEvent
import com.openclassrooms.eventorias.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

// Rejoue la dernière valeur, comme le listener Firestore partagé du vrai repository.
class FakeEventRepository : EventRepository {
    private val results = MutableSharedFlow<Result<List<Event>>>(replay = 1)

    var retryCount = 0
        private set

    val createdEvents = mutableListOf<NewEvent>()

    var createResult: Result<Unit> = Result.success(Unit)

    override suspend fun createEvent(event: NewEvent): Result<Unit> {
        createdEvents += event
        return createResult
    }

    override val events: Flow<Result<List<Event>>> = results

    override fun retry() {
        retryCount++
    }

    suspend fun emit(result: Result<List<Event>>) = results.emit(result)
}
