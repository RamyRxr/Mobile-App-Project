package com.hqp.evently.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.DateRange
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventSortBy
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.User
import com.hqp.evently.data.model.canOrganize
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.theme.categoryStyle
import com.hqp.evently.ui.theme.onSurfaceColor

/** Period, status, ownership and sort order. Changes apply immediately behind the sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFilterSheet(
    filter: EventFilter,
    user: User,
    onChange: (EventFilter) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Trier et filtrer", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onReset) { Text("Réinitialiser") }
            }
            ChipGroup("Période", DateRange.entries, filter.dateRange, DateRange::label) {
                onChange(filter.copy(dateRange = it))
            }
            if (user.role.canOrganize) {
                ChipGroup("Organisés par", listOf(null, user.id), filter.organizerId, { if (it == null) "Tous" else "Moi" }) {
                    onChange(filter.copy(organizerId = it))
                }
                ChipGroup("Statut", listOf(null) + EventStatus.entries, filter.status, { it?.label ?: "Tous" }) {
                    onChange(filter.copy(status = it))
                }
            }
            ChipGroup("Trier par", EventSortBy.entries, filter.sortBy, EventSortBy::label) {
                onChange(filter.copy(sortBy = it))
            }
            ChipGroup("Ordre", listOf(true, false), filter.ascending, { if (it) "Croissant" else "Décroissant" }) {
                onChange(filter.copy(ascending = it))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
            }
        }
    }
}

/** Filter chip carrying the category colour, shared by the list and the event form. */
@Composable
fun CategoryChip(category: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(category) },
        leadingIcon = {
            Box(Modifier.size(10.dp).background(categoryStyle(category).onSurfaceColor(), CircleShape))
        }
    )
}
