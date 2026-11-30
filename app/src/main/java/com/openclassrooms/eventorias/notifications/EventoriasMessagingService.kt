package com.openclassrooms.eventorias.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Reçoit les messages Firebase quand l'application est ouverte. */
class EventoriasMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        // On ignore les messages sans notification (titre et texte).
        val notification = message.notification ?: return
        AppNotifications.show(
            context = this,
            notificationId = System.currentTimeMillis().toInt(),
            title = notification.title.orEmpty(),
            text = notification.body.orEmpty(),
        )
    }
}
