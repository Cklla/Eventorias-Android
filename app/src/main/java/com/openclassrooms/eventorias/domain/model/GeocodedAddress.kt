package com.openclassrooms.eventorias.domain.model

/** Une adresse trouvée par le géocodage : son texte complet, avec le pays, et sa position sur la carte. */
data class GeocodedAddress(
    val fullAddress: String,
    val latitude: Double,
    val longitude: Double
)
