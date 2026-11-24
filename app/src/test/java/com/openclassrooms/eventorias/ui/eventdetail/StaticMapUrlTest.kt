package com.openclassrooms.eventorias.ui.eventdetail

import org.junit.Assert.assertTrue
import org.junit.Test

class StaticMapUrlTest {

    private val url = buildStaticMapUrl(
        latitude = 48.86,
        longitude = 2.34,
        width = 300,
        height = 150,
        apiKey = "test-key"
    )

    @Test
    fun `centers the map and the marker on longitude then latitude`() {
        assertTrue(url.contains("center=lonlat:2.34,48.86"))
        assertTrue(url.contains("marker=lonlat:2.34,48.86;"))
    }

    @Test
    fun `requests the given size in pixels`() {
        assertTrue(url.contains("width=300"))
        assertTrue(url.contains("height=150"))
    }

    @Test
    fun `keeps the data provider attribution and passes the api key`() {
        assertTrue(url.contains("attribution=mandatory"))
        assertTrue(url.endsWith("apiKey=test-key"))
    }
}
