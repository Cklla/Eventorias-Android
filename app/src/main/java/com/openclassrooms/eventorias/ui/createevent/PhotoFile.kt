package com.openclassrooms.eventorias.ui.createevent

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

private const val PHOTO_FOLDER = "photos"

/** Crée un fichier vide dans le cache et renvoie son adresse, pour que l'appareil photo y enregistre la photo.
 */
fun createPhotoUri(context: Context): Uri {
    val folder = File(context.cacheDir, PHOTO_FOLDER).apply { mkdirs() }
    val file = File.createTempFile("photo_", ".jpg", folder)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
