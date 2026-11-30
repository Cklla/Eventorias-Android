package com.openclassrooms.eventorias.ui.profile

import app.cash.turbine.test
import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository(USER)
    private val userRepository = FakeUserRepository()

    // Créé seulement à la première utilisation, une fois la règle de test en place.
    private val viewModel by lazy { ProfileViewModel(authRepository, userRepository) }

    @Test
    fun `shows loading until the profile arrives, then the profile`() = runTest {
        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())

            userRepository.emit(Result.success(PROFILE))

            assertEquals(ProfileUiState.Success(PROFILE), awaitItem())
        }
    }

    @Test
    fun `shows an error when the profile cannot be read`() = runTest {
        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())

            userRepository.emit(Result.failure(IllegalStateException("boom")))

            assertEquals(ProfileUiState.Error, awaitItem())
        }
    }

    @Test
    fun `retry reads the profile again and the profile shows up`() = runTest {
        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())
            userRepository.emit(Result.failure(IllegalStateException("boom")))
            assertEquals(ProfileUiState.Error, awaitItem())

            viewModel.onRetry()
            userRepository.emit(Result.success(PROFILE))

            assertEquals(ProfileUiState.Success(PROFILE), awaitItem())
            assertEquals(2, userRepository.observedUsers.size)
        }
    }

    @Test
    fun `without a signed-in user nothing is read and loading stays`() = runTest {
        val signedOutViewModel = ProfileViewModel(FakeAuthRepository(), userRepository)

        signedOutViewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())
            expectNoEvents()
        }
        assertTrue(userRepository.observedUsers.isEmpty())
    }

    @Test
    fun `changing the switch saves the choice for the signed-in user`() {
        viewModel.onNotificationsChange(true)

        assertEquals(listOf("uid" to true), userRepository.notificationChanges)
        assertFalse(viewModel.actionFailed.value)
    }

    @Test
    fun `changing the switch without a user saves nothing`() {
        val signedOutViewModel = ProfileViewModel(FakeAuthRepository(), userRepository)

        signedOutViewModel.onNotificationsChange(true)

        assertTrue(userRepository.notificationChanges.isEmpty())
    }

    @Test
    fun `a failed save raises the action error until it is shown`() {
        userRepository.setNotificationsResult = Result.failure(IllegalStateException("boom"))

        viewModel.onNotificationsChange(true)
        assertTrue(viewModel.actionFailed.value)

        viewModel.onActionErrorShown()
        assertFalse(viewModel.actionFailed.value)
    }

    @Test
    fun `sign out calls the repository and goes back to loading`() = runTest {
        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())
            userRepository.emit(Result.success(PROFILE))
            assertEquals(ProfileUiState.Success(PROFILE), awaitItem())

            viewModel.onSignOutClick()

            assertEquals(ProfileUiState.Loading, awaitItem())
        }
        assertEquals(1, authRepository.signOutCalls)
        assertFalse(viewModel.actionFailed.value)
    }

    @Test
    fun `a failed sign out raises the action error`() {
        authRepository.signOutResult = Result.failure(IllegalStateException("boom"))

        viewModel.onSignOutClick()

        assertTrue(viewModel.actionFailed.value)
    }

    private companion object {
        val USER = AuthUser(uid = "uid", email = "chris@example.com", displayName = null, photoUrl = null)

        val PROFILE = UserProfile(
            firstName = "Christopher",
            lastName = "Evans",
            email = "chris@example.com",
            photoUrl = "",
            notificationsEnabled = false
        )
    }
}
