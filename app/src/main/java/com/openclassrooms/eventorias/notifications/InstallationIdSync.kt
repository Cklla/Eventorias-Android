package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.di.ApplicationScope
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import com.openclassrooms.eventorias.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Garde l'identifiant d'installation de l'appareil à jour dans le profil de l'utilisateur connecté. */
@Singleton
class InstallationIdSync @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val messagingRepository: MessagingRepository,
    @ApplicationScope private val scope: CoroutineScope
) {

    /** Demande l'identifiant à Firebase chaque fois qu'un utilisateur se connecte. */
    fun start() {
        scope.launch {
            authRepository.currentUser
                .map { it?.uid }
                .distinctUntilChanged()
                .filterNotNull()
                .collect { messagingRepository.register() }
        }
    }

    /** Écrit l'identifiant reçu dans le profil de l'utilisateur connecté, s'il y en a un. */
    fun save(installationId: String) {
        scope.launch {
            val user = authRepository.currentUser.first() ?: return@launch
            userRepository.saveInstallationId(user.uid, installationId)
        }
    }
}
