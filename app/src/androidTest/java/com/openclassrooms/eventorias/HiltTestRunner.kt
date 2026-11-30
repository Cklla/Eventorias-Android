package com.openclassrooms.eventorias

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.test.runner.AndroidJUnitRunner
import com.openclassrooms.eventorias.notifications.EventoriasMessagingService
import dagger.hilt.android.testing.HiltTestApplication

/** Lance les tests d'interface avec une application de test Hilt au lieu de l'application réelle. */
class HiltTestRunner : AndroidJUnitRunner() {

    override fun newApplication(
        classLoader: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        return super.newApplication(classLoader, HiltTestApplication::class.java.name, context)
    }

    override fun onStart() {
        // Le service de messagerie peut être démarré par le système à tout moment, même entre deux
        // tests, quand Hilt n'est pas prêt : on le coupe pendant les tests.
        setMessagingServiceEnabled(false)
        super.onStart()
    }

    override fun finish(resultCode: Int, results: Bundle?) {
        setMessagingServiceEnabled(true)
        super.finish(resultCode, results)
    }

    private fun setMessagingServiceEnabled(enabled: Boolean) {
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        targetContext.packageManager.setComponentEnabledSetting(
            ComponentName(targetContext, EventoriasMessagingService::class.java),
            state,
            PackageManager.DONT_KILL_APP
        )
    }
}
