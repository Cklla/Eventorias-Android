package com.openclassrooms.eventorias.data.imageupload

import com.openclassrooms.eventorias.BuildConfig
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CloudinaryImageUploaderTest {

    // Faux service Cloudinary : garde ce qu'on lui envoie et répond (ou échoue) comme le test le décide
    private class FakeCloudinaryApi(
        private val behavior: () -> CloudinaryResponse
    ) : CloudinaryApi {
        var filePart: MultipartBody.Part? = null
        var presetBody: RequestBody? = null

        override suspend fun upload(file: MultipartBody.Part, uploadPreset: RequestBody): CloudinaryResponse {
            filePart = file
            presetBody = uploadPreset
            return behavior()
        }
    }

    private val photo = byteArrayOf(1, 2, 3)

    @Test
    fun upload_returnsSecureUrlFromResponse() = runTest {
        val api = FakeCloudinaryApi { CloudinaryResponse("https://res.cloudinary.com/demo/photo.jpg") }

        val url = CloudinaryImageUploader(api).upload(photo)

        assertEquals("https://res.cloudinary.com/demo/photo.jpg", url)
    }

    @Test
    fun upload_sendsPhotoAsFilePartAndConfiguredPreset() = runTest {
        val api = FakeCloudinaryApi { CloudinaryResponse("https://res.cloudinary.com/demo/photo.jpg") }

        CloudinaryImageUploader(api).upload(photo)

        val disposition = api.filePart?.headers?.get("Content-Disposition").orEmpty()
        assertTrue(disposition.contains("name=\"file\""))
        val sentPhoto = Buffer().also { api.filePart!!.body.writeTo(it) }.readByteArray()
        assertEquals(photo.toList(), sentPhoto.toList())
        val sentPreset = Buffer().also { api.presetBody!!.writeTo(it) }.readUtf8()
        assertEquals(BuildConfig.CLOUDINARY_UPLOAD_PRESET, sentPreset)
    }

    @Test
    fun upload_returnsNullWhenNetworkFails() = runTest {
        val api = FakeCloudinaryApi { throw IOException("pas de réseau") }

        assertNull(CloudinaryImageUploader(api).upload(photo))
    }

    @Test
    fun upload_returnsNullWhenCloudinaryRefusesTheImage() = runTest {
        val refusal = Response.error<CloudinaryResponse>(400, "{}".toResponseBody())
        val api = FakeCloudinaryApi { throw HttpException(refusal) }

        assertNull(CloudinaryImageUploader(api).upload(photo))
    }

    @Test
    fun upload_returnsNullWhenResponseIsUnreadable() = runTest {
        val api = FakeCloudinaryApi { throw SerializationException("réponse illisible") }

        assertNull(CloudinaryImageUploader(api).upload(photo))
    }
}
