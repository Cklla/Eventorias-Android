package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.model.Coordinates

// Faux géocodeur pour les tests : renvoie le résultat choisi par le test.
class FakeAddressGeocoder : AddressGeocoder {
    var result: Coordinates? = Coordinates(latitude = 45.0, longitude = 4.0)

    var lastAddress: String? = null
        private set

    override suspend fun findCoordinates(address: String): Coordinates? {
        lastAddress = address
        return result
    }
}
