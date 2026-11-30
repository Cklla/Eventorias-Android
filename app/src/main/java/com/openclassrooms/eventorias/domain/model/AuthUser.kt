package com.openclassrooms.eventorias.domain.model

/** Utilisateur connecté. Seul [uid] est toujours présent, les autres champs peuvent être vides. */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
)
