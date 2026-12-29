package com.hqp.evently.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.BookingStatusBadge
import com.hqp.evently.ui.components.EventStatusBadge
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.SecondaryButton
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.DateFormats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val event by viewModel.event.collectAsState()
    val attendees by viewModel.attendees.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column {
        TopAppBar(
            title = { Text("Détails de l'événement") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") } },
            actions = {
                if (viewModel.canManage) {
                    IconButton(onClick = { event?.let { onEdit(it.id) } }) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Supprimer")
                    }
                }
            }
        )

        if (loading) {
            LoadingBox()
        } else if (event == null) {
            Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Événement introuvable", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))
                SecondaryButton("Retour", onBack)
            }
        } else {
            val current = event!!
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(current.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f))
                            EventStatusBadge(current.status)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(current.title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                }

                DetailRow(Icons.Default.CalendarMonth, "Date et heure", DateFormats.toDisplayText(current.eventDateMillis))
                DetailRow(Icons.Default.LocationOn, "Lieu", current.location)
                DetailRow(Icons.Default.Person, "Organisateur", current.organizerName)
                DetailRow(Icons.Default.People, "Participants", "${current.confirmedBookings} / ${current.capacity} (${current.spotsLeft} places libres)")

                val fill = if (current.capacity > 0) current.confirmedBookings.toFloat() / current.capacity else 0f
                LinearProgressIndicator(
                    progress = { fill.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tarif", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (current.price == 0.0) "Gratuit" else String.format("%.0f MAD", current.price),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text("À propos", style = MaterialTheme.typography.titleMedium)
                Text(current.description, style = MaterialTheme.typography.bodyMedium, color = Ink500)

                Spacer(Modifier.height(4.dp))
                if (current.status == EventStatus.PUBLISHED && current.eventDateMillis > System.currentTimeMillis()) {
                    if (current.isBookedByCurrentUser) {
                        SecondaryButton("Annuler ma réservation", viewModel::cancelMyBooking)
                    } else {
                        PrimaryButton(
                            if (current.isSoldOut) "Événement complet" else "Réserver une place",
                            viewModel::book,
                            enabled = !current.isSoldOut
                        )
                    }
                }

                if (viewModel.canManage) {
                    Text("Gestion de l'événement", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (current.status != EventStatus.PUBLISHED) {
                            PrimaryButton("Publier", viewModel::publish, modifier = Modifier.weight(1f))
                        }
                        if (current.status != EventStatus.CANCELLED) {
                            SecondaryButton("Annuler l'événement", viewModel::cancelEvent, modifier = Modifier.weight(1f))
                        }
                    }
                    if (attendees.isNotEmpty()) {
                        Text("Réservations (${attendees.size})", style = MaterialTheme.typography.titleMedium)
                        attendees.forEach { booking ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(booking.userName, style = MaterialTheme.typography.bodyMedium)
                                    BookingStatusBadge(booking.status)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer cet événement ?") },
            text = { Text("Toutes les réservations associées seront également supprimées. Cette action est irréversible.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteEvent(onDeleted)
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Ink500)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
