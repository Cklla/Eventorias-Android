package com.openclassrooms.eventorias.ui.eventlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.testutil.TestData
import com.openclassrooms.eventorias.testutil.string
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Tests de l'écran de la liste, avec un état donné directement (sans ViewModel). */
class EventListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var clickedEventId: String? = null
    private var addClicks = 0
    private var retryClicks = 0
    private var lastQuery: String? = null
    private var lastSortOrder: EventSortOrder? = null
    private var lastCategory: EventCategory? = null

    private fun success(events: List<com.openclassrooms.eventorias.domain.model.Event> = TestData.allEvents) =
        EventListUiState.Success(
            events = events,
            query = "",
            sortOrder = EventSortOrder.DATE_ASCENDING,
            category = null
        )

    private fun setScreen(uiState: EventListUiState) {
        composeRule.setContent {
            EventoriasTheme {
                EventListScreen(
                    uiState = uiState,
                    onQueryChange = { lastQuery = it },
                    onSortOrderSelected = { lastSortOrder = it },
                    onCategorySelected = { lastCategory = it },
                    onRetry = { retryClicks++ },
                    onEventClick = { clickedEventId = it },
                    onAddEventClick = { addClicks++ }
                )
            }
        }
    }

    @Test
    fun success_showsEveryEventTitle() {
        setScreen(success())

        composeRule.onNodeWithText("Jazz night").assertIsDisplayed()
        composeRule.onNodeWithText("Morning run").assertIsDisplayed()
        composeRule.onNodeWithText("Street food market").assertIsDisplayed()
    }

    @Test
    fun clickOnEvent_givesItsId() {
        setScreen(success())

        composeRule.onNodeWithText("Morning run").performClick()

        assertEquals("2", clickedEventId)
    }

    @Test
    fun floatingButton_callsOnAddEventClick() {
        setScreen(success())

        composeRule.onNodeWithContentDescription(string(R.string.event_list_add_action)).performClick()

        assertEquals(1, addClicks)
    }

    @Test
    fun emptySuccess_showsEmptyMessage() {
        setScreen(success(events = emptyList()))

        composeRule.onNodeWithText(string(R.string.event_list_empty)).assertIsDisplayed()
    }

    @Test
    fun loading_showsLoadingIndicator() {
        setScreen(EventListUiState.Loading)

        composeRule.onNodeWithContentDescription(string(R.string.loading_description))
            .assertIsDisplayed()
    }

    @Test
    fun error_showsErrorAndRetries() {
        setScreen(EventListUiState.Error)

        composeRule.onNodeWithText(string(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.error_try_again)).performClick()

        assertEquals(1, retryClicks)
    }

    @Test
    fun searchIcon_opensSearchFieldAndSendsTypedText() {
        setScreen(success())

        composeRule.onNodeWithContentDescription(string(R.string.event_list_search_action))
            .performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("jazz")

        assertEquals("jazz", lastQuery)
    }

    @Test
    fun sortMenu_selectingDescendingOrderIsReported() {
        setScreen(success())

        composeRule.onNodeWithContentDescription(string(R.string.event_list_sort_action))
            .performClick()
        composeRule.onNodeWithText(string(R.string.event_list_sort_date_descending)).performClick()

        assertEquals(EventSortOrder.DATE_DESCENDING, lastSortOrder)
    }

    @Test
    fun sortMenu_selectingCategoryIsReported() {
        setScreen(success())

        composeRule.onNodeWithContentDescription(string(R.string.event_list_sort_action))
            .performClick()
        composeRule.onNodeWithText(string(R.string.event_category_sport)).performClick()

        assertEquals(EventCategory.SPORT, lastCategory)
    }
}
