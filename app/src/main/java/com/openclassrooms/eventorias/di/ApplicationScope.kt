package com.openclassrooms.eventorias.di

import javax.inject.Qualifier

/** Désigne le scope de coroutines qui vit aussi longtemps que l'application. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
