package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    /** Profil de [user], créé à sa première connexion, puis mis à jour à chaque changement. */
    fun observeProfile(user: AuthUser): Flow<Result<UserProfile>>

    /** Enregistre le choix de l'utilisateur pour les notifications. */
    suspend fun setNotificationsEnabled(uid: String, enabled: Boolean): Result<Unit>

    /** Enregistre l'identifiant d'installation de l'appareil dans le profil de l'utilisateur. */
    suspend fun saveInstallationId(uid: String, installationId: String): Result<Unit>
}
