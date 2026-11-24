package com.openclassrooms.eventorias.ui.eventdetail

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

/** Carte statique de l'emplacement de l'événement, suivie de l'attribution exigée par ses sources. */
@Composable
fun EventMap(event: Event, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 2f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            // La carte est demandée à la taille affichée (en dp), pas à une taille fixe.
            val width = maxWidth.value.toInt()
            val height = width * 2 / 3
            val apiKey = BuildConfig.GEOAPIFY_API_KEY
            val url = remember(event.latitude, event.longitude, width, apiKey) {
                buildStaticMapUrl(event.latitude, event.longitude, width, height, apiKey)
            }
            if (apiKey.isBlank()) {
                MapError()
            } else {
                SubcomposeAsyncImage(
                    model = url,
                    contentDescription = stringResource(
                        R.string.event_detail_map_description,
                        event.address
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth(),
                    loading = { ImageBackground() },
                    error = { MapError() }
                )
            }
        }
        MapAttribution(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun MapError() {
    ImageBackground {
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