package com.openclassrooms.eventorias.data.imageupload

import com.openclassrooms.eventorias.BuildConfig
import com.openclassrooms.eventorias.domain.imageupload.ImageUploader
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

/** Envoie les images sur Cloudinary. */
class CloudinaryImageUploader @Inject constructor(
    private val api: CloudinaryApi
) : ImageUploader {

    override suspend fun upload(imageBytes: ByteArray): String? {
        val imageBody = imageBytes.toRequestBody("image/jpeg".toMediaType())
        val filePart = MultipartBody.Part.createFormData("file", "photo.jpg", imageBody)
        val presetBody = BuildConfig.CLOUDINARY_UPLOAD_PRESET
            .toRequestBody("text/plain".toMediaType())

        // Pas de réseau, refus de Cloudinary ou réponse illisible : on renvoie null
        return try {
            api.upload(filePart, presetBody).secureUrl
        } catch (e: IOException) {
            null
        } catch (e: HttpException) {
            null
        } catch (e: SerializationException) {
            null
        }
    }
}
