package com.openclassrooms.eventorias.notifications

import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.Reminder
import java.util.Calendar
import java.util.TimeZone

private const val REMINDER_HOUR = 18

/** Heure du rappel d'un événement : la veille à 18 h, dans le fuseau [zone]. */
fun reminderTimeMillis(eventDateTimeMillis: Long, zone: TimeZone): Long =
    Calendar.getInstance(zone).apply {
        timeInMillis = eventDateTimeMillis
        add(Calendar.DAY_OF_YEAR, -1)
        set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

/**
 * Rappels à programmer pour [userId] : un par événement auquel il participe,
 * sauf si l'heure du rappel est déjà passée.
 */
fun planReminders(
    events: List<Event>,
    userId: String,
    nowMillis: Long,
    zone: TimeZone
): Set<Reminder> = events
    .filter { userId in it.participantIds }
    .map {
        Reminder(
            userId = userId,
            eventId = it.id,
            eventTitle = it.title,
            eventDateTimeMillis = it.dateTimeMillis,
            triggerAtMillis = reminderTimeMillis(it.dateTimeMillis, zone)
        )
    }
    .filter { it.triggerAtMillis > nowMillis }
    .toSet()
