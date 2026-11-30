package com.openclassrooms.eventorias.testutil


import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Faux repository d'authentification pour les tests, sans Firebase.
class FakeAuthRepository(initialUser: AuthUser? = null) : AuthRepository {
    private val user = MutableStateFlow(initialUser)

    override val currentUser: Flow<AuthUser?> = user
}

