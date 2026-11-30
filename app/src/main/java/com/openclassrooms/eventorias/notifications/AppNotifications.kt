package com.openclassrooms.eventorias.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.openclassrooms.eventorias.MainActivity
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

    /** Affiche une notification qui ouvre l'application quand on la touche. */
    @SuppressLint("MissingPermission") // La permission est vérifiée juste en dessous.
    fun show(context: Context, notificationId: Int, title: String, text: String) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(
            context,
            context.getString(R.string.notification_channel_id),
        )
            .setSmallIcon(R.drawable.ic_event)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(notificationId, notification)
    }
}

