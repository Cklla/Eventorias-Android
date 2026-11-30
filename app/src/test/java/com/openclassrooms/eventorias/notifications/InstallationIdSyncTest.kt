package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeMessagingRepository
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InstallationIdSyncTest {

    private val authRepository = FakeAuthRepository(USER)
    private val userRepository = FakeUserRepository()
    private val messagingRepository = FakeMessagingRepository()

    private fun TestScope.createSync() = InstallationIdSync(
        authRepository,
        userRepository,
        messagingRepository,
        backgroundScope
    )

    @Test
    fun `asks for the installation id when a user is signed in`() = runTest {
        createSync().start()
        runCurrent()

        assertEquals(1, messagingRepository.registerCalls)
    }

    @Test
    fun `does not ask while nobody is signed in, then asks after sign in`() = runTest {
        authRepository.setUser(null)
        createSync().start()
        runCurrent()
        assertEquals(0, messagingRepository.registerCalls)

        authRepository.setUser(USER)
        runCurrent()

        assertEquals(1, messagingRepository.registerCalls)
    }

    @Test
    fun `asks again when the same user signs out and back in`() = runTest {
        createSync().start()
        runCurrent()

        authRepository.setUser(null)
        runCurrent()
        authRepository.setUser(USER)
        runCurrent()

        assertEquals(2, messagingRepository.registerCalls)
    }

    @Test
    fun `saves the received id in the profile of the signed in user`() = runTest {
        createSync().save("installation-id")
        runCurrent()

        assertEquals(listOf("uid" to "installation-id"), userRepository.savedInstallationIds)
    }

    @Test
    fun `does not save the id when nobody is signed in`() = runTest {
        authRepository.setUser(null)

        createSync().save("installation-id")
        runCurrent()

        assertTrue(userRepository.savedInstallationIds.isEmpty())
    }

    private companion object {
        val USER = AuthUser(uid = "uid", email = "chris@example.com", displayName = null, photoUrl = null)
    }
}
