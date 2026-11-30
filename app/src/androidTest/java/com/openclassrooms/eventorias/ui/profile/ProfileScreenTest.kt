package com.openclassrooms.eventorias.ui.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.testutil.TestData
import com.openclassrooms.eventorias.testutil.string
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests de l'écran de profil, avec un état donné directement (sans ViewModel). */
class ProfileScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var retryClicks = 0
    private var signOutClicks = 0
    private var lastNotificationsValue: Boolean? = null
    private var actionErrorShown = false
    private var permissionDeniedShown = false

    private fun setScreen(
        uiState: ProfileUiState,
        actionFailed: Boolean = false,
        permissionDenied: Boolean = false
    ) {
        composeRule.setContent {
            EventoriasTheme {
                ProfileScreen(
                    uiState = uiState,
                    actionFailed = actionFailed,
                    permissionDenied = permissionDenied,
                    onRetry = { retryClicks++ },
                    onNotificationsChange = { lastNotificationsValue = it },
                    onSignOutClick = { signOutClicks++ },
                    onActionErrorShown = { actionErrorShown = true },
                    onPermissionDeniedShown = { permissionDeniedShown = true }
                )
            }
        }
    }

    @Test
    fun success_showsNameEmailAndTitle() {
        setScreen(ProfileUiState.Success(TestData.profile))

        composeRule.onNodeWithText(string(R.string.profile_title)).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.profile.fullName).assertIsDisplayed()
        composeRule.onNodeWithText(TestData.profile.email).assertIsDisplayed()
    }

    @Test
    fun success_showsAvatarWithDescription() {
        setScreen(ProfileUiState.Success(TestData.profile))

        composeRule.onNodeWithContentDescription(string(R.string.profile_avatar_description))
            .assertIsDisplayed()
    }

    @Test
    fun notificationsSwitch_reflectsProfileValue() {
        setScreen(ProfileUiState.Success(TestData.profile.copy(notificationsEnabled = true)))

        composeRule.onNode(isToggleable()).assertIsOn()
    }

    @Test
    fun notificationsSwitch_clickAsksToTurnOn() {
        setScreen(ProfileUiState.Success(TestData.profile.copy(notificationsEnabled = false)))

        composeRule.onNode(isToggleable()).assertIsOff().performClick()

        assertEquals(true, lastNotificationsValue)
    }

    @Test
    fun signOutButton_callsOnSignOutClick() {
        setScreen(ProfileUiState.Success(TestData.profile))

        composeRule.onNodeWithText(string(R.string.profile_sign_out)).performClick()

        assertEquals(1, signOutClicks)
    }

    @Test
    fun loading_showsLoadingIndicator() {
        setScreen(ProfileUiState.Loading)

        composeRule.onNodeWithContentDescription(string(R.string.loading_description))
            .assertIsDisplayed()
    }

    @Test
    fun error_showsErrorAndRetries() {
        setScreen(ProfileUiState.Error)

        composeRule.onNodeWithText(string(R.string.error_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.error_try_again)).performClick()

        assertEquals(1, retryClicks)
    }

    @Test
    fun actionFailure_showsMessageThenReportsItWasShown() {
        setScreen(ProfileUiState.Success(TestData.profile), actionFailed = true)

        composeRule.onNodeWithText(string(R.string.profile_action_error)).assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 10_000) { actionErrorShown }

        assertTrue(actionErrorShown)
    }

    @Test
    fun permissionDenied_showsMessageThenReportsItWasShown() {
        setScreen(ProfileUiState.Success(TestData.profile), permissionDenied = true)

        composeRule.onNodeWithText(string(R.string.profile_notifications_denied))
            .assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 10_000) { permissionDeniedShown }

        assertTrue(permissionDeniedShown)
    }
}
