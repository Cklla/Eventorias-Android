package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.di.ApplicationScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.domain.repository.ReminderScheduler
import com.openclassrooms.eventorias.domain.repository.UserRepository
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch

/**
 * Garde les rappels à jour : un par événement auquel l'utilisateur connecté participe, tant
 * que ses notifications sont activées. Rien n'est programmé s'il se déconnecte.
 */
@Singleton
class ReminderSync @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val eventRepository: EventRepository,
    private val reminderScheduler: ReminderScheduler,
    @ApplicationScope private val scope: CoroutineScope
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    fun start() {
        scope.launch {
            authRepository.currentUser
                .distinctUntilChanged { old, new -> old?.uid == new?.uid }
                .flatMapLatest { user ->
                    if (user == null) {
                        flowOf(emptySet())
                    } else {
                        // Si le profil ou les événements ne peuvent pas être lus, on garde les rappels actuels.
                        userRepository.observeProfile(user)
                            .mapNotNull { it.getOrNull()?.notificationsEnabled }
                            .distinctUntilChanged()
                            .flatMapLatest { enabled ->
                                if (enabled) {
                                    eventRepository.events
                                        .mapNotNull { it.getOrNull() }
                                        .map { events ->
                                            planReminders(
                                                events = events,
                                                userId = user.uid,
                                                nowMillis = System.currentTimeMillis(),
                                                zone = TimeZone.getDefault()
                                            )
                                        }
                                } else {
                                    flowOf(emptySet())
                                }
                            }
                    }
                }
                // On ne touche à WorkManager que si l'ensemble des rappels a vraiment changé.
                .distinctUntilChanged()
                .collect { reminderScheduler.replaceAll(it) }
        }
    }
}
