package com.openclassrooms.eventorias.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.openclassrooms.eventorias.domain.model.Reminder
import com.openclassrooms.eventorias.domain.repository.ReminderScheduler
import com.openclassrooms.eventorias.notifications.ReminderWorker
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Programme les rappels avec WorkManager : un travail par événement, déclenché après un délai. */
@Singleton
class WorkManagerReminderScheduler @Inject constructor(
    private val workManager: WorkManager
) : ReminderScheduler {

    override fun replaceAll(reminders: Set<Reminder>) {
        // On annule tout, puis on reprogramme : les rappels supprimés ou modifiés sont ainsi à jour.
        workManager.cancelAllWorkByTag(REMINDER_TAG)
        val now = System.currentTimeMillis()
        reminders.forEach { reminder ->
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay((reminder.triggerAtMillis - now).coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        ReminderWorker.KEY_USER_ID to reminder.userId,
                        ReminderWorker.KEY_EVENT_ID to reminder.eventId,
                        ReminderWorker.KEY_EVENT_TITLE to reminder.eventTitle,
                        ReminderWorker.KEY_EVENT_MILLIS to reminder.eventDateTimeMillis
                    )
                )
                .addTag(REMINDER_TAG)
                .build()
            workManager.enqueueUniqueWork(
                "$REMINDER_TAG-${reminder.eventId}",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    private companion object {
        const val REMINDER_TAG = "event-reminder"
    }
}
