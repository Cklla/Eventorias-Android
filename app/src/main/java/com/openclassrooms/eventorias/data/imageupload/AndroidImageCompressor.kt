package com.openclassrooms.eventorias.data.imageupload

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.openclassrooms.eventorias.domain.imageupload.ImageCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_SIDE_PX = 1280
private const val JPEG_QUALITY = 80

/** Réduit les images avec les outils d'Android. */
class AndroidImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) : ImageCompressor {

    // Lire et réduire une image est long : on le fait en arrière-plan
    override suspend fun compress(imageUri: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(imageUri)
            val smallBitmap = decodeSmallBitmap(uri) ?: return@withContext null
            val bitmap = rotateIfNeeded(smallBitmap, uri)

            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            output.toByteArray()
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
    }

    // Lit l'image en la réduisant, pour ne pas charger une grande photo entière en mémoire
    private fun decodeSmallBitmap(uri: Uri): Bitmap? {
        // Première lecture : on demande seulement la taille de l'image
        val sizeOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, sizeOptions)
        }
        val longestSide = maxOf(sizeOptions.outWidth, sizeOptions.outHeight)
        if (longestSide <= 0) return null

        // Deuxième lecture : on divise la taille par 2, 4, 8... tant qu'elle reste assez grande
        var sampleSize = 1
        while (longestSide / (sampleSize * 2) >= MAX_SIDE_PX) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return null

        // Ajustement final pour arriver à la taille voulue
        val scale = MAX_SIDE_PX.toFloat() / maxOf(decoded.width, decoded.height)
        if (scale >= 1f) return decoded
        return Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).roundToInt(),
            (decoded.height * scale).roundToInt(),
            true
        )
    }

    // Une photo d'appareil peut être enregistrée « couchée » : on la remet droite
    private fun rotateIfNeeded(bitmap: Bitmap, uri: Uri): Bitmap {
        val orientation = context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
