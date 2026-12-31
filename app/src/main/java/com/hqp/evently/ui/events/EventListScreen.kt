package com.hqp.evently.ui.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.db.DatabaseContract
import com.hqp.evently.data.model.User
import com.hqp.evently.data.model.canOrganize
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventCard
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.Labels

/** Keeps the last card clear of the floating button. */
private val FabClearance = 96.dp

@Composable
fun EventListScreen(
    viewModel: EventListViewModel,
    user: User,
    onOpenEvent: (Long) -> Unit,
    onCreateEvent: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }
    StatusBarIcons(onDarkArtwork = false)

    val filter by viewModel.filter.collectAsState()
    val events by viewModel.events.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val inset = Modifier.padding(horizontal = ScreenPadding)

    Box(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        LazyColumn(
            contentPadding = PaddingValues(top = 16.dp, bottom = if (user.role.canOrganize) FabClearance else 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { ScreenTitle("Explorer", inset) }
            item { SearchField(filter.query, viewModel::setQuery, inset) }
            item { CategoryChips(filter.category, viewModel::setCategory) }
            item {
                ResultsBar(
                    summary = "${Labels.count(events.size, "résultat")}, ${filter.dateRange.label.lowercase()}",
                    activeFilters = viewModel.sheetFilterCount(filter),
                    onOpenFilters = { showFilters = true },
                    modifier = inset
                )
            }
            when {
                loading -> item { LoadingBox() }
                events.isEmpty() -> item {
                    EmptyState(
                        Icons.Default.Search,
                        "Aucun événement trouvé",
                        "Essayez un autre mot-clé ou élargissez vos filtres.",
                        actionText = "Réinitialiser les filtres",
                        onAction = viewModel::clearFilters
                    )
                }
                else -> items(events, key = { it.id }) { event ->
                    EventCard(event, onClick = { onOpenEvent(event.id) }, modifier = inset)
                }
            }
        }

        if (user.role.canOrganize) {
            ExtendedFloatingActionButton(
                onClick = onCreateEvent,
                // The button hides its text from screen readers, so the icon carries the name.
                icon = { Icon(Icons.Default.Add, contentDescription = "Nouvel événement") },
                text = { Text("Nouvel événement") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }

    if (showFilters) {
        EventFilterSheet(
            filter = filter,
            user = user,
            onChange = viewModel::updateFilter,
            onReset = viewModel::clearFilters,
            onDismiss = { showFilters = false }
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Titre, lieu, organisateur…", maxLines = 1) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Effacer la recherche")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun CategoryChips(selected: String?, onSelect: (String?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { FilterChip(selected == null, onClick = { onSelect(null) }, label = { Text("Tout") }) }
        items(DatabaseContract.CATEGORIES) { category ->
            CategoryChip(category, selected == category) { onSelect(if (selected == category) null else category) }
        }
    }
}

@Composable
private fun ResultsBar(summary: String, activeFilters: Int, onOpenFilters: () -> Unit, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onOpenFilters) {
            BadgedBox(badge = { if (activeFilters > 0) Badge { Text(activeFilters.toString()) } }) {
                Icon(Icons.Default.Tune, contentDescription = null)
            }
            Text("Trier et filtrer", Modifier.padding(start = 12.dp))
        }
    }
}
