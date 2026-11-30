package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.di.ApplicationScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import com.openclassrooms.eventorias.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch

/**
 * Abonne l'appareil au topic des annonces quand l'utilisateur connecté a activé les
 * notifications, et le désabonne sinon (notifications coupées ou déconnexion).
 */
@Singleton
class TopicSync @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val messagingRepository: MessagingRepository,
    @ApplicationScope private val scope: CoroutineScope
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    fun start() {
        scope.launch {
            authRepository.currentUser
                // Un changement de nom ou de photo ne doit pas relancer la lecture du profil.
                .distinctUntilChanged { old, new -> old?.uid == new?.uid }
                .flatMapLatest { user ->
                    if (user == null) {
                        flowOf(false)
                    } else {
                        // Si le profil ne peut pas être lu, on garde l'abonnement actuel.
                        userRepository.observeProfile(user)
                            .mapNotNull { it.getOrNull()?.notificationsEnabled }
                    }
                }
                .distinctUntilChanged()
                .collect { enabled ->
                    if (enabled) {
                        messagingRepository.subscribeToEvents()
                    } else {
                        messagingRepository.unsubscribeFromEvents()
                    }
                }
        }
    }
}
