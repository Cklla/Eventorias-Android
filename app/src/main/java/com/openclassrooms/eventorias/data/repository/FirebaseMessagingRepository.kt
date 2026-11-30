package com.openclassrooms.eventorias.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

/** Pilote Firebase Cloud Messaging : identifiant d'installation. */
@Singleton
class FirebaseMessagingRepository @Inject constructor(
    private val messaging: FirebaseMessaging
) : MessagingRepository {

    override suspend fun register(): Result<Unit> =
        try {
            messaging.register().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}