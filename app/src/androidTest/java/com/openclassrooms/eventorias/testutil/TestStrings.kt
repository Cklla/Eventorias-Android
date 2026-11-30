package com.openclassrooms.eventorias.testutil

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.test.core.app.ApplicationProvider

/** Lit un texte de l'application : les tests marchent quelle que soit la langue de l'appareil. */
fun string(@StringRes id: Int, vararg args: Any): String =
    ApplicationProvider.getApplicationContext<Context>().getString(id, *args)

/** Lit un texte au pluriel de l'application. */
fun plural(@PluralsRes id: Int, quantity: Int): String =
    ApplicationProvider.getApplicationContext<Context>()
        .resources
        .getQuantityString(id, quantity, quantity)
