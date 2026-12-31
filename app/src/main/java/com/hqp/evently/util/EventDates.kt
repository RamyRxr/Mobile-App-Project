package com.hqp.evently.util

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * Conversions between an event instant and the Material date picker, which represents
 * a day as midnight UTC whatever the phone's time zone.
 */
object EventDates {
    private fun local(millis: Long, zone: ZoneId): ZonedDateTime = Instant.ofEpochMilli(millis).atZone(zone)

    fun toPickerMillis(millis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        local(millis, zone).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    /** Keeps the time of day of [currentMillis] and moves it to the day chosen in the picker. */
    fun withPickedDate(currentMillis: Long, pickerMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = Instant.ofEpochMilli(pickerMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.atTime(timeOf(currentMillis, zone)).atZone(zone).toInstant().toEpochMilli()
    }

    fun withTime(currentMillis: Long, hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long =
        local(currentMillis, zone).toLocalDate().atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    fun timeOf(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalTime =
        local(millis, zone).toLocalTime().withSecond(0).withNano(0)
}
