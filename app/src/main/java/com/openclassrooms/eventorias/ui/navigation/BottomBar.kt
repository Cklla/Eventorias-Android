package com.openclassrooms.eventorias.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme

/** Barre de navigation du bas, avec les onglets Events et Profile. */
@Composable
fun BottomBar(
    selectedTab: BottomBarTab?,
    onTabSelected: (BottomBarTab) -> Unit,
    modifier: Modifier = Modifier
) {
    // Le Box fournit le fond sur toute la largeur ; la barre, plus étroite, est centrée
    // pour regrouper les onglets comme sur la maquette.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        NavigationBar(
            // La largeur suit la taille de police pour que les libellés ne passent pas à la ligne
            modifier = Modifier.widthIn(max = BottomBarMaxWidth * LocalDensity.current.fontScale),
            containerColor = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp
        ) {
            BottomBarTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    // Le libellé suffit pour TalkBack : l'icône est décorative.
                    icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                    label = {
                        Text(
                            text = stringResource(tab.labelRes),
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    alwaysShowLabel = true,
                    // Libellés et icônes en blanc, sélectionnés ou non
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

/** Largeur maximale de la barre : garde les deux onglets groupés au centre. */
private val BottomBarMaxWidth = 160.dp


@Preview
@Composable
private fun BottomBarPreview() {
    EventoriasTheme {
        BottomBar(selectedTab = BottomBarTab.Events, onTabSelected = {})
    }
}
