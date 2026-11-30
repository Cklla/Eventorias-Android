package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.FakeReminderScheduler
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderSyncTest {

    private val authRepository = FakeAuthRepository(USER)
    private val userRepository = FakeUserRepository()
    private val eventRepository = FakeEventRepository()
    private val scheduler = FakeReminderScheduler()

    // Date fixée une seule fois par test : deux événements créés à une milliseconde d'écart seraient différents.
    private val eventDateTimeMillis = System.currentTimeMillis() + TEN_DAYS_MILLIS

    private fun TestScope.startSync() {
        ReminderSync(authRepository, userRepository, eventRepository, scheduler, backgroundScope).start()
        runCurrent()
    }

    private suspend fun TestScope.emitProfile(notificationsEnabled: Boolean) {
        userRepository.emit(Result.success(PROFILE.copy(notificationsEnabled = notificationsEnabled)))
        runCurrent()
    }

    private suspend fun TestScope.emitEvents(vararg events: Event) {
        eventRepository.emit(Result.success(events.toList()))
        runCurrent()
    }

    @Test
    fun `schedules a reminder for an event the user takes part in`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)

        emitEvents(event("e1", participants = listOf("uid")))

        assertEquals(listOf("e1"), scheduler.replacements.last().map { it.eventId })
    }

    @Test
    fun `schedules nothing while notifications are disabled`() = runTest {
        startSync()
        emitEvents(event("e1", participants = listOf("uid")))

        emitProfile(notificationsEnabled = false)

        assertTrue(scheduler.replacements.last().isEmpty())
    }

    @Test
    fun `cancels the reminders when the switch is turned off`() = runTest {
        startSync()
        emitEvents(event("e1", participants = listOf("uid")))
        emitProfile(notificationsEnabled = true)
        assertEquals(1, scheduler.replacements.last().size)

        emitProfile(notificationsEnabled = false)

        assertTrue(scheduler.replacements.last().isEmpty())
    }

    @Test
    fun `cancels the reminder when the user leaves the event`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)
        emitEvents(event("e1", participants = listOf("uid")))
        assertEquals(1, scheduler.replacements.last().size)

        emitEvents(event("e1", participants = emptyList()))

        assertTrue(scheduler.replacements.last().isEmpty())
    }

    @Test
    fun `cancels the reminders when the user signs out`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)
        emitEvents(event("e1", participants = listOf("uid")))

        authRepository.setUser(null)
        runCurrent()

        assertTrue(scheduler.replacements.last().isEmpty())
    }

    @Test
    fun `does not touch the scheduler when the reminders do not change`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)
        emitEvents(event("e1", participants = listOf("uid")))
        val calls = scheduler.replacements.size

        // Un autre champ de l'événement change : les rappels restent les mêmes.
        emitEvents(event("e1", participants = listOf("uid")).copy(description = "New description"))

        assertEquals(calls, scheduler.replacements.size)
    }

    @Test
    fun `reschedules the reminder when the event title changes`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)
        emitEvents(event("e1", participants = listOf("uid")))

        emitEvents(event("e1", participants = listOf("uid")).copy(title = "New title"))

        assertEquals("New title", scheduler.replacements.last().single().eventTitle)
    }

    @Test
    fun `keeps the current reminders when the events cannot be read`() = runTest {
        startSync()
        emitProfile(notificationsEnabled = true)
        emitEvents(event("e1", participants = listOf("uid")))
        val calls = scheduler.replacements.size

        eventRepository.emit(Result.failure(IllegalStateException("boom")))
        runCurrent()

        assertEquals(calls, scheduler.replacements.size)
    }

    // Une date dans 10 jours : le rappel (la veille à 18 h) est toujours dans le futur.
    private fun event(id: String, participants: List<String>) = Event(
        id = id,
        title = "Concert",
        description = "",
        category = EventCategory.MUSIC,
        dateTimeMillis = eventDateTimeMillis,
        address = "1 rue de Paris",
        latitude = 0.0,
        longitude = 0.0,
        imageUrl = "",
        authorId = "author",
        authorName = "Author",
        authorPhotoUrl = "",
        participantIds = participants
    )

    private companion object {
        const val TEN_DAYS_MILLIS = 10L * 24 * 60 * 60 * 1000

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
