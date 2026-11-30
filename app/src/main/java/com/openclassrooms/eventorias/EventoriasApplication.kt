package com.openclassrooms.eventorias

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.openclassrooms.eventorias.notifications.AppNotifications
import com.openclassrooms.eventorias.notifications.InstallationIdSync
import com.openclassrooms.eventorias.notifications.ReminderSync
import com.openclassrooms.eventorias.notifications.TopicSync
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Classe de départ de l'application : elle active Hilt et configure WorkManager. */
@HiltAndroidApp
class EventoriasApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var installationIdSync: InstallationIdSync

    @Inject
    lateinit var topicSync: TopicSync

    @Inject
    lateinit var reminderSync: ReminderSync

    // WorkManager crée les travaux avec la fabrique de Hilt, pour qu'ils reçoivent leurs dépendances.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        AppNotifications.createChannel(this)
        installationIdSync.start()
        topicSync.start()
        reminderSync.start()
    }
}
