package com.openclassrooms.eventorias.ui.eventlist

import androidx.annotation.StringRes
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.EventCategory

/** Ressource du libellé affiché pour une catégorie. */
@StringRes
fun EventCategory.labelRes(): Int = when (this) {
    EventCategory.MUSIC -> R.string.event_category_music
    EventCategory.SPORT -> R.string.event_category_sport
    EventCategory.FOOD -> R.string.event_category_food
    EventCategory.ART -> R.string.event_category_art
    EventCategory.TECH -> R.string.event_category_tech
    EventCategory.OTHER -> R.string.event_category_other
}
