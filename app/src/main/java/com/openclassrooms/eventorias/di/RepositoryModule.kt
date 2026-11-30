package com.openclassrooms.eventorias.di

import com.openclassrooms.eventorias.data.repository.FirebaseAuthRepository
import com.openclassrooms.eventorias.data.repository.FirestoreEventRepository
import com.openclassrooms.eventorias.data.repository.FirebaseMessagingRepository
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import com.openclassrooms.eventorias.data.repository.FirestoreUserRepository
import com.openclassrooms.eventorias.data.repository.WorkManagerReminderScheduler
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.domain.repository.ReminderScheduler
import com.openclassrooms.eventorias.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    abstract fun bindEventRepository(impl: FirestoreEventRepository): EventRepository

    @Binds
    abstract fun bindUserRepository(impl: FirestoreUserRepository): UserRepository

    @Binds
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler

    @Binds
    abstract fun bindMessagingRepository(impl: FirebaseMessagingRepository): MessagingRepository
}