package com.openclassrooms.eventorias.domain.geocoding

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.annotation.RequiresApi
import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.model.Coordinates
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/** Trouve les coordonnées d'une adresse avec le Geocoder d'Android. */
class AndroidAddressGeocoder @Inject constructor(
    @ApplicationContext private val context: Context
) : AddressGeocoder {

    override suspend fun findCoordinates(address: String): Coordinates? {
        // Certains appareils n'ont aucun service de géocodage
        if (!Geocoder.isPresent()) return null

        val geocoder = Geocoder(context)
        val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            searchWithListener(geocoder, address)
        } else {
            searchWithBlockingCall(geocoder, address)
        }

        val first = results.firstOrNull() ?: return null
        return Coordinates(latitude = first.latitude, longitude = first.longitude)
    }

    // Android 13 et plus : on reçoit la réponse dans un listener
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun searchWithListener(
        geocoder: Geocoder,
        address: String
    ): List<Address> = suspendCancellableCoroutine { continuation ->
        geocoder.getFromLocationName(address, 1, object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: List<Address>) {
                continuation.resume(addresses)
            }

            override fun onError(errorMessage: String?) {
                continuation.resume(emptyList())
            }
        })
    }

    // Avant Android 13 : l'appel attend la réponse, donc on le lance en arrière-plan
    @Suppress("DEPRECATION")
    private suspend fun searchWithBlockingCall(
        geocoder: Geocoder,
        address: String
    ): List<Address> = withContext(Dispatchers.IO) {
        try {
            geocoder.getFromLocationName(address, 1).orEmpty()
        } catch (e: IOException) {
            emptyList()
        }
    }
}
