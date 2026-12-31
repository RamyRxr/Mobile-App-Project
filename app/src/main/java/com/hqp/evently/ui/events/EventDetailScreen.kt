package com.hqp.evently.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.BackTopBar
import com.hqp.evently.ui.components.CategoryLabel
import com.hqp.evently.ui.components.ConfirmDialog
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventPoster
import com.hqp.evently.ui.components.EventStatusBadge
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.SecondaryButton
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Labels

private enum class Confirmation { DELETE_EVENT, CANCEL_EVENT, CANCEL_BOOKING }

@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit,
    onOpenTicket: (Long) -> Unit
) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val event by viewModel.event.collectAsState()
    val attendees by viewModel.attendees.collectAsState()
    val myBooking by viewModel.myBooking.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var confirmation by rememberSaveable { mutableStateOf<Confirmation?>(null) }

    val current = event
    StatusBarIcons(onDarkArtwork = current != null)
    if (current == null) {
        Column {
            BackTopBar("Événement", onBack)
            if (loading) {
                LoadingBox()
            } else {
                EmptyState(
                    Icons.Default.EventBusy,
                    "Événement indisponible",
                    "Il a été supprimé, annulé ou n'est pas encore publié.",
                    actionText = "Retour",
                    onAction = onBack
                )
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PosterHeader(
                event = current,
                canManage = viewModel.canManage,
                onBack = onBack,
                onEdit = { onEdit(current.id) },
                onDelete = { confirmation = Confirmation.DELETE_EVENT }
            )
            Column(Modifier.padding(ScreenPadding), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                EventSummary(current, showStatus = viewModel.canManage || current.isPast())
                Capacity(current)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionTitle("À propos")
                    Text(current.description, style = MaterialTheme.typography.bodyLarge)
                }
                if (viewModel.canManage) {
                    ManagementSection(
                        event = current,
                        attendees = attendees,
                        onPublish = viewModel::publish,
                        onCancelEvent = { confirmation = Confirmation.CANCEL_EVENT }
                    )
                }
            }
        }
        BookingBar(
            event = current,
            onBook = viewModel::book,
            onOpenTicket = { myBooking?.let { onOpenTicket(it.id) } },
            onCancelBooking = { confirmation = Confirmation.CANCEL_BOOKING }
        )
    }

    confirmation?.let { pending ->
        DetailConfirmation(
            pending = pending,
            event = current,
            onConfirm = {
                when (pending) {
                    Confirmation.DELETE_EVENT -> viewModel.deleteEvent(onDeleted)
                    Confirmation.CANCEL_EVENT -> viewModel.cancelEvent()
                    Confirmation.CANCEL_BOOKING -> viewModel.cancelMyBooking()
                }
            },
            onDismiss = { confirmation = null }
        )
    }
}

@Composable
private fun DetailConfirmation(pending: Confirmation, event: Event, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val attendees = Labels.count(event.confirmedBookings, "réservation")
    when (pending) {
        Confirmation.DELETE_EVENT -> ConfirmDialog(
            title = "Supprimer cet événement ?",
            message = "L'événement et ses réservations ($attendees) seront supprimés définitivement.",
            confirmLabel = "Supprimer",
            dismissLabel = "Conserver",
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        Confirmation.CANCEL_EVENT -> ConfirmDialog(
            title = "Annuler cet événement ?",
            message = "Il disparaîtra du catalogue et les billets déjà réservés ne seront plus valables ($attendees).",
            confirmLabel = "Annuler l'événement",
            dismissLabel = "Le maintenir",
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        Confirmation.CANCEL_BOOKING -> ConfirmDialog(
            title = "Annuler votre réservation ?",
            message = "Votre place sera libérée pour quelqu'un d'autre.",
            confirmLabel = "Annuler la réservation",
            dismissLabel = "Garder ma place",
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun PosterHeader(
    event: Event,
    canManage: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Box(Modifier.fillMaxWidth().height(260.dp)) {
        EventPoster(event.category, event.id, Modifier.matchParentSize())
        // Keeps the white status bar icons readable over the light parts of the artwork.
        Box(
            Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
        )
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PosterButton(Icons.AutoMirrored.Filled.ArrowBack, "Retour", onBack)
            Box(Modifier.weight(1f))
            if (canManage) {
                PosterButton(Icons.Default.Edit, "Modifier", onEdit)
                PosterButton(Icons.Default.Delete, "Supprimer", onDelete)
            }
        }
    }
}

/** Opaque background so the icon stays visible over any artwork. */
@Composable
private fun PosterButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(icon, contentDescription = description)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun EventSummary(event: Event, showStatus: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryLabel(event.category, Modifier.weight(1f))
            if (showStatus) EventStatusBadge(event)
        }
        Text(event.title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
        DetailRow(
            Icons.Default.CalendarMonth,
            DateFormats.toLongDate(event.eventDateMillis),
            "À ${DateFormats.toTime(event.eventDateMillis)}"
        )
        DetailRow(Icons.Default.LocationOn, event.location, "Lieu")
        DetailRow(Icons.Default.Person, event.organizerName, "Organisateur")
    }
}

@Composable
private fun DetailRow(icon: ImageVector, title: String, caption: String) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Capacity(event: Event) {
    val colors = MaterialTheme.colorScheme
    val fill = (event.confirmedBookings.toFloat() / event.capacity.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${event.confirmedBookings} / ${event.capacity} inscrits",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                Labels.spotsLeft(event.spotsLeft),
                style = MaterialTheme.typography.bodyMedium,
                color = if (event.isSoldOut) colors.error else colors.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { fill },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = if (event.isSoldOut) colors.error else colors.primary,
            trackColor = colors.outlineVariant,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun ManagementSection(
    event: Event,
    attendees: List<Booking>,
    onPublish: () -> Unit,
    onCancelEvent: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Gestion")
        if (event.status != EventStatus.PUBLISHED) {
            PrimaryButton(if (event.status == EventStatus.CANCELLED) "Remettre en ligne" else "Publier", onPublish)
        }
        if (event.status != EventStatus.CANCELLED) {
            SecondaryButton("Annuler l'événement", onCancelEvent, isDestructive = true)
        }
        SectionTitle("Participants (${attendees.size})")
        if (attendees.isEmpty()) {
            Text(
                "Personne n'est inscrit pour le moment.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            AttendeeList(attendees)
        }
    }
}

@Composable
private fun BookingBar(event: Event, onBook: () -> Unit, onOpenTicket: () -> Unit, onCancelBooking: () -> Unit) {
    val isOpen = event.status == EventStatus.PUBLISHED && !event.isPast()
    if (!isOpen) {
        // Nothing to book: only keep the content clear of the system bar.
        Box(Modifier.navigationBarsPadding())
        return
    }
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = ScreenPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (event.isBookedByCurrentUser) {
                SecondaryButton(
                    "Annuler", onCancelBooking, Modifier.weight(1f), isDestructive = true
                )
                PrimaryButton("Voir mon billet", onOpenTicket, Modifier.weight(1.6f))
            } else {
                Column(Modifier.weight(1f)) {
                    Text(Labels.price(event.price), style = MaterialTheme.typography.titleLarge)
                    if (event.price > 0) {
                        Text(
                            "par personne",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                PrimaryButton(
                    if (event.isSoldOut) "Complet" else "Réserver",
                    onBook,
                    Modifier.weight(1.4f),
                    enabled = !event.isSoldOut
                )
            }
        }
    }
}
