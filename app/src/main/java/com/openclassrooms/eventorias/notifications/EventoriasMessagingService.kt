package com.openclassrooms.eventorias.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Reçoit les messages et l'identifiant d'installation envoyés par Firebase. */
@AndroidEntryPoint
class EventoriasMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var installationIdSync: InstallationIdSync

    override fun onRegistered(installationId: String) {
        installationIdSync.save(installationId)
    }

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
