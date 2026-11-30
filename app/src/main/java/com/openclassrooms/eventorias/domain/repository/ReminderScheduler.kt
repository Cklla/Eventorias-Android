package com.openclassrooms.eventorias.domain.repository

import com.openclassrooms.eventorias.domain.model.Reminder

interface ReminderScheduler {

    /** Remplace tous les rappels programmés par [reminders]. */
    fun replaceAll(reminders: Set<Reminder>)
}
