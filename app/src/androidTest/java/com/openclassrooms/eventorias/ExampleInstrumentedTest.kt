package com.openclassrooms.eventorias

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/** Test d'exemple, exécuté sur un appareil Android. */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Contexte de l'application testée.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.openclassrooms.eventorias", appContext.packageName)
    }
}