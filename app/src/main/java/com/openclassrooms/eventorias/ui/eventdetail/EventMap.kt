package com.openclassrooms.eventorias.ui.eventdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.openclassrooms.eventorias.BuildConfig
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.Event

private const val OSM_COPYRIGHT_URL = "https://www.openstreetmap.org/copyright"
private const val GEOAPIFY_URL = "https://www.geoapify.com/"

// Dimensions de la vignette, en dp.
private const val MAP_WIDTH = 150
private const val MAP_HEIGHT = 75

// L'image est demandée à 2× la taille affichée pour rester nette sur un écran dense.
private const val MAP_IMAGE_SCALE = 2

/** Adresse de l'événement à gauche, vignette de carte à droite, puis l'attribution des sources. */
@Composable
fun EventLocation(event: Event, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = event.address,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            EventMapThumbnail(event = event)
        }
        MapAttribution(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun EventMapThumbnail(event: Event) {
    val apiKey = BuildConfig.GEOAPIFY_API_KEY
    val url = remember(event.latitude, event.longitude, apiKey) {
        buildStaticMapUrl(
            latitude = event.latitude,
            longitude = event.longitude,
            width = MAP_WIDTH * MAP_IMAGE_SCALE,
            height = MAP_HEIGHT * MAP_IMAGE_SCALE,
            apiKey = apiKey
        )
    }
    val thumbnailModifier = Modifier
        .size(width = MAP_WIDTH.dp, height = MAP_HEIGHT.dp)
        .clip(RoundedCornerShape(8.dp))
    if (apiKey.isBlank()) {
        MapError(modifier = thumbnailModifier)
    } else {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = stringResource(R.string.event_detail_map_description),
            contentScale = ContentScale.Crop,
            modifier = thumbnailModifier,
            loading = { ImageBackground() },
            error = { MapError() }
        )
    }
}

@Composable
private fun MapError(modifier: Modifier = Modifier) {
    ImageBackground(modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_broken_image),
            contentDescription = stringResource(R.string.event_detail_map_error),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Mentions « © OpenStreetMap contributors » et « Powered by Geoapify », avec leurs liens. */
@Composable
private fun MapAttribution(modifier: Modifier = Modifier) {
    val linkStyles = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
    val osm = stringResource(R.string.event_detail_map_attribution_osm)
    val geoapify = stringResource(R.string.event_detail_map_attribution_geoapify)
    val text = remember(osm, geoapify) {
        buildAnnotatedString {
            withLink(LinkAnnotation.Url(OSM_COPYRIGHT_URL, linkStyles)) { append(osm) }
            append(" · ")
            withLink(LinkAnnotation.Url(GEOAPIFY_URL, linkStyles)) { append(geoapify) }
        }
    }
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier
    )
}
