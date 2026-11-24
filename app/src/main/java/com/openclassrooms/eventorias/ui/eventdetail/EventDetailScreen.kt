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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
    EventDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = viewModel::onRetry,
        modifier = modifier
    )
}

@Composable
fun EventDetailScreen(
    uiState: EventDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val event = (uiState as? EventDetailUiState.Success)?.event
    Scaffold(
        modifier = modifier,
        topBar = {
            EventDetailTopBar(title = event?.title.orEmpty(), onBackClick = onBackClick)
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            EventDetailUiState.Loading -> LoadingScreen(modifier = contentModifier)
            EventDetailUiState.Error -> ErrorScreen(onRetry = onRetry, modifier = contentModifier)
            is EventDetailUiState.Success -> EventDetailContent(
                event = uiState.event,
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
            IconButton(onClick = onBackClick) {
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
private fun EventDetailContent(event: Event, modifier: Modifier = Modifier) {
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
    ) {
        EventImage(event = event)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow(iconRes = R.drawable.ic_event, text = date)
                InfoRow(iconRes = R.drawable.ic_schedule, text = time)
            }
            AuthorAvatar(name = event.authorName, photoUrl = event.authorPhotoUrl)
        }
        Text(
            text = event.description,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Text(
            text = event.address,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp)
        )
        EventMap(
            event = event,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        )
    }
}

/** Grande photo de l'événement, avec un fond neutre pendant le chargement et un pictogramme en cas d'échec. */
@Composable
private fun EventImage(event: Event) {
    SubcomposeAsyncImage(
        model = event.imageUrl,
        contentDescription = stringResource(R.string.event_detail_image_description, event.title),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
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
internal fun ImageBackground(content: @Composable () -> Unit = {}) {
    Box(
        modifier = Modifier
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
            style = MaterialTheme.typography.bodyLarge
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

@Preview(showBackground = true, backgroundColor = 0xFF222125)
@Composable
private fun EventDetailScreenPreview() {
    EventoriasTheme {
        EventDetailScreen(
            uiState = EventDetailUiState.Success(previewEvent),
            onBackClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF222125)
@Composable
private fun EventDetailScreenErrorPreview() {
    EventoriasTheme {
        EventDetailScreen(
            uiState = EventDetailUiState.Error,
            onBackClick = {},
            onRetry = {}
        )
    }
}
