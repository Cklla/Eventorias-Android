package com.openclassrooms.eventorias.notifications

import android.content.Context
import android.text.format.DateFormat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Date
import kotlinx.coroutines.flow.first

/** Affiche le rappel d'un événement au moment prévu. */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val authRepository: AuthRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val userId = inputData.getString(KEY_USER_ID) ?: return Result.failure()
        val eventId = inputData.getString(KEY_EVENT_ID) ?: return Result.failure()
        val title = inputData.getString(KEY_EVENT_TITLE).orEmpty()
        val eventMillis = inputData.getLong(KEY_EVENT_MILLIS, 0L)

        // Le rappel ne doit pas s'afficher pour un autre compte que celui qui l'a demandé.
        if (authRepository.currentUser.first()?.uid != userId) return Result.success()

        val time = DateFormat.getTimeFormat(applicationContext).format(Date(eventMillis))
        AppNotifications.show(
            context = applicationContext,
            notificationId = eventId.hashCode(),
            title = title,
            text = applicationContext.getString(R.string.reminder_text, time)
        )
        return Result.success()
    }

    companion object {
        const val KEY_USER_ID = "userId"
        const val KEY_EVENT_ID = "eventId"
        const val KEY_EVENT_TITLE = "eventTitle"
        const val KEY_EVENT_MILLIS = "eventMillis"
    }
}
