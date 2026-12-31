package com.hqp.evently.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.util.Labels

private enum class Tone { POSITIVE, WARNING, NEGATIVE, NEUTRAL }

@Composable
private fun Badge(text: String, tone: Tone, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        Tone.POSITIVE -> colors.primaryContainer to colors.onPrimaryContainer
        Tone.WARNING -> colors.secondaryContainer to colors.onSecondaryContainer
        Tone.NEGATIVE -> colors.errorContainer to colors.onErrorContainer
        Tone.NEUTRAL -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Text(
        text = text,
        color = content,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        modifier = modifier
            .background(container, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
fun EventStatusBadge(event: Event, modifier: Modifier = Modifier) = when {
    event.status == EventStatus.CANCELLED -> Badge(event.status.label, Tone.NEGATIVE, modifier)
    event.isPast() -> Badge("Terminé", Tone.NEUTRAL, modifier)
    event.status == EventStatus.DRAFT -> Badge(event.status.label, Tone.WARNING, modifier)
    else -> Badge(event.status.label, Tone.POSITIVE, modifier)
}

@Composable
fun BookingStatusBadge(booking: Booking, modifier: Modifier = Modifier) = when {
    booking.status == BookingStatus.CANCELLED -> Badge("Réservation annulée", Tone.NEUTRAL, modifier)
    booking.eventStatus == EventStatus.CANCELLED -> Badge("Événement annulé", Tone.NEGATIVE, modifier)
    booking.isPast() -> Badge("Terminé", Tone.NEUTRAL, modifier)
    booking.eventStatus == EventStatus.DRAFT -> Badge("Événement suspendu", Tone.WARNING, modifier)
    else -> Badge(booking.status.label, Tone.POSITIVE, modifier)
}

@Composable
fun RoleBadge(role: Role, modifier: Modifier = Modifier) = when (role) {
    Role.ADMIN -> Badge(role.label, Tone.WARNING, modifier)
    Role.ORGANIZER -> Badge(role.label, Tone.POSITIVE, modifier)
    Role.CLIENT -> Badge(role.label, Tone.NEUTRAL, modifier)
}

@Composable
fun Avatar(
    fullName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary
) {
    Box(
        // The name is always written next to the avatar, so the initials add nothing for screen readers.
        modifier.size(size).background(container, CircleShape).clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(Labels.initials(fullName), color = content, style = MaterialTheme.typography.titleMedium)
    }
}
