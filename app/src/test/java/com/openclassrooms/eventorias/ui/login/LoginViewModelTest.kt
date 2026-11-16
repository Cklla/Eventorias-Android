package com.openclassrooms.eventorias.ui.login

import app.cash.turbine.test
import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val viewModel = LoginViewModel(authRepository)

    @Test
    fun `already signed in user goes straight to SignedIn`() = runTest {
        authRepository.emit(USER)

        assertEquals(LoginUiState.SignedIn, viewModel.uiState.first { it != LoginUiState.Loading })
    }

    @Test
    fun `no user shows the sign-in flow after loading`() = runTest {
        viewModel.uiState.test {
            assertEquals(LoginUiState.Loading, awaitItem())

            authRepository.emit(null)

            assertEquals(LoginUiState.SignedOut, awaitItem())
        }
    }

    @Test
    fun `user created during sign-in keeps the flow until it completes`() = runTest {
        viewModel.uiState.test {
            assertEquals(LoginUiState.Loading, awaitItem())
            authRepository.emit(null)
            assertEquals(LoginUiState.SignedOut, awaitItem())

            // Le compte apparaît avant la fin du parcours FirebaseUI : on reste sur le parcours
            authRepository.emit(USER)
            advanceUntilIdle()
            expectNoEvents()

            viewModel.onSignInCompleted()
            assertEquals(LoginUiState.SignedIn, awaitItem())
        }
    }

    private companion object {
        val USER = AuthUser(uid = "uid", email = null, displayName = null, photoUrl = null)
    }
}

// Rejoue la dernière valeur, comme le listener Firebase qui répond dès l'enregistrement.
private class FakeAuthRepository : AuthRepository {
    private val users = MutableSharedFlow<AuthUser?>(replay = 1)

    override val currentUser: Flow<AuthUser?> = users

    suspend fun emit(user: AuthUser?) = users.emit(user)
}
