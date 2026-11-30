package com.openclassrooms.eventorias

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.FakeUserRepository
import com.openclassrooms.eventorias.testutil.TestData
import com.openclassrooms.eventorias.testutil.string
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Parcours complets dans la vraie [MainActivity], avec des faux repositories fournis par Hilt
 * (voir `FakeDataModule`) : aucun appel à Firebase, à Cloudinary ni à WorkManager.
 */
@HiltAndroidTest
class AppFlowTest {

    // Hilt doit être prêt avant le lancement de l'activité
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var fakeEvents: FakeEventRepository

    @Inject
    lateinit var fakeUsers: FakeUserRepository

    @Inject
    lateinit var fakeAuth: FakeAuthRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun showEvents() = runBlocking {
        fakeEvents.emit(Result.success(TestData.allEvents))
    }

    @Test
    fun eventList_showsEventsFromRepository() {
        showEvents()

        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
        composeRule.onNodeWithText("Morning run").assertIsDisplayed()
        composeRule.onNodeWithText("Street food market").assertIsDisplayed()
    }

    @Test
    fun eventList_searchKeepsOnlyMatchingEvents() {
        showEvents()

        composeRule.onNodeWithContentDescription(string(R.string.event_list_search_action))
            .performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("jazz")

        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
        composeRule.onNodeWithText("Morning run").assertDoesNotExist()
    }

    @Test
    fun eventList_errorThenRetryAsksRepositoryAgain() {
        runBlocking { fakeEvents.emit(Result.failure(Exception("réseau"))) }

        composeRule.onNodeWithText(string(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.error_try_again)).performClick()

        assertEquals(1, fakeEvents.retryCount)

        // Le repository répond cette fois : la liste remplace l'erreur
        showEvents()
        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
    }

    @Test
    fun eventDetail_opensFromListThenBackReturnsToList() {
        showEvents()

        composeRule.onNodeWithText("Jazz night").performClick()

        composeRule.onNodeWithText(TestData.jazzNight.description).assertIsDisplayed()
        // Le détail est plein écran : la barre du bas disparaît
        composeRule.onNodeWithText(string(R.string.nav_profile)).assertDoesNotExist()

        composeRule.onNodeWithContentDescription(string(R.string.event_detail_back_action))
            .performClick()

        composeRule.onNodeWithText("Morning run").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.nav_profile)).assertIsDisplayed()
    }

    @Test
    fun eventDetail_participateSavesParticipationOfSignedInUser() {
        showEvents()

        composeRule.onNodeWithText("Morning run").performClick()
        composeRule.onNodeWithText(string(R.string.event_detail_participate)).performClick()

        composeRule.waitForIdle()
        assertEquals(
            listOf(Triple(TestData.morningRun.id, TestData.user.uid, true)),
            fakeEvents.participationChanges
        )
    }

    @Test
    fun bottomBar_profileTabShowsProfileAndEventsTabComesBack() {
        showEvents()
        runBlocking { fakeUsers.emit(Result.success(TestData.profile)) }

        composeRule.onNodeWithText(string(R.string.nav_profile)).performClick()

        composeRule.onNodeWithText(string(R.string.profile_title)).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.profile.fullName).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.profile.email).assertIsDisplayed()

        composeRule.onNodeWithText(string(R.string.nav_events)).performClick()

        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
    }

    @Test
    fun profile_failedSignOutShowsErrorAndKeepsUserSignedIn() {
        runBlocking { fakeUsers.emit(Result.success(TestData.profile)) }
        // La déconnexion échoue : l'écran de connexion de FirebaseUI n'apparaît donc pas
        fakeAuth.signOutResult = Result.failure(Exception("réseau"))

        composeRule.onNodeWithText(string(R.string.nav_profile)).performClick()
        composeRule.onNodeWithText(string(R.string.profile_sign_out)).performClick()

        composeRule.onNodeWithText(string(R.string.profile_action_error)).assertIsDisplayed()
        assertEquals(1, fakeAuth.signOutCalls)
    }

    @Test
    fun createEvent_validatingEmptyFormShowsErrorsAndCreatesNothing() {
        showEvents()

        composeRule.onNodeWithContentDescription(string(R.string.event_list_add_action))
            .performClick()
        composeRule.onNodeWithText(string(R.string.create_event_title)).assertIsDisplayed()

        composeRule.onNodeWithText(string(R.string.create_event_validate)).performClick()

        composeRule.onAllNodesWithText(string(R.string.create_event_field_required)).onFirst()
            .assertExists()
        assertTrue(fakeEvents.createdEvents.isEmpty())

        composeRule.onNodeWithContentDescription(string(R.string.event_detail_back_action))
            .performClick()
        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
    }
}
