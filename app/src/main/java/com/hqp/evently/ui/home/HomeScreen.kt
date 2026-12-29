package com.hqp.evently.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventCard
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.RoleBadge
import com.hqp.evently.ui.components.SectionHeader
import com.hqp.evently.ui.theme.Indigo100
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.DateFormats

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    user: User,
    onOpenEvents: () -> Unit,
    onOpenEvent: (Long) -> Unit,
    onCreateEvent: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenUsers: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val events by viewModel.upcomingEvents.collectAsState()
    val bookings by viewModel.recentBookings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Bonjour, ${user.fullName.substringBefore(' ')}", style = MaterialTheme.typography.headlineSmall)
                Text("Que souhaitez-vous faire aujourd'hui ?", style = MaterialTheme.typography.bodyMedium, color = Ink500)
            }
            RoleBadge(user.role)
        }

        HeroBanner(onOpenEvents)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard("Événements", stats.availableEvents.toString(), Icons.Default.EventAvailable, Modifier.weight(1f))
            StatCard("Mes réservations", stats.myBookings.toString(), Icons.Default.ConfirmationNumber, Modifier.weight(1f))
            if (user.role == Role.ORGANIZER || user.role == Role.ADMIN) {
                StatCard("Organisés", stats.organizedEvents.toString(), Icons.Default.Add, Modifier.weight(1f))
            } else {
                StatCard("À découvrir", "7j", Icons.AutoMirrored.Filled.ArrowForward, Modifier.weight(1f))
            }
        }

        Text("Accès rapide", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (user.role == Role.ADMIN || user.role == Role.ORGANIZER) {
                QuickAction("Créer un événement", Icons.Default.Add, onCreateEvent)
            }
            QuickAction("Mes réservations", Icons.Default.ConfirmationNumber, onOpenBookings)
            if (user.role == Role.ADMIN) {
                QuickAction("Utilisateurs (${stats.totalUsers})", Icons.Default.Groups, onOpenUsers)
            }
        }

        SectionHeader("Événements à venir", "Voir tout", onOpenEvents)
        if (loading) {
            LoadingBox()
        } else if (events.isEmpty()) {
            EmptyState(Icons.Default.EventAvailable, "Aucun événement à venir", "Revenez bientôt ou créez le premier événement.")
        } else {
            events.forEach { event -> EventCard(event, onClick = { onOpenEvent(event.id) }) }
        }

        if (bookings.isNotEmpty()) {
            SectionHeader("Mes prochaines réservations", "Tout voir", onOpenBookings)
            bookings.forEach { booking ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenEvent(booking.eventId) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(booking.eventTitle, style = MaterialTheme.typography.titleSmall)
                            Text(DateFormats.toDisplayText(booking.eventDateMillis), style = MaterialTheme.typography.labelSmall, color = Ink500)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HeroBanner(onExplore: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
    ) {
        Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).size(90.dp)
                .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
        )
        Column(modifier = Modifier.padding(22.dp)) {
            Text("Vivez l'expérience", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text("Conférences, ateliers, concerts… tout est ici.", style = MaterialTheme.typography.bodySmall, color = Indigo100)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.clickable(onClick = onExplore),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Explorer le catalogue", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Ink500)
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.height(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
