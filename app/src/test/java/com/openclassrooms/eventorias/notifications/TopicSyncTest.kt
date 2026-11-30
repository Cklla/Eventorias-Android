package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeMessagingRepository
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicSyncTest {

    private val authRepository = FakeAuthRepository(USER)
    private val userRepository = FakeUserRepository()
    private val messagingRepository = FakeMessagingRepository()

    private fun TestScope.startSync() {
        TopicSync(authRepository, userRepository, messagingRepository, backgroundScope).start()
        runCurrent()
    }

    @Test
    fun `subscribes when the profile has notifications enabled`() = runTest {
        startSync()

        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = true)))
        runCurrent()

        assertEquals(listOf(true), messagingRepository.topicChanges)
    }

    @Test
    fun `unsubscribes when the profile has notifications disabled`() = runTest {
        startSync()

        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = false)))
        runCurrent()

        assertEquals(listOf(false), messagingRepository.topicChanges)
    }

    @Test
    fun `follows the switch from on to off`() = runTest {
        startSync()

        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = true)))
        runCurrent()
        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = false)))
        runCurrent()

        assertEquals(listOf(true, false), messagingRepository.topicChanges)
    }

    @Test
    fun `does not repeat the subscription when only another field changes`() = runTest {
        startSync()

        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = true)))
        runCurrent()
        userRepository.emit(Result.success(PROFILE.copy(firstName = "Chris", notificationsEnabled = true)))
        runCurrent()

        assertEquals(listOf(true), messagingRepository.topicChanges)
    }

    @Test
    fun `unsubscribes when the user signs out`() = runTest {
        startSync()
        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = true)))
        runCurrent()

        authRepository.setUser(null)
        runCurrent()

        assertEquals(listOf(true, false), messagingRepository.topicChanges)
    }

    @Test
    fun `keeps the current subscription when the profile cannot be read`() = runTest {
        startSync()
        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = true)))
        runCurrent()

        userRepository.emit(Result.failure(IllegalStateException("boom")))
        runCurrent()

        assertEquals(listOf(true), messagingRepository.topicChanges)
    }

    @Test
    fun `does nothing before the profile is known`() = runTest {
        startSync()

        assertTrue(messagingRepository.topicChanges.isEmpty())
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
