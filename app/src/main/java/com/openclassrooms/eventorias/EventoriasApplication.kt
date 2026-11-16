package com.openclassrooms.eventorias

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Point d'entrée de l'app : l'annotation déclenche la génération
 * du conteneur d'injection de dépendances de Hilt
 */
@HiltAndroidApp
class EventoriasApplication : Application() {
}