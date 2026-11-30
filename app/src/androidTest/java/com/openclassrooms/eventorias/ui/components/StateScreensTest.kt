package com.openclassrooms.eventorias.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.testutil.string
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Tests des états de chargement et d'erreur réutilisés par tous les écrans. */
class StateScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingScreen_isDescribedForScreenReaders() {
        composeRule.setContent { EventoriasTheme { LoadingScreen() } }

        composeRule.onNodeWithContentDescription(string(R.string.loading_description))
            .assertIsDisplayed()
    }

    @Test
    fun errorScreen_showsTitleAndMessage() {
        composeRule.setContent { EventoriasTheme { ErrorScreen(onRetry = {}) } }

        composeRule.onNodeWithText(string(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.error_message)).assertIsDisplayed()
    }

    @Test
    fun errorScreen_retryButtonCallsOnRetry() {
        var retryCount = 0
        composeRule.setContent { EventoriasTheme { ErrorScreen(onRetry = { retryCount++ }) } }

        composeRule.onNodeWithText(string(R.string.error_try_again)).performClick()

        assertEquals(1, retryCount)
    }
}
