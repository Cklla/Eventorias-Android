package com.openclassrooms.eventorias.data.repository

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Lit et écrit les profils des utilisateurs dans Firestore (`users/{uid}`). */
@Singleton
class FirestoreUserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    override fun observeProfile(user: AuthUser): Flow<Result<UserProfile>> = callbackFlow {
        val document = firestore.collection(USERS_COLLECTION).document(user.uid)
        val registration = document.addSnapshotListener { snapshot, error ->
            when {
                error != null -> trySend(Result.failure(error))
                snapshot == null -> Unit
                snapshot.exists() -> {
                    val profile = snapshot.toUserProfile()
                    if (profile == null) {
                        trySend(Result.failure(IllegalStateException("Invalid profile")))
                    } else {
                        trySend(Result.success(profile))
                        syncWithAccount(document, snapshot, user)
                    }
                }
                // Document absent : on le crée seulement si le serveur a répondu, pour ne pas
                // écraser un profil existant quand le cache local est encore vide
                !snapshot.metadata.isFromCache -> document.set(user.toNewProfileData())
            }
        }
        awaitClose { registration.remove() }
    }

    override suspend fun setNotificationsEnabled(uid: String, enabled: Boolean): Result<Unit> =
        try {
            firestore.collection(USERS_COLLECTION).document(uid)
                .update(NOTIFICATIONS_FIELD, enabled)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun saveInstallationId(uid: String, installationId: String): Result<Unit> =
        try {
            firestore.collection(USERS_COLLECTION).document(uid)
                .update(INSTALLATION_ID_FIELD, installationId)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    /** Recopie l'e-mail et la photo du compte dans le profil quand ils ont changé. */
    private fun syncWithAccount(
        document: DocumentReference,
        snapshot: DocumentSnapshot,
        user: AuthUser
    ) {
        val changes = buildMap<String, Any> {
            val email = user.email.orEmpty()
            val photoUrl = user.photoUrl.orEmpty()
            if (snapshot.getString("email") != email) put("email", email)
            if (snapshot.getString("photoUrl") != photoUrl) put("photoUrl", photoUrl)
        }
        if (changes.isNotEmpty()) document.update(changes)
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val NOTIFICATIONS_FIELD = "notificationsEnabled"
        const val INSTALLATION_ID_FIELD = "installationId"
    }
}

/** Transforme un document Firestore en [UserProfile] (`null` s'il manque un champ). */
private fun DocumentSnapshot.toUserProfile(): UserProfile? = UserProfile(
    firstName = getString("firstName") ?: return null,
    lastName = getString("lastName") ?: return null,
    email = getString("email") ?: return null,
    photoUrl = getString("photoUrl") ?: return null,
    notificationsEnabled = getBoolean("notificationsEnabled") ?: return null
)

/** Champs du premier profil : le nom d'affichage est coupé au premier espace. */
private fun AuthUser.toNewProfileData(): Map<String, Any> {
    val parts = displayName.orEmpty().trim().split(Regex("\\s+"), limit = 2)
    return mapOf(
        "firstName" to parts[0],
        "lastName" to parts.getOrElse(1) { "" },
        "email" to email.orEmpty(),
        "photoUrl" to photoUrl.orEmpty(),
        "notificationsEnabled" to false
    )
}
