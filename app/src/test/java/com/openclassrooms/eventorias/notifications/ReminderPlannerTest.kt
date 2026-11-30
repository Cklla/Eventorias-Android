package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderPlannerTest {

    // 15 juin 2030 à 10 h (UTC) : le rappel est donc le 14 juin à 18 h.
    private val eventMillis = utcMillis(2030, Calendar.JUNE, 15, 10)
    private val expectedTrigger = utcMillis(2030, Calendar.JUNE, 14, 18)
    private val now = utcMillis(2030, Calendar.JUNE, 1, 9)

    @Test
    fun `the reminder is the evening before at 6 pm`() {
        assertEquals(expectedTrigger, reminderTimeMillis(eventMillis, UTC))
    }

    @Test
    fun `an event just after midnight is reminded the previous evening`() {
        val lateNightEvent = utcMillis(2030, Calendar.JUNE, 15, 0, 30)

        assertEquals(expectedTrigger, reminderTimeMillis(lateNightEvent, UTC))
    }

    @Test
    fun `the reminder follows the time zone`() {
        // 10 h à Paris (UTC+2 en juin) : la veille à 18 h heure de Paris = 16 h UTC.
        val paris = TimeZone.getTimeZone("Europe/Paris")
        val parisEvent = utcMillis(2030, Calendar.JUNE, 15, 8)

        assertEquals(utcMillis(2030, Calendar.JUNE, 14, 16), reminderTimeMillis(parisEvent, paris))
    }

    @Test
    fun `plans one reminder for an event the user takes part in`() {
        val reminders = planReminders(listOf(event("e1", participants = listOf("uid"))), "uid", now, UTC)

        val reminder = reminders.single()
        assertEquals("e1", reminder.eventId)
        assertEquals("uid", reminder.userId)
        assertEquals("Concert", reminder.eventTitle)
        assertEquals(eventMillis, reminder.eventDateTimeMillis)
        assertEquals(expectedTrigger, reminder.triggerAtMillis)
    }

    @Test
    fun `ignores events the user does not take part in`() {
        val events = listOf(
            event("e1", participants = listOf("someone")),
            event("e2", participants = emptyList())
        )

        assertTrue(planReminders(events, "uid", now, UTC).isEmpty())
    }

    @Test
    fun `ignores an event whose reminder time has already passed`() {
        val afterReminder = utcMillis(2030, Calendar.JUNE, 14, 19)

        val reminders = planReminders(listOf(event("e1", participants = listOf("uid"))), "uid", afterReminder, UTC)

        assertTrue(reminders.isEmpty())
    }

    @Test
    fun `plans one reminder per event`() {
        val events = listOf(
            event("e1", participants = listOf("uid")),
            event("e2", participants = listOf("uid", "other")),
            event("e3", participants = listOf("other"))
        )

        val ids = planReminders(events, "uid", now, UTC).map { it.eventId }.toSet()

        assertEquals(setOf("e1", "e2"), ids)
    }

    private fun event(id: String, participants: List<String>) = Event(
        id = id,
        title = "Concert",
        description = "",
        category = EventCategory.MUSIC,
        dateTimeMillis = eventMillis,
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
        val UTC: TimeZone = TimeZone.getTimeZone("UTC")

        fun utcMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
            Calendar.getInstance(UTC).apply {
                clear()
                set(year, month, day, hour, minute)
            }.timeInMillis
    }
}
