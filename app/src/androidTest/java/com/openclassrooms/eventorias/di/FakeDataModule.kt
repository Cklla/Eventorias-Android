package com.openclassrooms.eventorias.di

import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.imageupload.ImageCompressor
import com.openclassrooms.eventorias.domain.imageupload.ImageUploader
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
import com.openclassrooms.eventorias.domain.repository.MessagingRepository
import com.openclassrooms.eventorias.domain.repository.ReminderScheduler
import com.openclassrooms.eventorias.domain.repository.UserRepository
import com.openclassrooms.eventorias.testutil.FakeAddressGeocoder
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.FakeImageCompressor
import com.openclassrooms.eventorias.testutil.FakeImageUploader
import com.openclassrooms.eventorias.testutil.FakeMessagingRepository
import com.openclassrooms.eventorias.testutil.FakeReminderScheduler
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import com.openclassrooms.eventorias.testutil.TestData
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Remplace les vrais services (Firebase, Cloudinary, WorkManager, géocodeur) par des faux
 * pendant les tests d'interface. L'utilisateur de départ est déjà connecté.
 *
 * Chaque faux est fourni sous son type concret, pour que les tests puissent le piloter,
 * et sous son interface, pour que l'application l'utilise.
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class, GeocodingModule::class, ImageUploadModule::class]
)
object FakeDataModule {

    @Provides
    @Singleton
    fun provideFakeAuthRepository(): FakeAuthRepository = FakeAuthRepository(TestData.user)

    @Provides
    fun provideAuthRepository(fake: FakeAuthRepository): AuthRepository = fake

    @Provides
    @Singleton
    fun provideFakeEventRepository(): FakeEventRepository = FakeEventRepository()

    @Provides
    fun provideEventRepository(fake: FakeEventRepository): EventRepository = fake

    @Provides
    @Singleton
    fun provideFakeUserRepository(): FakeUserRepository = FakeUserRepository()

    @Provides
    fun provideUserRepository(fake: FakeUserRepository): UserRepository = fake

    @Provides
    @Singleton
    fun provideFakeMessagingRepository(): FakeMessagingRepository = FakeMessagingRepository()

    @Provides
    fun provideMessagingRepository(fake: FakeMessagingRepository): MessagingRepository = fake

    @Provides
    @Singleton
    fun provideFakeReminderScheduler(): FakeReminderScheduler = FakeReminderScheduler()

    @Provides
    fun provideReminderScheduler(fake: FakeReminderScheduler): ReminderScheduler = fake

    @Provides
    @Singleton
    fun provideFakeAddressGeocoder(): FakeAddressGeocoder = FakeAddressGeocoder()

    @Provides
    fun provideAddressGeocoder(fake: FakeAddressGeocoder): AddressGeocoder = fake

    @Provides
    @Singleton
    fun provideFakeImageCompressor(): FakeImageCompressor = FakeImageCompressor()

    @Provides
    fun provideImageCompressor(fake: FakeImageCompressor): ImageCompressor = fake

    @Provides
    @Singleton
    fun provideFakeImageUploader(): FakeImageUploader = FakeImageUploader()

    @Provides
    fun provideImageUploader(fake: FakeImageUploader): ImageUploader = fake
}
