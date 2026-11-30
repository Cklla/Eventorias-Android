package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow
interface AuthRepository {

    /** Utilisateur connecté (`null` si personne), mis à jour à chaque connexion ou déconnexion. */
    val currentUser: Flow<AuthUser?>

    /** Déconnecte l'utilisateur. */
    suspend fun signOut(): Result<Unit>
}