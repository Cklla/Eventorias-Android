package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

// Faux repository des profils pour les tests, sans Firestore.
class FakeUserRepository : UserRepository {
    private val profiles = MutableSharedFlow<Result<UserProfile>>(replay = 1)

    /** Utilisateurs dont le profil a été demandé : un de plus à chaque nouvelle lecture. */
    val observedUsers = mutableListOf<AuthUser>()

    /** Changements de notifications reçus : identifiant de l'utilisateur et nouvelle valeur. */
    val notificationChanges = mutableListOf<Pair<String, Boolean>>()

    /** Résultat renvoyé par [setNotificationsEnabled]. */
    var setNotificationsResult: Result<Unit> = Result.success(Unit)

    /** Identifiants d'installation reçus : identifiant de l'utilisateur et identifiant d'installation. */
    val savedInstallationIds = mutableListOf<Pair<String, String>>()

    /** Résultat renvoyé par [saveInstallationId]. */
    var saveInstallationIdResult: Result<Unit> = Result.success(Unit)

    override fun observeProfile(user: AuthUser): Flow<Result<UserProfile>> {
        observedUsers += user
        return profiles
    }

    override suspend fun setNotificationsEnabled(uid: String, enabled: Boolean): Result<Unit> {
        notificationChanges += uid to enabled
        return setNotificationsResult
    }

    override suspend fun saveInstallationId(uid: String, installationId: String): Result<Unit> {
        savedInstallationIds += uid to installationId
        return saveInstallationIdResult
    }

    suspend fun emit(result: Result<UserProfile>) = profiles.emit(result)
}
