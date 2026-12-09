package com.openclassrooms.eventorias.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.UserProfile
import com.openclassrooms.eventorias.ui.components.AuthorAvatar
import com.openclassrooms.eventorias.ui.components.ErrorScreen
import com.openclassrooms.eventorias.ui.components.LoadingScreen
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect



/** Point d'entrée du profil : relie [ProfileScreen] à son [ProfileViewModel]. */
@Composable
fun ProfileRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actionFailed by viewModel.actionFailed.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }

    // Les notifications peuvent être coupées dans les réglages Android : on relit l'état à chaque retour sur l'écran.
    var notificationsAllowed by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose { }
    }

    // Le switch ne doit pas afficher « activé » si le système bloque les notifications.
    val shownState = when (val state = uiState) {
        is ProfileUiState.Success ->
            if (notificationsAllowed) {
                state
            } else {
                state.copy(profile = state.profile.copy(notificationsEnabled = false))
            }
        else -> state
    }

    // Fenêtre système de demande de permission : son résultat arrive ici
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onNotificationsChange(true) else permissionDenied = true
    }

    ProfileScreen(
        uiState = shownState,
        actionFailed = actionFailed,
        permissionDenied = permissionDenied,
        onRetry = viewModel::onRetry,
        onNotificationsChange = { enabled ->
            if (enabled && !context.hasNotificationPermission()) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onNotificationsChange(enabled)
            }
        },
        onSignOutClick = viewModel::onSignOutClick,
        onActionErrorShown = viewModel::onActionErrorShown,
        onPermissionDeniedShown = { permissionDenied = false },
        modifier = modifier
    )
}

/** Avant Android 13, aucune permission n'est nécessaire : la réponse est toujours « oui ». */
private fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    actionFailed: Boolean,
    permissionDenied: Boolean,
    onRetry: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onSignOutClick: () -> Unit,
    onActionErrorShown: () -> Unit,
    onPermissionDeniedShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Si une action a échoué, on affiche un message en bas.
    val actionErrorMessage = stringResource(R.string.profile_action_error)
    LaunchedEffect(actionFailed) {
        if (actionFailed) {
            snackbarHostState.showSnackbar(actionErrorMessage)
            onActionErrorShown()
        }
    }

    // Si l'utilisateur a refusé la permission, on lui explique comment l'accorder.
    val permissionDeniedMessage = stringResource(R.string.profile_notifications_denied)
    LaunchedEffect(permissionDenied) {
        if (permissionDenied) {
            snackbarHostState.showSnackbar(permissionDeniedMessage)
            onPermissionDeniedShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.profile_title),
                        modifier = Modifier.semantics { heading() }
                    )
                },
                actions = {
                    if (uiState is ProfileUiState.Success) {
                        val profile = uiState.profile
                        AuthorAvatar(
                            name = profile.fullName.ifBlank { profile.email },
                            photoUrl = profile.photoUrl,
                            description = stringResource(R.string.profile_avatar_description),
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            ProfileUiState.Loading -> LoadingScreen(modifier = contentModifier)
            ProfileUiState.Error -> ErrorScreen(onRetry = onRetry, modifier = contentModifier)
            is ProfileUiState.Success -> ProfileContent(
                profile = uiState.profile,
                onNotificationsChange = onNotificationsChange,
                onSignOutClick = onSignOutClick,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun ProfileContent(
    profile: UserProfile,
    onNotificationsChange: (Boolean) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Défilement : avec une grande taille de police, le contenu peut dépasser l'écran.
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileField(
            label = stringResource(R.string.profile_name_label),
            value = profile.fullName
        )
        ProfileField(
            label = stringResource(R.string.profile_email_label),
            value = profile.email
        )
        NotificationsSwitch(
            checked = profile.notificationsEnabled,
            onCheckedChange = onNotificationsChange
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(4.dp),
            // Texte blanc : le rouge sur fond sombre n'est pas assez contrasté pour du texte
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground
            )
        ) {
            Text(text = stringResource(R.string.profile_sign_out))
        }
    }
}

/** Champ en lecture seule : un petit libellé au-dessus de la valeur. */
@Composable
private fun ProfileField(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    // Un seul bloc pour TalkBack : « Name, Christopher Evans »
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/** Ligne « interrupteur + libellé » : toute la ligne est cliquable. */
@Composable
private fun NotificationsSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // onCheckedChange = null : c'est la ligne entière qui gère le clic
        Switch(checked = checked, onCheckedChange = null)
        Text(
            text = stringResource(R.string.profile_notifications),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun ProfileScreenPreview() {
    EventoriasTheme {
        ProfileScreen(
            uiState = ProfileUiState.Success(
                UserProfile(
                    firstName = "Christopher",
                    lastName = "Evans",
                    email = "christopherevans@gmail.com",
                    photoUrl = "",
                    notificationsEnabled = true
                )
            ),
            actionFailed = false,
            permissionDenied = false,
            onRetry = {},
            onNotificationsChange = {},
            onSignOutClick = {},
            onActionErrorShown = {},
            onPermissionDeniedShown = {}
        )
    }
}
