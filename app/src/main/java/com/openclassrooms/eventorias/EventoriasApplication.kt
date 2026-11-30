package com.openclassrooms.eventorias

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Classe de départ de l'application : elle active Hilt (injection de dépendances). */
@HiltAndroidApp
class EventoriasApplication : Application() {
}