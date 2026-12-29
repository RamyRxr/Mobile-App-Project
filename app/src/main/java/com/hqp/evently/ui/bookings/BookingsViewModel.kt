package com.hqp.evently.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.MessageBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BookingsViewModel(
    private val container: AppContainer,
    private val user: User,
    private val messageBus: MessageBus
) : ViewModel() {

    private val _statusFilter = MutableStateFlow<BookingStatus?>(null)
    val statusFilter: StateFlow<BookingStatus?> = _statusFilter.asStateFlow()
    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { reload() }

    fun setStatusFilter(status: BookingStatus?) {
        _statusFilter.value = status
        reload()
    }

    fun reload() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.bookingRepository.getBookingsForUser(user.id, _statusFilter.value)
            withContext(Dispatchers.Main) {
                _bookings.value = result
                _isLoading.value = false
            }
        }
    }

    fun cancel(bookingId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.bookingRepository.cancel(bookingId, user)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send("Réservation annulée") },
                    onFailure = { messageBus.send(it.message ?: "Annulation impossible") }
                )
                reload()
            }
        }
    }

    fun rebook(eventId: Long) {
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
}
