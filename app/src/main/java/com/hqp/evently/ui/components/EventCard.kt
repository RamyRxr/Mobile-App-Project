package com.hqp.evently.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.theme.categoryStyle
import com.hqp.evently.ui.theme.onSurfaceColor
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Labels

/** Ticket-shaped row: category artwork with the date on the stub, details on the main part. */
@Composable
fun TicketCard(
    category: String,
    seed: Long,
    dateMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        DateStub(category, seed, dateMillis)
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface, TicketShape(TicketPart.END))
                .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            content = content
        )
    }
}

@Composable
private fun DateStub(category: String, seed: Long, dateMillis: Long) {
    Box(Modifier.width(80.dp).fillMaxHeight().clip(TicketShape(TicketPart.START)), Alignment.Center) {
        EventPoster(category, seed, Modifier.matchParentSize(), quiet = true)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 12.dp)) {
            Text(DateFormats.toDay(dateMillis), style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(DateFormats.toMonth(dateMillis), style = MaterialTheme.typography.labelLarge, color = Color.White)
            Text(DateFormats.toTime(dateMillis), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
fun CategoryLabel(category: String, modifier: Modifier = Modifier) {
    Text(
        category,
        style = MaterialTheme.typography.labelMedium,
        color = categoryStyle(category).onSurfaceColor(),
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
fun EventCard(event: Event, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TicketCard(event.category, event.id, event.eventDateMillis, onClick, modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryLabel(event.category, Modifier.weight(1f))
            // "Publié" is the normal case; only exceptions deserve a badge.
            if (event.status != EventStatus.PUBLISHED || event.isPast()) EventStatusBadge(event)
        }
        Spacer(Modifier.height(2.dp))
        Text(event.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            event.location,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f).height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Labels.price(event.price), style = MaterialTheme.typography.titleMedium)
            Availability(event)
        }
    }
}

@Composable
private fun RowScope.Availability(event: Event) {
    val colors = MaterialTheme.colorScheme
    if (event.isBookedByCurrentUser) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, Modifier.size(16.dp), tint = colors.primary)
            Text("Inscrit", style = MaterialTheme.typography.labelMedium, color = colors.primary)
        }
    } else {
        Text(
            Labels.spotsLeft(event.spotsLeft),
            style = MaterialTheme.typography.labelMedium,
            color = if (event.isSoldOut) colors.error else colors.onSurfaceVariant
        )
    }
}
