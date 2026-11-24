package com.openclassrooms.eventorias.ui.eventdetail

private const val STATIC_MAP_BASE_URL = "https://maps.geoapify.com/v1/staticmap"

/**
 * Construit l'URL d'une carte statique Geoapify centrée sur un point, avec un marqueur.
 *
 * [width] et [height] sont les dimensions de l'image en pixels. `attribution=mandatory`
 * garde dans l'image la seule mention des fournisseurs de données ; celle de Geoapify
 * est affichée sous la carte par l'écran.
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
