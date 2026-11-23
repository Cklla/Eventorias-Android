package com.openclassrooms.eventorias.ui.eventlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme
import java.text.DateFormat
import java.util.Date

/**
 * Élément de la liste : avatar de l'auteur, titre, date et image de l'événement.
 *
 * Il est lu comme un seul bouton par TalkBack (titre, date, auteur).
 */
@Composable
fun EventListItem(
    event: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val date = remember(event.dateTimeMillis) {
        DateFormat.getDateInstance(DateFormat.LONG).format(Date(event.dateTimeMillis))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(
                onClickLabel = stringResource(R.string.event_list_item_click_label),
                role = Role.Button,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AuthorAvatar(
            name = event.authorName,
            photoUrl = event.authorPhotoUrl,
            modifier = Modifier.padding(start = 12.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = event.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = date,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        // L'image illustre le titre déjà lu : elle est décorative.
        AsyncImage(
            model = event.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxHeight()
                .width(120.dp)
        )
    }
}

/** Avatar rond de l'auteur ; sa première lettre s'affiche s'il n'a pas de photo. */
@Composable
private fun AuthorAvatar(
    name: String,
    photoUrl: String,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.event_author_description, name)
    if (photoUrl.isNotBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(40.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .clearAndSetSemantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF222125)
@Composable
private fun EventListItemPreview() {
    EventoriasTheme {
        EventListItem(
            event = Event(
                id = "1",
                title = "Jazz night",
                description = "",
                category = EventCategory.MUSIC,
                dateTimeMillis = 1_796_000_000_000,
                address = "",
                latitude = 0.0,
                longitude = 0.0,
                imageUrl = "",
                authorId = "u1",
                authorName = "Stef",
                authorPhotoUrl = ""
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
