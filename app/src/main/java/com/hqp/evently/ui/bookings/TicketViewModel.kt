package com.hqp.evently.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.User
import com.hqp.evently.data.repository.BookingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TicketState {
    data object Loading : TicketState
    data object Missing : TicketState
    data class Ready(val booking: Booking) : TicketState
}

class TicketViewModel(
    private val bookingRepository: BookingRepository,
    private val user: User,
    private val bookingId: Long
) : ViewModel() {

    private val _state = MutableStateFlow<TicketState>(TicketState.Loading)
    val state: StateFlow<TicketState> = _state.asStateFlow()

    fun reload() {
        viewModelScope.launch(Dispatchers.IO) {
            val booking = bookingRepository.getOwnBooking(bookingId, user.id)
            _state.value = if (booking == null) TicketState.Missing else TicketState.Ready(booking)
        }
    }
}
