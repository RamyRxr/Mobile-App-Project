package com.hqp.evently.ui.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.BackTopBar
import com.hqp.evently.ui.components.BookingStatusBadge
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventPoster
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.SecondaryButton
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.ui.components.TicketPart
import com.hqp.evently.ui.components.TicketShape
import com.hqp.evently.ui.components.topPerforation
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Labels

@Composable
fun TicketScreen(viewModel: TicketViewModel, onBack: () -> Unit, onOpenEvent: (Long) -> Unit) {
    LaunchedEffect(Unit) { viewModel.reload() }
    StatusBarIcons(onDarkArtwork = false)
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        BackTopBar("Mon billet", onBack)
        when (val current = state) {
            TicketState.Loading -> LoadingBox()
            TicketState.Missing -> EmptyState(
                Icons.Default.ConfirmationNumber,
                "Billet introuvable",
                "Cette réservation n'existe plus.",
                actionText = "Retour",
                onAction = onBack
            )
            is TicketState.Ready -> Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding)
                    .navigationBarsPadding()
            ) {
                Ticket(current.booking)
                Spacer(Modifier.height(20.dp))
                // Clients can only open published events, so the link would lead nowhere otherwise.
                if (current.booking.eventStatus == EventStatus.PUBLISHED) {
                    SecondaryButton("Voir l'événement", { onOpenEvent(current.booking.eventId) })
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun Ticket(booking: Booking) {
    val colors = MaterialTheme.colorScheme
    Column {
        Column(Modifier.fillMaxWidth().clip(TicketShape(TicketPart.TOP)).background(colors.surface)) {
            EventPoster(booking.eventCategory, booking.eventId, Modifier.fillMaxWidth().height(132.dp))
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BookingStatusBadge(booking)
                Text(booking.eventTitle, style = MaterialTheme.typography.headlineMedium)
                TicketLine("Date", DateFormats.toLongDate(booking.eventDateMillis))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TicketLine("Heure", DateFormats.toTime(booking.eventDateMillis), Modifier.weight(1f))
                    TicketLine("Tarif", Labels.price(booking.eventPrice), Modifier.weight(1f))
                }
                TicketLine("Lieu", booking.eventLocation)
                TicketLine("Au nom de", booking.userName)
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surface, TicketShape(TicketPart.BOTTOM))
                .topPerforation(colors.outlineVariant)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (booking.hasValidTicket()) {
                // Always black on white, even in dark mode: inverted codes fail on many scanners.
                Box(Modifier.background(Color.White, MaterialTheme.shapes.small).padding(16.dp)) {
                    QrCode(booking.reference, "Code QR du billet ${booking.reference}", Modifier.size(168.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(booking.reference, style = MaterialTheme.typography.titleLarge)
                Text(
                    "À présenter à l'entrée",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            } else {
                Text(
                    "Ce billet n'est pas valable",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(booking.reference, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TicketLine(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
