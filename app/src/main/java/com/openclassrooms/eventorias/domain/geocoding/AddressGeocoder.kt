package com.openclassrooms.eventorias.domain.geocoding

import com.openclassrooms.eventorias.domain.model.Coordinates

interface AddressGeocoder {

    /** Trouve les coordonnées d'une adresse, ou null si on ne les trouve pas. */
    suspend fun findCoordinates(address: String): Coordinates?
}
