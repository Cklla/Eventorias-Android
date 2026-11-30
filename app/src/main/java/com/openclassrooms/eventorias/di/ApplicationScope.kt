package com.openclassrooms.eventorias.di

import javax.inject.Qualifier

/** Étiquette pour demander à Hilt le scope de coroutines de toute l'application. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
