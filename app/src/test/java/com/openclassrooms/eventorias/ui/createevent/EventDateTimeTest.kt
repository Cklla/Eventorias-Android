package com.openclassrooms.eventorias.ui.createevent

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class EventDateTimeTest {

    // 25 décembre 2026 à minuit UTC, comme le renvoie le sélecteur de date.
    private val christmas = 1_798_156_800_000L

    @Test
    fun `combines the day and the time in the zone of the phone`() {
        val result = combineDateAndTime(
            dateMillis = christmas,
            hour = 20,
            minute = 30,
            timeZone = TimeZone.getTimeZone("Europe/Paris")
        )

        // 20:30 à Paris (UTC+1) = 19:30 UTC, le 25 décembre.
        assertEquals(1_798_227_000_000L, result)
    }

    @Test
    fun `keeps the chosen day in a zone behind UTC`() {
        val result = combineDateAndTime(
            dateMillis = christmas,
            hour = 20,
            minute = 30,
            timeZone = TimeZone.getTimeZone("America/Los_Angeles")
        )

        // 20:30 à Los Angeles (UTC-8) = 04:30 UTC, le 26 décembre : le jour local reste le 25.
        assertEquals(1_798_259_400_000L, result)
    }

    @Test
    fun `keeps the chosen day in a zone ahead of UTC`() {
        val result = combineDateAndTime(
            dateMillis = christmas,
            hour = 8,
            minute = 15,
            timeZone = TimeZone.getTimeZone("Pacific/Auckland")
        )

        // 08:15 à Auckland (UTC+13) = 19:15 UTC, le 24 décembre : le jour local reste le 25.
        assertEquals(1_798_139_700_000L, result)
    }
}
