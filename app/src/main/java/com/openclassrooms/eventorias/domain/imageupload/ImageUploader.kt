package com.openclassrooms.eventorias.domain.imageupload

interface ImageUploader {

    /** Envoie une image et renvoie son adresse web, ou null si l'envoi échoue. */
    suspend fun upload(imageBytes: ByteArray): String?
}