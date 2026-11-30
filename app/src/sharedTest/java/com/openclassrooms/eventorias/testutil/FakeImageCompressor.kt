package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.imageupload.ImageCompressor

// Faux compresseur pour les tests : compte les appels et renvoie le résultat choisi.
class FakeImageCompressor : ImageCompressor {
    var result: ByteArray? = byteArrayOf(1, 2, 3)

    var callCount = 0
        private set

    override suspend fun compress(imageUri: String): ByteArray? {
        callCount++
        return result
    }
}
