package com.hqp.evently.ui.bookings

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.ui.components.BookingStatusBadge
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.DateFormats

@Composable
fun BookingsScreen(
    viewModel: BookingsViewModel,
    onOpenEvent: (Long) -> Unit,
    onExploreEvents: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val bookings by viewModel.bookings.collectAsState()
    val filter by viewModel.statusFilter.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text("Mes réservations", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filter == null, onClick = { viewModel.setStatusFilter(null) }, label = { Text("Toutes") })
                BookingStatus.entries.forEach { status ->
                    FilterChip(
                        selected = filter == status,
                        onClick = { viewModel.setStatusFilter(status) },
                        label = { Text(status.label) }
                    )
                }
            }
        }

        if (loading) {
            LoadingBox()
        } else if (bookings.isEmpty()) {
            EmptyState(
                Icons.Default.ConfirmationNumber,
                "Aucune réservation",
                "Parcourez les événements et réservez votre première place.",
                "Explorer les événements",
                onExploreEvents
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookings, key = { it.id }) { booking ->
                    BookingCard(
                        booking = booking,
                        onOpen = { onOpenEvent(booking.eventId) },
                        onCancel = { viewModel.cancel(booking.id) },
                        onRebook = { viewModel.rebook(booking.eventId) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onRebook: () -> Unit
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(booking.eventCategory.uppercase(), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                BookingStatusBadge(booking.status)
            }
            Spacer(Modifier.height(8.dp))
            Text(booking.eventTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = androidx.compose.ui.Modifier.height(14.dp), tint = Ink500)
                Text(DateFormats.toDisplayText(booking.eventDateMillis), style = MaterialTheme.typography.bodySmall, color = Ink500)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = androidx.compose.ui.Modifier.height(14.dp), tint = Ink500)
                Text(booking.eventLocation, style = MaterialTheme.typography.bodySmall, color = Ink500, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (booking.status == BookingStatus.CONFIRMED && booking.eventStatus != com.hqp.evently.data.model.EventStatus.CANCELLED) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onCancel) {
                        Text("Annuler la réservation", color = MaterialTheme.colorScheme.error)
                    }
                }
            } else if (booking.status == BookingStatus.CANCELLED) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onRebook) { Text("Réserver à nouveau") }
                }
            }
        }
    }
}
