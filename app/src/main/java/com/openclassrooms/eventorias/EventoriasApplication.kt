package com.openclassrooms.eventorias

import android.app.Application
import com.openclassrooms.eventorias.notifications.AppNotifications
import com.openclassrooms.eventorias.notifications.InstallationIdSync
import com.openclassrooms.eventorias.notifications.TopicSync
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Classe de départ de l'application : elle active Hilt. */
@HiltAndroidApp
class EventoriasApplication : Application() {

    @Inject
    lateinit var installationIdSync: InstallationIdSync

    @Inject
    lateinit var topicSync: TopicSync

    override fun onCreate() {
        super.onCreate()
        AppNotifications.createChannel(this)
        installationIdSync.start()
        topicSync.start()
    }
}
