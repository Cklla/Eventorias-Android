package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow
interface AuthRepository {

    /**
     * Utilisateur connecté, ou `null` s'il n'y en a pas.
     *
     * Émet la valeur courante dès la collecte, puis à chaque connexion ou déconnexion.
     */
    val currentUser: Flow<AuthUser?>
}