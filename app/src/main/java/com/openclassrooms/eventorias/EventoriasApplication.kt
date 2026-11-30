package com.openclassrooms.eventorias

import android.app.Application
import com.openclassrooms.eventorias.notifications.AppNotifications
import dagger.hilt.android.HiltAndroidApp

/** Classe de départ de l'application : elle active Hilt. */
@HiltAndroidApp
class EventoriasApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppNotifications.createChannel(this)
    }
}
