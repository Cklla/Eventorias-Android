package com.openclassrooms.eventorias.ui.login

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.firebase.ui.auth.configuration.auth_provider.AuthProvider
import com.firebase.ui.auth.configuration.authUIConfiguration
import com.firebase.ui.auth.configuration.theme.AuthUITheme
import com.firebase.ui.auth.ui.screens.FirebaseAuthScreen
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.ui.components.LoadingScreen

private const val TAG = "LoginScreen"

/** Point d'entrée de l'écran de connexion : relie [LoginScreen] à son [LoginViewModel]. */
@Composable
fun LoginRoute(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LoginScreen(
        uiState = uiState,
        onSignInCompleted = viewModel::onSignInCompleted,
        modifier = modifier
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onSignInCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        LoginUiState.Loading -> LoadingScreen(modifier)
        LoginUiState.SignedOut -> SignInFlow(onSignInCompleted, modifier)
        LoginUiState.SignedIn -> SignedInPlaceholder(modifier)
    }
}

// Parcours de connexion géré par FirebaseUI : seul le choix de la méthode
// est remplacé par LoginMethodPicker.
@Composable
private fun SignInFlow(
    onSignInCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authTheme = AuthUITheme.fromMaterialTheme()
    val configuration = remember(context, authTheme) {
        authUIConfiguration {
            this.context = context
            providers {
                provider(
                    AuthProvider.Email(
                        emailLinkActionCodeSettings = null,
                        passwordValidationRules = emptyList()
                    )
                )
                provider(
                    AuthProvider.Google(
                        scopes = listOf("email"),
                        serverClientId = null
                    )
                )
            }
            theme = authTheme
        }
    }

    FirebaseAuthScreen(
        configuration = configuration,
        onSignInSuccess = { onSignInCompleted() },
        onSignInFailure = { exception -> Log.w(TAG, "Sign-in failed", exception) },
        onSignInCancelled = { },
        modifier = modifier,
        customMethodPickerLayout = { providers, onProviderSelected ->
            LoginMethodPicker(
                onGoogleClick = {
                    providers.firstOrNull { it is AuthProvider.Google }?.let(onProviderSelected)
                },
                onEmailClick = {
                    providers.firstOrNull { it is AuthProvider.Email }?.let(onProviderSelected)
                }
            )
        }
    )
}

@Composable
private fun SignedInPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.login_signed_in_placeholder),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
