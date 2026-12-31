package com.hqp.evently.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.db.DatabaseContract
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.User
import com.hqp.evently.data.model.canOrganize
import com.hqp.evently.ui.components.Avatar
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventCard
import com.hqp.evently.ui.components.EventPoster
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.SectionHeader
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.ui.components.TicketPart
import com.hqp.evently.ui.components.TicketShape
import com.hqp.evently.ui.components.topPerforation
import com.hqp.evently.util.DateFormats

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    user: User,
    onOpenEvents: (category: String?) -> Unit,
    onOpenEvent: (Long) -> Unit,
    onCreateEvent: () -> Unit,
    onOpenTicket: (Long) -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }
    StatusBarIcons(onDarkArtwork = false)

    val events by viewModel.upcomingEvents.collectAsState()
    val nextBooking by viewModel.nextBooking.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val inset = Modifier.padding(horizontal = ScreenPadding)

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(inset.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle("Bonjour, ${user.fullName.substringBefore(' ')}", Modifier.weight(1f))
                Avatar(user.fullName)
            }
        }
        if (loading) {
            item { LoadingBox() }
            return@LazyColumn
        }
        nextBooking?.let { booking ->
            item { NextTicket(booking, inset, onClick = { onOpenTicket(booking.id) }) }
        }
        if (user.role.canOrganize) {
            item { OrganizerPanel(stats, onCreateEvent, inset) }
        }
        item {
            CategoryRow(onSelect = { onOpenEvents(it) })
        }
        item {
            SectionHeader("Prochains événements", inset, "Tout voir") { onOpenEvents(null) }
        }
        if (events.isEmpty()) {
            item {
                EmptyState(
                    Icons.Default.EventAvailable,
                    "Rien de prévu pour l'instant",
                    "Les prochains événements publiés apparaîtront ici."
                )
            }
        }
        items(events, key = { it.id }) { event ->
            EventCard(event, onClick = { onOpenEvent(event.id) }, modifier = inset)
        }
    }
}

@Composable
private fun NextTicket(booking: Booking, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(Modifier.fillMaxWidth().height(148.dp).clip(TicketShape(TicketPart.TOP))) {
            EventPoster(booking.eventCategory, booking.eventId, Modifier.matchParentSize(), quiet = true)
            Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Text("Votre prochaine sortie", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text(
                    booking.eventTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        val colors = MaterialTheme.colorScheme
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.surface, TicketShape(TicketPart.BOTTOM))
                .topPerforation(colors.outlineVariant)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(DateFormats.toDisplayText(booking.eventDateMillis), style = MaterialTheme.typography.titleSmall)
                Text(
                    booking.eventLocation,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text("Voir le billet", style = MaterialTheme.typography.labelLarge, color = colors.primary)
        }
    }
}

@Composable
private fun OrganizerPanel(stats: HomeViewModel.OrganizerStats, onCreateEvent: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().background(colors.surface, MaterialTheme.shapes.large).padding(20.dp)
    ) {
        Text("Mon activité", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Figure(stats.publishedEvents, "en ligne", Modifier.weight(1f))
            Figure(stats.draftEvents, if (stats.draftEvents > 1) "brouillons" else "brouillon", Modifier.weight(1f))
            Figure(stats.confirmedBookings, if (stats.confirmedBookings > 1) "inscrits" else "inscrit", Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Créer un événement", onCreateEvent)
    }
}

@Composable
private fun Figure(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineLarge)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CategoryRow(onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        items(DatabaseContract.CATEGORIES) { category ->
            Box(
                Modifier
                    .widthIn(min = 128.dp)
                    .height(84.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.Button) { onSelect(category) }
            ) {
                EventPoster(category, seed = 2, Modifier.matchParentSize(), quiet = true)
                Text(
                    category,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                )
            }
        }
    }
}
