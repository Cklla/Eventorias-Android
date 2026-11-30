package com.openclassrooms.eventorias.domain.model

/** Profil d'un utilisateur, tel qu'il est enregistré dans Firestore. */
data class UserProfile(
    val firstName: String,
    val lastName: String,
    val email: String,
    val photoUrl: String,
    val notificationsEnabled: Boolean
) {

    /** Prénom et nom sur une seule ligne. */
    val fullName: String
        get() = "$firstName $lastName".trim()
}
