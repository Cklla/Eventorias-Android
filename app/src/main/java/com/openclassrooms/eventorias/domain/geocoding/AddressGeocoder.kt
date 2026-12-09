package com.openclassrooms.eventorias.domain.geocoding

import com.openclassrooms.eventorias.domain.model.GeocodedAddress

interface AddressGeocoder {

    /** Trouve l'adresse complète et les coordonnées d'une adresse saisie, ou null si on ne la trouve pas. */
    suspend fun findAddress(address: String): GeocodedAddress?
}
