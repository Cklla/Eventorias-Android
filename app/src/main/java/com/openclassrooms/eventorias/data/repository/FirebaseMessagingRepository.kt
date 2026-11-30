package com.openclassrooms.eventorias.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

/** Pilote Firebase Cloud Messaging : identifiant d'installation et abonnement au topic. */
@Singleton
class FirebaseMessagingRepository @Inject constructor(
    private val messaging: FirebaseMessaging
) : MessagingRepository {

    override suspend fun register(): Result<Unit> = runCatchingTask {
        messaging.register().await()
    }

    override suspend fun subscribeToEvents(): Result<Unit> = runCatchingTask {
        messaging.subscribeToTopic(EVENTS_TOPIC).await()
    }

    override suspend fun unsubscribeFromEvents(): Result<Unit> = runCatchingTask {
        messaging.unsubscribeFromTopic(EVENTS_TOPIC).await()
    }

    /** Renvoie un échec au lieu de lancer l'exception, sauf pour l'annulation de la coroutine. */
    private suspend fun runCatchingTask(block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private companion object {
        const val EVENTS_TOPIC = "events"
    }
}
