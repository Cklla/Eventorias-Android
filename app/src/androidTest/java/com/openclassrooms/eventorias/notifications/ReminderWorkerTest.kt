package com.openclassrooms.eventorias.notifications

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.openclassrooms.eventorias.testutil.TestData
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Tests du travail qui affiche un rappel, avec le faux utilisateur connecté fourni par Hilt. */
@HiltAndroidTest
class ReminderWorkerTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val notificationManager: NotificationManager =
        context.getSystemService(NotificationManager::class.java)

    @Before
    fun setUp() {
        hiltRule.inject()
        // Depuis Android 13, afficher une notification demande une permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        AppNotifications.createChannel(context)
        notificationManager.cancelAll()
    }

    @After
    fun tearDown() {
        notificationManager.cancelAll()
    }

    private fun runWorker(userId: String?, eventId: String?, title: String = "Jazz night"): Result {
        val input = workDataOf(
            *listOfNotNull(
                userId?.let { ReminderWorker.KEY_USER_ID to it },
                eventId?.let { ReminderWorker.KEY_EVENT_ID to it },
                ReminderWorker.KEY_EVENT_TITLE to title,
                ReminderWorker.KEY_EVENT_MILLIS to TestData.jazzNight.dateTimeMillis
            ).toTypedArray()
        )
        val worker = TestListenableWorkerBuilder<ReminderWorker>(context)
            .setWorkerFactory(workerFactory)
            .setInputData(input)
            .build()
        return runBlocking { worker.doWork() }
    }

    private fun notificationTitles(): List<String?> =
        notificationManager.activeNotifications.map {
            it.notification.extras.getString(android.app.Notification.EXTRA_TITLE)
        }

    // La notification est postée de façon asynchrone : on attend un peu qu'elle apparaisse
    private fun waitForNotification(title: String): Boolean {
        repeat(30) {
            if (title in notificationTitles()) return true
            Thread.sleep(100)
        }
        return false
    }

    @Test
    fun reminderForSignedInUser_showsNotificationWithEventTitle() {
        val result = runWorker(userId = TestData.user.uid, eventId = "1", title = "Jazz night")

        assertEquals(Result.success(), result)
        assertTrue(waitForNotification("Jazz night"))
    }

    @Test
    fun reminderForAnotherUser_showsNothing() {
        // Rappel destiné à un autre compte : ignoré, sans erreur
        val ignored = runWorker(userId = "someone-else", eventId = "1", title = "Not for me")
        // Rappel valable lancé ensuite : quand il apparaît, le premier aurait déjà dû l'être
        val shown = runWorker(userId = TestData.user.uid, eventId = "2", title = "For me")

        assertEquals(Result.success(), ignored)
        assertEquals(Result.success(), shown)
        assertTrue(waitForNotification("For me"))
        assertFalse("Not for me" in notificationTitles())
    }

    @Test
    fun reminderWithoutUserOrEvent_fails() {
        assertEquals(Result.failure(), runWorker(userId = null, eventId = "1"))
        assertEquals(Result.failure(), runWorker(userId = TestData.user.uid, eventId = null))
    }
}
