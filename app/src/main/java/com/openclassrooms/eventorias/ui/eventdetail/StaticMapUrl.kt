package com.openclassrooms.eventorias.ui.eventdetail

private const val STATIC_MAP_BASE_URL = "https://maps.geoapify.com/v1/staticmap"

/**
 * Construit l'URL d'une carte statique Geoapify centrée sur un point, avec un marqueur.
 *
 * [width] et [height] sont les dimensions affichées ; `scaleFactor=2` double la définition
 * de l'image sans changer l'étendue de la carte.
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
            "&zoom=15" +
            "&marker=lonlat:$longitude,$latitude;color:%23ff0000;size:48" +
            "&scaleFactor=2" +
            "&apiKey=$apiKey"
