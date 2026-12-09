package com.openclassrooms.eventorias.ui.eventdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.ui.components.AuthorAvatar
import com.openclassrooms.eventorias.ui.components.ErrorScreen
import com.openclassrooms.eventorias.ui.components.LoadingScreen
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import java.text.DateFormat
import java.util.Date

/** Point d'entrée du détail : relie [EventDetailScreen] à son [EventDetailViewModel]. */
@Composable
fun EventDetailRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EventDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val participationFailed by viewModel.participationFailed.collectAsStateWithLifecycle()
    EventDetailScreen(
        uiState = uiState,
        participationFailed = participationFailed,
        onBackClick = onBackClick,
        onRetry = viewModel::onRetry,
        onParticipationClick = viewModel::onParticipationClick,
        onParticipationErrorShown = viewModel::onParticipationErrorShown,
        modifier = modifier
    )
}

@Composable
fun EventDetailScreen(
    uiState: EventDetailUiState,
    participationFailed: Boolean,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onParticipationClick: () -> Unit,
    onParticipationErrorShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val event = (uiState as? EventDetailUiState.Success)?.event
    val snackbarHostState = remember { SnackbarHostState() }

    // Si la participation n'a pas pu être enregistrée, on affiche un message en bas.
    val participationErrorMessage = stringResource(R.string.event_detail_participation_error)
    LaunchedEffect(participationFailed) {
        if (participationFailed) {
            snackbarHostState.showSnackbar(participationErrorMessage)
            onParticipationErrorShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            EventDetailTopBar(title = event?.title.orEmpty(), onBackClick = onBackClick)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            EventDetailUiState.Loading -> LoadingScreen(modifier = contentModifier)
            EventDetailUiState.Error -> ErrorScreen(onRetry = onRetry, modifier = contentModifier)
            is EventDetailUiState.Success -> EventDetailContent(
                event = uiState.event,
                isParticipating = uiState.isParticipating,
                onParticipationClick = onParticipationClick,
                modifier = contentModifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDetailTopBar(title: String, onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            // Pendant le chargement ou en cas d'erreur, il n'y a pas encore de titre à annoncer.
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }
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

@Composable
private fun EventDetailContent(
    event: Event,
    isParticipating: Boolean,
    onParticipationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val date = remember(event.dateTimeMillis) {
        DateFormat.getDateInstance(DateFormat.LONG).format(Date(event.dateTimeMillis))
    }
    val time = remember(event.dateTimeMillis) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(event.dateTimeMillis))
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        EventImage(event = event)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow(iconRes = R.drawable.ic_event, text = date)
                InfoRow(iconRes = R.drawable.ic_schedule, text = time)
            }
            AuthorAvatar(
                name = event.authorName,
                photoUrl = event.authorPhotoUrl,
                size = 60.dp
            )
        }
        Text(
            text = event.description,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyMedium
        )
        ParticipationRow(
            participantCount = event.participantIds.size,
            isParticipating = isParticipating,
            onClick = onParticipationClick
        )
        EventLocation(event = event)
    }
}

/** Nombre de participants, et bouton pour participer ou annuler sa participation. */
@Composable
private fun ParticipationRow(
    participantCount: Int,
    isParticipating: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = pluralStringResource(
                R.plurals.event_detail_participants,
                participantCount,
                participantCount
            ),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge
        )
        if (isParticipating) {
            OutlinedButton(onClick = onClick) {
                Text(stringResource(R.string.event_detail_cancel_participation))
            }
        } else {
            Button(onClick = onClick) {
                Text(stringResource(R.string.event_detail_participate))
            }
        }
    }
}

/** Grande photo de l'événement, avec un fond neutre pendant le chargement et un pictogramme en cas d'erreur. */
@Composable
private fun EventImage(event: Event) {
    SubcomposeAsyncImage(
        model = event.imageUrl,
        contentDescription = stringResource(R.string.event_detail_image_description, event.title),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        loading = { ImageBackground() },
        error = {
            ImageBackground {
                Icon(
                    painter = painterResource(R.drawable.ic_broken_image),
                    contentDescription = stringResource(R.string.event_detail_image_error),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
internal fun ImageBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Ligne « pictogramme + texte » ; le pictogramme est décoratif, le texte suffit à TalkBack. */
@Composable
private fun InfoRow(iconRes: Int, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

private val previewEvent = Event(
    id = "1",
    title = "Jazz night",
    description = "Une soirée jazz en plein air avec trois groupes locaux. " +
            "Prévoyez de quoi vous asseoir, la buvette est sur place.",
    category = EventCategory.MUSIC,
    dateTimeMillis = 1_796_000_000_000,
    address = "12 rue de la République, 69002 Lyon",
    latitude = 45.7640,
    longitude = 4.8357,
    imageUrl = "",
    authorId = "u1",
    authorName = "Stef",
    authorPhotoUrl = ""
)

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun EventDetailScreenPreview() {
    EventoriasTheme {
        EventDetailScreen(
            uiState = EventDetailUiState.Success(
                event = previewEvent.copy(participantIds = listOf("u1", "u2", "u3")),
                isParticipating = true
            ),
            participationFailed = false,
            onBackClick = {},
            onRetry = {},
            onParticipationClick = {},
            onParticipationErrorShown = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun EventDetailScreenErrorPreview() {
    EventoriasTheme {
        EventDetailScreen(
            uiState = EventDetailUiState.Error,
            participationFailed = false,
            onBackClick = {},
            onRetry = {},
            onParticipationClick = {},
            onParticipationErrorShown = {}
        )
    }
}
