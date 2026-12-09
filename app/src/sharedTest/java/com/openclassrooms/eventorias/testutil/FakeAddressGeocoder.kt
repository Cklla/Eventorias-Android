package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.model.GeocodedAddress

// Faux géocodeur pour les tests : renvoie le résultat choisi par le test.
class FakeAddressGeocoder : AddressGeocoder {
    var result: GeocodedAddress? = GeocodedAddress(
        fullAddress = "1 Place Bellecour, 69002 Lyon, France",
        latitude = 45.0,
        longitude = 4.0
    )

    var lastAddress: String? = null
        private set

    override suspend fun findAddress(address: String): GeocodedAddress? {
        lastAddress = address
        return result
    }
}
