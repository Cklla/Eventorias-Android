package com.openclassrooms.eventorias.data.imageupload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/** Décrit l'appel d'envoi d'image de Cloudinary. */
interface CloudinaryApi {

    @Multipart
    @POST("image/upload")
    suspend fun upload(
        @Part file: MultipartBody.Part,
        @Part("upload_preset") uploadPreset: RequestBody
    ): CloudinaryResponse
}

/** Réponse de Cloudinary : on ne garde que l'adresse de l'image. */
@Serializable
data class CloudinaryResponse(
    @SerialName("secure_url") val secureUrl: String
)
