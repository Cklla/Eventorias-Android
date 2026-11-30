package com.openclassrooms.eventorias.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.openclassrooms.eventorias.di.ApplicationScope
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.repository.EventRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.openclassrooms.eventorias.domain.model.NewEvent
import java.util.Date
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await


/**
 * Lit les événements dans Firestore avec un seul listener partagé entre tous les observateurs.
 *
 * Le listener reste actif tant qu'un observateur est présent, puis [STOP_TIMEOUT_MILLIS]
 * après le dernier : un changement d'onglet ne coûte aucune lecture.
 */
@Singleton
class FirestoreEventRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationScope scope: CoroutineScope
) : EventRepository {

    private val attempt = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val events: Flow<Result<List<Event>>> = attempt
        .flatMapLatest { listenToEvents() }
        .shareIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), replay = 1)

    override fun retry() {
        attempt.update { it + 1 }
    }

    override suspend fun createEvent(event: NewEvent): Result<Unit> = try {
        firestore.collection(EVENTS_COLLECTION).add(event.toFirestoreData()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun listenToEvents(): Flow<Result<List<Event>>> = callbackFlow {
        val registration = firestore.collection(EVENTS_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                when {
                    error != null -> trySend(Result.failure(error))
                    snapshot != null ->
                        trySend(Result.success(snapshot.documents.mapNotNull { it.toEvent() }))
                }
            }
        awaitClose { registration.remove() }
    }

    private companion object {
        const val EVENTS_COLLECTION = "events"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** Convertit un document Firestore en [Event], ou `null` s'il manque un champ indispensable. */
private fun DocumentSnapshot.toEvent(): Event? = Event(
    id = id,
    title = getString("title") ?: return null,
    description = getString("description").orEmpty(),
    category = getString("category").toEventCategory(),
    dateTimeMillis = getTimestamp("dateTime")?.toDate()?.time ?: return null,
    address = getString("address") ?: return null,
    latitude = getDouble("latitude") ?: return null,
    longitude = getDouble("longitude") ?: return null,
    imageUrl = getString("imageUrl").orEmpty(),
    authorId = getString("authorId") ?: return null,
    authorName = getString("authorName").orEmpty(),
    authorPhotoUrl = getString("authorPhotoUrl").orEmpty()
)

/** Les valeurs inconnues ou absentes retombent sur [EventCategory.OTHER]. */
private fun String?.toEventCategory(): EventCategory =
    EventCategory.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }
        ?: EventCategory.OTHER

/** Champs du document, avec les types attendus par les règles de sécurité. */
private fun NewEvent.toFirestoreData(): Map<String, Any> = mapOf(
    "title" to title,
    "description" to description,
    "category" to category.toFirestoreValue(),
    "dateTime" to Timestamp(Date(dateTimeMillis)),
    "address" to address,
    "latitude" to latitude,
    "longitude" to longitude,
    "imageUrl" to imageUrl,
    "authorId" to authorId,
    "authorName" to authorName,
    "authorPhotoUrl" to authorPhotoUrl,
    "createdAt" to FieldValue.serverTimestamp()
)

/** « MUSIC » devient « Music », valeur attendue par les règles Firestore. */
private fun EventCategory.toFirestoreValue(): String =
    name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() }