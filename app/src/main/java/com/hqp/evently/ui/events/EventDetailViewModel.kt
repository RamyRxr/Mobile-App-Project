package com.hqp.evently.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventInput
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.MessageBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventDetailViewModel(
    private val container: AppContainer,
    private val user: User,
    private val messageBus: MessageBus,
    private val eventId: Long
) : ViewModel() {

    private val _event = MutableStateFlow<Event?>(null)
    val event: StateFlow<Event?> = _event.asStateFlow()
    private val _attendees = MutableStateFlow<List<Booking>>(emptyList())
    val attendees: StateFlow<List<Booking>> = _attendees.asStateFlow()
    private val _myBooking = MutableStateFlow<Booking?>(null)
    val myBooking: StateFlow<Booking?> = _myBooking.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val canManage: Boolean get() = user.role == Role.ADMIN || _event.value?.organizerId == user.id

    fun reload() {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = container.eventRepository.getById(eventId, user)
            val bookings = if (loaded != null && (user.role == Role.ADMIN || loaded.organizerId == user.id)) {
                container.bookingRepository.getBookingsForEvent(eventId, user).getOrElse { emptyList() }
                    .filter { it.status == BookingStatus.CONFIRMED }
            } else emptyList()
            val mine = if (loaded?.isBookedByCurrentUser == true) {
                container.bookingRepository.getBookingForEventAndUser(eventId, user.id)
            } else null
            withContext(Dispatchers.Main) {
                _event.value = loaded
                _attendees.value = bookings
                _myBooking.value = mine
                _isLoading.value = false
            }
        }
    }

    fun book() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.bookingRepository.book(eventId, user)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send("Réservation confirmée !") },
                    onFailure = { messageBus.send(it.message ?: "Réservation impossible") }
                )
                reload()
            }
        }
    }

    fun cancelMyBooking() {
        viewModelScope.launch(Dispatchers.IO) {
            val bookingId = container.bookingRepository.getBookingForEventAndUser(eventId, user.id)?.id
            val result = if (bookingId != null) {
                container.bookingRepository.cancel(bookingId, user)
            } else {
                Result.failure(IllegalStateException("Réservation introuvable"))
            }
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send("Réservation annulée") },
                    onFailure = { messageBus.send(it.message ?: "Annulation impossible") }
                )
                reload()
            }
        }
    }

    fun publish() = changeStatus(EventStatus.PUBLISHED, "Événement publié")
    fun cancelEvent() = changeStatus(EventStatus.CANCELLED, "Événement annulé")

    private fun changeStatus(status: EventStatus, confirmation: String) {
        val current = _event.value ?: return
        if (user.role != Role.ADMIN && current.organizerId != user.id) return
        val input = EventInput(
            title = current.title,
            description = current.description,
            category = current.category,
            location = current.location,
            eventDateMillis = current.eventDateMillis,
            capacity = current.capacity,
            price = current.price,
            status = status
        )
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.eventRepository.update(eventId, input, user)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send(confirmation) },
                    onFailure = { messageBus.send(it.message ?: "Mise à jour impossible") }
                )
                reload()
            }
        }
    }

    fun deleteEvent(onDeleted: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.eventRepository.delete(eventId, user)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send("Événement supprimé"); onDeleted() },
                    onFailure = { messageBus.send(it.message ?: "Suppression impossible") }
                )
            }
        }
    }
}
