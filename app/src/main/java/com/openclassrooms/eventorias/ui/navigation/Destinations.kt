package com.openclassrooms.eventorias.ui.navigation

import kotlinx.serialization.Serializable

/** Onglet « Events » : liste des événements. */
@Serializable
data object EventsDestination

/** Onglet « Profile » : profil de l'utilisateur. */
@Serializable
data object ProfileDestination

/** Détail d'un événement, identifié par son identifiant Firestore. */
@Serializable
data class EventDetailDestination(val eventId: String)

/** Création d'un événement. */
@Serializable
data object CreateEventDestination
