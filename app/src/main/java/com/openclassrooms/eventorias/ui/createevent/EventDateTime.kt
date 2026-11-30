package com.openclassrooms.eventorias.ui.createevent

import java.util.Calendar
import java.util.TimeZone

/**
 * Combine un jour (donné à minuit UTC par le sélecteur de date) et une heure
 * en une seule date, en millisecondes depuis le 1er janvier 1970.
 */
fun combineDateAndTime(
    dateMillis: Long,
    hour: Int,
    minute: Int,
    timeZone: TimeZone = TimeZone.getDefault()
): Long {
    val day = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dateMillis
    }
    return Calendar.getInstance(timeZone).apply {
        clear()
        set(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH), hour, minute)
    }.timeInMillis
}
