package com.hqp.evently.data

import com.hqp.evently.data.model.DateRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class DateRangeTest {
    private val zone = ZoneId.of("Africa/Casablanca")
    private val now = at("2026-12-31T19:30:00")

    private fun at(text: String): Long = LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    private fun DateRange.contains(text: String): Boolean {
        val bounds = bounds(now, zone)
        val millis = at(text)
        return millis >= (bounds.fromMillis ?: Long.MIN_VALUE) && millis <= (bounds.toMillis ?: Long.MAX_VALUE)
    }

    @Test
    fun `next seven days stops at the end of the seventh day`() {
        assertTrue(DateRange.NEXT_SEVEN_DAYS.contains("2027-01-07T23:59:00"))
        assertTrue(!DateRange.NEXT_SEVEN_DAYS.contains("2027-01-08T00:00:00"))
    }

    @Test
    fun `this month excludes the next one even on the last day`() {
        assertTrue(DateRange.THIS_MONTH.contains("2026-12-31T23:00:00"))
        assertTrue(!DateRange.THIS_MONTH.contains("2027-01-01T00:00:00"))
    }

    @Test
    fun `past and upcoming never overlap`() {
        assertEquals(now, DateRange.UPCOMING.bounds(now, zone).fromMillis)
        assertEquals(now - 1, DateRange.PAST.bounds(now, zone).toMillis)
    }

    @Test
    fun `all dates has no bounds`() {
        assertNull(DateRange.ALL.bounds(now, zone).fromMillis)
        assertNull(DateRange.ALL.bounds(now, zone).toMillis)
    }
}
