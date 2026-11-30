package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.imageupload.ImageUploader

// Faux service d'envoi de photo pour les tests : compte les appels et renvoie le résultat choisi.
class FakeImageUploader : ImageUploader {
    var result: String? = "https://images.example.com/photo.jpg"

    var callCount = 0
        private set

    override suspend fun upload(imageBytes: ByteArray): String? {
        callCount++
        return result
    }
}
