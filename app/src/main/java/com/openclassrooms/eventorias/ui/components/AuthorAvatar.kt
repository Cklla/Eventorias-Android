package com.openclassrooms.eventorias.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.openclassrooms.eventorias.R

/**
 * Avatar rond d'un utilisateur ; sa première lettre s'affiche s'il n'a pas de photo.
 *
 * [description] est lue par TalkBack ; par défaut : « Organisé par … ».
 */
@Composable
fun AuthorAvatar(
    name: String,
    photoUrl: String,
    modifier: Modifier = Modifier,
    description: String = stringResource(R.string.event_author_description, name)
) {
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
