package com.openclassrooms.eventorias.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.openclassrooms.eventorias.R

/** Fonctions communes pour les notifications de l'application. */
object AppNotifications {

    /** Crée le canal des notifications d'événements (sans effet s'il existe déjà). */
    fun createChannel(context: Context) {
        // Les canaux n'existent qu'à partir d'Android 8.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            context.getString(R.string.notification_channel_id),
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}
