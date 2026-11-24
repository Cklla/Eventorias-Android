package com.openclassrooms.eventorias.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme

/**
 * Barre de navigation inférieure à deux onglets.
 *
 * Elle ne connaît pas le contrôleur de navigation : elle reçoit l'onglet
 * sélectionné et notifie le choix de l'utilisateur.
 */
@Composable
fun BottomBar(
    selectedTab: BottomBarTab?,
    onTabSelected: (BottomBarTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        BottomBarTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                // Le libellé suffit pour TalkBack : l'icône est décorative.
                icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                label = { Text(stringResource(tab.labelRes)) },
                alwaysShowLabel = true
            )
        }
    }
}

@Preview
@Composable
private fun BottomBarPreview() {
    EventoriasTheme {
        BottomBar(selectedTab = BottomBarTab.Events, onTabSelected = {})
    }
}
