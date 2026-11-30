package com.openclassrooms.eventorias.di

import com.openclassrooms.eventorias.BuildConfig
import com.openclassrooms.eventorias.data.imageupload.AndroidImageCompressor
import com.openclassrooms.eventorias.data.imageupload.CloudinaryApi
import com.openclassrooms.eventorias.data.imageupload.CloudinaryImageUploader
import com.openclassrooms.eventorias.domain.imageupload.ImageCompressor
import com.openclassrooms.eventorias.domain.imageupload.ImageUploader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object ImageUploadModule {

    @Provides
    @Singleton
    fun provideCloudinaryApi(): CloudinaryApi {
        // On ignore les champs de la réponse dont on n'a pas besoin
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl("https://api.cloudinary.com/v1_1/${BuildConfig.CLOUDINARY_CLOUD_NAME}/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(CloudinaryApi::class.java)
    }

    @Provides
    fun provideImageUploader(impl: CloudinaryImageUploader): ImageUploader = impl

    @Provides
    fun provideImageCompressor(impl: AndroidImageCompressor): ImageCompressor = impl
}
