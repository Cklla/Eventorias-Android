package com.openclassrooms.eventorias.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.openclassrooms.eventorias.R

/** Onglet de la barre de navigation : sa destination, son icône et son libellé. */
enum class BottomBarTab(
    val destination: Any,
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int
) {
    Events(EventsDestination, R.drawable.ic_event, R.string.nav_events),
    Profile(ProfileDestination, R.drawable.ic_person, R.string.nav_profile)
}
