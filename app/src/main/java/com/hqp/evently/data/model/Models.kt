package com.hqp.evently.data.model

import java.util.Locale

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

    fun isPast(nowMillis: Long = System.currentTimeMillis()): Boolean = eventDateMillis <= nowMillis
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
    val eventPrice: Double = 0.0,
    val userName: String = ""
) {
    /** Printed on the ticket and in the organizer's attendee list so both can be matched at the door. */
    val reference: String get() = String.format(Locale.ROOT, "EVT-%04d-%04d", eventId, id)

    fun isPast(nowMillis: Long = System.currentTimeMillis()): Boolean = eventDateMillis <= nowMillis

    /** A ticket is only usable while the booking stands and the event is still on. */
    fun hasValidTicket(nowMillis: Long = System.currentTimeMillis()): Boolean =
        status == BookingStatus.CONFIRMED && eventStatus == EventStatus.PUBLISHED && !isPast(nowMillis)

    /** Also true while the organizer has moved the event back to draft, so nobody is stuck with a place. */
    fun canCancel(nowMillis: Long = System.currentTimeMillis()): Boolean =
        status == BookingStatus.CONFIRMED && eventStatus != EventStatus.CANCELLED && !isPast(nowMillis)
}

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
    val dateRange: DateRange = DateRange.ALL,
    val organizerId: Long? = null,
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
