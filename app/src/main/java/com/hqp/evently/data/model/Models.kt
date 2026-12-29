package com.hqp.evently.data.model

data class User(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: Role,
    val createdAtMillis: Long
)

data class Event(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val eventDateMillis: Long,
    val capacity: Int,
    val price: Double,
    val status: EventStatus,
    val organizerId: Long,
    val organizerName: String = "",
    val confirmedBookings: Int = 0,
    val isBookedByCurrentUser: Boolean = false
) {
    val spotsLeft: Int get() = (capacity - confirmedBookings).coerceAtLeast(0)
    val isSoldOut: Boolean get() = spotsLeft == 0
}

data class Booking(
    val id: Long,
    val eventId: Long,
    val userId: Long,
    val status: BookingStatus,
    val bookedAtMillis: Long,
    val eventTitle: String = "",
    val eventCategory: String = "",
    val eventLocation: String = "",
    val eventDateMillis: Long = 0L,
    val eventStatus: EventStatus = EventStatus.DRAFT,
    val userName: String = ""
)

enum class EventSortBy(val label: String, val column: String) {
    DATE("Date", "e.event_date"),
    TITLE("Titre", "e.title"),
    PRICE("Prix", "e.price"),
    CATEGORY("Catégorie", "e.category")
}

data class EventFilter(
    val query: String = "",
    val category: String? = null,
    val status: EventStatus? = null,
    val dateFromMillis: Long? = null,
    val dateToMillis: Long? = null,
    val sortBy: EventSortBy = EventSortBy.DATE,
    val ascending: Boolean = true
)

data class EventInput(
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val eventDateMillis: Long,
    val capacity: Int,
    val price: Double,
    val status: EventStatus
)
