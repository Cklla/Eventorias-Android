package com.openclassrooms.eventorias.testutil


import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Faux repository d'authentification pour les tests, sans Firebase.
class FakeAuthRepository(initialUser: AuthUser? = null) : AuthRepository {
    private val user = MutableStateFlow(initialUser)

    override val currentUser: Flow<AuthUser?> = user

    /** Nombre d'appels à [signOut]. */
    var signOutCalls = 0
        private set

    /** Résultat renvoyé par [signOut]. */
    var signOutResult: Result<Unit> = Result.success(Unit)

    /** Simule une connexion ([newUser]) ou une déconnexion (`null`) venant de l'extérieur. */
    fun setUser(newUser: AuthUser?) {
        user.value = newUser
    }

    override suspend fun signOut(): Result<Unit> {
        signOutCalls++
        if (signOutResult.isSuccess) user.value = null
        return signOutResult
    }
}

