package com.openclassrooms.eventorias.ui.eventdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.testutil.TestData
import com.openclassrooms.eventorias.testutil.plural
import com.openclassrooms.eventorias.testutil.string
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests de l'écran de détail, avec un état donné directement (sans ViewModel). */
class EventDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var backClicks = 0
    private var retryClicks = 0
    private var participationClicks = 0
    private var errorShown = false

    private fun setScreen(uiState: EventDetailUiState, participationFailed: Boolean = false) {
        composeRule.setContent {
            EventoriasTheme {
                EventDetailScreen(
                    uiState = uiState,
                    participationFailed = participationFailed,
                    onBackClick = { backClicks++ },
                    onRetry = { retryClicks++ },
                    onParticipationClick = { participationClicks++ },
                    onParticipationErrorShown = { errorShown = true }
                )
            }
        }
    }

    @Test
    fun success_showsTitleDescriptionAndAddress() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight))

        composeRule.onNodeWithText(TestData.jazzNight.title).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.jazzNight.description).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.jazzNight.address).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun success_showsParticipantCount() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight))

        composeRule.onNodeWithText(plural(R.plurals.event_detail_participants, 3))
            .assertIsDisplayed()
    }

    @Test
    fun notParticipating_showsParticipateButtonAndReportsClick() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight, isParticipating = false))

        composeRule.onNodeWithText(string(R.string.event_detail_participate)).performClick()

        assertEquals(1, participationClicks)
    }

    @Test
    fun participating_showsCancelButtonAndReportsClick() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight, isParticipating = true))

        composeRule.onNodeWithText(string(R.string.event_detail_cancel_participation))
            .performClick()

        assertEquals(1, participationClicks)
    }

    @Test
    fun backArrow_callsOnBackClick() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight))

        composeRule.onNodeWithContentDescription(string(R.string.event_detail_back_action))
            .performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun loading_showsLoadingIndicator() {
        setScreen(EventDetailUiState.Loading)

        composeRule.onNodeWithContentDescription(string(R.string.loading_description))
            .assertIsDisplayed()
    }

    @Test
    fun error_showsErrorAndRetries() {
        setScreen(EventDetailUiState.Error)

        composeRule.onNodeWithText(string(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.error_try_again)).performClick()

        assertEquals(1, retryClicks)
    }

    @Test
    fun participationFailure_showsMessageThenReportsItWasShown() {
        setScreen(EventDetailUiState.Success(TestData.jazzNight), participationFailed = true)

        composeRule.onNodeWithText(string(R.string.event_detail_participation_error))
            .assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 10_000) { errorShown }

        assertTrue(errorShown)
    }
}
