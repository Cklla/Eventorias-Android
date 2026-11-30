package com.openclassrooms.eventorias.ui.eventdetail

private const val STATIC_MAP_BASE_URL = "https://maps.geoapify.com/v1/staticmap"

/**
 * Construit l'adresse (URL) de l'image de carte Geoapify, avec un marqueur sur l'événement.
 *
 * [width] et [height] sont les dimensions de l'image en pixels.
 */
internal fun buildStaticMapUrl(
    latitude: Double,
    longitude: Double,
    width: Int,
    height: Int,
    apiKey: String
): String =
    "$STATIC_MAP_BASE_URL?style=osm-bright" +
            "&width=$width&height=$height" +
            "&center=lonlat:$longitude,$latitude" +
            "&zoom=14" +
            "&marker=lonlat:$longitude,$latitude;color:%23ff0000;size:32" +
            "&attribution=mandatory" +
            "&apiKey=$apiKey"
