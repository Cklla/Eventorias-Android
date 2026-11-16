package com.openclassrooms.eventorias.domain.model

/**
 * Utilisateur authentifié, indépendant de Firebase.
 *
 * Seul [uid] est garanti : les autres champs dépendent du fournisseur de connexion.
 */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
)
