package com.hqp.evently.ui.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.BookingStatusBadge
import com.hqp.evently.ui.components.CategoryLabel
import com.hqp.evently.ui.components.ConfirmDialog
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.ui.components.TicketCard

@Composable
fun BookingsScreen(
    viewModel: BookingsViewModel,
    onOpenTicket: (Long) -> Unit,
    onExploreEvents: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }
    StatusBarIcons(onDarkArtwork = false)

    val bookings by viewModel.bookings.collectAsState()
    val filter by viewModel.statusFilter.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var toCancel by remember { mutableStateOf<Booking?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenTitle("Mes billets") }
        item { StatusFilter(filter, viewModel::setStatusFilter) }
        when {
            loading -> item { LoadingBox() }
            bookings.isEmpty() && filter != null -> item {
                EmptyState(
                    Icons.Default.ConfirmationNumber,
                    "Aucun billet dans cette catégorie",
                    "Affichez toutes vos réservations pour retrouver les autres.",
                    actionText = "Tout afficher",
                    onAction = { viewModel.setStatusFilter(null) }
                )
            }
            bookings.isEmpty() -> item {
                EmptyState(
                    Icons.Default.ConfirmationNumber,
                    "Pas encore de billet",
                    "Réservez une place et votre billet apparaîtra ici.",
                    actionText = "Explorer les événements",
                    onAction = onExploreEvents
                )
            }
            else -> items(bookings, key = { it.id }) { booking ->
                BookingCard(
                    booking = booking,
                    onOpen = { onOpenTicket(booking.id) },
                    onCancel = { toCancel = booking },
                    onRebook = { viewModel.rebook(booking.eventId) }
                )
            }
        }
    }

    toCancel?.let { booking ->
        ConfirmDialog(
            title = "Annuler cette réservation ?",
            message = "Votre place pour « ${booking.eventTitle} » sera libérée.",
            confirmLabel = "Annuler la réservation",
            dismissLabel = "Garder ma place",
            onConfirm = { viewModel.cancel(booking.id) },
            onDismiss = { toCancel = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusFilter(selected: BookingStatus?, onSelect: (BookingStatus?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected == null, onClick = { onSelect(null) }, label = { Text("Toutes") })
        FilterChip(
            selected == BookingStatus.CONFIRMED,
            onClick = { onSelect(BookingStatus.CONFIRMED) },
            label = { Text("Confirmées") }
        )
        FilterChip(
            selected == BookingStatus.CANCELLED,
            onClick = { onSelect(BookingStatus.CANCELLED) },
            label = { Text("Annulées") }
        )
    }
}

@Composable
private fun BookingCard(booking: Booking, onOpen: () -> Unit, onCancel: () -> Unit, onRebook: () -> Unit) {
    val canRebook = booking.status == BookingStatus.CANCELLED &&
        booking.eventStatus == EventStatus.PUBLISHED && !booking.isPast()

    TicketCard(booking.eventCategory, booking.eventId, booking.eventDateMillis, onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryLabel(booking.eventCategory, Modifier.weight(1f))
            BookingStatusBadge(booking)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            booking.eventTitle,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            booking.eventLocation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        // Text buttons carry inner padding; the offset lines their label up with the title.
        val aligned = Modifier.offset(x = (-12).dp)
        when {
            booking.canCancel() -> TextButton(onClick = onCancel, modifier = aligned) {
                Text("Annuler ma place", color = MaterialTheme.colorScheme.error)
            }
            canRebook -> TextButton(onClick = onRebook, modifier = aligned) { Text("Réserver à nouveau") }
        }
    }
}
