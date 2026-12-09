package com.openclassrooms.eventorias.ui.eventlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openclassrooms.eventorias.R
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.ui.components.ErrorScreen
import com.openclassrooms.eventorias.ui.components.LoadingScreen
import com.openclassrooms.eventorias.ui.theme.EventoriasTheme

/** Point d'entrée de la liste : relie [EventListScreen] à son [EventListViewModel]. */
@Composable
fun EventListRoute(
    onEventClick: (String) -> Unit,
    onAddEventClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EventListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EventListScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSortOrderSelected = viewModel::onSortOrderSelected,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::onRetry,
        onEventClick = onEventClick,
        onAddEventClick = onAddEventClick,
        modifier = modifier
    )
}

@Composable
fun EventListScreen(
    uiState: EventListUiState,
    onQueryChange: (String) -> Unit,
    onSortOrderSelected: (EventSortOrder) -> Unit,
    onCategorySelected: (EventCategory?) -> Unit,
    onRetry: () -> Unit,
    onEventClick: (String) -> Unit,
    onAddEventClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    // Le texte saisi est gardé localement : le faire transiter par le ViewModel
    // provoquerait des sauts de curseur.
    var queryText by rememberSaveable { mutableStateOf("") }
    val success = uiState as? EventListUiState.Success

    Scaffold(
        modifier = modifier,
        topBar = {
            EventListTopBar(
                success = success,
                isSearchOpen = isSearchOpen,
                onSearchClick = {
                    if (isSearchOpen) {
                        queryText = ""
                        onQueryChange("")
                    }
                    isSearchOpen = !isSearchOpen
                },
                onSortOrderSelected = onSortOrderSelected,
                onCategorySelected = onCategorySelected
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddEventClick,
                // Rapproche le bouton des bords : 8 dp au lieu des 16 dp laissés par le Scaffold
                modifier = Modifier.offset(x = 8.dp, y = 8.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                // Bouton plat, sans ombre
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.event_list_add_action)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (success != null && isSearchOpen) {
                SearchField(
                    text = queryText,
                    onTextChange = {
                        queryText = it
                        onQueryChange(it)
                    }
                )
            }
            when (uiState) {
                EventListUiState.Loading -> LoadingScreen()
                EventListUiState.Error -> ErrorScreen(onRetry = onRetry)
                is EventListUiState.Success -> {
                    if (uiState.events.isEmpty()) {
                        EmptyResult()
                    } else {
                        EventList(events = uiState.events, onEventClick = onEventClick)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventListTopBar(
    success: EventListUiState.Success?,
    isSearchOpen: Boolean,
    onSearchClick: () -> Unit,
    onSortOrderSelected: (EventSortOrder) -> Unit,
    onCategorySelected: (EventCategory?) -> Unit
) {
    var isSortMenuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.event_list_title),
                // Aligné sur la marge de 24 dp des cartes
                modifier = Modifier
                    .padding(start = 8.dp)
                    .semantics { heading() }
            )
        },
        actions = {
            IconButton(onClick = onSearchClick, enabled = success != null) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(
                        if (isSearchOpen) R.string.event_list_search_close
                        else R.string.event_list_search_action
                    )
                )
            }
            Box {
                IconButton(onClick = { isSortMenuOpen = true }, enabled = success != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sort),
                        contentDescription = stringResource(R.string.event_list_sort_action)
                    )
                }
                if (success != null) {
                    SortMenu(
                        expanded = isSortMenuOpen,
                        onDismiss = { isSortMenuOpen = false },
                        sortOrder = success.sortOrder,
                        category = success.category,
                        onSortOrderSelected = onSortOrderSelected,
                        onCategorySelected = onCategorySelected
                    )
                }
            }
            // Icône de tri à 24 dp du bord
            Spacer(modifier = Modifier.width(8.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

/** Menu de tri par date et de filtre par catégorie. */
@Composable
private fun SortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sortOrder: EventSortOrder,
    category: EventCategory?,
    onSortOrderSelected: (EventSortOrder) -> Unit,
    onCategorySelected: (EventCategory?) -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        MenuHeader(stringResource(R.string.event_list_sort_by_date))
        SortMenuItem(
            text = stringResource(R.string.event_list_sort_date_ascending),
            isSelected = sortOrder == EventSortOrder.DATE_ASCENDING,
            onClick = {
                onSortOrderSelected(EventSortOrder.DATE_ASCENDING)
                onDismiss()
            }
        )
        SortMenuItem(
            text = stringResource(R.string.event_list_sort_date_descending),
            isSelected = sortOrder == EventSortOrder.DATE_DESCENDING,
            onClick = {
                onSortOrderSelected(EventSortOrder.DATE_DESCENDING)
                onDismiss()
            }
        )
        HorizontalDivider()
        MenuHeader(stringResource(R.string.event_list_filter_by_category))
        SortMenuItem(
            text = stringResource(R.string.event_category_all),
            isSelected = category == null,
            onClick = {
                onCategorySelected(null)
                onDismiss()
            }
        )
        EventCategory.entries.forEach { entry ->
            SortMenuItem(
                text = stringResource(entry.labelRes()),
                isSelected = category == entry,
                onClick = {
                    onCategorySelected(entry)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun MenuHeader(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { heading() }
    )
}

@Composable
private fun SortMenuItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        trailingIcon = if (isSelected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null
                )
            }
        } else {
            null
        },
        modifier = Modifier.semantics { selected = isSelected }
    )
}

@Composable
private fun SearchField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    TextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .focusRequester(focusRequester),
        placeholder = { Text(stringResource(R.string.event_list_search_placeholder)) },
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null)
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun EventList(
    events: List<Event>,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        // Le bas laisse la place au bouton flottant (56 dp + marges).
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = events, key = { it.id }) { event ->
            EventListItem(event = event, onClick = { onEventClick(event.id) })
        }
    }
}

@Composable
private fun EmptyResult(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.event_list_empty),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun previewEvents() = listOf(
    previewEvent("1", "Jazz night", EventCategory.MUSIC, 1_796_000_000_000),
    previewEvent("2", "City marathon", EventCategory.SPORT, 1_797_000_000_000),
    previewEvent("3", "Street food festival", EventCategory.FOOD, 1_798_000_000_000)
)

private fun previewEvent(id: String, title: String, category: EventCategory, date: Long) = Event(
    id = id,
    title = title,
    description = "",
    category = category,
    dateTimeMillis = date,
    address = "",
    latitude = 0.0,
    longitude = 0.0,
    imageUrl = "",
    authorId = "u1",
    authorName = "Stef",
    authorPhotoUrl = ""
)

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun EventListScreenSuccessPreview() {
    EventoriasTheme {
        EventListScreen(
            uiState = EventListUiState.Success(
                events = previewEvents(),
                query = "",
                sortOrder = EventSortOrder.DATE_ASCENDING,
                category = null
            ),
            onQueryChange = {},
            onSortOrderSelected = {},
            onCategorySelected = {},
            onRetry = {},
            onEventClick = {},
            onAddEventClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun EventListScreenEmptyPreview() {
    EventoriasTheme {
        EventListScreen(
            uiState = EventListUiState.Success(
                events = emptyList(),
                query = "xyz",
                sortOrder = EventSortOrder.DATE_ASCENDING,
                category = null
            ),
            onQueryChange = {},
            onSortOrderSelected = {},
            onCategorySelected = {},
            onRetry = {},
            onEventClick = {},
            onAddEventClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1D1B20)
@Composable
private fun EventListScreenErrorPreview() {
    EventoriasTheme {
        EventListScreen(
            uiState = EventListUiState.Error,
            onQueryChange = {},
            onSortOrderSelected = {},
            onCategorySelected = {},
            onRetry = {},
            onEventClick = {},
            onAddEventClick = {}
        )
    }
}
