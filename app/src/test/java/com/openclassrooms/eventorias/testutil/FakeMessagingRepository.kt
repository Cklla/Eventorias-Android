package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.repository.MessagingRepository

// Faux repository de messagerie pour les tests, sans Firebase.
class FakeMessagingRepository : MessagingRepository {

    /** Nombre d'appels à [register]. */
    var registerCalls = 0
        private set

    /** Abonnements et désabonnements au topic, dans l'ordre : `true` pour un abonnement. */
    val topicChanges = mutableListOf<Boolean>()

    override suspend fun register(): Result<Unit> {
        registerCalls++
        return Result.success(Unit)
    }

    override suspend fun subscribeToEvents(): Result<Unit> {
        topicChanges += true
        return Result.success(Unit)
    }

    override suspend fun unsubscribeFromEvents(): Result<Unit> {
        topicChanges += false
        return Result.success(Unit)
    }
}
