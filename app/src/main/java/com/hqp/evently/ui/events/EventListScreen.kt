package com.hqp.evently.ui.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.EventSortBy
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventCard
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.theme.Ink500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    viewModel: EventListViewModel,
    user: User,
    onOpenEvent: (Long) -> Unit,
    onCreateEvent: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val filter by viewModel.filter.collectAsState()
    val events by viewModel.events.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var sortExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    Column {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text("Explorer les événements", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = filter.query,
                onValueChange = viewModel::setQuery,
                placeholder = { Text("Rechercher par titre, lieu, catégorie…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        Icon(Icons.Default.Close, contentDescription = "Effacer", modifier = Modifier.clickable { viewModel.setQuery("") })
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BoxWithMenu(
                    label = "Trier : ${filter.sortBy.label}",
                    expanded = sortExpanded,
                    onToggle = { sortExpanded = !sortExpanded },
                    onDismiss = { sortExpanded = false }
                ) {
                    EventSortBy.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = { viewModel.setSortBy(option); sortExpanded = false }
                        )
                    }
                }
                AssistChip(
                    onClick = viewModel::toggleSortDirection,
                    label = { Text(if (filter.ascending) "Croissant" else "Décroissant") },
                    leadingIcon = {
                        Icon(
                            if (filter.ascending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null
                        )
                    }
                )
                if (user.role == Role.ORGANIZER || user.role == Role.ADMIN) {
                    BoxWithMenu(
                        label = filter.status?.label ?: "Statut",
                        expanded = statusExpanded,
                        onToggle = { statusExpanded = !statusExpanded },
                        onDismiss = { statusExpanded = false }
                    ) {
                        DropdownMenuItem(text = { Text("Tous") }, onClick = { viewModel.setStatus(null); statusExpanded = false })
                        EventStatus.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = { viewModel.setStatus(option); statusExpanded = false }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter.dateFromMillis != null,
                    onClick = { viewModel.setNextSevenDaysOnly(filter.dateFromMillis == null) },
                    label = { Text("7 prochains jours") }
                )
                categories.take(4).forEach { category ->
                    FilterChip(
                        selected = filter.category == category,
                        onClick = { viewModel.setCategory(if (filter.category == category) null else category) },
                        label = { Text(category) }
                    )
                }
            }
            if (categories.size > 4 || filter.category != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(4).forEach { category ->
                        FilterChip(
                            selected = filter.category == category,
                            onClick = { viewModel.setCategory(if (filter.category == category) null else category) },
                            label = { Text(category) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "${events.size} résultat${if (events.size > 1) "s" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = Ink500
            )
        }

        if (loading) {
            LoadingBox()
        } else if (events.isEmpty()) {
            EmptyState(
                Icons.Default.Search,
                "Aucun événement trouvé",
                "Essayez un autre mot-clé ou modifiez vos filtres.",
                "Réinitialiser les filtres",
                viewModel::clearFilters
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(events, key = { it.id }) { event ->
                    EventCard(event, onClick = { onOpenEvent(event.id) })
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }

        if (user.role == Role.ADMIN || user.role == Role.ORGANIZER) {
            Row(modifier = Modifier.fillMaxWidth().padding(end = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onCreateEvent,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Nouvel événement")
                }
            }
        }
    }
}

@Composable
private fun BoxWithMenu(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    menuContent: @Composable () -> Unit
) {
    Box {
        AssistChip(
            onClick = onToggle,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            menuContent()
        }
    }
}
