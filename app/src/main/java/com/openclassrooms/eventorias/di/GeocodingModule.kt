package com.openclassrooms.eventorias.di

import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.geocoding.AndroidAddressGeocoder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GeocodingModule {

    @Binds
    abstract fun bindAddressGeocoder(impl: AndroidAddressGeocoder): AddressGeocoder
}
