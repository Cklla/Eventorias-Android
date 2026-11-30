package com.openclassrooms.eventorias.ui.createevent

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.testutil.string
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests du formulaire de création, avec un état donné directement (sans ViewModel). */
class CreateEventScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var backClicks = 0
    private var validateClicks = 0
    private var takePhotoClicks = 0
    private var pickPhotoClicks = 0
    private var lastTitle: String? = null
    private var lastCategory: EventCategory? = null
    private var errorDismissed = false

    private fun setScreen(uiState: CreateEventUiState) {
        composeRule.setContent {
            EventoriasTheme {
                CreateEventScreen(
                    uiState = uiState,
                    onBackClick = { backClicks++ },
                    onTitleChange = { lastTitle = it },
                    onDescriptionChange = {},
                    onCategorySelected = { lastCategory = it },
                    onDateSelected = {},
                    onTimeSelected = { _, _ -> },
                    onAddressChange = {},
                    onTakePhotoClick = { takePhotoClicks++ },
                    onPickPhotoClick = { pickPhotoClicks++ },
                    onValidateClick = { validateClicks++ },
                    onErrorDismissed = { errorDismissed = true }
                )
            }
        }
    }

    @Test
    fun emptyForm_showsTitleAndNoError() {
        setScreen(CreateEventUiState())

        composeRule.onNodeWithText(string(R.string.create_event_title)).assertIsDisplayed()
        composeRule.onAllNodesWithText(string(R.string.create_event_field_required))
            .assertCountEquals(0)
    }

    @Test
    fun validateButton_callsOnValidateClick() {
        setScreen(CreateEventUiState())

        composeRule.onNodeWithText(string(R.string.create_event_validate)).performClick()

        assertEquals(1, validateClicks)
    }

    @Test
    fun backArrow_callsOnBackClick() {
        setScreen(CreateEventUiState())

        composeRule.onNodeWithContentDescription(string(R.string.event_detail_back_action))
            .performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun showErrors_flagsEmptyFieldsAndMissingPhoto() {
        setScreen(CreateEventUiState(showErrors = true))

        composeRule.onAllNodesWithText(string(R.string.create_event_field_required)).onFirst()
            .assertExists()
        composeRule.onNodeWithText(string(R.string.create_event_photo_required)).assertExists()
    }

    @Test
    fun typingInTitle_isReported() {
        setScreen(CreateEventUiState())

        // Le titre est le premier champ de saisie du formulaire
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Jazz night")

        assertEquals("Jazz night", lastTitle)
    }

    @Test
    fun categoryChip_isReported() {
        setScreen(CreateEventUiState())

        composeRule.onNodeWithText(string(R.string.event_category_music)).performScrollTo()
            .performClick()

        assertEquals(EventCategory.MUSIC, lastCategory)
    }

    @Test
    fun photoButtons_areReported() {
        setScreen(CreateEventUiState())

        composeRule.onNodeWithContentDescription(string(R.string.create_event_take_photo))
            .performScrollTo().performClick()
        composeRule.onNodeWithContentDescription(string(R.string.create_event_pick_photo))
            .performScrollTo().performClick()

        assertEquals(1, takePhotoClicks)
        assertEquals(1, pickPhotoClicks)
    }

    @Test
    fun saving_disablesTextFields() {
        setScreen(CreateEventUiState(title = "Jazz night", isSaving = true))

        // Un champ désactivé n'accepte plus de saisie : on le retrouve par son texte
        composeRule.onNodeWithText("Jazz night").assertIsNotEnabled()
    }

    @Test
    fun saveError_showsMessageThenIsDismissed() {
        setScreen(CreateEventUiState(error = CreateEventError.SAVE_FAILED))

        composeRule.onNodeWithText(string(R.string.create_event_error_save)).assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 10_000) { errorDismissed }

        assertTrue(errorDismissed)
    }
}
