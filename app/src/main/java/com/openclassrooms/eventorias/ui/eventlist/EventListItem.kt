package com.openclassrooms.eventorias.ui.eventlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.ui.components.AuthorAvatar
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
            .heightIn(min = 80.dp)
            // Hauteur de la ligne la plus haute : l'élément grandit avec la taille de police
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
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
            modifier = Modifier.padding(start = 16.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = event.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = date,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        // L'image illustre le titre déjà lu : elle est décorative.
        // Elle prend la hauteur de la ligne sans jamais l'agrandir.
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(136.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            AsyncImage(
                model = event.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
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
