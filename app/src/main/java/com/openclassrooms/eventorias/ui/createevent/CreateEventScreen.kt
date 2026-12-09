package com.openclassrooms.eventorias.ui.createevent

import android.text.format.DateFormat as SystemDateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.ui.eventlist.labelRes
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import com.openclassrooms.eventorias.ui.theme.accentTextButtonColors
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private const val DEFAULT_HOUR = 12

/** Point d'entrée de la création : relie [CreateEventScreen] à son [CreateEventViewModel]. */
@Composable
fun CreateEventRoute(
    onBackClick: () -> Unit,
    onCreated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateEventViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Adresse du fichier de la photo en cours de prise : gardée si l'écran est recréé
    // (par exemple à la rotation) pendant que l'appareil photo est ouvert.
    var pendingPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }

    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) pendingPhotoUri?.let(viewModel::onPhotoSelected)
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onPhotoSelected(it.toString()) }
    }

    // L'événement est créé : on quitte l'écran
    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) onCreated()
    }

    CreateEventScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategorySelected = viewModel::onCategorySelected,
        onDateSelected = viewModel::onDateSelected,
        onTimeSelected = viewModel::onTimeSelected,
        onAddressChange = viewModel::onAddressChange,
        onTakePhotoClick = {
            val photoUri = createPhotoUri(context)
            pendingPhotoUri = photoUri.toString()
            takePhoto.launch(photoUri)
        },
        onPickPhotoClick = {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onValidateClick = viewModel::onValidateClick,
        onErrorDismissed = viewModel::onErrorDismissed,
        modifier = modifier
    )
}

@Composable
fun CreateEventScreen(
    uiState: CreateEventUiState,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onDateSelected: (Long) -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
    onAddressChange: (String) -> Unit,
    onTakePhotoClick: () -> Unit,
    onPickPhotoClick: () -> Unit,
    onValidateClick: () -> Unit,
    onErrorDismissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Le message d'erreur s'affiche dans une barre en bas, puis l'erreur est effacée.
    val errorMessage = uiState.error?.let { stringResource(it.messageRes()) }
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorDismissed()
        }
    }

    val errors = uiState.visibleErrors
    val isEditable = !uiState.isSaving

    Scaffold(
        modifier = modifier,
        topBar = { CreateEventTopBar(onBackClick = onBackClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                FormTextField(
                    value = uiState.title,
                    onValueChange = onTitleChange,
                    label = stringResource(R.string.create_event_field_title),
                    placeholder = stringResource(R.string.create_event_placeholder_title),
                    isError = CreateEventField.TITLE in errors,
                    enabled = isEditable,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    )
                )
                FormTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    label = stringResource(R.string.create_event_field_description),
                    placeholder = stringResource(R.string.create_event_placeholder_description),
                    isError = CreateEventField.DESCRIPTION in errors,
                    enabled = isEditable,
                    singleLine = false,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    PickerField(
                        label = stringResource(R.string.create_event_field_date),
                        value = uiState.dateMillis?.let(::formatDay),
                        placeholder = stringResource(R.string.create_event_placeholder_date),
                        isError = CreateEventField.DATE in errors,
                        enabled = isEditable,
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                    PickerField(
                        label = stringResource(R.string.create_event_field_time),
                        value = formatTimeOrNull(uiState.hour, uiState.minute),
                        placeholder = stringResource(R.string.create_event_placeholder_time),
                        isError = CreateEventField.TIME in errors,
                        enabled = isEditable,
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                CategorySelector(
                    selected = uiState.category,
                    isError = CreateEventField.CATEGORY in errors,
                    enabled = isEditable,
                    onCategorySelected = onCategorySelected
                )
                FormTextField(
                    value = uiState.address,
                    onValueChange = onAddressChange,
                    label = stringResource(R.string.create_event_field_address),
                    placeholder = stringResource(R.string.create_event_placeholder_address),
                    isError = CreateEventField.ADDRESS in errors,
                    enabled = isEditable,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    )
                )
                PhotoSection(
                    modifier = Modifier.padding(top = 24.dp),
                    photoUri = uiState.photoUri,
                    isError = CreateEventField.PHOTO in errors,
                    enabled = isEditable,
                    onTakePhotoClick = onTakePhotoClick,
                    onPickPhotoClick = onPickPhotoClick
                )
            }
            ValidateButton(
                isSaving = uiState.isSaving,
                onClick = onValidateClick,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp)
            )
        }
    }

    if (showDatePicker) {
        EventDatePickerDialog(
            initialDateMillis = uiState.dateMillis,
            onConfirm = {
                onDateSelected(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
    if (showTimePicker) {
        EventTimePickerDialog(
            initialHour = uiState.hour ?: DEFAULT_HOUR,
            initialMinute = uiState.minute ?: 0,
            onConfirm = { hour, minute ->
                onTimeSelected(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateEventTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.create_event_title),
                modifier = Modifier.semantics { heading() }
            )
        },
        navigationIcon = {
            // Flèche alignée sur la marge de 24 dp du contenu
            IconButton(onClick = onBackClick, modifier = Modifier.padding(start = 8.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.event_detail_back_action)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

/** Champ de saisie du formulaire, avec un message si le champ est vide après « Validate ». */
@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isError: Boolean,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        isError = isError,
        supportingText = if (isError) {
            { Text(stringResource(R.string.create_event_field_required)) }
        } else {
            null
        },
        singleLine = singleLine,
        shape = RoundedCornerShape(4.dp),
        keyboardOptions = keyboardOptions,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

/**
 * Champ qui ouvre un sélecteur (date ou heure) quand on le touche.
 * C'est un bouton qui ressemble à un champ : TalkBack l'annonce comme un bouton.
 */
@Composable
private fun PickerField(
    label: String,
    value: String?,
    placeholder: String,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 56.dp)
            .semantics { role = Role.Button },
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = if (isError) BorderStroke(2.dp, MaterialTheme.colorScheme.error) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = value ?: placeholder,
                color = if (value == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.bodyLarge
            )
            if (isError) {
                Text(
                    text = stringResource(R.string.create_event_field_required),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/** Les catégories sous forme de pastilles : une seule peut être choisie. */
@Composable
private fun CategorySelector(
    selected: EventCategory?,
    isError: Boolean,
    enabled: Boolean,
    onCategorySelected: (EventCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.create_event_field_category),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EventCategory.entries.forEach { category ->
                FilterChip(
                    selected = selected == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(stringResource(category.labelRes())) },
                    enabled = enabled
                )
            }
        }
        if (isError) {
            Text(
                text = stringResource(R.string.create_event_field_required),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Aperçu de la photo choisie et boutons pour la prendre ou la choisir dans la galerie. */
@Composable
private fun PhotoSection(
    photoUri: String?,
    isError: Boolean,
    enabled: Boolean,
    onTakePhotoClick: () -> Unit,
    onPickPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.create_event_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledIconButton(
                onClick = onTakePhotoClick,
                enabled = enabled,
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_photo_camera),
                    contentDescription = stringResource(R.string.create_event_take_photo)
                )
            }
            FilledIconButton(
                onClick = onPickPhotoClick,
                enabled = enabled,
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_attach_file),
                    contentDescription = stringResource(R.string.create_event_pick_photo)
                )
            }
        }
        if (isError) {
            Text(
                text = stringResource(R.string.create_event_photo_required),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Bouton « Validate » : pendant l'enregistrement, il affiche un cercle de chargement. */
@Composable
private fun ValidateButton(
    isSaving: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loadingDescription = stringResource(R.string.loading_description)
    Button(
        // Le ViewModel ignore les clics pendant l'enregistrement : le bouton reste actif
        // pour que le cercle de chargement garde ses couleurs.
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(4.dp)
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { contentDescription = loadingDescription },
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = stringResource(R.string.create_event_validate),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.32.sp
            )
        }
    }
}

@Composable
private fun EventDatePickerDialog(
    initialDateMillis: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(onConfirm) ?: onDismiss() },
                colors = accentTextButtonColors()
            ) {
                Text(stringResource(R.string.create_event_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = accentTextButtonColors()) {
                Text(stringResource(R.string.create_event_dialog_cancel))
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = SystemDateFormat.is24HourFormat(LocalContext.current)
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_event_time_picker_title)) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(state.hour, state.minute) },
                colors = accentTextButtonColors()
            ) {
                Text(stringResource(R.string.create_event_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = accentTextButtonColors()) {
                Text(stringResource(R.string.create_event_dialog_cancel))
            }
        }
    )
}

@StringRes
private fun CreateEventError.messageRes(): Int = when (this) {
    CreateEventError.ADDRESS_NOT_FOUND -> R.string.create_event_error_address
    CreateEventError.PHOTO_UNREADABLE -> R.string.create_event_error_photo_unreadable
    CreateEventError.UPLOAD_FAILED -> R.string.create_event_error_upload
    CreateEventError.SAVE_FAILED -> R.string.create_event_error_save
}

/** Le sélecteur donne le jour à minuit UTC : on l'affiche donc en UTC. */
private fun formatDay(dateMillis: Long): String {
    val format = DateFormat.getDateInstance(DateFormat.MEDIUM)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(dateMillis))
}

private fun formatTimeOrNull(hour: Int?, minute: Int?): String? {
    if (hour == null || minute == null) return null
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(calendar.time)
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun CreateEventScreenEmptyPreview() {
    EventoriasTheme {
        PreviewScreen(CreateEventUiState())
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun CreateEventScreenErrorsPreview() {
    EventoriasTheme {
        PreviewScreen(CreateEventUiState(title = "Jazz night", showErrors = true))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun CreateEventScreenSavingPreview() {
    EventoriasTheme {
        PreviewScreen(
            CreateEventUiState(
                title = "Jazz night",
                description = "Une soirée jazz en plein air.",
                category = EventCategory.MUSIC,
                dateMillis = 1_796_000_000_000,
                hour = 20,
                minute = 30,
                address = "12 rue de la République, 69002 Lyon",
                photoUri = "content://preview",
                isSaving = true
            )
        )
    }
}

@Composable
private fun PreviewScreen(uiState: CreateEventUiState) {
    CreateEventScreen(
        uiState = uiState,
        onBackClick = {},
        onTitleChange = {},
        onDescriptionChange = {},
        onCategorySelected = {},
        onDateSelected = {},
        onTimeSelected = { _, _ -> },
        onAddressChange = {},
        onTakePhotoClick = {},
        onPickPhotoClick = {},
        onValidateClick = {},
        onErrorDismissed = {}
    )
}
