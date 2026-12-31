package com.hqp.evently.data

import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.EventStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingTest {
    private val now = 1_000_000L
    private val valid = Booking(
        id = 7, eventId = 3, userId = 1, status = BookingStatus.CONFIRMED, bookedAtMillis = 0,
        eventDateMillis = now + 1, eventStatus = EventStatus.PUBLISHED
    )

    @Test
    fun `reference identifies the event then the booking`() {
        assertEquals("EVT-0003-0007", valid.reference)
    }

    @Test
    fun `ticket is valid only when confirmed, published and still to come`() {
        assertTrue(valid.hasValidTicket(now))
        assertFalse(valid.copy(status = BookingStatus.CANCELLED).hasValidTicket(now))
        assertFalse(valid.copy(eventStatus = EventStatus.CANCELLED).hasValidTicket(now))
        assertFalse(valid.copy(eventDateMillis = now).hasValidTicket(now))
    }

    @Test
    fun `place can still be given up when the event goes back to draft`() {
        val suspended = valid.copy(eventStatus = EventStatus.DRAFT)

        assertFalse(suspended.hasValidTicket(now))
        assertTrue(suspended.canCancel(now))
    }

    @Test
    fun `place cannot be cancelled twice, after the event, or once the event is off`() {
        assertFalse(valid.copy(status = BookingStatus.CANCELLED).canCancel(now))
        assertFalse(valid.copy(eventStatus = EventStatus.CANCELLED).canCancel(now))
        assertFalse(valid.copy(eventDateMillis = now).canCancel(now))
    }
}
