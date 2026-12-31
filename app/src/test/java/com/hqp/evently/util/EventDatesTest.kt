package com.hqp.evently.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class EventDatesTest {
    // Far from UTC on both sides: a naive conversion would land on the wrong day.
    private val zones = listOf(ZoneId.of("America/Los_Angeles"), ZoneId.of("Asia/Tokyo"))

    private fun at(text: String, zone: ZoneId): Long =
        LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `picker shows the local calendar day`() = zones.forEach { zone ->
        val expected = at("2027-01-10T00:00:00", ZoneOffset.UTC)
        assertEquals(expected, EventDates.toPickerMillis(at("2027-01-10T23:30:00", zone), zone))
        assertEquals(expected, EventDates.toPickerMillis(at("2027-01-10T00:30:00", zone), zone))
    }

    @Test
    fun `picking a day keeps the time`() = zones.forEach { zone ->
        val picked = at("2027-02-03T00:00:00", ZoneOffset.UTC)
        val result = EventDates.withPickedDate(at("2027-01-10T20:15:00", zone), picked, zone)
        assertEquals(at("2027-02-03T20:15:00", zone), result)
    }

    @Test
    fun `picking a time keeps the day`() = zones.forEach { zone ->
        assertEquals(
            at("2027-01-10T08:05:00", zone),
            EventDates.withTime(at("2027-01-10T20:15:00", zone), 8, 5, zone)
        )
    }
}
