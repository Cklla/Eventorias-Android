package com.openclassrooms.eventorias.domain.imageupload

interface ImageCompressor {

    /** Réduit une image et renvoie son contenu en JPEG, ou null si on ne peut pas la lire. */
    suspend fun compress(imageUri: String): ByteArray?
}
