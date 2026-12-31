package com.hqp.evently.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.User
import com.hqp.evently.data.model.canOrganize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val container: AppContainer,
    private val user: User
) : ViewModel() {

    private val _upcomingEvents = MutableStateFlow<List<Event>>(emptyList())
    val upcomingEvents: StateFlow<List<Event>> = _upcomingEvents.asStateFlow()
    private val _nextBooking = MutableStateFlow<Booking?>(null)
    val nextBooking: StateFlow<Booking?> = _nextBooking.asStateFlow()
    private val _stats = MutableStateFlow(OrganizerStats())
    val stats: StateFlow<OrganizerStats> = _stats.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun reload() {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val upcoming = container.eventRepository.getVisibleEvents(
                EventFilter(status = EventStatus.PUBLISHED), user
            ).filterNot { it.isPast(now) }
            val next = container.bookingRepository.getBookingsForUser(user.id, BookingStatus.CONFIRMED)
                .firstOrNull { it.hasValidTicket(now) }
            val stats = if (user.role.canOrganize) loadStats(now) else OrganizerStats()

            withContext(Dispatchers.Main) {
                _upcomingEvents.value = upcoming.filterNot { it.id == next?.eventId }.take(MAX_EVENTS)
                _nextBooking.value = next
                _stats.value = stats
                _isLoading.value = false
            }
        }
    }

    private fun loadStats(now: Long): OrganizerStats {
        val mine = container.eventRepository.getVisibleEvents(EventFilter(organizerId = user.id), user)
        val online = mine.filter { it.status == EventStatus.PUBLISHED && !it.isPast(now) }
        return OrganizerStats(
            publishedEvents = online.size,
            draftEvents = mine.count { it.status == EventStatus.DRAFT },
            confirmedBookings = online.sumOf { it.confirmedBookings }
        )
    }

    /** Figures about the user's own events: what is online now, and how many people are coming. */
    data class OrganizerStats(
        val publishedEvents: Int = 0,
        val draftEvents: Int = 0,
        val confirmedBookings: Int = 0
    )

    private companion object {
        const val MAX_EVENTS = 4
    }
}
