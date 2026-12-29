package com.hqp.evently.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventSortBy
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.User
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
    private val _recentBookings = MutableStateFlow<List<Booking>>(emptyList())
    val recentBookings: StateFlow<List<Booking>> = _recentBookings.asStateFlow()
    private val _stats = MutableStateFlow(HomeStats())
    val stats: StateFlow<HomeStats> = _stats.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { reload() }

    fun reload() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val allEvents = container.eventRepository.getVisibleEvents(
                EventFilter(sortBy = EventSortBy.DATE, ascending = true), user
            )
            val published = allEvents.filter { it.status == EventStatus.PUBLISHED && it.eventDateMillis > now }
            val bookings = container.bookingRepository.getBookingsForUser(user.id, BookingStatus.CONFIRMED)
            val userCount = if (user.role == com.hqp.evently.data.model.Role.ADMIN) {
                container.userRepository.getAllUsers().size
            } else 0

            withContext(Dispatchers.Main) {
                _upcomingEvents.value = published.take(4)
                _recentBookings.value = bookings.filter { it.eventDateMillis > now }.take(2)
                _stats.value = HomeStats(
                    availableEvents = published.size,
                    myBookings = bookings.count { it.eventDateMillis > now },
                    organizedEvents = allEvents.count { it.organizerId == user.id },
                    totalUsers = userCount
                )
                _isLoading.value = false
            }
        }
    }

    data class HomeStats(
        val availableEvents: Int = 0,
        val myBookings: Int = 0,
        val organizedEvents: Int = 0,
        val totalUsers: Int = 0
    )
}
