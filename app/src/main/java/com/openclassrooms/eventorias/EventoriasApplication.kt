package com.openclassrooms.eventorias

import android.app.Application
import com.openclassrooms.eventorias.notifications.AppNotifications
import com.openclassrooms.eventorias.notifications.InstallationIdSync
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Classe de départ de l'application : elle active Hilt. */
@HiltAndroidApp
class EventoriasApplication : Application() {

    @Inject
    lateinit var installationIdSync: InstallationIdSync

    override fun onCreate() {
        super.onCreate()
        AppNotifications.createChannel(this)
        installationIdSync.start()
    }
}
