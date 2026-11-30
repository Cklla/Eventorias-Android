package com.openclassrooms.eventorias.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.openclassrooms.eventorias.domain.model.Reminder
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Tests de la programmation des rappels, avec la version de test de WorkManager. */
class WorkManagerReminderSchedulerTest {

    private lateinit var workManager: WorkManager
    private lateinit var scheduler: WorkManagerReminderScheduler

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        workManager = WorkManager.getInstance(context)
        scheduler = WorkManagerReminderScheduler(workManager)
    }

    // Rappels dans une heure : le travail attend son délai, il ne s'exécute pas pendant le test
    private fun reminder(eventId: String) = Reminder(
        userId = "user-1",
        eventId = eventId,
        eventTitle = "Event $eventId",
        eventDateTimeMillis = System.currentTimeMillis() + 2 * HOUR,
        triggerAtMillis = System.currentTimeMillis() + HOUR
    )

    private fun stateOf(eventId: String): List<WorkInfo.State> =
        workManager.getWorkInfosForUniqueWork("event-reminder-$eventId").get().map { it.state }

    @Test
    fun replaceAll_programsOneWaitingWorkPerReminder() {
        scheduler.replaceAll(setOf(reminder("1"), reminder("2")))

        assertEquals(listOf(WorkInfo.State.ENQUEUED), stateOf("1"))
        assertEquals(listOf(WorkInfo.State.ENQUEUED), stateOf("2"))
    }

    @Test
    fun replaceAll_cancelsRemindersThatAreNoLongerWanted() {
        scheduler.replaceAll(setOf(reminder("1"), reminder("2")))

        scheduler.replaceAll(setOf(reminder("2")))

        assertEquals(listOf(WorkInfo.State.CANCELLED), stateOf("1"))
        assertEquals(listOf(WorkInfo.State.ENQUEUED), stateOf("2"))
    }

    @Test
    fun replaceAll_withEmptySetCancelsEverything() {
        scheduler.replaceAll(setOf(reminder("1"), reminder("2")))

        scheduler.replaceAll(emptySet())

        assertEquals(listOf(WorkInfo.State.CANCELLED), stateOf("1"))
        assertEquals(listOf(WorkInfo.State.CANCELLED), stateOf("2"))
    }

    @Test
    fun replaceAll_twiceWithSameReminderKeepsASingleWaitingWork() {
        scheduler.replaceAll(setOf(reminder("1")))

        scheduler.replaceAll(setOf(reminder("1")))

        val waiting = workManager.getWorkInfosForUniqueWork("event-reminder-1").get()
            .count { it.state == WorkInfo.State.ENQUEUED }
        assertEquals(1, waiting)
    }

    private companion object {
        const val HOUR = 60 * 60 * 1000L
    }
}
