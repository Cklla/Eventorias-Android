package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.model.Reminder
import com.openclassrooms.eventorias.domain.repository.ReminderScheduler

// Faux planificateur de rappels pour les tests, sans WorkManager.
class FakeReminderScheduler : ReminderScheduler {

    /** Ensembles de rappels reçus, dans l'ordre : un de plus à chaque remplacement. */
    val replacements = mutableListOf<Set<Reminder>>()

    override fun replaceAll(reminders: Set<Reminder>) {
        replacements += reminders
    }
}
