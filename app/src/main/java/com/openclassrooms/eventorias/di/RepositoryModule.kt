package com.openclassrooms.eventorias.di

import com.openclassrooms.eventorias.data.repository.FirebaseAuthRepository
import com.openclassrooms.eventorias.data.repository.FirestoreEventRepository
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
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
}